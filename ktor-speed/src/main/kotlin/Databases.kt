package com.example

import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.plugins.contentnegotiation.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import io.vertx.pgclient.PgConnectOptions
import io.vertx.pgclient.PgPool
import io.vertx.sqlclient.PoolOptions
import io.vertx.kotlin.coroutines.await
import kotlinx.coroutines.runBlocking
import java.sql.Connection
import java.sql.DriverManager

// Global pool instance (will be initialized in configureDatabases)
lateinit var pgPool: PgPool

fun Application.configureDatabases() {
    val dbConnection: Connection = connectToPostgres(embedded = true)
    val cityService = CityService(dbConnection)
    
    // Configure Vert.x PostgreSQL pool for users
    configureUserDatabase()
    
    routing {
    
        // Create city
        post("/cities") {
            val city = call.receive<City>()
            val id = cityService.create(city)
            call.respond(HttpStatusCode.Created, id)
        }
    
        // Read city
        get("/cities/{id}") {
            val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
            try {
                val city = cityService.read(id)
                call.respond(HttpStatusCode.OK, city)
            } catch (e: Exception) {
                call.respond(HttpStatusCode.NotFound)
            }
        }
    
        // Update city
        put("/cities/{id}") {
            val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
            val user = call.receive<City>()
            cityService.update(id, user)
            call.respond(HttpStatusCode.OK)
        }
    
        // Delete city
        delete("/cities/{id}") {
            val id = call.parameters["id"]?.toInt() ?: throw IllegalArgumentException("Invalid ID")
            cityService.delete(id)
            call.respond(HttpStatusCode.OK)
        }
    }
}
/**
 * Makes a connection to a Postgres database.
 *
 * In order to connect to your running Postgres process,
 * please specify the following parameters in your configuration file:
 * - postgres.url -- Url of your running database process.
 * - postgres.user -- Username for database connection
 * - postgres.password -- Password for database connection
 *
 * If you don't have a database process running yet, you may need to [download]((https://www.postgresql.org/download/))
 * and install Postgres and follow the instructions [here](https://postgresapp.com/).
 * Then, you would be able to edit your url,  which is usually "jdbc:postgresql://host:port/database", as well as
 * user and password values.
 *
 *
 * @param embedded -- if [true] defaults to an embedded database for tests that runs locally in the same process.
 * In this case you don't have to provide any parameters in configuration file, and you don't have to run a process.
 *
 * @return [Connection] that represent connection to the database. Please, don't forget to close this connection when
 * your application shuts down by calling [Connection.close]
 * */
fun Application.connectToPostgres(embedded: Boolean): Connection {
    Class.forName("org.h2.Driver")
    if (embedded) {
        log.info("Using embedded H2 database for testing; replace this flag to use postgres")
        return DriverManager.getConnection("jdbc:h2:mem:test;DB_CLOSE_DELAY=-1", "root", "")
    } else {
        val url = environment.config.property("postgres.url").getString()
        log.info("Connecting to postgres database at $url")
        val user = environment.config.property("postgres.user").getString()
        val password = environment.config.property("postgres.password").getString()

        return DriverManager.getConnection(url, user, password)
    }
}

fun Application.configureUserDatabase() {
    // Try environment variables first, then config file, then default to in-memory H2
    val dbUrl = System.getenv("POSTGRES_URL") ?: try {
        environment.config.property("postgres.url").getString()
    } catch (e: Exception) {
        null
    }
    
    val user = System.getenv("POSTGRES_USER") ?: try {
        environment.config.property("postgres.user").getString()
    } catch (e: Exception) {
        "postgres"
    }
    
    val password = System.getenv("POSTGRES_PASSWORD") ?: try {
        environment.config.property("postgres.password").getString()
    } catch (e: Exception) {
        ""
    }
    
    // Parse the JDBC URL to extract host, port, and database
    // Expected format: jdbc:postgresql://host:port/database
    val (host, port, database) = if (dbUrl != null && dbUrl.startsWith("jdbc:postgresql://")) {
        val withoutPrefix = dbUrl.removePrefix("jdbc:postgresql://")
        val parts = withoutPrefix.split("/")
        val hostPort = parts[0].split(":")
        Triple(hostPort[0], hostPort.getOrNull(1)?.toIntOrNull() ?: 5432, parts.getOrNull(1) ?: "postgres")
    } else {
        log.info("Using in-memory H2 database for user data (no PostgreSQL configured)")
        // For H2, we won't use Vert.x pool - will be handled separately
        Triple("localhost", 5432, "h2mem")
    }
    
    if (database != "h2mem") {
        log.info("Configuring Vert.x PostgreSQL pool: host=$host, port=$port, database=$database, user=$user")
        
        val connectOptions = PgConnectOptions()
            .setHost(host)
            .setPort(port)
            .setDatabase(database)
            .setUser(user)
            .setPassword(password)
        
        val poolOptions = PoolOptions()
            .setMaxSize(10)
        
        pgPool = PgPool.pool(connectOptions, poolOptions)
        
        // Create table if it doesn't exist
        runBlocking {
            try {
                pgPool.query("""
                    CREATE TABLE IF NOT EXISTS users (
                        id BIGSERIAL PRIMARY KEY,
                        username VARCHAR(100) UNIQUE NOT NULL,
                        email VARCHAR(255) UNIQUE NOT NULL,
                        created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                    )
                """.trimIndent()).execute().await()
                log.info("User table created or already exists")
            } catch (e: Exception) {
                log.error("Failed to create users table", e)
            }
        }
    }
}

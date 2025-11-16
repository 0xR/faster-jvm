package com.example

import kotlinx.coroutines.Dispatchers
import org.jetbrains.exposed.dao.LongEntity
import org.jetbrains.exposed.dao.LongEntityClass
import org.jetbrains.exposed.dao.id.EntityID
import org.jetbrains.exposed.dao.id.LongIdTable
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.javatime.datetime
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

// Database table definition
object UserTable : LongIdTable("users") {
    val username = varchar("username", 100).uniqueIndex()
    val email = varchar("email", 255).uniqueIndex()
    val createdAt = datetime("created_at").clientDefault { LocalDateTime.now() }
}

// DAO entity
class UserDAO(id: EntityID<Long>) : LongEntity(id) {
    companion object : LongEntityClass<UserDAO>(UserTable)

    var username by UserTable.username
    var email by UserTable.email
    var createdAt by UserTable.createdAt
}

// Extension function for safe database transactions
suspend fun <T> suspendTransaction(block: Transaction.() -> T): T =
    newSuspendedTransaction(Dispatchers.IO, statement = block)

// Converter function from DAO to model
fun daoToModel(dao: UserDAO): User = User(
    id = dao.id.value,
    username = dao.username,
    email = dao.email,
    createdAt = dao.createdAt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)
)

// PostgreSQL implementation of UserRepository
class PostgresUserRepository : UserRepository {
    
    override suspend fun findByUsername(username: String): User? = suspendTransaction {
        UserDAO.find { UserTable.username eq username }
            .limit(1)
            .map(::daoToModel)
            .firstOrNull()
    }
    
    override suspend fun findByEmail(email: String): User? = suspendTransaction {
        UserDAO.find { UserTable.email eq email }
            .limit(1)
            .map(::daoToModel)
            .firstOrNull()
    }
    
    override suspend fun findByUsernameContainingIgnoreCase(username: String): List<User> = suspendTransaction {
        UserDAO.find { UserTable.username.lowerCase() like "%${username.lowercase()}%" }
            .map(::daoToModel)
    }
    
    override suspend fun findByEmailDomain(domain: String): List<User> = suspendTransaction {
        UserDAO.find { UserTable.email like "%@$domain" }
            .map(::daoToModel)
    }
    
    override suspend fun findAllOrderByCreatedAtDesc(): List<User> = suspendTransaction {
        UserDAO.all().orderBy(UserTable.createdAt to SortOrder.DESC)
            .map(::daoToModel)
    }
    
    override suspend fun save(user: User): User = suspendTransaction {
        if (user.id == null) {
            // Create new user
            val dao = UserDAO.new {
                username = user.username
                email = user.email
                // createdAt is set automatically by clientDefault
            }
            daoToModel(dao)
        } else {
            // Update existing user
            val dao = UserDAO[user.id]
            dao.username = user.username
            dao.email = user.email
            daoToModel(dao)
        }
    }
    
    override suspend fun findById(id: Long): User? = suspendTransaction {
        UserDAO.findById(id)?.let(::daoToModel)
    }
    
    override suspend fun count(): Long = suspendTransaction {
        UserDAO.count()
    }
    
    override suspend fun deleteById(id: Long): Boolean = suspendTransaction {
        val rowsDeleted = UserTable.deleteWhere { UserTable.id eq id }
        rowsDeleted == 1
    }
}
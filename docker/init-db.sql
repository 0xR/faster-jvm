-- Initialize databases for faster-jvm projects

-- Create database for Spring Boot application (only if not exists)
SELECT 'CREATE DATABASE speedtest'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'speedtest')\gexec

-- Create database for Quarkus application (only if not exists) 
SELECT 'CREATE DATABASE quarkus_speedtest'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'quarkus_speedtest')\gexec

-- Switch to speedtest database for Spring Boot
\c speedtest;

-- Create a sample table for testing (Spring Boot)
CREATE TABLE IF NOT EXISTS users (
    id SERIAL PRIMARY KEY,
    username VARCHAR(100) NOT NULL UNIQUE,
    email VARCHAR(255) NOT NULL UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Create an index on email
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);

-- Insert some sample data for Spring Boot
INSERT INTO users (username, email) VALUES
    ('john_doe', 'john@example.com'),
    ('jane_smith', 'jane@example.com'),
    ('bob_wilson', 'bob@example.com')
ON CONFLICT DO NOTHING;

-- Switch to quarkus_speedtest database for Quarkus
\c quarkus_speedtest;

-- Note: Quarkus will auto-create its own tables via Hibernate
-- The User entity will create the users table automatically

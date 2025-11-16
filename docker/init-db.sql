-- Initialize databases for faster-jvm projects

-- Create database for Spring Boot application (only if not exists)
SELECT 'CREATE DATABASE speedtest'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'speedtest')\gexec

-- Create database for Quarkus application (only if not exists) 
SELECT 'CREATE DATABASE quarkus_speedtest'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'quarkus_speedtest')\gexec

-- Create database for Ktor application (only if not exists)
SELECT 'CREATE DATABASE ktorspeedtest'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'ktorspeedtest')\gexec
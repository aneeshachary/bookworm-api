1. Project Overview
Bookworm API, a Java 21 Spring Boot backend
PostgreSQL database
JWT authentication
Swagger/OpenAPI documentation
Flyway database migrations
2. Prerequisites
Java JDK 21
Apache Maven
PostgreSQL
Git
VS Code (optional)
3. Database Configuration
In application.yml:



spring:
  datasource:
    url: ${DB_URL:jdbc:postgresql://localhost:5432/BobCapstone}
    username: ${DB_USERNAME:postgres}
    password: ${DB_PASSWORD}
    driver-class-name: org.postgresql.Driver
 
bookworm:
  jwt:
    secret: ${JWT_SECRET}
 
server:
  port: 8080
Preserve your other existing YAML settings.

4. Environment Variables
In Windows PowerShell:



$env:DB_PASSWORD = Read-Host "PostgreSQL password"
Generate a JWT secret:



$bytes = New-Object byte[] 32
[System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
$secret = [Convert]::ToBase64String($bytes)
Save it permanently:



[Environment]::SetEnvironmentVariable("JWT_SECRET", $secret, "User")
Restart VS Code to load the saved variable.

5. Build and Run
From the directory containing pom.xml:



mvn clean install
Start the application:



mvn spring-boot:run
6. Swagger UI
Open http://localhost:8080/swagger-ui/index.html.

Test the endpoints:

Method	Endpoint
POST	/v1/auth/register
POST	/v1/auth/login
GET	/v1/books
GET	/v1/books/{bookId}
POST	/v1/cart/items
POST	/v1/orders
For book listing, start with page=1 and pageSize=10.

7. GitHub Security
Add to .gitignore:



.env
.env.*
!.env.example
target/
*.log
Never commit actual passwords, JWT signing secrets, or authentication tokens.

8. Important Notes
PostgreSQL must be running before starting the application.
Each developer must configure their own environment variables.
The application does not remain running after its PowerShell process closes.
The books table currently contains no records, so book-listing responses may be empty.
Existing Flyway migrations should be used to initialize the schema.
API Documentation
The Bookworm API provides REST endpoints for:

User registration and authentication
Book catalogue management
Shopping cart operations
Wishlist management
Order processing
Payment processing
Book reviews
Swagger Documentation
After starting the Spring Boot application, access:

http://localhost:8080/swagger-ui/index.html
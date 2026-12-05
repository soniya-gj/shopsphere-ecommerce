
# ShopSphere - E-Commerce Backend

ShopSphere is a backend-focused e-commerce application developed using
Java and Spring Boot.

The application provides REST APIs for product management, customer
authentication, shopping carts, wishlists, addresses, checkout,
payments, order tracking, inventory management, and product reviews.

## 1. Technology Stack

| Component | Technology |
|---|---|
| Language | Java 21 |
| Backend Framework | Spring Boot 3.4.2 |
| Build Tool | Maven |
| Database | MySQL 8.4 |
| Persistence | Spring Data JPA / Hibernate |
| Security | Spring Security |
| Authentication | JWT |
| Password Hashing | BCrypt |
| Payment Gateway | Razorpay |
| API Documentation | Springdoc OpenAPI / Swagger UI |
| Testing | JUnit 5, Mockito, Spring Boot Test |
| Containerization | Docker |

## 2. Features

### Product and Category Management
- Create, update, retrieve, and delete products.
- Category management.
- Product pagination and sorting.
- Product search and filtering.
- Category-based product listing.

### Authentication and Authorization
- Customer registration.
- Customer login.
- JWT-based authentication.
- BCrypt password hashing.
- Role-based authorization for customers and administrators.

### Shopping Experience
- Shopping cart management.
- Wishlist management.
- Customer address management.

### Orders and Payments
- Checkout and order creation.
- Order history and order details.
- Order cancellation.
- Order status management.
- Razorpay test payment integration.

### Inventory
- Stock validation during checkout.
- Inventory reservation management.
- Reservation release and consumption.

### Product Reviews
- Customer product reviews.
- Review eligibility based on delivered purchases.
- Product ratings and review summaries.

## 3. Project Structure

```text
shopsphere-ecommerce/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/shopsphere/ecommerce/
│   │   │   │   ├── config/
│   │   │   │   ├── controller/
│   │   │   │   ├── dto/
│   │   │   │   ├── entity/
│   │   │   │   ├── exception/
│   │   │   │   ├── mapper/
│   │   │   │   ├── repository/
│   │   │   │   ├── security/
│   │   │   │   ├── service/
│   │   │   │   └── specifications/
│   │   │   └── resources/
│   │   │       └── application.yml
│   │   │
│   │   └── test/
│   │
│   ├── Dockerfile
│   ├── docker-compose.yml
│   └── pom.xml
│
├── docs/
│
├── .gitignore
└── README.md
```

## 4. Prerequisites

For local development:

- Java 21
- Maven 3.9+
- MySQL 8.4

For containerized execution:

- Docker
- Docker Compose

## 5. Database Setup

Create a MySQL database and application user:

```sql
CREATE DATABASE shopsphere;

CREATE USER 'shopsphere_user'@'localhost'
IDENTIFIED BY 'shopsphere_password';

GRANT ALL PRIVILEGES ON shopsphere.*
TO 'shopsphere_user'@'localhost';

FLUSH PRIVILEGES;
```

The application uses environment variables for database configuration.

## 6. Run Locally

Navigate to the backend directory:

```bash
cd backend
```

Set the required environment variables.

PowerShell example:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/shopsphere"
$env:DB_USERNAME="shopsphere_user"
$env:DB_PASSWORD="shopsphere_password"

$env:JWT_SECRET="replace_with_a_secure_random_secret_at_least_32_bytes"

$env:RAZORPAY_KEY_ID="your_razorpay_test_key_id"
$env:RAZORPAY_KEY_SECRET="your_razorpay_test_key_secret"
```

Build the application:

```bash
mvn clean package
```

Run the application:

```bash
mvn spring-boot:run
```

The backend runs at:

http://localhost:8080

## 7. Docker Execution

Navigate to the backend directory:

```bash
cd backend
```

Create your environment file:

```bash
cp .env.example .env
```

On Windows PowerShell, use:

```powershell
Copy-Item .env.example .env
```

Edit `.env` and replace the JWT and Razorpay placeholders.

Start the services:

```bash
docker compose up --build
```

Stop the services:

```bash
docker compose down
```

Stop services and remove the database volume:

```bash
docker compose down -v
```

Warning: Removing the volume deletes the local MySQL data.

## 8. API Documentation

After starting the application, open Swagger UI:

http://localhost:8080/swagger-ui.html

OpenAPI JSON:

http://localhost:8080/v3/api-docs

For protected APIs, use the Authorize option in Swagger UI and provide:

```text
Bearer <your-jwt-token>
```

## 9. Main API Groups

| Module | Base path |
|---|---|
| Authentication | `/api/v1/auth` |
| Products | `/api/v1/products` |
| Categories | `/api/v1/categories` |
| User profile | `/api/v1/users` |
| Cart | `/api/v1/cart` |
| Wishlist | `/api/v1/wishlist` |
| Addresses | `/api/v1/addresses` |
| Orders | `/api/v1/orders` |
| Payments | `/api/v1/payments` |
| Reviews | `/api/v1/products` and `/api/v1/reviews` |

Refer to Swagger UI for individual operations, request schemas, and response formats.

## 10. Testing

Run the automated test suite:

```bash
mvn clean test
```

Test reports are generated under:

```text
target/surefire-reports/
```

## 11. Health Monitoring

Spring Boot Actuator health endpoint:

http://localhost:8080/actuator/health

Application information:

http://localhost:8080/actuator/info

## 12. Configuration and Security Notes

- Do not commit `.env` files.
- Do not hardcode production credentials.
- Use a securely generated JWT signing secret.
- Use Razorpay test credentials for development.
- Rotate any credentials that have been exposed.
- Configure HTTPS and production-grade database settings before deployment.
- The current Hibernate schema setting is intended for development. Use a database migration tool such as Flyway or Liquibase for controlled production schema changes.

## 13. Deployment

The backend includes a Dockerfile and Docker Compose configuration for
local containerized execution.

A production deployment can use:
- AWS ECS or EKS for application hosting.
- Amazon RDS for managed MySQL.
- AWS Secrets Manager for credentials.
- Application Load Balancer for HTTPS traffic.
- CloudWatch for logs and monitoring.

These are proposed deployment options, not services currently provisioned
by this repository.

## 14. Project Scope

ShopSphere is a backend-focused e-commerce project.

A frontend application is outside the current implementation scope.

## 15. License

This project is developed for academic and learning purposes.

# Bibliotech

**Bibliotech** is a modern, full-stack Library Management System built with Spring Boot 3, Java 21, and vanilla HTML/CSS/JS. It provides a robust architecture for managing books, users, categories, authors, and borrowing workflows, complete with JWT-based authentication and role-based access control (Admin, Librarian, Student).

## 🚀 Features

- **Role-Based Authentication**: Secure JWT-based login with distinct privileges for Students, Librarians, and Administrators.
- **Book & Inventory Management**: Full CRUD operations for books, including cover image uploads and stock tracking.
- **Borrowing Workflow**: Issue and return books with real-time stock adjustment and historical borrowing records.
- **Automated Email Notifications**: Asynchronous email alerts for successful book issuance and automated due-date reminders.
- **Global Response Format**: Consistent enterprise-grade API responses containing standard `status`, `message`, `data`, and `time` payloads.
- **Automated Auditing**: Built-in JPA Auditing tracks `createdAt`, `updatedAt`, and `createdBy` for all entities automatically.
- **Modern DTO Architecture**: Complete separation of internal JPA entities from exposed API payloads using ModelMapper.

## 🛠️ Technology Stack

- **Backend**: Java 21, Spring Boot (Web, Data JPA, Security, Mail)
- **Database**: MySQL (local) / PostgreSQL (production-ready via Neon)
- **Security**: Spring Security 6 with JWT (JSON Web Tokens)
- **Utilities**: Lombok, ModelMapper, SLF4J
- **Frontend**: Vanilla HTML5, CSS3 (Custom Design System), JavaScript (ES6+ Fetch API)
- **Deployment**: Docker, Multi-stage builds, Render/Railway ready

## 📦 Local Setup & Installation

### Prerequisites
- JDK 21
- Maven
- MySQL Server

### 1. Database Configuration
Create a local MySQL database named `library_management`. The application will automatically create and update the schema on launch. Update the credentials in `src/main/resources/application.properties` if necessary:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/library_management?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=yourpassword
```

### 2. Run the Application
You can run the application directly using the Maven wrapper:

```bash
./mvnw spring-boot:run
```

The application and frontend will be accessible at: `http://localhost:8080/`

## ☁️ Deployment

This project includes a multi-stage `Dockerfile` and a production properties file (`application-prod.properties`) designed for zero-config deployment on platforms like Render or Railway. 

To deploy:
1. Connect this repository to your hosting provider.
2. Set the `SPRING_PROFILES_ACTIVE` environment variable to `prod`.
3. Provide the necessary database variables (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `DB_DIALECT`, `JWT_SECRET`).
4. Deploy!
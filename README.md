# STUDENTS ASSEMBLY: Student Management System

A Spring Boot and Thymeleaf web application for managing students, courses, and course enrollments. It features Spring Security authentication with self-registration, server-side search, status filtering, pagination, centralized exception handling, and structured logging.

> **Status: Complete.** Authentication (login, logout, BCrypt self-registration, and seeded admin setup), logging, centralized exception handling, and the Courses and Students CRUD/search/filter/pagination modules are implemented and verified against MySQL.

**Live Demo:** https://students-assembly.onrender.com

## Table of Contents

- [How This Project Is Built](#how-this-project-is-built)
- [Project Status](#project-status)
- [Tech Stack](#tech-stack)
- [Authentication & Security Architecture](#authentication--security-architecture)
- [Courses Module Architecture](#courses-module-architecture)
- [Students Module Architecture](#students-module-architecture)
- [Logging Configuration](#logging-configuration)
- [Getting Started](#getting-started)

## How This Project Is Built

This is a learning project, built with three sources of help:

- **My own work:** writing, wiring, testing, debugging, and adapting the code to fit STUDENTS ASSEMBLY.
- **YouTube tutorials:** following tutorials to learn core Spring Boot, Spring Data JPA, Spring Security, and Thymeleaf concepts and patterns.
- **AI assistance:** using AI tools for code review, refactoring ideas, debugging help, template drafts, and documentation.

I treat tutorials and AI as learning aids. I read, run, and debug everything I commit, and the project is shaped by my own requirements and decisions.

## Project Status

**Completed**

- Project setup, shared dark-themed layout fragments (`fragments/layout.html`), and Spring Security integration (`Springconfig`).
- **Authentication & Registration:** end-to-end implementation with MySQL persistence (`Users`, `UsersRepository`, `AuthController`, `DataInitializer`, `login.html`, `register.html`), featuring `BCryptPasswordEncoder` hashing, duplicate username checks, CSRF protection, and environment-based admin seeding.
- **Courses module:** end-to-end implementation with MySQL persistence, including CRUD, search, status filtering, pagination, quick-jump by code, and templates.
- **Students module:** end-to-end implementation with MySQL persistence (`Students`, `StudentDTO`, `StudentRepository`, `StudentService`, `StudentServiceImpl`, `StudentController`, and Thymeleaf templates), including keyword search, active/inactive status filtering, pagination, `registrationNumber`, and a 500-character `address` field.
- Centralized exception handling (`GlobalExceptionHandler`) and Logback logging (`logback-spring.xml`).

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Backend** | Java, Spring Boot, Spring MVC, Spring Data JPA, Spring Security, Jakarta Bean Validation |
| **Mapping & Utilities** | ModelMapper, SLF4J / Logback |
| **Database** | MySQL, TiDB Cloud (MySQL-compatible) |
| **Frontend** | Thymeleaf, Bootstrap 5, Bootstrap Icons, custom dark-theme CSS/JS |
| **Build Tool** | Maven |

## Authentication & Security Architecture

Access control is managed via `Springconfig` (`SecurityFilterChain`) and `AuthController`.

| Component | Class / Template | Responsibility |
| :--- | :--- | :--- |
| **Entity & Repo** | `Users`, `UsersRepository` | Stores `id`, unique `username`, BCrypt-hashed `password`, and `active` status flag. |
| **Security Config** | `Springconfig` | Permits public access to `/login`, `/register`, and static assets; protects all application routes behind form login and configures `BCryptPasswordEncoder`. |
| **Startup Seeder** | `DataInitializer` | Seeds the initial admin account at startup using `APP_SEED_ADMIN_PASSWORD` without hardcoding credentials in source control. |
| **Controller** | `AuthController` | Serves `/login` and `/register`, validates new user input, blocks duplicate usernames, encodes passwords, and persists active user accounts. |
| **Views** | `login.html`, `register.html` | Dark-themed `STUDENTS ASSEMBLY` authentication pages with CSRF tokens and validation/status alerts. |

## Courses Module Architecture

The **Courses** module (`/courses`) follows a layered MVC design.

| Layer | Class | Responsibility |
| :--- | :--- | :--- |
| **DTO** | `CourseDTO` | Carries `id`, `courseCode`, `courseName`, `duration`, `fee` (`BigDecimal`), `description`, and `active`, with validation constraints. |
| **Repository** | `CourseRepository` | Spring Data JPA queries for keyword search (code and name), active/inactive filtering, pagination, and lookup by normalized `courseCode`. |
| **Service** | `CourseService`, `CourseServiceImpl` | `@Transactional` business logic: trims and uppercases `courseCode`, blocks duplicate codes on create/update, resolves IDs by code, and logs with SLF4J. |
| **Controller** | `CourseController` | Handles the routes listed below. |
| **Errors** | `GlobalExceptionHandler` | Centralized error handling, redirect flows, and detailed logging. |

**Routes**

| Method | Path | Purpose |
| :--- | :--- | :--- |
| `GET` | `/courses` | List with search, status filter, and pagination |
| `GET` | `/courses/new` | New course form |
| `POST` | `/courses/save` | Create a course |
| `GET` | `/courses/view/{id}` | Course details |
| `GET` | `/courses/view/by-code` | Quick jump by course code |
| `GET` | `/courses/edit/{id}` | Edit form |
| `POST` | `/courses/update/{id}` | Update a course |
| `POST` | `/courses/delete/{id}` | Delete a course |

## Students Module Architecture

The **Students** module (`/students`) follows the same layered MVC design and persists to MySQL.

| Layer | Class | Responsibility |
| :--- | :--- | :--- |
| **Entity & DTO** | `Students`, `StudentDTO` | Stores `id`, `studentName`, `registrationNumber`, `email`, `phone`, `program`, `semester`, `address` (up to 500 chars), `active`, and `createdAt`, with bean validation on `StudentDTO`. |
| **Repository** | `StudentRepository` | Spring Data JPA queries for keyword search, active/inactive filtering, pagination and uniqueness checks on `registrationNumber` and `email`. |
| **Service** | `StudentService`, `StudentServiceImpl` | `@Transactional` business logic: normalizes `registrationNumber` (uppercase/trimmed) and `email` (lowercase/trimmed), blocks duplicates on create/update, maps via `ModelMapper`, and logs with SLF4J. |
| **Controller** | `StudentController` | Handles list, create, detail view, edit, update, and delete routes with `@Valid`, `BindingResult`, and flash messages. |

**Routes**

| Method | Path | Purpose |
| :--- | :--- | :--- |
| `GET` | `/students` | List with search, status filter, and pagination |
| `GET` | `/students/new` | New student form |
| `POST` | `/students/save` | Create a student |
| `GET` | `/students/view/{id}` | Student profile and details |
| `GET` | `/students/view/by-reg` | Lookup student by registration number |
| `GET` | `/students/edit/{id}` | Edit student form |
| `POST` | `/students/update/{id}` | Update a student |
| `POST` | `/students/delete/{id}` | Delete a student |

**Views** (`src/main/resources/templates/`)

- `fragments/layout.html`: shared head, sidebar, navbar, footer, and scripts.
- `login.html`, `register.html`: authentication and self-registration views.
- `courses.html`, `add-course.html`, `view-course.html`, `edit-course.html`: Courses views.
- `students.html`, `add-student.html`, `view-student.html`, `edit-student.html`: Students views.

## Logging Configuration

Logging is configured in `logback-spring.xml`:

- Console output.
- Daily rolling log files.
- `DEBUG` level for the application package (`com.project1.StudentManagement`).

## Getting Started

### Prerequisites

- Java Development Kit (JDK) 27.
- Git.
- A MySQL-compatible database.
- The Maven Wrapper included in the repository.

### 1. Clone the Repository

```bash
git clone https://github.com/subhamkar-codes/student-management-system.git
cd student-management-system
```

### 2. Configure the Database

Create a MySQL database and configure your datasource properties in:

`src/main/resources/application.properties`

Alternatively, configure a compatible TiDB Cloud database.

Keep database credentials out of version control. Use environment variables or an appropriate local configuration for sensitive values.

### 3. Configure the Admin Seed Password

Define the `APP_SEED_ADMIN_PASSWORD` environment variable so `DataInitializer` can create the initial admin account during startup.

**Linux / macOS:**

```bash
export APP_SEED_ADMIN_PASSWORD=your_secure_password
```

**Windows PowerShell:**

```powershell
$env:APP_SEED_ADMIN_PASSWORD="your_secure_password"
```

Replace the example value with a strong password.

### 4. Build the Application

**Linux / macOS:**

```bash
./mvnw clean package
```

**Windows:**

```powershell
.\mvnw.cmd clean package
```

### 5. Run the Application

**Linux / macOS:**

```bash
./mvnw spring-boot:run
```

**Windows:**

```powershell
.\mvnw.cmd spring-boot:run
```

Once the application starts, open:

**http://localhost:8080**

Log in using the seeded admin account or register a new account through the registration page.

---

## Deployment

The application is deployed on Render and uses TiDB Cloud as its MySQL-compatible database.

**Live Application:** https://students-assembly.onrender.com

Deployment requires the appropriate database connection properties and the `APP_SEED_ADMIN_PASSWORD` environment variable to be configured in the hosting environment.

---

## Author

**Subham Kar**

- GitHub: https://github.com/subhamkar-codes
- Portfolio: https://subhamkar-codes.github.io

*Built with Java, Spring Boot, curiosity, and a lot of debugging.*

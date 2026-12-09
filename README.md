# STUDENTS ASSEMBLY: Student Management System

A Spring Boot and Thymeleaf web application for managing students, courses, and course enrollments. It features server-side search, status filtering, pagination, centralized exception handling, and structured logging.

> **Status: ~75–80% complete.** The core backend layers, logging, exception handling, and both the Courses and Students CRUD/search/filter/pagination flows are in place and verified against MySQL. Course enrollments, enrollment listing with pagination, and the dashboard remain to be built.

## Table of Contents

- [How This Project Is Built](#how-this-project-is-built)
- [Project Progress](#project-progress)
- [Tech Stack](#tech-stack)
- [Courses Module Architecture](#courses-module-architecture)
- [Students Module Architecture](#students-module-architecture)
- [Logging Configuration](#logging-configuration)
- [Getting Started](#getting-started)
- [Roadmap](#roadmap)

## How This Project Is Built

This is a learning project, built with three sources of help:

- **My own work:** writing, wiring, testing, debugging and adapting the code to fit STUDENTS ASSEMBLY.
- **YouTube tutorials:** following tutorials to learn core Spring Boot, Spring Data JPA, Spring Security and Thymeleaf concepts and patterns.
- **AI assistance:** using AI tools for code review, refactoring ideas, debugging help, template drafts and documentation.

I treat tutorials and AI as learning aids. I read, run and debug everything I commit, and the project is shaped by my own requirements and decisions.

## Project Progress (~75–80% Complete)

**Completed**
- Project setup, shared layout fragments (`fragments/layout.html`) and login/security integration
- **Courses module** end-to-end with MySQL persistence (CRUD, search, status filtering, pagination, quick-jump by code and templates)
- **Students module** end-to-end with MySQL persistence (`Students`, `StudentDTO`, `StudentRepository`, `StudentService`, `StudentServiceImpl`, `StudentController`, and Thymeleaf templates `students.html`, `add-student.html`, `edit-student.html`, `view-student.html`) including keyword search, active/inactive status filtering, pagination, `registrationNumber`, and a 500-character `address` field
- Centralized exception handling (`GlobalExceptionHandler`) and Logback logging (`logback-spring.xml`)

**Remaining / Planned (~20–25%)**
- Student course enrollment workflows (linking students and courses) and enrollment list with pagination
- Dashboard overview page
- Planned future refactor: splitting `studentName` into `firstName` and `lastName` across entity, DTO, repository queries and templates once core flows stay stable

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Backend** | Java, Spring Boot, Spring MVC, Spring Data JPA, Spring Security, Jakarta Bean Validation |
| **Mapping & utilities** | ModelMapper, SLF4J / Logback |
| **Database** | MySQL |
| **Frontend** | Thymeleaf, Bootstrap 5, Bootstrap Icons, custom CSS/JS |

## Courses Module Architecture

The **Courses** module (`/courses`) follows a layered MVC design.

| Layer | Class | Responsibility |
| :--- | :--- | :--- |
| **DTO** | `CourseDTO` | Carries `id`, `courseCode`, `courseName`, `duration`, `fee` (`BigDecimal`), `description`, `active`, with validation constraints. |
| **Repository** | `CourseRepository` | Spring Data JPA queries for keyword search (code and name), active/inactive filtering, pagination, and lookup by normalized `courseCode`. |
| **Service** | `CourseService`, `CourseServiceImpl` | `@Transactional` business logic: trims and uppercases `courseCode`, blocks duplicate codes on create/update, resolves IDs by code, and logs with SLF4J. |
| **Controller** | `CourseController` | Handles the routes listed below. |
| **Errors** | `GlobalExceptionHandler` | Centralized error handling, redirect flows and detailed logging. |

**Routes**

| Method | Path | Purpose |
| :--- | :--- | :--- |
| `GET` | `/courses` | List with search, status filter and pagination |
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
| **Entity & DTO** | `Students`, `StudentDTO` | Stores `id`, `studentName`, `registrationNumber`, `email`, `phone`, `program`, `semester`, `address` (up to 500 chars), `active` and `createdAt`, with bean validation on `StudentDTO`. |
| **Repository** | `StudentRepository` | Spring Data JPA queries for keyword search, active/inactive filtering, pagination and uniqueness checks on `registrationNumber` and `email`. |
| **Service** | `StudentService`, `StudentServiceImpl` | `@Transactional` business logic: normalizes `registrationNumber` (uppercase/trimmed) and `email` (lowercase/trimmed), blocks duplicates on create/update, maps via `ModelMapper` and logs with SLF4J. |
| **Controller** | `StudentController` | Handles list, create, detail view, edit, update and delete routes with `@Valid`, `BindingResult` and flash messages. |

**Routes**

| Method | Path | Purpose |
| :--- | :--- | :--- |
| `GET` | `/students` | List with search, status filter and pagination |
| `GET` | `/students/new` | New student form |
| `POST` | `/students/save` | Create a student |
| `GET` | `/students/view/{id}` | Student profile and details |
| `GET` | `/students/view/by-reg` | Lookup student by registration number |
| `GET` | `/students/edit/{id}` | Edit student form |
| `POST` | `/students/update/{id}` | Update a student |
| `POST` | `/students/delete/{id}` | Delete a student |

**Views** (`src/main/resources/templates/`)
- `fragments/layout.html`: shared head, sidebar, navbar, footer and scripts
- `courses.html`, `add-course.html`, `view-course.html`, `edit-course.html`: Courses views
- `students.html`, `add-student.html`, `view-student.html`, `edit-student.html`: Students views

## Logging Configuration

Logging is configured in `logback-spring.xml`: console output, daily rolling log files, and `DEBUG` level for the application package (`com.project1.StudentManagement`).

## Getting Started

1. **Configure the database.** Create a MySQL database and set your datasource properties in `src/main/resources/application.properties` (or `application.yml`). Keep real credentials out of version control.
2. **Run the application.**

   ```bash
   ./mvnw spring-boot:run

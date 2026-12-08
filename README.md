# EduManage: Student Management System

A Spring Boot and Thymeleaf web application for managing students, courses, and course enrollments. It features server-side search, status filtering, pagination, centralized exception handling, and structured logging.

> **Status: In progress (~65-70% complete).** The core backend layers, logging, exception handling and the courses list/search/pagination flow are in place. The remaining templates, CRUD polish and the student/enrollment modules are still being built.

## Table of Contents

- [How This Project Is Built](#how-this-project-is-built)
- [Project Progress](#project-progress)
- [Tech Stack](#tech-stack)
- [Courses Module Architecture](#courses-module-architecture)
- [Logging Configuration](#logging-configuration)
- [Getting Started](#getting-started)
- [Roadmap](#roadmap)

## How This Project Is Built

This is a learning project, built with three sources of help:

- **My own work:** writing, wiring, testing, debugging and adapting the code to fit my Student Management System.
- **YouTube tutorials:** following tutorials to learn core Spring Boot, Spring Data JPA, Spring Security and Thymeleaf concepts and patterns.
- **AI assistance:** using AI tools for code review, refactoring ideas, debugging help, template drafts and documentation.

I treat tutorials and AI as learning aids. I read, run and debug everything I commit, and the project is shaped by my own requirements and decisions.

## Project Progress

**Completed or mostly done**
- Project setup, shared layout fragments (`fragments/layout.html`) and login/security integration
- Courses backend (`CourseDTO`, `CourseRepository`, `CourseService`, `CourseServiceImpl`, `CourseController`) with course code normalization, duplicate checks, search, status filtering, pagination and quick-jump by code
- Centralized exception handling (`GlobalExceptionHandler`) and Logback logging (`logback-spring.xml`)
- Courses list template (`courses.html`) with search, status filter and pagination

**In progress**
- Finishing the `view-course.html` and `edit-course.html` templates
- Syncing `fee` explicitly in `CourseServiceImpl.applyNormalizedFields(...)`
- Verifying CSRF tokens on `POST` forms (`logout`, `delete`)
- Student and enrollment workflows, plus end-to-end testing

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

**Views** (`src/main/resources/templates/`)
- `fragments/layout.html`: shared head, sidebar, navbar, footer and scripts
- `courses.html`: list with search, status filter, pagination and CRUD actions
- `view-course.html`: single-course detail view *(next up)*
- `edit-course.html`: edit form *(next up)*

## Logging Configuration

Logging is configured in `logback-spring.xml`: console output, daily rolling log files, and `DEBUG` level for the application package (`com.project1.StudentManagement`).

## Getting Started

1. **Configure the database.** Create a MySQL database and set your datasource properties in `src/main/resources/application.properties` (or `application.yml`). Keep real credentials out of version control.
2. **Run the application.**

   ```bash
   ./mvnw spring-boot:run
   ```

## Roadmap

- [ ] Complete `view-course.html` and `edit-course.html`
- [ ] Sync `fee` in `applyNormalizedFields(...)` and verify CSRF on `POST` forms
- [ ] Build out student and enrollment workflows
- [ ] End-to-end testing

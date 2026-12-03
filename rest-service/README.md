# Task CRUD REST API

Spring Boot REST service for practicing Java, Spring Boot, PostgreSQL and testing.

## Stack

- Java 17 and Spring Boot 3.5.16
- Controller -> Service -> Repository layers
- Constructor dependency injection with `@Autowired`
- Spring Data JPA and Hibernate
- PostgreSQL with Liquibase migrations
- `dev` and `test` configuration profiles
- JUnit 5 and MockMvc integration tests

## Start

Start Colima once with `colima start --vm-type=vz --cpu 2 --memory 4 --disk 40`. From this folder, run `docker compose up -d --wait`, then `mvn test`, then `mvn spring-boot:run`. The database is exposed at `localhost:5433`. The default profile is `dev`; the integration test uses `test`. Stop the container with `docker compose down` and stop Colima with `colima stop`.

## Endpoints

- `GET /api/health`
- `GET /api/projects` and `GET /api/projects/{id}`
- `POST /api/projects`
- `PUT /api/projects/{id}`
- `DELETE /api/projects/{id}`
- `GET /api/projects/{projectId}/tasks`
- `POST /api/projects/{projectId}/tasks`

The integration test creates a project and task through HTTP, then verifies their persisted relationship with a SQL `JOIN`.

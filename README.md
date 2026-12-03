# Java pet projects: REST API and API tests

Two local projects that build on each other:

1. `rest-service` - Spring Boot REST CRUD service, PostgreSQL, Liquibase, JPA, dev/test profiles, MockMvc integration tests, Docker Compose and GitHub Actions CI.
2. `api-tests` - standalone Java/JUnit 5 API test project. It calls the running service over HTTP and checks committed data with a PostgreSQL JOIN query.

## Prerequisites

- JDK 17 or newer. Spring Boot 3.5.16 requires Java 17 or newer.
- Maven 3.6.3 or newer.
- Docker CLI and Docker Compose. This setup uses Colima as the local Docker engine; Docker Desktop is also an option.

Check what is installed:

```zsh
java -version
mvn -version
docker compose version
```

## Run locally

Terminal 1 - start PostgreSQL and the REST service:

```zsh
cd rest-service
docker compose up -d --wait
mvn test
mvn spring-boot:run
```

The API listens on `http://localhost:8080`. PostgreSQL is exposed on port `5433` to avoid colliding with a local PostgreSQL installation. Liquibase creates the schema automatically.

Terminal 2 - run the separate API tests:

```zsh
cd api-tests
mvn test
```

The API tests use the REST service at `http://localhost:8080` and read-only SQL checks against the same PostgreSQL database. Override `APP_BASE_URL`, `DB_URL`, `DB_USER`, and `DB_PASSWORD` if needed.

Stop the PostgreSQL container when finished (the database volume is preserved):

```zsh
cd rest-service
docker compose down
colima stop
```

To remove the local database volume as well:

```zsh
docker compose down -v
```

## API examples

```zsh
curl -X POST http://localhost:8080/api/projects \
  -H 'Content-Type: application/json' \
  -d '{"name":"Demo project","description":"Practice REST, SQL and tests"}'

curl http://localhost:8080/api/projects
```

Use the returned project `id` to create a task:

```zsh
curl -X POST http://localhost:8080/api/projects/1/tasks \
  -H 'Content-Type: application/json' \
  -d '{"title":"Add integration test","status":"TODO"}'
```

## Practice Git branches and pull requests

Keep both folders in one repository so the root GitHub Actions workflow can build the service and run the API tests. Example workflow:

```zsh
cd outputs/java_pet_projects
git init -b main
git add .
git commit -m "chore: add Java pet projects"
git switch -c feat/project-pagination
# Make a small change and update its tests, then:
git add .
git commit -m "feat: add project pagination"
```

When you are ready to use GitHub, create an empty repository in your own account, add it as `origin`, push the branch, and open a pull request. Review the Actions checks and merge only after they pass. No remote repository is configured by these local files.

## Portfolio notes

- The service demonstrates Controller -> Service -> Repository, constructor dependency injection with `@Autowired`, CRUD, DTO validation, JPA relationships, Liquibase, PostgreSQL, and a `test` Spring profile.
- The service integration test writes through the API, then confirms persisted data using SQL `JOIN`.
- The API test project demonstrates JUnit 5, HTTP requests, Git workflow, and verifying committed database state from a separate connection.

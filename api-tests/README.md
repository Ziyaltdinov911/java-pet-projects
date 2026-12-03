# Java API tests

Separate JUnit 5 project for the REST service in `../rest-service`.

## Run

1. Start PostgreSQL and the REST service using the instructions in the root README.
2. From this folder, run `mvn test`.

Configuration comes from environment variables:

- `APP_BASE_URL` (default `http://localhost:8080`)
- `DB_URL` (default `jdbc:postgresql://localhost:5433/pet_projects`)
- `DB_USER` (default `pet_user`)
- `DB_PASSWORD` (default `pet_password`)

The suite sends HTTP requests through the service. After creating a task, it opens a new JDBC connection and runs a read-only `JOIN` between `tasks` and `projects`. Seeing the row through this independent connection demonstrates that the API transaction committed before the response was returned. The test does not write directly to the database to set up the behavior under test.

## Suggested branch/PR exercise

```zsh
git switch -c test/project-task-api-flow
mvn test
git add .
git commit -m "test: cover project and task API flow"
git push -u origin test/project-task-api-flow
```

Open a pull request against your own GitHub repository. Summarize the endpoints covered, the SQL join assertion, and the test result. Add the CI run as a check before merging.

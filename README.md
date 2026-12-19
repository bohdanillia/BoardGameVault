# BoardGameVault

Find board-game groups, browse their sessions, and manage signups in the JavaFX desktop app.

## Project structure

| Module | Responsibility |
|---|---|
| `desktop/` | JavaFX client with login, group management, session management, signups, and leaderboard. |
| `server/` | Spring Boot website, REST API, and PostgreSQL access through Hibernate and Spring JDBC. |
| Root `pom.xml` | Maven reactor for building both modules together. |
| `compose.yaml` | Local PostgreSQL for both modules. |

## Run locally

Use Java 21, Maven, and Docker with the Compose plugin. Run the commands below from the repository root.

### Start PostgreSQL

```bash
docker compose up -d
docker compose exec -T postgres pg_isready -U boardgame -d boardgamevault
```

Wait until PostgreSQL reports that it is accepting connections. On first startup, Compose loads the schema and demo data into the database volume.

### Run the website

```bash
mvn -pl server spring-boot:run
```

Open [localhost:8080/groups](http://localhost:8080/groups) to search by group or game name and view upcoming sessions. Keep the server running if you want to use the desktop app in API mode.

### Run the JavaFX app

Open a second terminal and start the desktop app in API mode.

```bash
BOARDGAME_API_URL=http://localhost:8080 mvn -pl desktop javafx:run
```

In API mode, the desktop **Termíny** screen loads session rows from `GET /api/groups/{groupId}/sessions`. Login, group management, and signups use the desktop client's PostgreSQL DAOs.

To run JavaFX with PostgreSQL alone, use `mvn -pl desktop javafx:run`. On a fresh database, sign in with `illia@example.com` and password `demo1234`.

The server validates the existing schema at startup. Set `BOARDGAME_DB_URL`, `BOARDGAME_DB_USER`, and `BOARDGAME_DB_PASSWORD` to connect it to another PostgreSQL instance.

## Run the tests

Start Docker, then run this from the repository root to build both modules and run the desktop integration tests.

```bash
mvn clean verify
```

The tests start their own PostgreSQL container through Testcontainers and load the project schema. Docker Compose is optional for testing.

To run just the desktop suite or a single test class, use one of these commands.

```bash
mvn -pl desktop test
mvn -pl desktop -Dtest=SessionPlayerDaoTest test
```

## Third-party libraries

| Library | Version | Used for |
|---|---|---|
| [OpenJFX](https://openjfx.io/) (`javafx-controls`, `javafx-fxml`) | 21.0.2 | Desktop UI controls and loading FXML views. |
| [PostgreSQL JDBC Driver](https://jdbc.postgresql.org/) | 42.7.15 | Connecting the Java application to PostgreSQL. |
| [Spring JDBC](https://docs.spring.io/spring-framework/reference/data-access/jdbc.html) | 6.2.0 | Executing SQL with `JdbcTemplate` and managing database transactions. |
| [HikariCP](https://github.com/brettwooldridge/HikariCP) | 7.1.0 | Pooling database connections. |
| [jBCrypt](https://github.com/jeremyh/jBCrypt) | 0.4 | Hashing passwords and verifying login credentials. |
| [JUnit Jupiter](https://junit.org/) | 5.11.4 | Running tests and checking assertions. |
| [Testcontainers for Java](https://java.testcontainers.org/modules/databases/postgres/) | 2.0.5 | Starting an isolated PostgreSQL instance for integration tests. |

JUnit Jupiter and Testcontainers are test dependencies. See the [desktop POM](desktop/pom.xml) and [server POM](server/pom.xml) for their dependencies. The app's PostgreSQL server runs via Docker Compose.

## Implementation references

- Password hashing and verification use the [jBCrypt API](https://github.com/jeremyh/jBCrypt#readme).
- Group creation uses [Spring's TransactionTemplate](https://docs.spring.io/spring-framework/reference/data-access/transaction/programmatic.html).
- Group search uses [PostgreSQL DISTINCT ON](https://www.postgresql.org/docs/18/sql-select.html#SQL-DISTINCT).
- Session signup uses [PostgreSQL row-level locks](https://www.postgresql.org/docs/18/explicit-locking.html#LOCKING-ROWS).

The server also uses [Spring Boot](https://spring.io/projects/spring-boot), [Spring Data JPA](https://spring.io/projects/spring-data-jpa), [Hibernate ORM](https://hibernate.org/orm/), [Thymeleaf](https://www.thymeleaf.org/), and [Jackson](https://github.com/FasterXML/jackson). The desktop API client uses Jackson to read session responses.

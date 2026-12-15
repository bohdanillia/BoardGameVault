it's an app that is made for people who are looking where to play board games.

run it with:
docker compose up
mvn clean javafx:run
mvn test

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

JUnit Jupiter and Testcontainers are test dependencies. The dependency declarations are in [pom.xml](pom.xml). The app's PostgreSQL server runs via Docker Compose.

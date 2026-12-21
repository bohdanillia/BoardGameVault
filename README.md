# BoardGameVault

Find board-game groups and sign up for sessions from the browser or the JavaFX desktop app.

## Project structure

| Module | Responsibility |
|---|---|
| `desktop/` | JavaFX client with login, group management, session management, signups, and leaderboard. |
| `server/` | Spring Boot website, REST API, and PostgreSQL access through Hibernate and Spring JDBC. |
| Root `pom.xml` | Maven reactor for building both modules together. |
| `compose.yaml` | Local PostgreSQL for both modules. |

## Technologies and why we use them

| Technology | Why it fits BoardGameVault |
|---|---|
| Java 21 and Maven | Both applications share a Java baseline and can be built together or run independently. |
| JavaFX and FXML | JavaFX powers the desktop UI. FXML keeps screen layouts separate from controller code. |
| Spring Boot, Spring MVC, and Thymeleaf | One server renders browser pages and provides a JSON endpoint for the desktop client. Spring Security handles browser login and protects form submissions. |
| PostgreSQL and the PostgreSQL JDBC driver | Both apps connect to the same relational database. Foreign keys and unique constraints protect membership and signup records. |
| Spring Data JPA and Hibernate | JPA mappings support straightforward reads of web groups, sessions, and venues. |
| Spring JDBC and HikariCP | Explicit SQL handles specialized queries and desktop transactions. HikariCP reuses connections. |
| Jackson and jBCrypt | Jackson handles JSON responses. jBCrypt hashes and verifies desktop account passwords. |
| JUnit Jupiter, Testcontainers, and Docker Compose | JUnit runs the tests with isolated PostgreSQL instances from Testcontainers. Compose starts the local development database. |

Dependency versions are in the [desktop POM](desktop/pom.xml) and [server POM](server/pom.xml).

## Architecture decisions

- **Separate desktop and server modules.** Each application has its own entry point and dependencies. The root Maven build verifies them together.
- **Incremental API migration.** The desktop can load session listings through the API. Desktop login and writes still use its DAOs. Browser login, group joining, signup, and withdrawal run on the server against the same database.
- **One transaction for seat allocation.** The web signup service and desktop signup DAO lock the same group row before checking capacity and inserting a signup. Requests for the same group take turns checking the available seats.

The Spring Boot server runs as a single application that serves the website and a REST API for session listings. The planned architecture is a modular monolith with feature packages for accounts, groups, membership, and sessions. Browser authentication, joining, and signup are organized into feature packages. Moving desktop writes to the API will let both clients use the same server-side implementation.

## Database ER diagram

![BoardGameVault ER diagram showing seven PostgreSQL tables, their keys, and relationship cardinalities](docs/er-diagram.png)

The diagram reflects the [PostgreSQL schema](desktop/src/main/resources/sql/schema.sql).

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

Open [localhost:8080/groups](http://localhost:8080/groups) to search by group or game name and view upcoming sessions. Create an account or sign in with an existing BoardGameVault account to join a group, sign up, or withdraw. On a fresh database, use `pavlo@example.com` with `demo1234` to try joining Catan Košice and taking its available seat. Keep the server running if you want to use the desktop app in API mode.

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

## Team contributions

BoardGameVault started as a two-person university project. We split the work by feature.

- **Illia** implemented registration and login, group search and creation, and group membership management. After the university defense, he added the Spring Boot website and REST API for the portfolio version.
- **Pavlo** implemented session management, venue selection, session signup and withdrawal, winner recording, and the leaderboard.

We worked on each task in a separate Git branch and opened a pull request on GitHub. The other teammate reviewed and approved the changes before merging.

BEGIN;

CREATE TABLE game_category (
                               id   INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                               name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE venue (
                       id           INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                       name         VARCHAR(255) NOT NULL,
                       address      VARCHAR(255) NOT NULL,
                       city         VARCHAR(120) NOT NULL,
                       country_code CHAR(2)      NOT NULL
);

CREATE TABLE "user" (
                        id            INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        email         VARCHAR(255) NOT NULL UNIQUE,
                        name          VARCHAR(255) NOT NULL,
                        password_hash VARCHAR(255) NOT NULL
);

CREATE TABLE game_group (
                            id           INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                            name         VARCHAR(255) NOT NULL,
                            game         VARCHAR(255) NOT NULL,
                            category_id  INTEGER      NOT NULL,
                            city         VARCHAR(120) NOT NULL,
                            country_code CHAR(2)      NOT NULL,
                            min_players  INTEGER      NOT NULL,
                            max_players  INTEGER      NOT NULL,
                            CONSTRAINT fk_game_group_category
                                FOREIGN KEY (category_id) REFERENCES game_category (id) ON DELETE RESTRICT
);

CREATE TABLE member (
                        id       INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                        user_id  INTEGER NOT NULL,
                        group_id INTEGER NOT NULL,
                        is_admin BOOLEAN NOT NULL DEFAULT FALSE,
                        CONSTRAINT uq_member_user_group UNIQUE (user_id, group_id),
                        CONSTRAINT fk_member_user
                            FOREIGN KEY (user_id) REFERENCES "user" (id) ON DELETE CASCADE,
                        CONSTRAINT fk_member_group
                            FOREIGN KEY (group_id) REFERENCES game_group (id) ON DELETE CASCADE
);

CREATE TABLE game_session (
                              id        INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                              group_id  INTEGER NOT NULL,
                              venue_id  INTEGER NOT NULL,
                              starts_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
                              winner_id INTEGER,
                              CONSTRAINT fk_game_session_group
                                  FOREIGN KEY (group_id) REFERENCES game_group (id) ON DELETE CASCADE,
                              CONSTRAINT fk_game_session_venue
                                  FOREIGN KEY (venue_id) REFERENCES venue (id) ON DELETE RESTRICT,
                              CONSTRAINT fk_game_session_winner
                                  FOREIGN KEY (winner_id) REFERENCES "user" (id) ON DELETE SET NULL
);

CREATE TABLE session_player (
                                id         INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
                                session_id INTEGER NOT NULL,
                                user_id    INTEGER NOT NULL,
                                CONSTRAINT uq_session_player UNIQUE (session_id, user_id),
                                CONSTRAINT fk_session_player_session
                                    FOREIGN KEY (session_id) REFERENCES game_session (id) ON DELETE CASCADE,
                                CONSTRAINT fk_session_player_user
                                    FOREIGN KEY (user_id) REFERENCES "user" (id) ON DELETE CASCADE
);

INSERT INTO game_category (name)
VALUES ('Strategická'),
       ('Rodinná'),
       ('Kartová'),
       ('Párty'),
       ('Kooperatívna');

INSERT INTO "user" (email, name, password_hash)
VALUES ('bohdan@example.com', 'Bohdan', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5r3l/T3N4l4/n0d9yO2L8B2U6U4W.'),
       ('jana@example.com', 'Jana', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5r3l/T3N4l4/n0d9yO2L8B2U6U4W.'),
       ('pavlo@example.com', 'Pavlo', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5r3l/T3N4l4/n0d9yO2L8B2U6U4W.'),
       ('marek@example.com', 'Marek', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5r3l/T3N4l4/n0d9yO2L8B2U6U4W.');

INSERT INTO venue (name, address, city, country_code)
VALUES ('Kaviareň Pri stole', 'Sadová 4', 'Košice', 'SK'),
       ('Klub Kocka', 'Herná 12', 'Košice', 'SK'),
       ('Internát Medická', 'Medická 6', 'Košice', 'SK');

INSERT INTO game_group (name, game, category_id, city, country_code, min_players, max_players)
VALUES ('Catan Košice', 'Catan', 1, 'Košice', 'SK', 3, 4),
       ('Poker pri káve', 'Poker', 3, 'Košice', 'SK', 2, 6);

INSERT INTO member (user_id, group_id, is_admin)
VALUES (1, 1, TRUE),
       (2, 1, FALSE),
       (3, 1, FALSE),
       (4, 1, FALSE),
       (1, 2, FALSE);

INSERT INTO game_session (group_id, venue_id, starts_at, winner_id)
VALUES (1, 2, '2026-10-29 18:00:00', 1),
       (1, 2, '2026-11-05 18:00:00', 2),
       (1, 1, '2026-11-12 18:00:00', 2),
       (1, 3, '2026-12-17 18:00:00', NULL);

INSERT INTO session_player (session_id, user_id)
VALUES (1, 1), (1, 2), (1, 3),
       (2, 1), (2, 2), (2, 3),
       (3, 1), (3, 2), (3, 3),
       (4, 1), (4, 2), (4, 3);

COMMIT;

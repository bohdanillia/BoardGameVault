BEGIN;

CREATE TABLE game_category
(
    id   INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE venue
(
    id           INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name         VARCHAR(255) NOT NULL,
    address      VARCHAR(255) NOT NULL,
    city         VARCHAR(120) NOT NULL,
    country_code CHAR(2)      NOT NULL
);

CREATE TABLE "user"
(
    id            INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    name          VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL
);

CREATE TABLE game_group
(
    id           INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name         VARCHAR(255) NOT NULL,
    game         VARCHAR(255) NOT NULL,
    category_id  INTEGER      NOT NULL
        CONSTRAINT fk_game_group_category REFERENCES game_category (id) ON DELETE RESTRICT,
    min_players  INTEGER      NOT NULL,
    max_players  INTEGER      NOT NULL
);

CREATE TABLE member
(
    id       INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id  INTEGER NOT NULL
        CONSTRAINT fk_member_user REFERENCES "user" (id) ON DELETE CASCADE,
    group_id INTEGER NOT NULL
        CONSTRAINT fk_member_group REFERENCES game_group (id) ON DELETE CASCADE,
    is_admin BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT uq_member_user_group UNIQUE (user_id, group_id)
);

-- якшо видалити групу, її терміни теж зникнуть
CREATE TABLE game_session
(
    id        INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    group_id  INTEGER NOT NULL
        CONSTRAINT fk_game_session_group REFERENCES game_group (id) ON DELETE CASCADE,
    venue_id  INTEGER NOT NULL
        CONSTRAINT fk_game_session_venue REFERENCES venue (id) ON DELETE RESTRICT,
    starts_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,
    winner_id INTEGER
        CONSTRAINT fk_game_session_winner REFERENCES "user" (id) ON DELETE SET NULL
);

-- один юзер може записатись на термін тільки раз
CREATE TABLE session_player
(
    id         INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    session_id INTEGER NOT NULL
        CONSTRAINT fk_session_player_session REFERENCES game_session (id) ON DELETE CASCADE,
    user_id    INTEGER NOT NULL
        CONSTRAINT fk_session_player_user REFERENCES "user" (id) ON DELETE CASCADE,
    CONSTRAINT uq_session_player UNIQUE (session_id, user_id)
);

INSERT INTO game_category (name)
VALUES ('Strategická'),
       ('Rodinná'),
       ('Kartová'),
       ('Párty'),
       ('Kooperatívna'),
       ('Iné');

-- Demo accounts use the password demo1234. Only BCrypt hashes are stored.
INSERT INTO "user" (email, name, password_hash)
VALUES ('illia@example.com', 'Illia', '$2a$10$8kl2R1nqjiCRwkcTzNhw6.8NaeE3j1WolV/wgwMSL/13aaxXO35uO'),
       ('jana@example.com', 'Jana', '$2a$10$Gv11sfNXSPjt.yVQBTufwukiqUJffrXwerYVLgRT0l06DOe0KlnmK'),
       ('pavlo@example.com', 'Pavlo', '$2a$10$yNzd7cp913.9aN5ac2SihePAhT3xv/F.JaAcjqLpuQeA3k54LANpi'),
       ('marek@example.com', 'Marek', '$2a$10$m7kmuBGme9O83cuej78fLuB2fmH6m9VobuKrTt66BZSuBJBs2nW/G');

INSERT INTO venue (name, address, city, country_code)
VALUES ('Kaviareň Pri stole', 'Sadová 4', 'Košice', 'SK'),
       ('Klub Kocka', 'Herná 12', 'Košice', 'SK'),
       ('Internát Medická', 'Medická 6', 'Košice', 'SK');

INSERT INTO game_group (name, game, category_id, min_players, max_players)
VALUES ('Catan Košice', 'Catan', 1, 3, 4),
       ('Poker pri káve', 'Poker', 3, 2, 6);

INSERT INTO member (user_id, group_id, is_admin)
VALUES (1, 1, TRUE),
       (2, 1, FALSE),
       (4, 1, FALSE),
       (1, 2, FALSE);

INSERT INTO game_session (group_id, venue_id, starts_at, winner_id)
VALUES (1, 2, '2026-10-29 18:00:00', 1),
       (1, 2, '2026-11-05 18:00:00', 2),
       (1, 1, '2026-11-12 18:00:00', 2),
       (1, 3, CURRENT_DATE + INTERVAL '7 days 18 hours', NULL),
       (1, 2, (CURRENT_DATE - 1) + TIME '18:00', NULL);

INSERT INTO session_player (session_id, user_id)
VALUES (1, 1),
       (1, 2),
       (1, 3),
       (2, 1),
       (2, 2),
       (2, 3),
       (3, 1),
       (3, 2),
       (3, 3),
       (4, 1),
       (4, 2),
       (4, 4),
       (5, 1),
       (5, 2);

COMMIT;

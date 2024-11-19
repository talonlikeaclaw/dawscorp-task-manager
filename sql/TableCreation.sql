/*
 * Project Name: Dawscorp Task Management System
 * Authors: Alessandro Chiby - 2343171
 *          Talon Dunbar - 2131651
 * Course: Database II
 * Date: 11-18-2024
 */

BEGIN;

--  Drop tables for fresh slate:
DROP TABLE IF EXISTS task_management.users CASCADE;
DROP TABLE IF EXISTS task_management.teams CASCADE;
DROP TABLE IF EXISTS task_management.user_team CASCADE;
DROP TABLE IF EXISTS task_management.status CASCADE;
DROP TABLE IF EXISTS task_management.types CASCADE;
DROP TABLE IF EXISTS task_management.sprints CASCADE;
DROP TABLE IF EXISTS task_management.tickets CASCADE;
DROP SCHEMA IF EXISTS task_management CASCADE;
CREATE SCHEMA task_management;

-- GRANT ALL ON SCHEMA task_management TO "2131651";
-- GRANT USAGE ON SCHEMA task_management TO "2131651";
-- GRANT ALL ON ALL TABLES IN SCHEMA task_management TO "2131651";
-- GRANT ALL ON ALL SEQUENCES IN SCHEMA task_management TO "2131651";

-- Create Users table :
CREATE TABLE task_management.users
(
    username        VARCHAR(50) PRIMARY KEY,
    full_name       VARCHAR(100) NOT NULL,
    pronouns        VARCHAR(20),
    gitlab_username VARCHAR(50),
    email           VARCHAR(100) NOT NULL UNIQUE,
    active          BOOLEAN,
    hash            BYTEA,
    salt            BYTEA
);

-- Create Teams table:
CREATE TABLE task_management.teams
(
    team_id   SERIAL PRIMARY KEY,
    team_name VARCHAR(50) NOT NULL
);

-- Create User Team bridging table:
CREATE TABLE task_management.user_team
(
    username VARCHAR(50) REFERENCES task_management.users (username),
    team_id  INTEGER REFERENCES task_management.teams (team_id),
    PRIMARY KEY (username, team_id)
);

-- Users view without confidential info:
DROP VIEW IF EXISTS task_management.user_view;
CREATE VIEW task_management.user_view AS
SELECT u.username,
       u.full_name,
       u.pronouns,
       u.gitlab_username,
       u.email,
       t.team_name,
       CASE
           WHEN u.active = true THEN '+'
           ELSE ''
       END AS active
FROM task_management.users u
         JOIN task_management.user_team ut on u.username = ut.username
         JOIN task_management.teams t on ut.team_id = t.team_id;

-- Create Status table:
CREATE TABLE task_management.status
(
    status_id   SERIAL PRIMARY KEY,
    status_type VARCHAR(50) NOT NULL
);

-- Insert Status values:
INSERT INTO task_management.status (status_type)
VALUES ('TO-DO'),
       ('IN-PROGRESS'),
       ('COMPLETED');

-- Create Types table:
CREATE TABLE task_management.types
(
    type_id     SERIAL PRIMARY KEY,
    ticket_type VARCHAR(50) NOT NULL
);

-- Insert Type values:
INSERT INTO task_management.types (ticket_type)
VALUES ('TASK'),
       ('BUG'),
       ('STORY'),
       ('EPIC');

-- Create Sprints table:
CREATE TABLE task_management.sprints
(
    sprint_id   SERIAL PRIMARY KEY,
    team_id     INTEGER REFERENCES task_management.teams (team_id),
    status_id   INTEGER REFERENCES task_management.status (status_id),
    sprint_name VARCHAR(50) NOT NULL,
    start_date  DATE,
    duration    INTEGER NOT NULL
);

-- Sprint view with relevant details:
DROP VIEW IF EXISTS task_management.sprint_view;
CREATE VIEW task_management.sprint_view AS
SELECT s.sprint_id    AS id,
       s.sprint_name,
       s.start_date,
       s.start_date + s.duration AS end_date,
       t.team_name,
       st.status_type AS status
FROM task_management.sprints s
         JOIN task_management.teams t ON s.team_id = t.team_id
         JOIN task_management.status st ON s.status_id = st.status_id;

-- Create Tickets table:
CREATE TABLE task_management.tickets
(
    ticket_id   SERIAL PRIMARY KEY,
    reporter    VARCHAR(50) REFERENCES task_management.users (username),
    assignee    VARCHAR(50) REFERENCES task_management.users (username),
    label       VARCHAR(50) NOT NULL,
    title       VARCHAR(50) NOT NULL,
    description TEXT,
    type_id     INTEGER REFERENCES task_management.types (type_id),
    team_id     INTEGER REFERENCES task_management.teams (team_id),
    status_id   INTEGER REFERENCES task_management.status (status_id),
    sprint_id   INTEGER REFERENCES task_management.sprints (sprint_id),
    gitbranch   VARCHAR(50)
);

-- Ticket view with relevant details:
DROP VIEW IF EXISTS task_management.ticket_view;
CREATE VIEW task_management.ticket_view AS
SELECT t.ticket_id    AS id,
       st.status_type AS status,
       t.title        AS ticket_title,
       ty.ticket_type AS type,
       t.label,
       r.username    AS reporter,
       a.username    AS assignee,
       tm.team_name  AS team,
       t.gitbranch,
       sp.sprint_name,
       sp.sprint_id,
       t.description  AS description
FROM task_management.tickets t
         JOIN task_management.users r ON t.reporter = r.username
         LEFT JOIN task_management.users a ON t.assignee = a.username
         JOIN task_management.types ty ON t.type_id = ty.type_id
         LEFT JOIN task_management.teams tm ON t.team_id = tm.team_id
         JOIN task_management.status st ON t.status_id = st.status_id
         LEFT JOIN task_management.sprints sp ON t.sprint_id = sp.sprint_id
ORDER BY t.sprint_id;

COMMIT;
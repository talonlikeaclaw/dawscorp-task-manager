-- Create Schemas:
-- user_management for user info only for admins
-- task_management for task management info only for users
DROP SCHEMA IF EXISTS task_management CASCADE;
DROP SCHEMA IF EXISTS user_management CASCADE;
CREATE SCHEMA IF NOT EXISTS task_management;
CREATE SCHEMA IF NOT EXISTS user_management;

-- TODO: Need to make roles

--  Drop tables for fresh slate:
DROP TABLE IF EXISTS user_management.users CASCADE;
DROP TABLE IF EXISTS task_management.teams CASCADE;
DROP TABLE IF EXISTS task_management.user_team CASCADE;
DROP TABLE IF EXISTS task_management.status CASCADE;
DROP TABLE IF EXISTS task_management.types CASCADE;
DROP TABLE IF EXISTS task_management.sprints CASCADE;
DROP TABLE IF EXISTS task_management.tickets CASCADE;

-- Create Users table :
CREATE TABLE user_management.users (
    username VARCHAR(50) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    pronouns VARCHAR(20),
    gitlab_username VARCHAR(50),
    email VARCHAR(100) NOT NULL UNIQUE,
    hash BYTEA,
    salt BYTEA
);

-- Users view without confidential info:
DROP VIEW IF EXISTS task_management.user_view;
CREATE VIEW task_management.user_view AS
SELECT
    username,
    full_name,
    pronouns,
    gitlab_username,
    email
FROM
    user_management.users;

-- Create Teams table:
CREATE TABLE task_management.teams (
    team_id SERIAL PRIMARY KEY,
    team_name VARCHAR(50) NOT NULL
);

-- Create User Team bridging table:
CREATE TABLE task_management.user_team (
    username VARCHAR(50) REFERENCES user_management.users(username),
    team_id INTEGER REFERENCES task_management.teams(team_id),
    PRIMARY KEY(username, team_id)
);

-- Create Status table:
CREATE TABLE task_management.status (
    status_id SERIAL PRIMARY KEY,
    status_type VARCHAR(50) NOT NULL
);

-- Insert Status values:
INSERT INTO task_management.status (status_type)
VALUES  
    ('TO-DO'),
    ('IN-PROGRESS'),
    ('COMPLETED');

-- Create Types table:
CREATE TABLE task_management.types (
    type_id SERIAL PRIMARY KEY,
    ticket_type VARCHAR(50) NOT NULL
);

-- Insert Type values:
INSERT INTO task_management.types (ticket_type)
VALUES
    ('TASK'),
    ('BUG'),
    ('STORY'),
    ('EPIC');

-- Create Sprints table:
CREATE TABLE task_management.sprints (
    sprint_id SERIAL PRIMARY KEY,
    team_id INTEGER REFERENCES task_management.teams(team_id),
    status_id INTEGER REFERENCES task_management.status(status_id),
    sprint_name VARCHAR(50) NOT NULL,
    start_date DATE,
    end_date DATE
);

-- Sprint view with relevant details:
DROP VIEW IF EXISTS task_management.sprint_view;
CREATE VIEW task_management.sprint_view AS
SELECT
    s.sprint_id AS id,
    s.sprint_name,
    s.start_date,
    s.end_date,
    t.team_name,
    st.status_type AS status
FROM task_management.sprints s
JOIN task_management.teams t ON s.team_id = t.team_id
JOIN task_management.status st ON s.status_id = st.status_id;

-- Create Tickets table:
CREATE TABLE task_management.tickets (
    ticket_id SERIAL PRIMARY KEY,
    reporter VARCHAR(50) REFERENCES user_management.users(username),
    assignee VARCHAR(50) REFERENCES user_management.users(username),
    label VARCHAR(50) NOT NULL,
    title VARCHAR(50) NOT NULL,
    description TEXT,
    type_id INTEGER REFERENCES task_management.types(type_id),
    team_id INTEGER REFERENCES task_management.teams(team_id),
    status_id INTEGER REFERENCES task_management.status(status_id),
    sprint_id INTEGER REFERENCES task_management.sprints(sprint_id),
    gitbranch VARCHAR(50)
);

-- Ticket view with relevant details:
DROP VIEW IF EXISTS task_management.ticket_view;
CREATE VIEW task_management.ticket_view AS
SELECT
    t.ticket_id AS id,
    t.title AS ticket_title,
    r.full_name AS reporter_name,
    a.full_name AS assignee_name,
    t.label,
    ty.ticket_type AS type,
    tm.team_name,
    st.status_type AS status,
    sp.sprint_name,
    sp.start_date AS sprint_start_date,
    sp.end_date AS sprint_end_date
FROM task_management.tickets t
JOIN  user_management.users r ON t.reporter = r.username
LEFT JOIN  user_management.users a ON t.assignee = a.username
JOIN  task_management.types ty ON t.type_id = ty.type_id
JOIN  task_management.teams tm ON t.team_id = tm.team_id
JOIN  task_management.status st ON t.status_id = st.status_id
LEFT JOIN task_management.sprints sp ON t.sprint_id = sp.sprint_id
ORDER BY t.sprint_id;
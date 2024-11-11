--  Drop tables for fresh slate:
DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS teams CASCADE;
DROP TABLE IF EXISTS user_team CASCADE;
DROP TABLE IF EXISTS status CASCADE;
DROP TABLE IF EXISTS types CASCADE;
DROP TABLE IF EXISTS sprints CASCADE;
DROP TABLE IF EXISTS tickets CASCADE;

-- Create Users table :
CREATE TABLE users (
    username VARCHAR(50) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    pronouns VARCHAR(20),
    gitlab_username VARCHAR(50),
    email VARCHAR(100) NOT NULL UNIQUE,
    hash BYTEA,
    salt BYTEA
);

-- Create Teams table:
CREATE TABLE teams (
    team_id SERIAL PRIMARY KEY,
    team_name VARCHAR(50) NOT NULL
);

-- Create User Team bridging table:
CREATE TABLE user_team (
    username VARCHAR(50) REFERENCES users(username),
    team_id INTEGER REFERENCES teams(team_id),
    PRIMARY KEY(username, team_id)
);

-- Users view without confidential info:
DROP VIEW IF EXISTS user_view;
CREATE VIEW user_view AS
SELECT
    u.username,
    u.full_name,
    u.pronouns,
    u.gitlab_username,
    u.email,
    t.team_name
FROM
    users u
    JOIN user_team ut on u.username = ut.username
    JOIN teams t on ut.team_id = t.team_id;

-- Create Status table:
CREATE TABLE status (
    status_id SERIAL PRIMARY KEY,
    status_type VARCHAR(50) NOT NULL
);

-- Insert Status values:
INSERT INTO status (status_type)
VALUES  
    ('TO-DO'),
    ('IN-PROGRESS'),
    ('COMPLETED');

-- Create Types table:
CREATE TABLE types (
    type_id SERIAL PRIMARY KEY,
    ticket_type VARCHAR(50) NOT NULL
);

-- Insert Type values:
INSERT INTO types (ticket_type)
VALUES
    ('TASK'),
    ('BUG'),
    ('STORY'),
    ('EPIC');

-- Create Sprints table:
CREATE TABLE sprints (
    sprint_id SERIAL PRIMARY KEY,
    team_id INTEGER REFERENCES teams(team_id),
    status_id INTEGER REFERENCES status(status_id),
    sprint_name VARCHAR(50) NOT NULL,
    start_date DATE,
    end_date DATE
);

-- Sprint view with relevant details:
DROP VIEW IF EXISTS sprint_view;
CREATE VIEW sprint_view AS
SELECT
    s.sprint_id AS id,
    s.sprint_name,
    s.start_date,
    s.end_date,
    t.team_name,
    st.status_type AS status
FROM sprints s
JOIN teams t ON s.team_id = t.team_id
JOIN status st ON s.status_id = st.status_id;

-- Create Tickets table:
CREATE TABLE tickets (
    ticket_id SERIAL PRIMARY KEY,
    reporter VARCHAR(50) REFERENCES users(username),
    assignee VARCHAR(50) REFERENCES users(username),
    label VARCHAR(50) NOT NULL,
    title VARCHAR(50) NOT NULL,
    description TEXT,
    type_id INTEGER REFERENCES types(type_id),
    team_id INTEGER REFERENCES teams(team_id),
    status_id INTEGER REFERENCES status(status_id),
    sprint_id INTEGER REFERENCES sprints(sprint_id),
    gitbranch VARCHAR(50)
);

-- Ticket view with relevant details:
DROP VIEW IF EXISTS ticket_view;
CREATE VIEW ticket_view AS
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
FROM tickets t
JOIN  users r ON t.reporter = r.username
LEFT JOIN  users a ON t.assignee = a.username
JOIN  types ty ON t.type_id = ty.type_id
JOIN  teams tm ON t.team_id = tm.team_id
JOIN  status st ON t.status_id = st.status_id
LEFT JOIN sprints sp ON t.sprint_id = sp.sprint_id
ORDER BY t.sprint_id;
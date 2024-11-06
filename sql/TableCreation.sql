DROP TABLE IF EXISTS users CASCADE;
DROP TABLE IF EXISTS teams CASCADE;
DROP TABLE IF EXISTS user_team CASCADE;
DROP TABLE IF EXISTS status CASCADE;
DROP TABLE IF EXISTS types CASCADE;
DROP TABLE IF EXISTS sprints CASCADE;
DROP TABLE IF EXISTS tickets CASCADE;

CREATE TABLE users (
    username VARCHAR(50) PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    pronouns VARCHAR(20),
    gitlab_username VARCHAR(50),
    email VARCHAR(100) NOT NULL UNIQUE,
    hash BYTEA NOT NULL,
    salt BYTEA NOT NULL
);

CREATE TABLE teams (
    team_id SERIAL PRIMARY KEY,
    team_name VARCHAR(50) NOT NULL
);

CREATE TABLE user_team (
    username VARCHAR(50) REFERENCES USERS(username),
    team_id INTEGER REFERENCES TEAMS(team_id),
    PRIMARY KEY(username, team_id)
);

CREATE TABLE status (
    status_id SERIAL PRIMARY KEY,
    status_type VARCHAR(50) NOT NULL
);

INSERT INTO status (status_type)
VALUES  
    ("TO-DO"),
    ("IN-PROGRESS"),
    ("COMPLETED");

CREATE TABLE types (
    type_id SERIAL PRIMARY KEY,
    ticket_type VARCHAR(50) NOT NULL
);

INSERT INTO types (ticket_type)
VALUES
    ("TASK"),
    ("BUG"),
    ("STORY"),
    ("EPIC");

CREATE TABLE sprints (
    sprint_id SERIAL PRIMARY KEY,
    team_id INTEGER REFERENCES TEAMS(team_id),
    status_id INTEGER REFERENCES STATUS(status_id),
    sprint_name VARCHAR(50) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL
);

CREATE TABLE tickets (
    ticket_id SERIAL PRIMARY KEY,
    reporter VARCHAR(50) REFERENCES USERS(username),
    assignee VARCHAR(50) REFERENCES USERS(username),
    label VARCHAR(50) NOT NULL,
    title VARCHAR(50) NOT NULL,
    description TEXT,
    type_id INTEGER REFERENCES TYPES(type_id),
    team_id INTEGER REFERENCES TEAMS(team_id),
    status_id INTEGER REFERENCES STATUS(status_id),
    sprint_id INTEGER REFERENCES SPRINTS(sprint_id)
);
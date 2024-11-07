INSERT INTO users(username, full_name, pronouns, gitlab_username, email)
VALUES
 ('db_kid', 'Alice Thompson', 'She/They', '@dbkid1928', 'db_kid@dawscorp.qc.ca'),
 ('binary_ben', 'Benoit Legrand', 'He/Him', '@ben10', 'ben10@dawscorp.qc.ca'),
 ('cparenteau', 'Chloe Parenteau', 'She/Her', '@cpar', 'cparenteau@dawscorp.qc.ca'),
 ('daksha', 'Daksha Choudhury', 'They/Then/Theirs', NULL, 'daksha@dawscorp.qc.ca'),
 ('eng', 'Erzsébet Nagy', 'She/Her', '@engie', 'engornear@dawscorp.qc.ca'),
 ('adeoyeF', 'Florian Adeoye', 'He/Him', '@adeoye', 'adeoye@dawscorp.qc.ca'),
 ('gll', 'Gabriella Luis Lorca', 'Xe/Xyr', '@gabby', 'gll@dawscorp.qc.ca'),
 ('himi', 'Himiko Ito', 'She/Her', NULL, 'himi@dawscorp.qc.ca'),
 ('wiz_of_oz', 'Ibrahim Osman', 'He/Him', '@ozzy', 'ibrahim.osmnan@dawscorp.qc.ca');

INSERT INTO teams(team_name)
VALUES
    ('Infrastructure'),
    ('Software'),
    ('Management'),
    ('IT Admin');

INSERT INTO user_team(username, team_id)
VALUES
    ('db_kid', 1),
    ('binary_ben', 2),
    ('cparenteau', 1),
    ('cparenteau', 2),
    ('daksha', 3),
    ('eng', 2),
    ('adeoyeF', 1),
    ('gll',2),
    ('himi', 4),
    ('wiz_of_oz', 1),
    ('wiz_of_oz', 3);

INSERT INTO sprints(team_id, status_id, sprint_name, start_date, end_date)
VALUES
    (2, 3, 'SW 1', '2024-10-01', '2024-10-08'),
    (2, 3, 'SW 2', '2024-10-08', '2024-10-15'),
    (2, 3, 'SW 3', '2024-10-15', '2024-10-22'),
    (2, 2, 'SW 4', '2024-10-22', '2024-10-29'),
    (2, 1, 'SW 5', NULL, NULL),
    (1, 3, 'Infra 1', '2024-10-01', '2024-10-08'),
    (1, 3, 'Infra 2', '2024-10-08', '2024-10-15'),
    (1, 3, 'Infra 3', '2024-10-15', '2024-10-22'),
    (1, 2, 'Infra 4', '2024-10-22', '2024-10-29'),
    (1, 1, 'Infra 5', NULL, NULL);

INSERT INTO tickets(reporter, assignee, label, title, description, type_id, team_id, status_id, sprint_id)
VALUES
    ('cparenteau', 'db_kid', 'High priority', 'Set up apache server', '', 1, 1, 3, 6),
    ('db_kid', 'cparenteau', 'Medium priority', 'assess possible server side tools', '', 1, 1, 3, 6),
    ('cparenteau', 'db_kid', 'Medium priority', 'Set up flash for backend', '', 1, 1, 3, 7),
    ('cparenteau', 'db_kid', 'Low priority', 'Update apache server', '', 1, 1, 1, 10),
    ('cparenteau', 'db_kid', 'Medium priority', 'Add load balancer', '', 1, 1, 1, 10),
    ('db_kid', 'adeoyeF', 'High priority', 'Set up remote postgres server', '', 1, 1, 2, 9),
    ('cparenteau', 'adeoyeF', 'High priority', 'Add roles and set up permissions', '', 1, 1, 2, 9),
    ('adeoyeF', 'cparenteau', 'Medium priority', 'Set up Virtual Hosts for handling languages', '', 1, 1, 3, 9),
    ('db_kid', 'cparenteau', 'Medium priority', 'Create RPC interface', '', 1, 1, 1, 10),
    ('daksha', 'wiz_of_oz', 'High priority', 'Develop migration plan to cloud based infra', '', 1, 1, 2, NULL),
    ('binary_ben', 'gll', 'High priority', 'Fix front end bug that causes 404', '', 2, 2, 2, 4),
    ('gll', 'binary_ben', 'Medium priority', 'Write basic CRUD API', '', 1, 2, 2, 4),
    ('gll', 'binary_ben', 'Medium priority', 'Write database connection manager', '', 1, 2, 2, 4),
    ('gll', 'himi', 'High priority', 'Setup Gabriella''s laptop', '', 1, 4, 1, NULL),
    ('daksha', 'himi', 'High priority', 'Assess system security', '', 1, 4, 2, NULL);

-- SELECT * FROM users;
-- SELECT * FROM teams;
-- SELECT * FROM types;
-- SELECT * FROM status;

-- Sprint view
DROP VIEW IF EXISTS sprint_overview;
CREATE VIEW sprint_overview AS
SELECT
    s.sprint_name,
    s.start_date,
    s.end_date,
    t.team_name,
    st.status_type AS status
FROM sprints s
JOIN teams t ON s.team_id = t.team_id
JOIN status st ON s.status_id = st.status_id;

SELECT * FROM sprint_overview;

-- Ticket view
DROP VIEW IF EXISTS ticket_overview;
CREATE VIEW ticket_overview AS
SELECT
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

SELECT * FROM ticket_overview;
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

SELECT * FROM teams;
SELECT * FROM types;
SELECT * FROM status;

-- Sprint view
SELECT
    s.sprint_id,
    s.sprint_name,
    s.start_date,
    s.end_date,
    t.team_name,
    st.status_type AS status
FROM
    sprints s
JOIN
    teams t ON s.team_id = t.team_id
JOIN
    status st ON s.status_id = st.status_id;
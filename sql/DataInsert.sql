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

INSERT INTO tickets(reporter, assignee, label, title, description, type_id, team_id, status_id, sprint_id)
-- DELETE FROM task_management.user_team CASCADE;
-- DELETE FROM task_management.tickets CASCADE;
-- DELETE FROM task_management.sprints CASCADE;
-- DELETE FROM task_management.users CASCADE;
-- DELETE FROM task_management.teams CASCADE;

INSERT INTO task_management.users(username, full_name, pronouns, gitlab_username, email, active, hash, salt)
VALUES ('db_kid', 'Alice Thompson', 'She/They', '@dbkid1928', 'db_kid@dawscorp.qc.ca', FALSE, decode(
        'F044875A8A05DA1EFFF0D1416660AAA642F3D98138855E074E4128CF902A5A1029EDFA8F7CB7B11FE1825768FFA99C087B6426F86AC4595B409A08F7F4A63475',
        'hex'), decode('e3c8ca4cd613d4a9b7747c13bcf7af12', 'hex')),
       ('binary_ben', 'Benoit Legrand', 'He/Him', '@ben10', 'ben10@dawscorp.qc.ca', FALSE, decode(
               '7B07C2C8054E28F90D2638D4417C7FA99EE47E670806CCE6A6BB105BA4F970A14FE83E78A5653A6C88160DFDB492B0A4BC40683FBDA0128E4075A5003718C75F',
               'hex'), decode('66ebf7c6a0a4760a43cf85a389b4f9b5', 'hex')),
       ('cparenteau', 'Chloe Parenteau', 'She/Her', '@cpar', 'cparenteau@dawscorp.qc.ca', FALSE, decode(
               '1D509BBB3A037555DB6FA6682A05BB413A8F8ABB941F45717BE93CD86E4094FAA93D594530B1D3A2AB68170F4879C539AC8A071C00BE14F3DE21EFC2BE52FBAD',
               'hex'), decode('62b8a986dd797df41f6dd143f442f04f', 'hex')),
       ('daksha', 'Daksha Choudhury', 'They/Then/Theirs', NULL, 'daksha@dawscorp.qc.ca', FALSE, decode(
               '508D8E2AAE054EDE4A41FD4F17747E5932FF91734D3AF5D42877D67F73688ADB2DA68F11EA1A6CAE7E138E13FFD2E8D6B97D9F07999FB793991BB44F91A57D70',
               'hex'), decode('aa3cfb3f4b1523bcc3758dc3f177b3bd', 'hex')),
       ('eng', 'Erzsébet Nagy', 'She/Her', '@engie', 'engornear@dawscorp.qc.ca', FALSE, decode(
               'FF66F1484CF0307B63DE9C6D1DD7A2B66E86D65BBCE743298FCF0F893B87E66BD9BFCC46285022FDD0B0D9A8E72F384CDEC4F9BF667FF16853C38198A761F197',
               'hex'), decode('feaefb47e7a79d9e9c6fba817d0a9a9a', 'hex')),
       ('adeoyeF', 'Florian Adeoye', 'He/Him', '@adeoye', 'adeoye@dawscorp.qc.ca', FALSE, decode(
               '735F8103A21FCD732BD687A83518E25A166298DF669878A6B8943DACE1127282A9292EAB71BC4EABE98855EC5C483052CC57607DA4B5CE828B77CE0D33FA4AFC',
               'hex'), decode('a87030091083a56b93530398877feae3', 'hex')),
       ('gll', 'Gabriella Luis Lorca', 'Xe/Xyr', '@gabby', 'gll@dawscorp.qc.ca', FALSE, decode(
               '97CAEE5E4A40FBCDAA889A0D549E84A4C3A8B6732E92E9F065EB14692236BA9889C7822988BFA7218CC2F41FA613E08FF6DE89AEC2CF3795A1C179852DDA1F7A',
               'hex'), decode('a7aab232824b748e5a0c65d83d1cc031', 'hex')),
       ('himi', 'Himiko Ito', 'She/Her', NULL, 'himi@dawscorp.qc.ca', FALSE, decode(
               '343FC9572552A447F3BDA789111C13AB87C81FA19B1075799B2FCDA7FC490941E6AD1BC7A24F542824D99580D58A99DA6E849FF237E857358E1116F31D2FD567',
               'hex'), decode('dd1abbdffa335ed42302134b6424d1ed', 'hex')),
       ('wiz_of_oz', 'Ibrahim Osman', 'He/Him', '@ozzy', 'ibrahim.osmnan@dawscorp.qc.ca', FALSE, decode(
               'B63464EB976A31C523B0FE0FC7906B3C18BDD81B56D433466E6DEDC926D0EC66A5F1437695252503FA7CABE9A6C14BDE36606225ECAABD051D4C4C7EC2C6065E',
               'hex'), decode('aba0842cb853dd276b52c68db2d13096', 'hex')),
       ('2131651', 'Talon Dunbar', 'He/Him', '@talonlikeaclaw', 'talonlikeaclaw@dawscorp.qc.ca', FALSE, decode(
               'BD22C6EE7848E2133EC9D8427FFFE3656256676BE04CEF14C07BB91B68C78DAFF4A82106B63FAF928A4E7E41471038C4C0F9F0FD1280A0A169B44F4D7BE8198F',
               'hex'), decode('8645115091f320c20bd7744a83d3731a', 'hex')),
       ('2343171', 'Alessandro Chiby', 'He/Him', '@alessandrochiby', 'alessandro.chiby@dawscorp.qc.ca', FALSE, decode(
               '7127D334C10483C96922921F0E4353C6FC5E919D2EAB0E98245F2DF9FBA8FBC389E75BB591429CC9ECA6DF3870BC10DDE24EEAFB85E44C742C438C07250EEEBB',
               'hex'), decode('6bd44631b6f78a89bc0864beb75e271d', 'hex'));

INSERT INTO task_management.teams(team_name)
VALUES ('Infrastructure'),
       ('Software'),
       ('Management'),
       ('IT Admin');

INSERT INTO task_management.user_team(username, team_id)
VALUES ('db_kid', 1),
       ('binary_ben', 2),
       ('cparenteau', 1),
       ('cparenteau', 2),
       ('daksha', 3),
       ('eng', 2),
       ('adeoyeF', 1),
       ('gll', 2),
       ('himi', 4),
       ('wiz_of_oz', 1),
       ('wiz_of_oz', 3),
       ('2131651', 4),
       ('2343171', 4);

INSERT INTO task_management.sprints(team_id, status_id, sprint_name, start_date, end_date)
VALUES (2, 3, 'SW 1', '2024-10-01', '2024-10-08'),
       (2, 3, 'SW 2', '2024-10-08', '2024-10-15'),
       (2, 3, 'SW 3', '2024-10-15', '2024-10-22'),
       (2, 2, 'SW 4', '2024-10-22', '2024-10-29'),
       (2, 1, 'SW 5', NULL, NULL),
       (1, 3, 'Infra 1', '2024-10-01', '2024-10-08'),
       (1, 3, 'Infra 2', '2024-10-08', '2024-10-15'),
       (1, 3, 'Infra 3', '2024-10-15', '2024-10-22'),
       (1, 2, 'Infra 4', '2024-10-22', '2024-10-29'),
       (1, 1, 'Infra 5', NULL, NULL);

INSERT INTO task_management.tickets(reporter, assignee, label, title, description, type_id, team_id, status_id,
                                    sprint_id, gitbranch)
VALUES ('cparenteau', 'db_kid', 'High priority', 'Set up apache server', 'Set up apache server', 1, 1, 3, 6,'dev/web-server'),
       ('db_kid', 'cparenteau', 'Medium priority', 'assess possible server side tools', 'assess possible server side tools', 1, 1, 3, 6, 'dev/server-setup'),
       ('cparenteau', 'db_kid', 'Medium priority', 'Set up flash for backend', 'Set up flash for backend', 1, 1, 3, 7, 'dev/server-setup'),
       ('cparenteau', 'db_kid', 'Low priority', 'Update apache server', 'Update apache server', 1, 1, 1, 10, 'dev/web-server'),
       ('cparenteau', 'db_kid', 'Medium priority', 'Add load balancer', 'Add load balancer', 1, 1, 1, 10, 'dev/web-server'),
       ('db_kid', 'adeoyeF', 'High priority', 'Set up remote postgres server', 'Set up remote postgres server', 1, 1, 2, 9, 'dev/postgres'),
       ('cparenteau', 'adeoyeF', 'High priority', 'Add roles and set up permissions', 'Add roles and set up permissions', 1, 1, 2, 9, 'dev/postgres'),
       ('adeoyeF', 'cparenteau', 'Medium priority', 'Set up Virtual Hosts for handling languages', 'Set up Virtual Hosts for handling languages', 1, 1, 3, 9, 'dev/web-server'),
       ('db_kid', 'cparenteau', 'Medium priority', 'Create RPC interface', 'Create RPC interface', 1, 1, 1, 10, NULL),
       ('daksha', 'wiz_of_oz', 'High priority', 'Develop migration plan to cloud based infra', 'Develop migration plan to cloud based infra', 1, 1, 2, NULL, NULL),
       ('binary_ben', 'gll', 'High priority', 'Fix front end bug that causes 404', 'Fix front end bug that causes 404', 2, 2, 2, 4, 'dev/web-server/404-fix'),
       ('gll', 'binary_ben', 'Medium priority', 'Write basic CRUD API', 'Write basic CRUD API', 1, 2, 2, 4, NULL),
       ('gll', 'binary_ben', 'Medium priority', 'Write database connection manager', 'Write database connection manager', 1, 2, 2, 4, 'dev/postgres'),
       ('gll', 'himi', 'High priority', 'Setup Gabriella''s laptop', 'Setup Gabriella''s laptop', 1, 4, 1, NULL, 'dotfiles'),
       ('daksha', 'himi', 'High priority', 'Assess system security', 'Assess system security', 1, 4, 2, NULL, NULL);

-- Index creation:
-- UsersTeams table indices:
DROP INDEX IF EXISTS user_team_username_index;
CREATE INDEX user_team_username_index
ON task_management.user_team (username);

DROP INDEX IF EXISTS user_team_team_id_index;
CREATE INDEX user_team_team_id_index
ON task_management.user_team (team_id);

-- Sprints table indices:
DROP INDEX IF EXISTS sprints_team_id_index;
CREATE INDEX sprints_team_id_index
ON task_management.sprints (team_id);

DROP INDEX IF EXISTS sprints_status_id_index;
CREATE INDEX sprints_status_id_index
ON task_management.sprints (status_id);

-- Tickets table indices:
DROP INDEX IF EXISTS tickets_sprint_id_index;
CREATE INDEX tickets_sprint_id_index
ON task_management.tickets (sprint_id);

DROP INDEX IF EXISTS tickets_type_id_index;
CREATE INDEX tickets_type_id_index
ON task_management.tickets (type_id);
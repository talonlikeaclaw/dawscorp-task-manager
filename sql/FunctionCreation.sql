DROP FUNCTION IF EXISTS login;
DROP PROCEDURE IF EXISTS createTicket;
DROP PROCEDURE IF EXISTS updateTicketStatus;

CREATE OR REPLACE FUNCTION user_management.login(
    IN username_in users.username%type,
    IN hash_in users.hash%type
)
RETURNS boolean
LANGUAGE plpgsql
AS
$$
    BEGIN
        RETURN (hash_in = (SELECT DISTINCT hash FROM users WHERE username = username_in));
    END;
$$;

CREATE OR REPLACE PROCEDURE task_management.createTicket(
    IN reporter_in tickets.reporter%type,
    IN assignee_in tickets.assignee%type,
    IN label_in tickets.label%type,
    IN title_in tickets.title%type,
    IN description_in tickets.description%type,
    IN type_in tickets.type_id%type,
    IN team_in tickets.team_id%type,
    IN status_in tickets.status_id%type,
    IN sprint_in tickets.sprint_id%type
)
LANGUAGE plpgsql
AS
$$
    BEGIN
        INSERT INTO tickets (reporter, assignee, label, title, description, type_id, team_id, status_id, sprint_id)
        VALUES
            (reporter_in, assignee_in, label_in, title_in, description_in, type_in, team_in, status_in, sprint_in);
    END;
$$;

CREATE OR REPLACE PROCEDURE task_management.updateTicketStatus(
    IN ticket_in tickets.ticket_id%type,
    IN status_in tickets.status_id%type
)
LANGUAGE plpgsql
AS
$$
    BEGIN
        IF ticket_in IN (SELECT ticket_id FROM tickets) THEN
            UPDATE tickets
                SET status_id = status_in
                WHERE ticket_id = ticket_in;
        ELSE
            RAISE EXCEPTION 'Invalid ticket_id';
        END IF;
    END;
$$;

CREATE OR REPLACE PROCEDURE user_management.createUser(
    IN username_in user_management.users.username%type,
    IN full_name_in user_management.users.full_name%type,
    IN pronouns_in user_management.users.pronouns%type,
    IN gitlab_username_in user_management.users.gitlab_username%type,
    IN email_in user_management.users.email%type,
    IN hash_in user_management.users.hash%type,
    IN salt_in user_management.users.salt%type
)
    LANGUAGE plpgsql
AS
$$
BEGIN
    INSERT INTO user_management.users (username, full_name, pronouns, gitlab_username, email, hash, salt)
    VALUES
        (username_in, full_name_in, pronouns_in, gitlab_username_in, email_in, hash_in, salt_in);
END;
$$;
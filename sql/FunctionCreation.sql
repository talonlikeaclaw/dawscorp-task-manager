DROP FUNCTION IF EXISTS login;
DROP PROCEDURE IF EXISTS createTicket;
DROP PROCEDURE IF EXISTS updateTicketStatus;

CREATE OR REPLACE FUNCTION login(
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

CREATE OR REPLACE PROCEDURE createTicket(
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

CREATE OR REPLACE PROCEDURE updateTicketStatus(
    IN ticket_in tickets.ticket_id%type,
    IN status_in tickets.status_id%type
)
LANGUAGE plpgsql
AS
$$
    DECLARE
        row record;
    BEGIN
        IF ticket_in IN (SELECT ticket_id FROM tickets) THEN
            row = (SELECT status_id, gitbranch FROM tickets WHERE ticket_id = ticket_in);
            IF row.gitbranch IS NULL AND status_in = 3 THEN
                RAISE EXCEPTION 'Cannot complete task if not on a git branch!';
            ELSE
                UPDATE tickets
                SET status_id = status_in
                WHERE ticket_id = ticket_in;
            END IF;
        ELSE
            RAISE EXCEPTION 'Invalid ticket_id';
        END IF;
    END;
$$;

SELECT * FROM status
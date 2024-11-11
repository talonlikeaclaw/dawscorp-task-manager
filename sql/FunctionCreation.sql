-- Drop existing functions for fresh slate
DROP PROCEDURE IF EXISTS createUser;
DROP FUNCTION IF EXISTS login;
DROP FUNCTION IF EXISTS authenticate_admin;
DROP FUNCTION IF EXISTS modifyTicket;
DROP PROCEDURE IF EXISTS updateTicketStatus;
DROP PROCEDURE IF EXISTS deleteTicket;
DROP FUNCTION IF EXISTS startSprint;
DROP FUNCTION IF EXISTS createSprint;
DROP FUNCTION IF EXISTS completeSprintNext;
DROP FUNCTION IF EXISTS completeSprintNull;
DROP PROCEDURE IF EXISTS createTicket;
DROP PROCEDURE IF EXISTS addTicketToSprint;
DROP PROCEDURE IF EXISTS deleteSprint;
DROP FUNCTION IF EXISTS setTicketSprintIDNull CASCADE;
DROP TRIGGER IF EXISTS beforeSprintDelete ON sprints CASCADE;

-- User Management Functions --
-- Procedure for creating a new User:
CREATE OR REPLACE PROCEDURE createUser(
    IN username_in users.username%type,
    IN full_name_in users.full_name%type,
    IN pronouns_in users.pronouns%type,
    IN gitlab_username_in users.gitlab_username%type,
    IN email_in users.email%type,
    IN hash_in users.hash%type,
    IN salt_in users.salt%type,
    IN team_id_in teams.team_id%type
)
    LANGUAGE plpgsql
AS
$$
BEGIN
    INSERT INTO users (username, full_name, pronouns, gitlab_username, email, hash, salt)
    VALUES
        (username_in, full_name_in, pronouns_in, gitlab_username_in, email_in, hash_in, salt_in);

    INSERT INTO user_team (username, team_id)
    VALUES
        (username_in, team_id_in);
END;
$$;

-- Function for allowing a User to login:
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

-- Function for authenticating admins:
-- Checks to see if User is part of IT Admin team.
CREATE OR REPLACE FUNCTION authenticate_admin(
    IN username_in users.username%type,
    IN hash_in users.hash%type
)
RETURNS BOOLEAN
LANGUAGE plpgsql
AS
$$
DECLARE
    is_admin BOOLEAN;
BEGIN
    SELECT TRUE INTO is_admin
    FROM users u
    JOIN user_team ut ON u.username = ut.username
    JOIN teams t ON ut.team_id = t.team_id
    WHERE u.username = username_in
      AND u.hash = hash_in
      AND t.team_name = 'IT Admin';

    RETURN is_admin IS NOT NULL AND is_admin;
END;
$$;

-- Ticket Management Functions --
-- Procedure for creating a new Ticket:
CREATE OR REPLACE PROCEDURE createTicket(
    IN reporter_in tickets.reporter%type,
    IN assignee_in tickets.assignee%type,
    IN label_in tickets.label%type,
    IN title_in tickets.title%type,
    IN description_in tickets.description%type,
    IN type_in tickets.type_id%type,
    IN team_in tickets.team_id%type,
    IN status_in tickets.status_id%type,
    IN sprint_in tickets.sprint_id%type,
    IN gitbranch_in tickets.gitbranch%type
)
LANGUAGE plpgsql
AS
$$
    BEGIN
        INSERT INTO tickets (reporter, assignee, label, title, description, type_id, team_id, status_id, sprint_id, gitbranch)
        VALUES
            (reporter_in, assignee_in, label_in, title_in, description_in, type_in, team_in, status_in, sprint_in, gitbranch_in);
    END;
$$;

-- Function for modifying a Ticket's attributes:
CREATE OR REPLACE FUNCTION modifyTicket(
    IN ticket_id_in tickets.ticket_id%type,
    IN title_in tickets.title%type DEFAULT NULL,
    IN description_in tickets.description%type DEFAULT NULL,
    IN assignee_in tickets.assignee%type DEFAULT NULL,
    IN status_id_in tickets.status_id%type DEFAULT NULL,
    IN sprint_id_in tickets.sprint_id%type DEFAULT NULL,
    IN gitbranch_in tickets.gitbranch%type DEFAULT NULL
)
RETURNS VOID
LANGUAGE plpgsql
AS
$$
BEGIN
    IF title_in IS NOT NULL THEN
        UPDATE tickets
        SET title = title_in
        WHERE ticket_id = ticket_id_in;
    END IF;

    IF description_in IS NOT NULL THEN
        UPDATE tickets
        SET description = description_in
        WHERE ticket_id = ticket_id_in;
    END IF;

    IF assignee_in IS NOT NULL THEN
        UPDATE tickets
        SET assignee = assignee_in
        WHERE ticket_id = ticket_id_in;
    END IF;

    IF status_id_in IS NOT NULL THEN
        UPDATE tickets
        SET status_id = status_id_in
        WHERE ticket_id = ticket_id_in;
    END IF;

    IF sprint_id_in IS NOT NULL THEN
        UPDATE tickets
        SET sprint_id = sprint_id_in
        WHERE ticket_id = ticket_id_in;
    END IF;

    IF gitbranch_in IS NOT NULL THEN
        UPDATE tickets
        SET gitbranch = gitbranch_in
        WHERE ticket_id = ticket_id_in;
    END IF;
END;
$$;

-- Procedure for updating a Ticket's Status:
CREATE OR REPLACE PROCEDURE updateTicketStatus(
    IN ticket_in tickets.ticket_id%type,
    IN status_in tickets.status_id%type
)
LANGUAGE plpgsql
AS
$$
DECLARE
    ticket_gitbranch   tickets.gitbranch%type;
    ticket_assignee    tickets.assignee%type;
    completed_status   status.status_id%type;
    in_progress_status status.status_id%type;
BEGIN
    IF ticket_in IN (SELECT ticket_id FROM tickets) THEN
        SELECT status_id
        INTO completed_status
        FROM status
        WHERE status_type = 'COMPLETED';

        SELECT status_id
        INTO in_progress_status
        FROM status
        WHERE status_type = 'IN-PROGRESS';

        SELECT DISTINCT status_id, gitbranch, assignee
        INTO ticket_gitbranch, ticket_assignee
        FROM tickets
        WHERE ticket_id = ticket_in;

        -- Invalid: complete without git branch
        IF ticket_gitbranch IS NULL AND status_in = completed_status THEN
            RAISE EXCEPTION 'Cannot complete task if not on a git branch!';

            -- Invalid: start without assignee
        ELSEIF ticket_assignee IS NULL AND status_in = in_progress_status THEN
            RAISE EXCEPTION 'Cannot start task without an assignee!';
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

-- Function for deleting a Ticket:
CREATE OR REPLACE PROCEDURE deleteTicket(
    IN ticket_id_in tickets.ticket_id%type
)
LANGUAGE plpgsql
AS
$$
BEGIN
    DELETE FROM tickets
    WHERE ticket_id = ticket_id_in;
END;
$$;

-- Sprint Management Functions --
-- Function for creating a new Sprint:
CREATE OR REPLACE FUNCTION createSprint(
    IN team_id_in sprints.team_id%type,
    IN sprint_name_in sprints.sprint_name%type
)
RETURNS VOID
LANGUAGE plpgsql
AS
$$
DECLARE
    to_do_status status.status_id%type;
BEGIN
    SELECT status_id INTO to_do_status
    FROM status
    WHERE status_type = 'TO-DO';
    INSERT INTO sprints (team_id, status_id, sprint_name, start_date, end_date)
    VALUES (team_id_in, to_do_status, sprint_name_in, NULL, NULL);
END;
$$;

-- Function for starting a Sprint:
CREATE OR REPLACE FUNCTION startSprint(
    IN sprint_id_in sprints.sprint_id%type,
    IN duration_in INTEGER
)
RETURNS VOID
LANGUAGE plpgsql
AS
$$
DECLARE
    current_start_date DATE;
    in_progress_status INTEGER;
    ticket_count INTEGER;
BEGIN
    IF duration_in <= 0 THEN
        RAISE EXCEPTION 'Duration must be a positive integer.';
    END IF;

    SELECT COUNT(*) INTO ticket_count FROM tickets WHERE sprint_id = sprint_id_in;
    IF ticket_count = 0 THEN
        RAISE EXCEPTION 'Sprint must contain at least one ticket.';
    END IF;
    
    SELECT status_id INTO in_progress_status
    FROM status
    WHERE status_type = 'IN-PROGRESS';

    -- Check if the sprint already has a start date to avoid restarting
    SELECT start_date INTO current_start_date
    FROM sprints
    WHERE sprint_id = sprint_id_in;

    IF current_start_date IS NOT NULL THEN
        RAISE EXCEPTION 'Sprint has already started on %', current_start_date;
    END IF;

    -- Update sprint with start date as today, calculate end date based on duration, and set IN-PROGRESS
    UPDATE sprints
    SET start_date = CURRENT_DATE,
        end_date = CURRENT_DATE + duration_in,
        status_id = in_progress_status
    WHERE sprint_id = sprint_id_in;
END;
$$;

-- Function to complete a sprint, all uncompleted tasks to next sprint
CREATE OR REPLACE FUNCTION completeSprintNext(
    IN sprint_id_in sprints.sprint_id%type
)
RETURNS VOID
LANGUAGE plpgsql
AS
$$
DECLARE
    completed_status INTEGER;
    next_sprint_id sprints.sprint_id%type;
    sprint_team_id teams.team_id%type;
    -- gets all subtasks
    my_cursor CURSOR FOR
        SELECT ticket_id, status_id
        FROM tickets
        WHERE sprint_id = sprint_id_in;
    row RECORD;
BEGIN
    -- get completed status id
    SELECT status_id INTO completed_status
    FROM status
    WHERE status_type = 'COMPLETED';

    -- get sprint team id
    SELECT team_id INTO sprint_team_id
    FROM sprints
    WHERE sprint_id = sprint_id_in;

    -- update the sprint
    IF EXISTS(SELECT sprint_id FROM sprints WHERE sprint_id = sprint_id_in) THEN
        UPDATE sprints
        SET status_id = completed_status
        WHERE sprint_id = sprint_id_in;
    ELSE
        RAISE EXCEPTION 'Sprint not found';
    END IF;

    -- get next sprint id based on team id and not being completed
    SELECT sprint_id INTO next_sprint_id
    FROM sprints
    WHERE team_id = sprint_team_id
        AND sprint_id > sprint_id_in
        AND status_id != completed_status
    ORDER BY sprint_id
    LIMIT 1;

    IF next_sprint_id IS NULL THEN
        RAISE EXCEPTION 'No next sprint found';
    END IF;

    OPEN my_cursor;

    LOOP
        FETCH NEXT FROM my_cursor INTO row;
        EXIT WHEN NOT FOUND;

        -- if subtask is not completed, move to next sprint
        IF row.status_id != completed_status THEN
            UPDATE tickets
            SET sprint_id = next_sprint_id
            WHERE ticket_id = row.ticket_id;
        END IF;
    END LOOP;

    CLOSE my_cursor;
END;
$$;

-- Function to complete a sprint, all uncompleted tasks to no sprint
CREATE OR REPLACE FUNCTION completeSprintNull(
    IN sprint_id_in sprints.sprint_id%type
)
RETURNS VOID
LANGUAGE plpgsql
AS
$$
DECLARE
    completed_status INTEGER;
    -- gets all subtasks
    my_cursor CURSOR FOR
        SELECT ticket_id, sprint_id, status_id
        FROM tickets
        WHERE sprint_id = sprint_id_in;
    row RECORD;
BEGIN
    SELECT status_id INTO completed_status
    FROM status
    WHERE status_type = 'COMPLETED';

    OPEN my_cursor;

    -- update the sprint
    IF EXISTS(SELECT sprint_id FROM sprints WHERE sprint_id = sprint_id_in) THEN
        UPDATE sprints
            SET status_id = completed_status
            WHERE sprint_id = sprint_id_in;
    ELSE
        RAISE EXCEPTION 'Sprint not found';
    END IF;

    LOOP
        FETCH NEXT FROM my_cursor INTO row;
        EXIT WHEN NOT FOUND;

        -- if subtask is not completed
        IF row.status_id != completed_status THEN
            UPDATE tickets
                SET sprint_id = NULL
                WHERE CURRENT OF my_cursor;
        END IF;
    END LOOP;

    CLOSE my_cursor;
END;
$$;

-- Procedure to add ticket to sprint
CREATE OR REPLACE PROCEDURE addTicketToSprint(
    IN sprint_id_in sprints.sprint_id%type,
    IN ticket_id_in tickets.ticket_id%type
)
LANGUAGE plpgsql
AS
$$
DECLARE

BEGIN
    -- check for sprint
    IF sprint_id_in IN (SELECT sprint_id FROM sprints) THEN

        -- check for ticket
        IF ticket_id_in IN (SELECT ticket_id FROM tickets) THEN

            -- update
            UPDATE tickets
                SET sprint_id = sprint_id_in
                WHERE ticket_id = ticket_id_in;
        ELSE
            RAISE EXCEPTION 'Invalid ticket id';
        END IF;

    ELSE
        RAISE EXCEPTION 'Invalid sprint id';
    END IF;
END;
$$;

-- Trigger function for setting ticket sprint_ids to NULL
CREATE OR REPLACE FUNCTION setTicketSprintIDNull()
RETURNS TRIGGER
LANGUAGE plpgsql
AS
$$
BEGIN
    -- Set sprint_id to NULL for all tickets that had the deleted sprint_id
    UPDATE tickets
    SET sprint_id = NULL
    WHERE sprint_id = OLD.sprint_id;

    RETURN OLD;
END;
$$;

-- Trigger for updating ticket sprint_ids
CREATE OR REPLACE TRIGGER beforeSprintDelete
BEFORE DELETE ON sprints
FOR EACH ROW
EXECUTE FUNCTION deleteSprint();

CREATE OR REPLACE PROCEDURE deleteSprint(
    sprint_id_in sprints.sprint_id%type
)
LANGUAGE plpgsql
AS
$$
BEGIN
    DELETE FROM sprints
    WHERE sprint_id = sprint_id_in;
END;
$$
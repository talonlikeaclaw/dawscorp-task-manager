/*
 * Project Name: Dawscorp Task Management System
 * Authors: Alessandro Chiby - 2343171
 *          Talon Dunbar - 2131651
 * Course: Database II
 * Date: 11-18-2024
 */

BEGIN;

-- Drop existing functions for fresh slate
DROP PROCEDURE IF EXISTS task_management.createUser;
DROP FUNCTION IF EXISTS task_management.login;
DROP FUNCTION IF EXISTS task_management.authenticate_admin;
DROP PROCEDURE IF EXISTS task_management.set_active;
DROP PROCEDURE IF EXISTS task_management.modifyTicket;
DROP PROCEDURE IF EXISTS task_management.updateTicketStatus;
DROP PROCEDURE IF EXISTS task_management.deleteTicket;
DROP PROCEDURE IF EXISTS task_management.startSprint;
DROP PROCEDURE IF EXISTS task_management.createSprint;
DROP PROCEDURE IF EXISTS task_management.completeSprintNext;
DROP PROCEDURE IF EXISTS task_management.completeSprintNull;
DROP PROCEDURE IF EXISTS task_management.createTicket;
DROP PROCEDURE IF EXISTS task_management.addTicketToSprint;
DROP PROCEDURE IF EXISTS task_management.deleteSprint;
DROP PROCEDURE IF EXISTS task_management.updatepassword;
DROP PROCEDURE IF EXISTS task_management.set_inactive;

-- User Management Functions --
-- Procedure for creating a new User:
CREATE OR REPLACE PROCEDURE task_management.createUser(
    IN username_in task_management.users.username%type,
    IN full_name_in task_management.users.full_name%type,
    IN pronouns_in task_management.users.pronouns%type,
    IN gitlab_username_in task_management.users.gitlab_username%type,
    IN email_in task_management.users.email%type,
    IN hash_in task_management.users.hash%type,
    IN salt_in task_management.users.salt%type,
    IN team_id_in task_management.teams.team_id%type
)
    LANGUAGE plpgsql
AS
$$
DECLARE
    existing_username task_management.users.username%type;
BEGIN
    SELECT username INTO existing_username FROM task_management.users WHERE username = username_in;
    IF existing_username IS NOT NULL THEN
        RAISE EXCEPTION 'User with username % already exists', username_in;
    END IF;

    INSERT INTO task_management.users (username, full_name, pronouns, gitlab_username, email, active, hash, salt)
    VALUES (username_in, full_name_in, pronouns_in, gitlab_username_in, email_in, FALSE, hash_in, salt_in);

    INSERT INTO task_management.user_team (username, team_id)
    VALUES (username_in, team_id_in);
END;
$$;

-- Function for allowing a User to login:
CREATE OR REPLACE FUNCTION task_management.login(
    IN username_in task_management.users.username%type,
    IN hash_in task_management.users.hash%type
)
    RETURNS boolean
    LANGUAGE plpgsql
AS
$$
BEGIN
    RETURN (hash_in = (SELECT DISTINCT hash FROM task_management.users WHERE username = username_in));
END;
$$;

-- Function for updating user's hash and salt
CREATE OR REPLACE PROCEDURE task_management.updatePassword(
    username_in task_management.users.username%type,
    hash_in task_management.users.hash%type,
    salt_in task_management.users.salt%type
)
    LANGUAGE plpgsql
AS
$$
BEGIN
    UPDATE task_management.users
    SET hash = hash_in,
        salt = salt_in
    WHERE username = username_in;
END;
$$;

-- Function for authenticating admins:
-- Checks to see if User is part of IT Admin team.
CREATE OR REPLACE FUNCTION task_management.authenticate_admin(
    IN username_in task_management.users.username%type,
    IN hash_in task_management.users.hash%type
)
    RETURNS BOOLEAN
    LANGUAGE plpgsql
AS
$$
DECLARE
    is_admin BOOLEAN;
BEGIN
    SELECT TRUE
    INTO is_admin
    FROM task_management.users u
             JOIN task_management.user_team ut ON u.username = ut.username
             JOIN task_management.teams t ON ut.team_id = t.team_id
    WHERE u.username = username_in
      AND u.hash = hash_in
      AND t.team_name = 'IT Admin';

    RETURN is_admin IS NOT NULL AND is_admin;
END;
$$;

CREATE OR REPLACE PROCEDURE task_management.set_active(
    IN username_in task_management.users.username%type
)
    LANGUAGE plpgsql
AS
$$
BEGIN
    UPDATE task_management.users
    SET active = TRUE
    WHERE username = username_in;
END;
$$;

CREATE OR REPLACE PROCEDURE task_management.set_inactive(
    IN username_in task_management.users.username%type
)
    LANGUAGE plpgsql
AS
$$
BEGIN
    UPDATE task_management.users
    SET active = FALSE
    WHERE username = username_in;
END;
$$;

-- Ticket Management Functions --
-- Procedure for creating a new Ticket:
CREATE OR REPLACE PROCEDURE task_management.createTicket(
    IN reporter_in task_management.tickets.reporter%type,
    IN assignee_in task_management.tickets.assignee%type,
    IN label_in task_management.tickets.label%type,
    IN title_in task_management.tickets.title%type,
    IN description_in task_management.tickets.description%type,
    IN type_in task_management.tickets.type_id%type,
    IN team_in task_management.tickets.team_id%type,
    IN gitbranch_in task_management.tickets.gitbranch%type
)
    LANGUAGE plpgsql
AS
$$
DECLARE
    final_team task_management.tickets.team_id%type;
    to_do_status task_management.status.status_id%type;
BEGIN
    IF team_in = 0 THEN
        final_team = NULL;
    ELSE
        final_team = team_in;
    END IF;

    SELECT status_id
    INTO to_do_status
    FROM task_management.status
    WHERE status_type = 'TO-DO';

    INSERT INTO task_management.tickets (reporter, assignee, label, title, description, type_id, team_id, status_id,
                                         sprint_id, gitbranch)
    VALUES (reporter_in, assignee_in, label_in, title_in, description_in, type_in, final_team, to_do_status, NULL,
            gitbranch_in);
END;
$$;

-- Function for modifying a Ticket's attributes:
CREATE OR REPLACE PROCEDURE task_management.modifyTicket(
    IN ticket_id_in task_management.tickets.ticket_id%type,
    IN title_in task_management.tickets.title%type,
    IN description_in task_management.tickets.description%type,
    IN assignee_in task_management.tickets.assignee%type,
    IN gitbranch_in task_management.tickets.gitbranch%type
)
    LANGUAGE plpgsql
AS
$$
BEGIN
    IF title_in != 'NULL0' THEN
        UPDATE task_management.tickets
        SET title = title_in
        WHERE ticket_id = ticket_id_in;
    END IF;

    IF description_in IS NULL THEN
        UPDATE task_management.tickets
        SET description = description_in
        WHERE ticket_id = ticket_id_in;
    ELSEIF description_in != 'NULL0' THEN
        UPDATE task_management.tickets
        SET description = description_in
        WHERE ticket_id = ticket_id_in;
    END IF;

    IF assignee_in != 'NULL0' THEN
        UPDATE task_management.tickets
        SET assignee = assignee_in
        WHERE ticket_id = ticket_id_in;
    END IF;

    IF gitbranch_in IS NULL THEN
        UPDATE task_management.tickets
        SET gitbranch = gitbranch_in
        WHERE ticket_id = ticket_id_in;
    ELSEIF gitbranch_in != 'NULL0' THEN
        UPDATE task_management.tickets
        SET gitbranch = gitbranch_in
        WHERE ticket_id = ticket_id_in;
    END IF;
END;
$$;

-- Procedure for updating a Ticket's Status:
CREATE OR REPLACE PROCEDURE task_management.updateTicketStatus(
    IN ticket_in task_management.tickets.ticket_id%type,
    IN status_in task_management.tickets.status_id%type
)
    LANGUAGE plpgsql
AS
$$
DECLARE
    ticket_gitbranch   task_management.tickets.gitbranch%type;
    ticket_assignee    task_management.tickets.assignee%type;
    completed_status   task_management.status.status_id%type;
    in_progress_status task_management.status.status_id%type;
BEGIN
    IF ticket_in IN (SELECT ticket_id FROM task_management.tickets) THEN
        SELECT status_id
        INTO completed_status
        FROM task_management.status
        WHERE status_type = 'COMPLETED';

        SELECT status_id
        INTO in_progress_status
        FROM task_management.status
        WHERE status_type = 'IN-PROGRESS';

        SELECT DISTINCT gitbranch, assignee
        INTO ticket_gitbranch, ticket_assignee
        FROM task_management.tickets
        WHERE ticket_id = ticket_in;

        -- Invalid: complete without git branch
        IF ticket_gitbranch IS NULL AND status_in = completed_status THEN
            RAISE EXCEPTION 'Cannot complete task if not on a git branch!';

            -- Invalid: start without assignee
        ELSEIF ticket_assignee IS NULL AND status_in = in_progress_status THEN
            RAISE EXCEPTION 'Cannot start task without an assignee!';
        ELSE
            UPDATE task_management.tickets
            SET status_id = status_in
            WHERE ticket_id = ticket_in;
        END IF;
    ELSE
        RAISE EXCEPTION 'Invalid ticket_id';
    END IF;
END;
$$;

-- Function for deleting a Ticket:
CREATE OR REPLACE PROCEDURE task_management.deleteTicket(
    IN ticket_id_in task_management.tickets.ticket_id%type
)
    LANGUAGE plpgsql
AS
$$
BEGIN
    IF ticket_id_in IN (SELECT ticket_id FROM task_management.tickets) THEN
        DELETE
        FROM task_management.tickets
        WHERE ticket_id = ticket_id_in;
    ELSE
        RAISE EXCEPTION 'Ticket not found!';
    END IF;
END;
$$;

-- Sprint Management Functions --
-- Function for creating a new Sprint:
CREATE OR REPLACE PROCEDURE task_management.createSprint(
    IN team_id_in task_management.sprints.team_id%type,
    IN sprint_name_in task_management.sprints.sprint_name%type,
    IN duration_in task_management.sprints.duration%type
)
    LANGUAGE plpgsql
AS
$$
DECLARE
    to_do_status task_management.status.status_id%type;
BEGIN
    IF duration_in <= 0 THEN
        RAISE EXCEPTION 'Duration must be a positive integer.';
    END IF;

    SELECT status_id
    INTO to_do_status
    FROM task_management.status
    WHERE status_type = 'TO-DO';
    INSERT INTO task_management.sprints (team_id, status_id, sprint_name, start_date, duration)
    VALUES (team_id_in, to_do_status, sprint_name_in, NULL, duration_in);
END;
$$;

-- Function for starting a Sprint:
CREATE OR REPLACE PROCEDURE task_management.startSprint(
    IN sprint_id_in task_management.sprints.sprint_id%type
)
    LANGUAGE plpgsql
AS
$$
DECLARE
    sprint_team_id      INTEGER;
    sprints_in_progress INTEGER;
    current_start_date  DATE;
    in_progress_status  INTEGER;
    ticket_count        INTEGER;
BEGIN

    -- Get sprint team id
    SELECT team_id
    INTO sprint_team_id
    FROM task_management.sprints
    WHERE sprint_id = sprint_id_in;

    -- See how many sprints are in progress for this team
    SELECT COUNT(sprint_id)
    INTO sprints_in_progress
    FROM task_management.sprints
    WHERE team_id = sprint_team_id
      AND status_id = 2;
    IF sprints_in_progress > 0 THEN
        RAISE EXCEPTION 'Only one sprint per team can be active at a time';
    END IF;

    SELECT COUNT(*) INTO ticket_count FROM task_management.tickets WHERE sprint_id = sprint_id_in;
    IF ticket_count = 0 THEN
        RAISE EXCEPTION 'Sprint must contain at least one ticket.';
    END IF;

    SELECT status_id
    INTO in_progress_status
    FROM task_management.status
    WHERE status_type = 'IN-PROGRESS';

    -- Check if the sprint already has a start date to avoid restarting
    SELECT start_date
    INTO current_start_date
    FROM task_management.sprints
    WHERE sprint_id = sprint_id_in;

    IF current_start_date IS NOT NULL THEN
        RAISE EXCEPTION 'Sprint has already started on %', current_start_date;
    END IF;

    -- Update sprint with start date as today, calculate end date based on duration, and set IN-PROGRESS
    UPDATE task_management.sprints
    SET start_date = CURRENT_DATE,
        status_id  = in_progress_status
    WHERE sprint_id = sprint_id_in;
END;
$$;

-- Function to complete a sprint, all uncompleted tasks to next sprint
CREATE OR REPLACE PROCEDURE task_management.completeSprintNext(
    IN sprint_id_in task_management.sprints.sprint_id%type
)
    LANGUAGE plpgsql
AS
$$
DECLARE
    completed_status  INTEGER;
    inprogress_status INTEGER;
    current_status    INTEGER;
    next_sprint_id    task_management.sprints.sprint_id%type;
    sprint_team_id    task_management.teams.team_id%type;
    -- gets all subtasks
    my_cursor CURSOR FOR
        SELECT ticket_id, status_id
        FROM task_management.tickets
        WHERE sprint_id = sprint_id_in;
    row               RECORD;
BEGIN
    -- get in-progress status id
    SELECT status_id
    INTO inprogress_status
    FROM task_management.status
    WHERE status_type = 'IN-PROGRESS';

    -- get current status to ensure it is in progress
    SELECT status_id
    INTO current_status
    FROM task_management.sprints
    WHERE sprint_id = sprint_id_in;

    -- check ticket is in progress, if not raise exception
    IF current_status != inprogress_status THEN
        RAISE EXCEPTION 'Sprint must be in progress to complete.';
    END IF;

    -- get completed status id
    SELECT status_id
    INTO completed_status
    FROM task_management.status
    WHERE status_type = 'COMPLETED';

    -- get sprint team id
    SELECT team_id
    INTO sprint_team_id
    FROM task_management.sprints
    WHERE sprint_id = sprint_id_in;

    -- update the sprint
    IF EXISTS(SELECT sprint_id FROM task_management.sprints WHERE sprint_id = sprint_id_in) THEN
        UPDATE task_management.sprints
        SET status_id = completed_status
        WHERE sprint_id = sprint_id_in;
    ELSE
        RAISE EXCEPTION 'Sprint not found';
    END IF;

    -- get next sprint id based on team id and not being completed
    SELECT sprint_id
    INTO next_sprint_id
    FROM task_management.sprints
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
            UPDATE task_management.tickets
            SET sprint_id = next_sprint_id
            WHERE ticket_id = row.ticket_id;
        END IF;
    END LOOP;

    CLOSE my_cursor;
END;
$$;

-- Function to complete a sprint, all uncompleted tasks to no sprint
CREATE OR REPLACE PROCEDURE task_management.completeSprintNull(
    IN sprint_id_in task_management.sprints.sprint_id%type
)
    LANGUAGE plpgsql
AS
$$
DECLARE
    completed_status  INTEGER;
    inprogress_status INTEGER;
    current_status    INTEGER;
    -- gets all subtasks
    my_cursor CURSOR FOR
        SELECT ticket_id, sprint_id, status_id
        FROM task_management.tickets
        WHERE sprint_id = sprint_id_in;
    row               RECORD;
BEGIN
    -- get in-progress status id
    SELECT status_id
    INTO inprogress_status
    FROM task_management.status
    WHERE status_type = 'IN-PROGRESS';

    -- get current status to ensure it is IN-PROGRESS
    SELECT status_id
    INTO current_status
    FROM task_management.sprints
    WHERE sprint_id = sprint_id_in;

    -- check ticket is in progress
    IF current_status != inprogress_status THEN
        RAISE EXCEPTION 'Sprint must be in progress to complete.';
    END IF;

    -- get complete status id
    SELECT status_id
    INTO completed_status
    FROM task_management.status
    WHERE status_type = 'COMPLETED';

    OPEN my_cursor;

    -- update the sprint
    IF EXISTS(SELECT sprint_id FROM task_management.sprints WHERE sprint_id = sprint_id_in) THEN
        UPDATE task_management.sprints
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
            UPDATE task_management.tickets
            SET sprint_id = NULL
            WHERE CURRENT OF my_cursor;
        END IF;
    END LOOP;

    CLOSE my_cursor;
END;
$$;

-- Procedure to add ticket to sprint
CREATE OR REPLACE PROCEDURE task_management.addTicketToSprint(
    IN sprint_id_in task_management.sprints.sprint_id%type,
    IN ticket_id_in task_management.tickets.ticket_id%type
)
    LANGUAGE plpgsql
AS
$$
DECLARE
    completed_status  INTEGER;
BEGIN
    -- check for sprint
    IF sprint_id_in IN (SELECT sprint_id FROM task_management.sprints) THEN

        -- check for ticket
        IF ticket_id_in IN (SELECT ticket_id FROM task_management.tickets) THEN

            SELECT status_id
            INTO completed_status
            FROM task_management.status
            WHERE status_type = 'COMPLETED';

            -- check for sprint completion
            IF completed_status != (SELECT status_id FROM task_management.sprints WHERE sprint_id = sprint_id_in) THEN
                -- update
                UPDATE task_management.tickets
                SET sprint_id = sprint_id_in
                WHERE ticket_id = ticket_id_in;
            ELSE
                RAISE EXCEPTION 'Cannot add to a completed sprint!';
            END IF;
        ELSE
            RAISE EXCEPTION 'Invalid ticket id';
        END IF;

    ELSE
        RAISE EXCEPTION 'Invalid sprint id';
    END IF;
END;
$$;

-- Function for deleting a sprint and setting sub-task sprint_id to NULL
CREATE OR REPLACE PROCEDURE task_management.deleteSprint(
    sprint_id_in task_management.sprints.sprint_id%type
)
    LANGUAGE plpgsql
AS
$$
BEGIN
    UPDATE task_management.tickets
    SET sprint_id = NULL
    WHERE sprint_id = sprint_id_in;

    DELETE
    FROM task_management.sprints
    WHERE sprint_id = sprint_id_in;
END;
$$;

COMMIT;
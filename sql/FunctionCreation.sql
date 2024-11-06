DROP FUNCTION IF EXISTS createTicket;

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
$$
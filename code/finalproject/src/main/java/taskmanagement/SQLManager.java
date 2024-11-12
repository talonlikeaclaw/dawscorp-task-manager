package taskmanagement;

import java.sql.*;
import java.util.Properties;

/**
 * Connecting point between the database and the java program
 * Access through set functions
 */
public class SQLManager {
    private static final String URL = "jdbc:postgresql://cspostgres.dawsoncollege.qc.ca/task-management";
    private Connection conn;

    /**
     * Creates a connection to the database
     * 
     * @param props Properties of connection (username, password)
     * @throws SQLException
     */
    public SQLManager(Properties props) throws SQLException {
        this.conn = DriverManager.getConnection(URL, props);
    }

    /**
     * Use at end of app to close the connection
     * 
     * @throws SQLException In case conn cannot be closed
     */
    public void close() throws SQLException {
        this.conn.close();
    }

    /**
     * Helper function to get result sets from queries
     * 
     * @param query String of query to be ran
     * @return Resultset of query ran
     * @throws SQLException
     */
    private ResultSet getStatementResult(String query) throws SQLException {
        PreparedStatement statement = conn.prepareStatement(query);
        ResultSet result = statement.executeQuery();
        statement.close();
        return result;
    }

    // getters

    /**
     * Runs a query in the ticket view to retrieve all tickets and their relevant
     * informations
     * 
     * @return Resultset of the ticket_view
     * @throws SQLException
     */
    public ResultSet getTickets() throws SQLException {
        return this.getStatementResult("select * from ticket_view ORDER BY(id)");
    }

    /**
     * Runs a query in the sprint view to retrieve all sprints
     * 
     * @return Resultset of the sprint_view
     * @throws SQLException
     */
    public ResultSet getSprints() throws SQLException {
        return this.getStatementResult("select * from sprint_view ORDER BY(id)");
    }

    /**
     * Runs a query in the user view to retrieve all sprints
     * 
     * @return Resultset of the user_view
     * @throws SQLException
     */
    public ResultSet getUsers() throws SQLException {
        return this.getStatementResult("select * from user_view");
    }

    /**
     * Runs a query in the teans table to retrieve all sprints
     * 
     * @return Resultset of the teams
     * @throws SQLException
     */
    public ResultSet getTeams() throws SQLException {
        return this.getStatementResult("select * from teams");
    }

    // management

    // TODO - ticket management
    /**
     * Function for creating a new Ticket in the database
     * 
     * @param reporter    the username of the reporter
     * @param assignee    the username of the assignee
     * @param label       the label (High priority, etc)
     * @param title       the title of the Ticket
     * @param description a text description
     * @param typeId      the id of the type (1, 2, 3, 4)
     * @param teamId      the team's id (1, 2, 3, 4)
     * @param statusId    the id of the status (1, 2, 3)
     * @param sprintId    the id of the sprint
     * @param gitBranch   the associated git branch
     * @throws SQLException
     */
    public void createTicket(
            String reporter,
            String assignee,
            String label,
            String title,
            String description,
            int typeId,
            int teamId,
            int statusId,
            int sprintId,
            String gitBranch) throws SQLException {
        String query = "call createTicket(?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (CallableStatement stmt = conn.prepareCall(query)) {
            stmt.setString(1, reporter);
            stmt.setString(2, assignee);
            stmt.setString(3, label);
            stmt.setString(4, title);
            stmt.setString(5, description);
            stmt.setInt(6, typeId);
            stmt.setInt(7, teamId);
            stmt.setInt(8, statusId);
            stmt.setInt(9, sprintId);
            stmt.setString(10, gitBranch);
            stmt.execute();
            System.out.println("Ticket created.");
        }
    }

    public void StartTicket() throws SQLException {
        throw new UnsupportedOperationException();
    }

    public void CompleteTicket() throws SQLException {
        throw new UnsupportedOperationException();
    }

    public void modifyTicket(
            int ticketId,
            String title,
            String description,
            String assignee,
            Integer sprintId, // need wrapper class for null check
            String gitBranch) throws SQLException {
        String query = "{call modifyTicket(?, ?, ?, ?, ?, ?)}";
        try (CallableStatement stmt = conn.prepareCall(query)) {
            stmt.setInt(1, ticketId);

            if (title != null) {
                stmt.setString(2, title);
            } else {
                stmt.setNull(2, Types.VARCHAR);
            }

            if (description != null) {
                stmt.setString(3, description);
            } else {
                stmt.setNull(3, Types.VARCHAR);
            }

            if (assignee != null) {
                stmt.setString(4, assignee);
            } else {
                stmt.setNull(4, Types.VARCHAR);
            }

            if (sprintId != null) {
                stmt.setInt(5, sprintId);
            } else {
                stmt.setNull(5, Types.INTEGER);
            }

            if (gitBranch != null) {
                stmt.setString(6, gitBranch);
            } else {
                stmt.setNull(6, Types.VARCHAR);
            }

            stmt.execute();
            System.out.println("Ticket modified.");
        }
    }

    public void dropTicket() throws SQLException {
        throw new UnsupportedOperationException();
    }

    // TODO - sprint management
    public void createSprint() throws SQLException {
        throw new UnsupportedOperationException();
    }

    public void startSprint() throws SQLException {
        throw new UnsupportedOperationException();
    }

    public void completeSprintNext() throws SQLException {
        throw new UnsupportedOperationException();
    }

    public void completeSprintNull() throws SQLException {
        throw new UnsupportedOperationException();
    }

    // TODO - sprint to ticket management
    public void addTicketToSprint() throws SQLException {
        throw new UnsupportedOperationException();
    }
}

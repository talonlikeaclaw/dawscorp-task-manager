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
     * @param props Properties of connection (username, password)
     * @throws SQLException
     */
    public SQLManager(Properties props) throws SQLException {
        this.conn = DriverManager.getConnection(URL, props);
    }

    /**
     * Use at end of app to close the connection
     * @throws SQLException In case conn cannot be closed
     */
    public void close() throws SQLException {
        this.conn.close();
    }

    /**
     * Helper function to get result sets from queries
     * @param query String of query to be ran
     * @return Resultset of query ran
     * @throws SQLException
     */
    private ResultSet getStatementResult(String query) throws SQLException {
        try (PreparedStatement statement = conn.prepareStatement(query)) {
            ResultSet result = statement.executeQuery();
            return result;
        }
    }

    // getters

    /**
     * Runs a query in the ticket view to retrieve all tickets and their relevant informations
     * @return Resultset of the ticket_view
     * @throws SQLException
     */
    public ResultSet getTickets() throws SQLException {
        return this.getStatementResult("select * from ticket_view ORDER BY(id)");
    }

    /**
     * Runs a query in the sprint view to retrieve all sprints
     * @return Resultset of the sprint_view
     * @throws SQLException
     */
    public ResultSet getSprints() throws SQLException {
        return this.getStatementResult("select * from sprint_view ORDER BY(id)");
    }

    /**
     * Runs a query in the user view to retrieve all sprints
     * @return Resultset of the user_view
     * @throws SQLException
     */
    public ResultSet getUsers() throws SQLException {
        return this.getStatementResult("select * from user_view");
    }

    /**
     * Runs a query in the teans table to retrieve all sprints
     * @return Resultset of the teams
     * @throws SQLException
     */
    public ResultSet getTeams() throws SQLException {
        return this.getStatementResult("select * from teams");
    }

    // management

    // TODO - ticket management
    public void createTicket() throws SQLException {
        throw new UnsupportedOperationException();
    }

    public void StartTicket() throws SQLException {
        throw new UnsupportedOperationException();
    }

    public void CompleteTicket() throws SQLException {
        throw new UnsupportedOperationException();
    }

    public void modifyTicket() throws SQLException {
        throw new UnsupportedOperationException();
    }

    public void dropTicket() throws SQLException {
        throw new UnsupportedOperationException();
    }

    // TODO - sprint management

    /**
     * Creates a sprint
     * @param teamId Team id of the desired team of the sprint
     * @param sprintName Name of the sprint
     * @throws SQLException 
     */
    public void createSprint(int teamId, String sprintName) throws SQLException {
        try (CallableStatement statement = conn.prepareCall("call createSprint(?, ?)")) {;
            statement.setInt(1, teamId);
            statement.setString(2, sprintName);
            statement.execute();
        }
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

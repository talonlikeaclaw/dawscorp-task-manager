/*
 * Project Name: Dawscorp Task Management System
 * Authors: Alessandro Chiby - 2343171
 *          Talon Dunbar - 2131651
 * Course: Database II
 * Date: 11-18-2024
 */

package taskmanagement;

import java.sql.*;
import java.util.Properties;

/**
 * Connecting point between the database and the java program
 * Access through set functions
 */
public class SQLManager {
    private static final String URL = "jdbc:postgresql://cspostgres.dawsoncollege.qc.ca/2343171";
    private Connection conn;
    private PasswordManager pass;

    private PreparedStatement statement;
    private ResultSet result;

    /**
     * Creates a connection to the database
     * 
     * @param props Properties of connection (username, password)
     * @throws SQLException
     */
    public SQLManager(Properties props) throws SQLException {
        this.conn = DriverManager.getConnection(URL, props);
        this.pass = new PasswordManager();
    }

    /**
     * Use at end of app to close the connection
     * 
     * @throws SQLException In case conn cannot be closed
     */
    public void close() throws SQLException {
        if (this.result != null) {
            this.result.close();
        }
        if (this.statement != null) {
            this.statement.close();
        }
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
        this.statement = this.conn.prepareStatement(query);
        this.result = statement.executeQuery();
        return this.result;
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
        return this.getStatementResult("select * from task_management.ticket_view ORDER BY(id)");
    }

    /**
     * Runs a query in the sprint view to retrieve all sprints
     * 
     * @return Resultset of the sprint_view
     * @throws SQLException
     */
    public ResultSet getSprints() throws SQLException {
        return this.getStatementResult("select * from task_management.sprint_view ORDER BY(id)");
    }

    /**
     * Runs a query in the user view to retrieve all sprints
     * 
     * @return Resultset of the user_view
     * @throws SQLException
     */
    public ResultSet getUsers() throws SQLException {
        return this.getStatementResult("select * from task_management.user_view");
    }

    /**
     * Runs a query in the teans table to retrieve all sprints
     * 
     * @return Resultset of the teams
     * @throws SQLException
     */
    public ResultSet getTeams() throws SQLException {
        return this.getStatementResult("select * from task_management.teams");
    }

    // user management functions
    // -------------------------

    /**
     * Function for verifying user can log in by hashing entered password
     * and comparing againsnt the hash stored in the database
     * 
     * @param username        the user's username
     * @param enteredPassword the password the user entered to login
     * @return true if the login is successful (hashes match), false otherwise
     * @throws SQLException
     */
    public boolean login(String username, String enteredPassword) throws SQLException {
        byte[] hashedPassword = getHashedPassword(username, enteredPassword);
        if (hashedPassword == null) {
            return false; // User not found
        }

        // call login to verify hash password with stored one
        String call = "{? = call task_management.login(?, ?)}";
        try (CallableStatement stmt = this.conn.prepareCall(call)) {
            stmt.registerOutParameter(1, Types.BOOLEAN);
            stmt.setString(2, username);
            stmt.setBytes(3, hashedPassword);
            stmt.execute();
            return stmt.getBoolean(1);
        }
    }

    /**
     * Function for authenticating an admin user
     * 
     * @param username the user's username
     * @param hash     the hashed password of the user
     * @return true if the user is authenticated as an admin and hashes match
     * @throws SQLException
     */
    public boolean authenticateAdmin(String username, String enteredPassword) throws SQLException {
        byte[] hashedPassword = getHashedPassword(username, enteredPassword);
        if (hashedPassword == null) {
            return false; // User not found
        }

        String call = "{? = call task_management.authenticate_admin(?, ?)}";
        try (CallableStatement stmt = this.conn.prepareCall(call)) {
            stmt.registerOutParameter(1, Types.BOOLEAN);
            stmt.setString(2, username);
            stmt.setBytes(3, hashedPassword);
            stmt.execute();
            return stmt.getBoolean(1);
        }
    }

    /**
     * Sets the user's active field to TRUE
     * 
     * @param username - the username of the user's status to update
     * @throws SQLException
     */
    public void setActive(String username) throws SQLException {
        String call = "call task_management.set_active(?)";
        try (CallableStatement stmt = this.conn.prepareCall(call)) {
            stmt.setString(1, username);
            stmt.execute();
        }
    }

    /**
     * Sets the user's active field to FALSE
     * 
     * @param username - the username of the user's status to update
     * @throws SQLException
     */
    public void setInactive(String username) throws SQLException {
        String call = "call task_management.set_inactive(?)";
        try (CallableStatement stmt = this.conn.prepareCall(call)) {
            stmt.setString(1, username);
            stmt.execute();
        }
    }

    /**
     * Helper method to retrieve the salt for a user,
     * using the salt to hash the entered password
     *
     * @param username        the user's username
     * @param enteredPassword the password the user entered for authentication
     * @return the hashed password as a byte array, or null if the user is not found
     * @throws SQLException
     */
    private byte[] getHashedPassword(String username, String enteredPassword) throws SQLException {
        byte[] salt;

        // Retrieve the salt for the specified username
        String query = "select salt from task_management.users where username = ?";
        try (PreparedStatement stmt = this.conn.prepareStatement(query)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    salt = rs.getBytes("salt");
                } else {
                    return null; // User not found
                }
            }
        }

        // Hash the entered password with the retrieved salt
        return this.pass.hashPassword(enteredPassword.toCharArray(), salt);
    }

    /**
     * Uses the createUser method as a helper for registering user with plain
     * password
     * 
     * @param username       the user's username
     * @param fullName       the user's full name
     * @param pronouns       the user's pronouns
     * @param gitlabUsername the user's gitlab username
     * @param email          the user's commpany email
     * @param plainPassword  the users password in plain text
     * @param teamId         the user's team id
     * @throws SQLException
     */
    public void registerUser(
            String username,
            String fullName,
            String pronouns,
            String gitlabUsername,
            String email,
            String plainPassword,
            int teamId) throws SQLException {
        byte[] salt = pass.generateSalt();
        byte[] hash = pass.hashPassword(plainPassword.toCharArray(), salt);

        createUser(username, fullName, pronouns, gitlabUsername, email, hash, salt, teamId);
    }

    /**
     * Function for updating your password in the database.
     * 
     * @param username the user to update the password of's username
     * @param password the password they are changing to
     * @throws SQLException
     */
    public void updatePassword(String username, String password) throws SQLException {
        byte[] salt = pass.generateSalt();
        byte[] hash = pass.hashPassword(password.toCharArray(), salt);
        String call = "call task_management.updatePassword(?, ?, ?)";
        try (CallableStatement stmt = this.conn.prepareCall(call)) {
            stmt.setString(1, username);
            stmt.setBytes(2, hash);
            stmt.setBytes(3, salt);
            stmt.execute();
        }
    }

    /**
     * Function for creating a new user
     * 
     * @param username       the username of the user
     * @param fullName       the user's full name
     * @param pronouns       the user's pronouns
     * @param gitlabUsername the user's gitlab username
     * @param email          the user's email
     * @param hash           the user's passsword hash
     * @param salt           the user's salt applied to password
     * @param teamId         the user's team id
     * @throws SQLException
     */
    private void createUser(
            String username,
            String fullName,
            String pronouns,
            String gitlabUsername,
            String email,
            byte[] hash,
            byte[] salt,
            int teamId) throws SQLException {
        String call = "call task_management.createUser(?, ?, ?, ?, ?, ?, ?, ?)";
        try (CallableStatement stmt = this.conn.prepareCall(call)) {
            stmt.setString(1, username);
            stmt.setString(2, fullName);
            stmt.setString(3, pronouns);
            stmt.setString(4, gitlabUsername);
            stmt.setString(5, email);
            stmt.setBytes(6, hash);
            stmt.setBytes(7, salt);
            stmt.setInt(8, teamId);
            stmt.execute();
        }
    }

    // ticket management functions
    // ---------------------------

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
            String gitBranch) throws SQLException {
        String call = "call task_management.createTicket(?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (CallableStatement stmt = this.conn.prepareCall(call)) {
            stmt.setString(1, reporter);
            stmt.setString(2, assignee);
            stmt.setString(3, label);
            stmt.setString(4, title);
            stmt.setString(5, description);
            stmt.setInt(6, typeId);
            if (teamId > 0) {
                stmt.setInt(7, teamId);
            } else {
                stmt.setNull(7, Types.INTEGER);
            }
            stmt.setInt(8, statusId);
            stmt.setString(9, gitBranch);
            stmt.execute();
        }
    }

    /**
     * Private helper method for getting a paticular status id
     * 
     * @param statusType
     * @return the status_id of the input status type
     * @throws SQLException
     */
    private int getStatusId(String statusType) throws SQLException {
        String query = "select status_id from task_management.status where status_type = ?";
        PreparedStatement stmt = null;
        ResultSet result = null;
        try {
            stmt = this.conn.prepareStatement(query);
            stmt.setString(1, statusType);
            result = stmt.executeQuery();
            if (result.next()) {
                return result.getInt("status_id");
            } else {
                throw new SQLException("Status not found: " + statusType);
            }
        } finally {
            if (result != null) {
                result.close();
            }
            if (stmt != null) {
                stmt.close();
            }
        }
    }

    /**
     * Retrieves all tickets associated with a specific sprint
     * 
     * @param sprintId the ID of the sprint
     * @return a ResultSet containing the tickets for the given sprint
     * @throws SQLException
     */
    public ResultSet getTicketsBySprint(int sprintId) throws SQLException {
        String query = "select * from task_management.ticket_view where sprint_id = ? order by(id)";
        PreparedStatement stmt = conn.prepareStatement(query);
        stmt.setInt(1, sprintId);
        return stmt.executeQuery();
    }

    /**
     * Retrieves all tickets associated without a sprint
     * 
     * @return a ResultSet containing the tickets without a sprint
     * @throws SQLException
     */
    public ResultSet getTicketsWithoutSprint() throws SQLException {
        String query = "select * from task_management.ticket_view where sprint_id is null order by(id)";
        PreparedStatement stmt = conn.prepareStatement(query);
        return stmt.executeQuery();
    }

    /**
     * Retrieves all tickets tickets by a certain status
     * 
     * @param status Status id
     * @return ResultSet containing tickets by a status
     * @throws SQLException
     */
    public ResultSet getTicketsByStatus(int statusId) throws SQLException {
        String query = "select * from task_management.ticket_view where status = ? order by(id)";
        PreparedStatement stmt = conn.prepareStatement(query);

        switch (statusId) {
            case 1:
                stmt.setString(1, "TO-DO");
                break;
            case 2:
                stmt.setString(1, "IN-PROGRESS");
                break;
            case 3:
                stmt.setString(1, "COMPLETED");
                break;
        }

        return stmt.executeQuery();
    }

    /**
     * Function for starting a Ticket
     * Sets the status to IN-PROGRESS
     * 
     * @param ticketId the id of the ticket to start
     * @throws SQLException
     */
    public void startTicket(int ticketId) throws SQLException {
        String call = "call task_management.updateTicketStatus(?, ?)";
        int inProgressId = getStatusId("IN-PROGRESS");
        try (CallableStatement stmt = this.conn.prepareCall(call)) {
            stmt.setInt(1, ticketId);
            stmt.setInt(2, inProgressId);
            stmt.execute();
        }
    }

    /**
     * Function for completing a Ticket
     * Sets the status to COMPLETED
     * 
     * @param ticketId the id of the ticket to complete
     * @throws SQLException
     */
    public void completeTicket(int ticketId) throws SQLException {
        String call = "call task_management.updateTicketStatus(?, ?)";
        int completedId = getStatusId("COMPLETED");
        try (CallableStatement stmt = this.conn.prepareCall(call)) {
            stmt.setInt(1, ticketId);
            stmt.setInt(2, completedId);
            stmt.execute();
        }
    }

    /**
     * Method for modifying the parameters of a ticket
     * 
     * @param ticketId    the id associated with the ticket
     * @param title       the new title of the ticket
     * @param description the new ticket description
     * @param assignee    the username of the new assignee
     * @param gitBranch   the new git branch
     * @throws SQLException
     */
    public void modifyTicket(
            int ticketId,
            String title,
            String description,
            String assignee,
            String gitBranch) throws SQLException {
        String call = "call task_management.modifyTicket(?, ?, ?, ?, ?)";
        try (CallableStatement stmt = this.conn.prepareCall(call)) {
            stmt.setInt(1, ticketId);

            stmt.setString(2, title);
            stmt.setString(3, description);
            stmt.setString(4, assignee);
            stmt.setString(5, gitBranch);

            stmt.execute();
        }
    }

    /**
     * Function for deleting a ticket with a given ticket id
     * 
     * @param ticketId the id of the ticket to delete
     * @throws SQLException
     */
    public void dropTicket(int ticketId) throws SQLException {
        String call = "call task_management.deleteTicket(?)";
        try (CallableStatement stmt = this.conn.prepareCall(call)) {
            stmt.setInt(1, ticketId);
            stmt.execute();
        }
    }

    // sprint management functions
    // ---------------------------

    /**
     * Creates a sprint
     * 
     * @param teamId     Team id of the desired team of the sprint
     * @param sprintName Name of the sprint
     * @param duration   Duration in days
     * @throws SQLException
     */
    public void createSprint(int teamId, String sprintName, int duration) throws SQLException {
        String call = "call task_management.createSprint(?, ?, ?)";
        try (CallableStatement statement = conn.prepareCall(call)) {
            statement.setInt(1, teamId);
            statement.setString(2, sprintName);
            statement.setInt(3, duration);
            statement.execute();
        }
    }

    /**
     * Starts a sprint
     * 
     * @param sprintId Sprint to start
     * @throws SQLException
     */
    public void startSprint(int sprintId) throws SQLException {
        String call = "call task_management.startSprint(?)";
        try (CallableStatement statement = conn.prepareCall(call)) {
            statement.setInt(1, sprintId);
            statement.execute();
        }
    }

    /**
     * Completes a sprint and moves all uncompelted tasks to next sprint of the team
     * 
     * @param sprintId Sprint to complete
     * @throws SQLException
     */
    public void completeSprintNext(int sprintId) throws SQLException {
        String call = "call task_management.completeSprintNext(?)";
        try (CallableStatement statement = conn.prepareCall(call)) {
            statement.setInt(1, sprintId);
            statement.execute();
        }
    }

    /**
     * Completes a sprint and moves all uncompelted tasks to sprintless
     * 
     * @param sprintId Sprint to complete
     * @throws SQLException
     */
    public void completeSprintNull(int sprintId) throws SQLException {
        String call = "call task_management.completeSprintNull(?)";
        try (CallableStatement statement = conn.prepareCall(call)) {
            statement.setInt(1, sprintId);
            statement.execute();
        }
    }

    /**
     * Deletes a sprint and moves all of its tickets to the backlog
     * 
     * @param sprintId Sprint to be deleted
     * @throws SQLException
     */
    public void dropSprint(int sprintId) throws SQLException {
        String call = "call task_management.deleteSprint(?)";
        try (CallableStatement statement = conn.prepareCall(call)) {
            statement.setInt(1, sprintId);
            statement.execute();
        }
    }

    // ticket sprint function
    // ----------------------

    /**
     * Adds a ticket to a sprint
     * 
     * @param sprintId Sprint to add ticket to
     * @param ticketId Ticket to add to a sprint
     * @throws SQLException
     */
    public void addTicketToSprint(int sprintId, int ticketId) throws SQLException {
        String call = "call task_management.addTicketToSprint(?, ?)";
        try (CallableStatement statement = conn.prepareCall(call)) {
            statement.setInt(1, sprintId);
            statement.setInt(2, ticketId);
            statement.execute();
        }
    }
}
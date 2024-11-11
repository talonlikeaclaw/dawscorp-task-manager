package taskmanagement;

import java.sql.*;
import java.util.Properties;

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
}

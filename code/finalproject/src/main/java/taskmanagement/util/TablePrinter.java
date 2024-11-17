package taskmanagement.util;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;

import taskmanagement.SQLManager;

/**
 * Prints tables
 */
public class TablePrinter {
    private static final int WAIT_TIME = 2000;
    
    /**
     * Prints a resultset into a formatted table
     * Cannot be repeated with same resultset
     * 
     * @param res Resultset to turn into a table
     * @throws SQLException
     */
    private static void printResultSet(ResultSet res) throws SQLException {
        ResultSetMetaData resData = res.getMetaData();

        ArrayList<String[]> table = new ArrayList<String[]>();

        // column names
        String[] row = new String[resData.getColumnCount()];
        for (int i = 1; i <= resData.getColumnCount(); i++) {
            row[i - 1] = resData.getColumnName(i);
        }
        table.add(row);

        // for each row of data
        while (res.next()) {
            row = new String[resData.getColumnCount()];
            // for each column
            for (int i = 1; i <= resData.getColumnCount(); i++) {
                row[i - 1] = res.getString(resData.getColumnName(i));
            }
            table.add(row);
        }

        // max width for each column
        int[] maxWidths = new int[resData.getColumnCount()];
        for (int i = 0; i < resData.getColumnCount(); i++) {
            for (String[] line : table) {
                for (int j = 0; j < line.length; j++) {
                    if (line[i] != null)
                        maxWidths[i] = Math.max(line[i].length(), maxWidths[i]);
                }
            }
        }

        // print the table using printf
        for (String[] line : table) {
            System.out.print("| ");
            for (int i = 0; i < resData.getColumnCount(); i++) {
                System.out.printf("%-" + (maxWidths[i] + 1) + "s", line[i]);
                System.out.print("| ");
            }
            System.out.print("\n");
        }
    }

    /**
     * Method for printing tickets by sprint id
     * 
     * @param manager   the SQLManager object to pass functions
     * @param sprint_id the sprint id of the tickets associated
     */
    public static void printTicketsBySprint(SQLManager manager, int sprintId) {
        PrettyUtils.wipe();
        try (ResultSet tickets = manager.getTicketsBySprint(sprintId)) {
            if (!tickets.isBeforeFirst()) {
                PrettyUtils.printRed("\nNo tickets found for sprint ID: " + sprintId);
                PrettyUtils.messageDelay(WAIT_TIME * 2);
                return;
            }
            PrettyUtils.printGreen("\nTickets for sprint ID: " + sprintId + "\n");
            printResultSet(tickets);
        } catch (SQLException e) {
            PrettyUtils.printRed("\nError loading tickets for sprint ID: " + sprintId);
            PrettyUtils.printRed(e.getMessage());
            PrettyUtils.messageDelay(WAIT_TIME * 2);
        }
    }

    /**
     * Prints tickets that are not assigned to any sprint.
     *
     * @param manager the SQLManager object to fetch tickets
     */
    public static void printTicketsNoSprint(SQLManager manager) {
        PrettyUtils.wipe();
        try (ResultSet tickets = manager.getTicketsWithoutSprint()) {
            if (!tickets.isBeforeFirst()) {
                PrettyUtils.printRed("\nNo tickets found without a sprint ID.");
                PrettyUtils.messageDelay(WAIT_TIME);
                return;
            }
            PrettyUtils.printGreen("\nTickets without sprint ID:\n");
            printResultSet(tickets);
        } catch (SQLException e) {
            PrettyUtils.printRed("\nError loading tickets without sprint ID.");
            PrettyUtils.printRed(e.getMessage());
            PrettyUtils.messageDelay(WAIT_TIME * 2);
        }
    }

    /**
     * Prints tickets by status
     * 
     * @param manager The SQLManager object to pass functions
     * @param statusId Status id
     */
    public static void printTicketByStatus(SQLManager manager, int statusId) {
        PrettyUtils.wipe();
        try (ResultSet tickets = manager.getTicketByStatus(statusId)) {
            if (!tickets.isBeforeFirst()) {
                PrettyUtils.printRed("\nNo tickets found for that status!");
                PrettyUtils.messageDelay(WAIT_TIME * 2);
                return;
            }
            PrettyUtils.printGreen("\nTickets by status:\n");
            printResultSet(tickets);
        } catch (SQLException e) {
            PrettyUtils.printRed("\nError loading tickets by status:");
            PrettyUtils.printRed(e.getMessage());
            PrettyUtils.messageDelay(WAIT_TIME * 2);
        }
    }

    /**
     * Prints User table
     * 
     * @param manager SQLManager object
     */
    public static void printUsers(SQLManager manager) {
        try {
            ResultSet users = manager.getUsers();
            System.out.println("\nUsers:\n");
            printResultSet(users);
        } catch (SQLException e) {
            PrettyUtils.printRed("User table failed to load!");
            PrettyUtils.printRed(e.getMessage());
        }
    }

    /**
     * Prints Tickets table
     * 
     * @param manager SQLManager object
     */
    public static void printTickets(SQLManager manager) {
        try {
            ResultSet tickets = manager.getTickets();
            System.out.println("\nTickets:\n");
            printResultSet(tickets);
        } catch (SQLException e) {
            PrettyUtils.printRed("Tickets table failed to load!");
            PrettyUtils.printRed(e.getMessage());
        }
    }

    /**
     * Prints Sprints table
     * 
     * @param manager SQLManager object
     */
    public static void printSprints(SQLManager manager) {
        try {
            ResultSet sprints = manager.getSprints();
            System.out.println("\nSprints:\n");
            printResultSet(sprints);
        } catch (SQLException e) {
            PrettyUtils.printRed("Sprints table failed to load!");
            PrettyUtils.printRed(e.getMessage());
        }
    }

    /**
     * Prints Teams table
     * 
     * @param manager SQLManager object
     */
    public static void printTeams(SQLManager manager) {
        try {
            ResultSet teams = manager.getTeams();
            System.out.println("\nTeams:\n");
            printResultSet(teams);
        } catch (SQLException e) {
            PrettyUtils.printRed("Teams table failed to load!");
            PrettyUtils.printRed(e.getMessage());
        }
    }

}

package taskmanagement;

import java.util.InputMismatchException;
import java.sql.*;
import java.util.Properties;
import java.util.Scanner;
import java.io.Console;

import java.util.ArrayList;

public class App {
    private static Scanner reader;
    private static String currentUsername; // to be assigned as the current user

    public static void main(String[] args) {
        // TODO remove
        currentUsername = "eng";

        reader = new Scanner(System.in);
        Properties props = new Properties();
        // props.setProperty("user", "postgres");
        // props.setProperty("password", "cs420");
        Scanner reader = new Scanner(System.in);
        System.out.println("Enter user: ");
        props.setProperty("user", reader.next());

        Console console = System.console();
        System.out.println("\nEnter password: ");
        String password = new String(console.readPassword());
        props.setProperty("password", password);
        try {
            SQLManager manager = new SQLManager(props);
            // uncomment this and run once to send hash and salt to database for your
            // previously enter password
            // do a select * from users to see the generate hash and salt
            // add hash and salt to your slot on the insert statement for users on
            // DataInsert.sql
            // Manually remove `0x` prefix from hash, and remove each `-` from the salt for
            // storage.

            // manager.registerUser("user", "name", "pronoun", "git", "email", password, 4);
            boolean isAdmin = login(manager);
            if (isAdmin) {
                // admin view
                // user registration
                viewTasks(manager);
            } else {
                viewTasks(manager);
            }
            logout(manager);
            manager.close();
        } catch (SQLException e) {
            System.out.println(e.toString());
        } finally {
            reader.close();
        }
    }

    /**
     * Function for login into task maangement system
     * Loops until user is authenticated.
     * Checks if user is admin or note.
     * 
     * @param manager the SQL Manager object
     * @return boolean - true if admin, flase otherwise
     * @throws SQLException
     */
    private static boolean login(SQLManager manager) throws SQLException {
        int attempts = 0;
        Console console = System.console();
        boolean isAuthenticated = false;
        boolean isAdmin = false;

        while (!isAuthenticated) {
            wipe();
            System.out.println("***********************************************");
            System.out.println(" Welcome to Dawscorp's Task Management System! ");
            System.out.println("***********************************************\n");

            if (attempts > 0) {
                System.out.println("Invalid username or password! Please try again.\n");
            }

            System.out.println("Enter username:");
            currentUsername = reader.next();
            System.out.println("\nEnter password:");
            String password = new String(console.readPassword());
            isAuthenticated = manager.login(currentUsername, password);
            isAdmin = manager.authenticateAdmin(currentUsername, password);

            if (!isAuthenticated) {
                attempts++;
            }
        }

        wipe();
        if (isAdmin) {
            System.out.println("Authenticated as admin.");
            System.out.println("Login successful! Welcome " + currentUsername + "!\n");
        } else {
            System.out.println("\nLogin successful! Welcome " + currentUsername + "!\n");
        }
        manager.setActive(currentUsername);

        // pause for 2.5 seconds to show successful login
        try {
            Thread.sleep(2500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return isAdmin;
    }

    private static void logout(SQLManager manager) throws SQLException {
        manager.setInactive(currentUsername);
    }

    /**
     * Page for viewing tasks
     * 
     * @param manager SQLManager object being passed around to get results
     * @throws SQLException
     */
    private static void viewTasks(SQLManager manager) throws SQLException {
        boolean inPage = true;
        while (inPage) {
            wipe();
            ResultSet res = manager.getTickets();
            System.out.println("Tikets:\n");
            printResultSet(res);
            switch (prompt("1: Go back\n2: Edit tickets", 2)) {
                case 1:
                    inPage = false;
                    break;
                case 2:
                    editTasks(manager);
                    break;
            }
        }
    }

    private static void editTasks(SQLManager manager) throws SQLException {
        boolean inPage = true;
        while (inPage) {
            wipe();
            ResultSet res = manager.getTickets();
            System.out.println("Edit Tikets:\n");
            printResultSet(res);
            switch (prompt(
                    "1: Finish editing\n2: Add ticket\n3: Modify ticket status\n4: Modify ticket fields\n5: Delete ticket\n6: Add ticket to sprint",
                    2)) {
                case 1:
                    inPage = false;
                    break;
                case 2:
                    System.out.println("\nCreate Ticket:");
                    try {
                        addTicket(manager);
                        System.out.println("\nTicket successfully added!\n");
                    } catch (SQLException e) {
                        System.err.println("\nTicket not added!\n");
                        System.err.println(e.getMessage());
                    }
                    System.out.println("\nEnter to continue:");
                    reader.nextLine();
                    reader.nextLine();
                    break;
            }
        }
    }

    private static void addTicket(SQLManager manager) throws SQLException {
        // TODO check for nulls
        // assignee
        System.out.println("\nEnter assignee username: ");
        String assignee_in = reader.next();
        // label
        System.out.println("\nEnter label priority: ");
        String label_in = promptLabel();
        // title
        System.out.println("\nEnter title: ");
        String title_in = reader.nextLine();
        reader.nextLine();
        // description
        System.out.println("\nEnter description: ");
        String description_in = reader.nextLine();
        // type
        System.out.println("\nEnter type: ");
        int type_in = promptType();
        // team
        System.out.println("\nEnter team id: ");
        int team_in = promptInt(); // enter valid id function
        // status
        System.out.println("\nEnter status: ");
        int status_in = promptStatus();
        // sprint
        System.out.println("\nEnter sprint id: ");
        int sprint_in = promptInt(); // enter valid id function
        // branch
        System.out.println("\nEnter git branch: ");
        String branch_in = reader.next();

        manager.createTicket(currentUsername, assignee_in, label_in, title_in, description_in, type_in, team_in,
                status_in, sprint_in, branch_in);

    }

    /**
     * Ensures user response is a valid option
     * 
     * @param question  The question to be asked
     * @param optionCap The amount of options
     * @return Int representing option. To be handled
     */
    private static int prompt(String question, int optionCap) {
        int value = 0;
        boolean invalidValue = true;
        System.out.println("\n" + question);
        while (invalidValue) {
            try {
                int pendingValue = reader.nextInt();
                if (pendingValue >= 1 && pendingValue <= optionCap) {
                    value = pendingValue;
                    invalidValue = false;
                } else {
                    System.out.println("Invalid Input!");
                }
            } catch (InputMismatchException e) {
                System.out.println("Illegal Input!");
                reader.next();
            }
        }
        return value;
    }

    /**
     * Gets an int and only an int from the user
     * 
     * @return Int
     */
    private static int promptInt() {
        int value = 0;
        boolean invalidValue = true;
        while (invalidValue) {
            try {
                value = reader.nextInt();
                invalidValue = false;
            } catch (InputMismatchException e) {
                System.out.println("Illegal Input!");
                reader.next();
            }
        }
        return value;
    }

    /**
     * Promps the user to enter a priority
     * 
     * @return The priority string
     */
    private static String promptLabel() {
        switch (prompt("1: Low\n2: Medium\n3: High", 3)) {
            case 1:
                return "Low priority";
            case 2:
                return "Medium priority";
            case 3:
                return "High priority";
        }
        return null;
    }

    /**
     * Promps the user to enter a type
     * 
     * @return The type ID
     */
    private static int promptType() {
        return (prompt("1: Task\n2: Bug\n3: Story\n4: Epic", 4));
    }

    /**
     * Promps the user to enter a status
     * 
     * @return The status ID
     */
    private static int promptStatus() {
        return (prompt("1: To-do\n2: In Progress\n3: Completed", 3));
    }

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
     * Wipes the console screen
     */
    private static void wipe() {
        System.out.print("\033[H\033[2J");
    }
}

package taskmanagement;

import java.util.InputMismatchException;
import java.sql.*;
import java.util.Properties;
import java.util.Scanner;
import java.io.Console;

import java.util.ArrayList;

/**
 * Hello world!
 *
 */
public class App {
    public static void main(String[] args) {
        // System.out.println( "Hello World!" );
        // prompt("What is your favorite color?\n1: blue\n2: red\n", 2);

        Properties props = new Properties();
        // props.setProperty("user", "postgres");
        // props.setProperty("password", "cs420");
        Scanner reader = new Scanner(System.in);
        System.out.println("Enter user: ");
        props.setProperty("user", reader.next());

        Console console = System.console();
        System.out.println("Enter password: ");
        String password = new String(console.readPassword());
        props.setProperty("password", password);

        try {
            SQLManager manager = new SQLManager(props);
            taskView(manager);
            manager.close();
        } catch (SQLException e) {
            System.out.println(e.toString());
        } finally {
            reader.close();
        }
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
        wipe();
        System.err.println(question);
        Scanner reader = new Scanner(System.in);
        while (invalidValue) {
            try {
                int pendingValue = reader.nextInt();
                if (pendingValue >= 1 && pendingValue <= optionCap) {
                    invalidValue = false;
                } else {
                    wipe();
                    System.out.println("Invalid Input!\n\n" + question);
                }
            } catch (InputMismatchException e) {
                wipe();
                System.out.println("Invalid Input!\n\n" + question);
                reader.next();
            }
        }
        reader.close();
        return value;
    }

    private static void loginScreen(SQLManager manager) throws SQLException {
        boolean isAuthenticated = false;
        Scanner reader = new Scanner(System.in);
        Console console = System.console();
        while (!isAuthenticated) {
            wipe();
            System.out.println("Welcome to Dawscorp's Task Management System!");
            System.out.println("Enter username:");
            String username = reader.next();
            System.out.println("Enter password:");
            String password = new String(console.readPassword());
            isAuthenticated = manager.login(username, password); 
            if (!isAuthenticated) {
                System.out.println("Invalid username or password!");
                System.out.println("Please try again.");
            }
        } 
        reader.close();
    }

    private static void taskView(SQLManager manager) throws SQLException {
        wipe();
        ResultSet res = manager.getTickets();
        System.err.println("Tikets:\n");
        printResultSet(res);
    }

    /**
     * Prints a resultset into a formatted table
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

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
    public static void main( String[] args )
    {
        reader = new Scanner(System.in);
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
            viewTasks(manager);
            
            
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
     * @param question The question to be asked
     * @param optionCap The amount of options
     * @return Int representing option. To be handled
     */
    private static int prompt(String question, int optionCap) {
        question = "Enter value:\n" + question;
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
            } catch(InputMismatchException e) {
                System.out.println("Illegal Input!");
                reader.next();
            }
        }
        return value;
    }

    /**
     * Page for viewing tasks
     * 
     * @param manager SQLManager object being passed around to get results
     * @throws SQLException
     */
    private static void viewTasks(SQLManager manager) throws SQLException {
        wipe();
        ResultSet res = manager.getTickets();
        System.out.println("Tikets:\n");
        printResultSet(res);
        boolean inView = true;
        while(inView) {
            switch(prompt("1: Go back\n2: Edit tickets", 2)) {
                case 1:
                    inView = false;
                    break;
                case 2:
                    // editTasks(manager);
                    break;
            }
        }
    }

    private static void editTasks(SQLManager manager) throws SQLException {
        wipe();
        ResultSet res = manager.getTickets();
        System.out.println("Edit Tikets:\n");
        printResultSet(res);
        boolean inView = true;
        while(inView) {
            switch(prompt("1: Finish editing\n2: Add ticket\n3: Modify ticket status\n4: Modify ticket fields\n5: Delete ticket\n6: Add ticket to sprint", 2)) {
                case 1:
                    inView = false;
                    break;
                case 2:
                    System.out.println("Create Ticket:\n");
                    boolean editing = true;
                    while(editing) {
                        
                    }
                    break;
            }
        }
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
        while(res.next()) {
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
                    if (line[i] != null) maxWidths[i] = Math.max(line[i].length(), maxWidths[i]);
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

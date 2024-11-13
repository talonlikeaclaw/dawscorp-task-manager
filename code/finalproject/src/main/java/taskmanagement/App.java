package taskmanagement;

import java.util.InputMismatchException;
import java.sql.*;
import java.util.Properties;
import java.util.Scanner;
import java.io.Console;

/**
 * Hello world!
 *
 */
public class App 
{
    public static void main( String[] args )
    {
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
        char[] pass = console.readPassword();
        String password = new String(pass);
        props.setProperty("password", password);
        reader.close();

        try {
            SQLManager manager = new SQLManager(props);
            System.out.println(taskView(manager));

        } catch (SQLException e) {
            System.out.println(e.toString());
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
        int value = 0;
        boolean invalidValue = true;
        System.err.println("\033[H\033[2J" + question);
        Scanner reader = new Scanner(System.in);
        while (invalidValue) {
            try {
                int pendingValue = reader.nextInt();
                if (pendingValue >= 1 && pendingValue <= optionCap) {
                    invalidValue = false;
                } else {
                    System.out.println("\033[H\033[2JInvalid Input!\n\n" + question);
                }
            } catch(InputMismatchException e) {
                System.out.println("\033[H\033[2JInvalid Input!\n\n" + question);
                reader.next();
            }
        }
        reader.close();
        return value;
    }

    private static String taskView(SQLManager manager) throws SQLException {
        ResultSet res = manager.getTickets();
        
        String table = "";
        while (res.next()) {
            table += res.getString(1);
        }
        return table;
    }
}

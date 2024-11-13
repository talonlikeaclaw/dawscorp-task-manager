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
        String password = new String(console.readPassword());
        props.setProperty("password", password);
        
        try {
            SQLManager manager = new SQLManager(props);
            System.out.println(taskView(manager));
            
            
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
        
    }

    private static String printResultSet(ResultSet res) throws SQLException {
        ResultSetMetaData resData = res.getMetaData();

        String[][] table = new String[resData.getColumnCount()][getResultSize(res) + 1];
        // column names
        for (int i = 0; i < resData.getColumnCount(); i++) {
            table[0][i] = resData.getColumnName(i);
        }
        
    }

    private static int getResultSize(ResultSet res) throws SQLException {
        int size = 0;
        while (res.next()) {
            size++;
        }
        res.beforeFirst();
        return size;
    }
}

/*
 * Project Name: Dawscorp Task Management System
 * Authors: Alessandro Chiby - 2343171
 *          Talon Dunbar - 2131651
 * Course: Database II
 * Date: 11-18-2024
 */

package taskmanagement.util;

/**
 *  Misc. printing and prettifying static methods
 */
public class PrettyUtils {
    private static final int WAIT_TIME = 1000;
    
    /**
     * Wipes the console screen
     */
    public static void wipe() {
        System.out.print("\033[H\033[2J");
    }

    /**
     * Prints message in color
     * 
     * @param color   Color of message
     * @param message Message to be printed
     */
    private static void printColor(String color, String message) {
        final String ANSI_RESET = "\u001B[0m";

        System.out.println(color + message + ANSI_RESET);
    }

    /**
     * Prints in red
     * 
     * @param message String message to be printed in red
     */
    public static void printRed(String message) {
        final String ANSI_RED = "\u001B[31m";
        printColor(ANSI_RED, message);
    }

    /**
     * Prints in greem
     * 
     * @param message String message to be printed in red
     */
    public static void printGreen(String message) {
        final String ANSI_GREEN = "\u001B[32m";
        printColor(ANSI_GREEN, message);
    }

    /**
     * Lets confirmation messages hang before next screen wipe
     * 
     * @param factor Ratio of the WAIT_TIME to be slept
     */
    public static void messageDelay(int factor) {
        try {
            Thread.sleep(WAIT_TIME * factor);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Prints in red the first line of an exception
     * This line is the message thrown in SQLException throws
     * 
     * @param e Exception, usually SQLException
     */
    public static void printError(Exception e) {
        printRed(e.getMessage().split("\n")[0]);
    }

}

package taskmanagement.util;

/**
 *  Misc. printing and prettifying static methods
 */
public class PrettyUtils {
    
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
     * @param milliseconds the amount of milliseconds to hang for
     */
    public static void messageDelay(int milliseconds) {
        try {
            Thread.sleep(milliseconds);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

}

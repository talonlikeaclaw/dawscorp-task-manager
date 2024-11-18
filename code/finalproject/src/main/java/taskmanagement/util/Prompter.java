/*
 * Project Name: Dawscorp Task Management System
 * Authors: Alessandro Chiby - 2343171
 *          Talon Dunbar - 2131651
 * Course: Database II
 * Date: 11-18-2024
 */

package taskmanagement.util;

import java.io.Console;
import java.util.Scanner;

import java.util.regex.Pattern;

/**
 * Prompts user for different inputs
 */
public class Prompter {
    private Scanner reader;

    public Prompter() {
        this.reader = new Scanner(System.in);
    }

    /**
     * Closes the reader
     * To be used at end of program
     */
    public void close() {
        this.reader.close();
    }

    /**
     * General prompt to get user input
     * 
     * @return String of user input
     */
    private String prompt() {
        System.out.print("> ");
        return reader.nextLine();
    }

    /**
     * Ensures user response is a valid option
     * 
     * @param question  The question to be asked
     * @param optionCap The amount of options
     * @param allowZero if true, 0 is accepted as a valid input
     * @return Int representing option. To be handled
     */
    public int promptOption(String question, int optionCap, boolean allowZero) {
        int value = -1;
        boolean invalidValue = true;

        if (!question.equals("")) {
            System.out.println("\n" + question);
        }

        while (invalidValue) {
            String input = prompt();
            try {
                if (!input.equals("")) {
                    int pendingValue = Integer.parseInt(input);
                    // allow valid options within range or any positive integer if optionCap = 0
                    if ((optionCap > 0 && pendingValue >= 1 && pendingValue <= optionCap) ||
                            (optionCap == 0 && pendingValue > 0) ||
                            (allowZero && pendingValue == 0)) {
                        value = pendingValue;
                        invalidValue = false;
                    } else {
                        PrettyUtils.printRed("Invalid Input! Please choose a valid option.");
                    }
                }

            } catch (NumberFormatException e) {
                PrettyUtils.printRed("Illegal Input!");
            }
        }
        return value;
    }

    /**
     * Gets the user's input, null if empty
     * 
     * @return User input
     */
    public String promptString() {
        String input = prompt();
        if (removeSpace(input) == null) {
            return null;
        }
        return input;
    }

    /**
     * Helper method to see if strings are entirely constructed of spaces and if so, return null
     * 
     * @return
     */
    private static String removeSpace(String input) {
        if (input.replaceAll("\\s", "").equals("")) {
            return null;
        } else {
            return input;
        }
    }

    /**
     * Helper method to see if a string contains spaces
     * 
     * @param input String to check
     * @return True if contains, false otherwise
     */
    private static boolean containsSpaces(String input) {
        for (char character : input.toCharArray()) {
            if (character == ' ') {
                return true;
            }
        }
        return false;
    }

    /**
     * Prompts the user to input a no space input
     * 
     * @return String input
     */
    public String promptStringSpace() {
        boolean invalid = true;
        String input = null;
        while (invalid) {
            input = promptString();
            // cannot include a space
            if (input != null) {
                invalid = containsSpaces(input);
            } else {
                invalid = false;
            }
            if (invalid) {
                PrettyUtils.printRed("Field cannot contain spaces!");
            }
        }
        return input;
    }

    /**
     * Prompts the user to enter a string that cannot be null
     * 
     * @return User input
     */
    public String promptNonNull() {
        boolean invalid = true;
        String input = null;
        while (invalid) {
            input = promptString();
            // cannot be null or keyword NULL0 (used in database to signify ignore) or cancel
            if (input != null && !input.equals("NULL0") && !input.equals("cancel")) {
                invalid = false;
            } else {
                PrettyUtils.printRed("Field cannot be null or keyword!");
            }
        }
        return input;
    }

    /**
     * Prompts the user to input a non null, no space input
     * 
     * @return String input
     */
    public String promptNonNullSpace() {
        boolean invalid = true;
        String input = null;
        while (invalid) {
            input = promptNonNull();
            // cannot include a space
            invalid = containsSpaces(input);
            if (invalid) {
                PrettyUtils.printRed("Field cannot contain spaces!");
            }
        }
        return input;
    }

    /**
     * Method to retrieve valid full name from user
     * 
     * @return Valid email String
     */
    public String promptFullName() {
        boolean invalid = true;
        String input = null;
        while (invalid) {
            input = promptNonNull();
            // compare against email regex
            final String fullnameRegEx = "^[A-Z][a-z]+ [A-Z][a-z]+( [A-Z][a-z]+)*$"; // Xxx Xxxxx Xxx ...
            if (matchRegEx(input, fullnameRegEx)) {
                invalid = false;
            } else {
                PrettyUtils.printRed("Invalid fullname! (must be properly capitalized)");
            }
        }
        return input;
    }

    /**
     * Method to retrieve valid email from user
     * 
     * @return Valid email String
     */
    public String promptEmail() {
        boolean invalid = true;
        String input = null;
        while (invalid) {
            input = promptNonNullSpace();
            // compare against email regex
            final String emailRegEx = "^[a-zA-Z0-9_.+-]+@dawscorp.qc.ca$"; // has to end in @dawscorp.qc.ca
            if (matchRegEx(input, emailRegEx)) {
                invalid = false;
            } else {
                PrettyUtils.printRed("Invalid email! (must end with '@dawscorp.qc.ca')");
            }
        }
        return input;
    }

    /**
     * Method to retrieve valid gitlab username from user
     * 
     * @return Valid email String
     */
    public String promptGitlabUser() {
        boolean invalid = true;
        String input = null;
        while (invalid) {
            input = promptStringSpace();
            // compare against gitlab regex
            final String gitUserRegEx = "^@[a-zA-Z0-9_.+-]{2,}$"; // has to start with @
            if (input == null) {
                invalid = false;
            // else if for same outcome to avoid using matchRegEx with a null string
            } else if (matchRegEx(input, gitUserRegEx)) {
                invalid = false;
            } else {
                PrettyUtils.printRed("Invalid gitlab username! (must start with '@')");
            }
        }
        return input;
    }

    /**
     * Compares a string to a regex and sees if they match
     * 
     * @param input Imput to be checked
     * @param regex Regex rule to be used
     * @return True if matches, false otherwise
     */
    private boolean matchRegEx(String input, String regex) {
        Pattern pattern = Pattern.compile(regex);
        if (pattern.matcher(input).matches()) {
            return true;
        }
        return false;
    }

    /**
     * Same as promptNonNull but allows for cancel
     * 
     * @return User input
     */
    public String promptCancellable() {
        boolean invalid = true;
        String input = null;
        while (invalid) {
            input = promptString();
            // cannot be null or keyword NULL0 (used in database to signify ignore)
            if (input != null && !input.equals("NULL0")) {
                invalid = false;
            } else {
                PrettyUtils.printRed("Field cannot be null!");
            }
        }
        return input;
    }

    /**
     * Prompts the user for a password (hidden)
     * 
     * @return Password string
     */
    public String promptPassword() {
        Console console = System.console();
        String password = null;

        boolean invalid = true;
        while (invalid) {
            System.out.print("> ");
            password = new String(console.readPassword());

            // password requirements here

            // length > 3 and no spaces
            if (password.length() >= 3 && !containsSpaces(password)) {
                invalid = false;
            } else {
                PrettyUtils.printRed("Password must be atleast 3 characters and cannot contain any spaces!");
            }
        }
        return password;
    }


    /**
     * Gets a yes or answer from the user
     * 
     * @return Boolean of user's answer. Yes: true, No: false
     */
    public boolean promptYesNo() {
        return (promptOption("1: Yes.\n2: No.", 2, false) == 1);
    }

    /**
     * Gets an int and only an int from the user
     * 
     * @return Int
     */
    public int promptInt() {
        return promptOption("", 0, false);
    }

    /**
     * Promps the user to enter a priority
     * 
     * @return The priority string
     */
    public String promptLabel() {
        switch (promptOption("1: Low\n2: Medium\n3: High", 3, false)) {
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
    public int promptType() {
        return (promptOption("1: Task\n2: Bug\n3: Story\n4: Epic", 4, false));
    }

    /**
     * Promps the user to enter a status
     * 
     * @return The status ID
     */
    public int promptStatus() {
        return (promptOption("1: To-do\n2: In Progress\n3: Completed", 3, false));
    }

    /**
     * Makes the user press Enter to continue
     */
    public void promptEnter() {
        System.out.println("\nPress ENTER to continue:");
        reader.nextLine();
    }

    
}

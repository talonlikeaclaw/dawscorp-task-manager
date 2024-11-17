package taskmanagement;

import taskmanagement.util.*;

import java.sql.*;
import java.util.Properties;
import java.util.Scanner;

import java.io.Console;

import java.util.ArrayList;

public class App {
    private static Scanner reader;
    private static String currentUsername;
    private static final int WAIT_TIME = 2000;

    public static void main(String[] args) {
        reader = new Scanner(System.in);
        Properties props = new Properties();

        // admin login

        // user
        Scanner reader = new Scanner(System.in);

        PrettyUtils.wipe();
        System.out.println("Database Connection [admin credentials needed!]\n");

        System.out.println("Enter postgres username: ");
        props.setProperty("user", promptNonNull());

        // password
        System.out.println("\nEnter postgres password: ");
        String password = promptPassword();
        props.setProperty("password", password);
        try {
            SQLManager manager = new SQLManager(props);
            // user login
            loginView(manager);

            manager.close();
        } catch (SQLException e) {
            System.out.println(e.toString());
        } finally {
            reader.close();
        }
    }

    /**
     * Screen for logging in and logging out
     * 
     * @param manager SQLManager object
     * @throws SQLException
     */
    private static void loginView(SQLManager manager) throws SQLException {
        boolean inPage = true;
        while (inPage) {
            boolean isAdmin = login(manager);

            if (isAdmin) {
                adminView(manager);
            } else {
                userView(manager);
            }
            logout(manager);

            // once view is over (logout option)
            PrettyUtils.wipe();
            System.out.println("Enter action:");
            switch (promptOption("1: Login.\n2: Exit.\n", 2)) {
                case 1:
                    break;
                case 2:
                    inPage = false;
                    break;
            }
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
        boolean isAuthenticated = false;
        boolean isAdmin = false;

        while (!isAuthenticated) {
            PrettyUtils.wipe();
            System.out.println("***********************************************");
            System.out.println(" Welcome to Dawscorp's Task Management System! ");
            System.out.println("***********************************************\n");

            if (attempts > 0) {
                PrettyUtils.printRed("Invalid username or password! Please try again. (attempts: " + attempts + ")\n");
            }

            System.out.println("Enter username:");
            currentUsername = promptNonNull();
            System.out.println("\nEnter password:");
            String password = promptPassword();
            isAuthenticated = manager.login(currentUsername, password);
            isAdmin = manager.authenticateAdmin(currentUsername, password);

            if (!isAuthenticated) {
                attempts++;
            }
        }

        PrettyUtils.wipe();
        if (isAdmin) {
            System.out.println("Authenticated as admin.\n");
        }
        PrettyUtils.printGreen("Login successful! Welcome " + currentUsername + "!\n");
        manager.setActive(currentUsername);

        PrettyUtils.messageDelay(WAIT_TIME);
        return isAdmin;
    }

    /**
     * Function for logging out (setting active to false)
     * 
     * @param manager SQLManager object being passed to set active status
     * @throws SQLException
     */
    private static void logout(SQLManager manager) throws SQLException {
        manager.setInactive(currentUsername);
        System.out.println("\nLogging out from Dawscorp's Task Management system.");
        System.out.println("See you next time " + currentUsername + "!");
        PrettyUtils.messageDelay(WAIT_TIME);
    }

    /**
     * Function for admins to register new users in database users table
     * 
     * @param manager SQLManager object to user database functions
     * @throws SQLException
     */
    private static void registerUser(SQLManager manager) throws SQLException {
        PrettyUtils.wipe();

        System.out.println("\nStarting user registration process:");
        // username
        System.out.println("\nEnter username: ");
        String username = promptNonNull();
        // full name
        System.out.println("\nEnter full name: ");
        String fullName = promptNonNull();
        // pronouns
        System.out.println("\nEnter pronouns: ");
        String pronouns = promptString();
        // gitlab username
        System.out.println("\nEnter GitLab username: ");
        String gitlabUsername = promptString();
        // email
        System.out.println("\nEnter company email: ");
        String email = promptNonNull();
        // password
        System.out.println("\nEnter password: ");
        String password = promptPassword();
        System.out.println("Confirm password: ");
        String confirmPassword = promptPassword();

        if (!password.equals(confirmPassword)) {
            PrettyUtils.printRed("\nPasswords do not match. Registration cancelled.\n");
            return;
        }
        // teamm id
        printTeams(manager);
        System.out.println("Enter team ID: ");
        int teamId = promptInt();

        PrettyUtils.wipe();
        // confirmation
        System.out.println("\nPlease confirm the following details:");
        System.out.println("Username: " + username);
        System.out.println("Full Name: " + fullName);
        System.out.println("Pronouns: " + pronouns);
        System.out.println("GitLab Username: " + gitlabUsername);
        System.out.println("Email: " + email);
        System.out.println("Team ID: " + teamId);

        System.out.println("\nAre these details correct?");
        if (promptYesNo()) {
            manager.registerUser(username, fullName, pronouns, gitlabUsername, email, password, teamId);
            PrettyUtils.printGreen("\nUser registered successfully!");
            PrettyUtils.messageDelay(WAIT_TIME);
        } else {
            PrettyUtils.printRed("\nRegistration cancelled.");
            PrettyUtils.messageDelay(WAIT_TIME);
        }
    }

    /**
     * Function for updating password.
     * 
     * @param manager the SQLManger object the facilicates the database connection
     * @throws SQLException
     */
    private static void updatePassword(SQLManager manager) throws SQLException {
        Console console = System.console();
        System.out.println("\nEnter current password: ");
        String originalPassword = new String(console.readPassword());
        boolean isValid = manager.login(currentUsername, originalPassword);
        if (isValid) {
            System.out.println("\nEnter new password: ");
            String newPassword = new String(console.readPassword());
            System.out.println("Confirm password: ");
            String confirmPassword = new String(console.readPassword());
            if (!newPassword.equals(confirmPassword)) {
                PrettyUtils.printRed("Invalid password! Going back.");
                PrettyUtils.messageDelay(WAIT_TIME);
                return;
            }
            manager.updatePassword(currentUsername, confirmPassword);
            PrettyUtils.printGreen("Password updated succesdfully!");
            PrettyUtils.messageDelay(WAIT_TIME);
        } else {
            PrettyUtils.printRed("Password incorrect! Password update cancelled.");
            PrettyUtils.messageDelay(WAIT_TIME);
        }
    }

    /**
     * View for admin users (with extra options)
     * 
     * @param manager SQLManager object to pass to functions
     * @throws SQLException
     */
    private static void adminView(SQLManager manager) throws SQLException {
        boolean inPage = true;
        while (inPage) {
            PrettyUtils.wipe();
            System.out.println("Admin view:");
            switch (promptOption(
                    "1: View sprints.\n2: View tasks.\n3: Register new user.\n4: Update password.\n5: Logout.", 5)) {
                case 1:
                    viewSprintsView(manager);
                    break;
                case 2:
                    viewTicketsView(manager);
                    break;
                case 3:
                    try {
                        registerUser(manager);
                        PrettyUtils.messageDelay(WAIT_TIME);
                    } catch (SQLException e) {
                        PrettyUtils.printRed("\nUser not created!\n");
                        PrettyUtils.printRed(e.getMessage());
                        PrettyUtils.messageDelay(WAIT_TIME * 2);
                    }

                    break;
                case 4:
                    updatePassword(manager);
                    break;
                case 5:
                    inPage = false;
                    break;
            }
        }
    }

    /**
     * View for users without admin privledges.
     * 
     * @param manager SQLManager object to pass functions
     * @throws SQLException
     */
    private static void userView(SQLManager manager) throws SQLException {
        boolean inPage = true;
        while (inPage) {
            PrettyUtils.wipe();
            switch (promptOption("1: View sprints.\n2: View tickets.\n3: Update password.\n4: Logout.", 4)) {
                case 1:
                    viewSprintsView(manager);
                    break;
                case 2:
                    viewTicketsView(manager);
                    break;
                case 3:
                    updatePassword(manager);
                    break;
                case 4:
                    inPage = false;
                    break;
            }
        }
    }

    /**
     * Page for viewing tasks
     * 
     * @param manager SQLManager object being passed around to get results
     * @throws SQLException
     */
    private static void viewTicketsView(SQLManager manager) throws SQLException {
        boolean inPage = true;
        while (inPage) {
            PrettyUtils.wipe();
            printTickets(manager);
            switch (promptOption("1: Go back.\n2: Edit tickets.", 2)) {
                case 1:
                    inPage = false;
                    break;
                case 2:
                    editTicketsView(manager);
                    break;
            }
        }
    }

    /**
     * Edit tickets screen
     * 
     * @param manager SQLManager object
     * @throws SQLException
     */
    private static void editTicketsView(SQLManager manager) throws SQLException {
        boolean inPage = true;
        while (inPage) {
            PrettyUtils.wipe();
            System.out.println("[Edit Mode]");
            printTickets(manager);
            switch (promptOption(
                    "1: Finish editing\n2: Add ticket\n3: Start ticket\n4: Complete ticket\n5: Modify ticket fields\n6: Delete ticket\n7: Add ticket to sprint",
                    7)) {
                case 1:
                    inPage = false;
                    break;
                case 2:
                    System.out.println("\nCreate Ticket:");
                    try {
                        addTicket(manager);
                        PrettyUtils.printGreen("\nTicket added successfully!\n");
                        PrettyUtils.messageDelay(WAIT_TIME);
                    } catch (SQLException e) {
                        PrettyUtils.printRed("\nTicket not added!\n");
                        PrettyUtils.printRed(e.getMessage());
                        PrettyUtils.messageDelay(WAIT_TIME * 2);
                    }
                    break;
                case 3:
                    try {
                        System.out.println("\nEnter ticket id:");
                        manager.startTicket(promptInt());
                        PrettyUtils.printGreen("\nTicket started!\n");
                        PrettyUtils.messageDelay(WAIT_TIME);
                    } catch (SQLException e) {
                        PrettyUtils.printRed("\nInvalid ticket id\n");
                        PrettyUtils.messageDelay(WAIT_TIME * 2);
                    }
                    break;
                case 4:
                    try {
                        System.out.println("\nEnter ticket id:");
                        manager.completeTicket(promptInt());
                        PrettyUtils.printGreen("\nTicket completed!\n");
                        PrettyUtils.messageDelay(WAIT_TIME);
                    } catch (SQLException e) {
                        PrettyUtils.printRed("\nInvalid ticket id\n");
                        PrettyUtils.printRed(e.getMessage());
                        PrettyUtils.messageDelay(WAIT_TIME * 2);
                    }
                    break;
                case 5:
                    System.out.println("\nModify ticket:");
                    try {
                        modifyTicket(manager);
                        PrettyUtils.printGreen("\nTicket modified successfully!\n");
                        PrettyUtils.messageDelay(WAIT_TIME);
                    } catch (SQLException e) {
                        PrettyUtils.printRed("\nTicket not modified!\n");
                        PrettyUtils.printRed(e.getMessage());
                        PrettyUtils.messageDelay(WAIT_TIME * 2);
                    }
                    break;
                case 6:
                    System.out.println("\nDelete ticket:");
                    try {
                        deleteTicket(manager);
                        PrettyUtils.messageDelay(WAIT_TIME);
                    } catch (SQLException e) {
                        PrettyUtils.printRed("\nInvalid ticket id\n");
                        PrettyUtils.printRed(e.getMessage());
                        PrettyUtils.messageDelay(WAIT_TIME * 2);
                    }
                    break;
                case 7:
                    System.out.println("\nAdd ticket to sprint:");
                    try {
                        addTicketToSprint(manager);
                        PrettyUtils.messageDelay(WAIT_TIME);
                        PrettyUtils.printGreen("\nTicket added to sprint successfully!\n");
                    } catch (SQLException e) {
                        PrettyUtils.printRed("\nTicket could not be added!\n");
                        PrettyUtils.printRed(e.getMessage());
                        PrettyUtils.messageDelay(WAIT_TIME * 2);
                    }
                    break;
            }
        }
    }

    /**
     * View for viewing sprints
     * 
     * @param manager SQLManager object
     */
    private static void viewSprintsView(SQLManager manager) throws SQLException {
        boolean inPage = true;
        while (inPage) {
            PrettyUtils.wipe();
            printSprints(manager);
            switch (promptOption(
                    "1: Go back.\n2: Edit sprints.\n3: View tickets by sprint.\n4: View tickets without sprint.", 4)) {
                case 1:
                    inPage = false;
                    break;
                case 2:
                    editSprintsView(manager);
                    break;
                case 3:
                    viewTicketsForSprint(manager);
                    break;
                case 4:
                    viewTicketsWithoutSprint(manager);
                    break;
            }
        }
    }

    /**
     * View all tickets within a specified sprint
     * 
     * @param manager the SQLManager object to use functions
     */
    private static void viewTicketsForSprint(SQLManager manager) throws SQLException {
        boolean inPage = true;
        while (inPage) {
            System.out.println("\nEnter sprint ID:");
            int sprintId = promptInt();
            printTicketsBySprint(manager, sprintId);
            switch (promptOption("1: Go back.\n2: Edit tickets.", 2)) {
                case 1:
                    inPage = false;
                    break;
                case 2:
                    editTicketsView(manager);
                    break;
            }
        }
    }

    /**
     * Retrieves and prints all tikcets without a sprint id
     * 
     * @param manager the SQLManager object to use functions
     */
    /**
     * Retrieves and displays all tickets without a sprint ID.
     *
     * @param manager the SQLManager object to use functions
     */
    private static void viewTicketsWithoutSprint(SQLManager manager) throws SQLException {
        boolean inPage = true;
        while (inPage) {
            printTicketsNoSprint(manager);
            switch (promptOption("1: Go back.\n2: Edit tickets.", 2)) {
                case 1:
                    inPage = false;
                    break;
                case 2:
                    editTicketsView(manager);
                    break;
            }
        }
    }

    /**
     * View for editing sprints
     * 
     * @param manager SQLManager object
     */
    private static void editSprintsView(SQLManager manager) {
        boolean inPage = true;
        while (inPage) {
            PrettyUtils.wipe();
            System.out.println("[Edit Mode]");
            printSprints(manager);
            switch (promptOption(
                    "1: Finish editing.\n2: Add sprint\n3: Start sprint\n4: Complete sprint\n5: Delete sprint", 5)) {
                case 1:
                    inPage = false;
                    break;
                case 2:
                    System.out.println("\nCreate Sprint:");
                    try {
                        addSprint(manager);
                        PrettyUtils.printGreen("\nSprint added successfully!\n");
                        PrettyUtils.messageDelay(WAIT_TIME);
                    } catch (SQLException e) {
                        PrettyUtils.printRed("\nSprint not added!\n");
                        PrettyUtils.printRed(e.getMessage());
                        PrettyUtils.messageDelay(WAIT_TIME * 2);
                    }
                    break;
                case 3:
                    System.out.println("\nStart sprint:");
                    try {
                        startSprint(manager);
                        PrettyUtils.printGreen("\nSprint started!\n");
                        PrettyUtils.messageDelay(WAIT_TIME);
                    } catch (SQLException e) {
                        PrettyUtils.printRed("\nSprint could not be started\n");
                        PrettyUtils.printRed(e.getMessage());
                        PrettyUtils.messageDelay(WAIT_TIME * 2);
                    }
                    break;
                case 4:
                    System.out.println("\nComplete sprint:");
                    try {
                        completeSprint(manager);
                        PrettyUtils.printGreen("\nSprint completed!\n");
                        PrettyUtils.messageDelay(WAIT_TIME);
                    } catch (SQLException e) {
                        PrettyUtils.printRed("\nSprint could not be completed\n");
                        PrettyUtils.printRed(e.getMessage());
                        PrettyUtils.messageDelay(WAIT_TIME * 2);
                    }
                    break;
                case 5:
                    System.out.println("\nDelete sprint:");
                    try {
                        deleteSprint(manager);
                        PrettyUtils.messageDelay(WAIT_TIME);
                    } catch (SQLException e) {
                        PrettyUtils.printRed("\nSprint could not be deleted\n");
                        PrettyUtils.printRed(e.getMessage());
                        PrettyUtils.messageDelay(WAIT_TIME * 2);
                    }
                    break;

            }
        }
    }

    /**
     * Create a sprint
     * 
     * @param manager SQLManager object
     * @throws SQLException
     */
    private static void addSprint(SQLManager manager) throws SQLException {

        // name
        System.out.println("\nEnter sprint name: ");
        String name_in = promptNonNull();
        // team
        printTeams(manager);
        System.out.println("\nEnter team id: ");
        int team_in = promptInt();

        manager.createSprint(team_in, name_in);
    }

    /**
     * Start a sprint
     * Sets the start date to current date and end date to {duration} days from now
     * 
     * @param manager SQLManager object
     * @throws SQLException
     */
    private static void startSprint(SQLManager manager) throws SQLException {

        // sprint
        System.out.println("\nEnter sprint id: ");
        int sprint_in = promptInt();
        // duration
        System.out.println("\nEnter duration (in days): ");
        int duration_in = promptInt();

        manager.startSprint(
                sprint_in,
                duration_in);
    }

    /**
     * Complete a chosen sprint with 2 different options:
     * move uncompelted children to backlog or move them to the next sprint
     * 
     * @param manager SQLManager object
     * @throws SQLException
     */
    private static void completeSprint(SQLManager manager) throws SQLException {

        // sprint
        System.out.println("\nEnter sprint id: ");
        int sprint_in = promptInt();

        System.out.println("\nWhat would you like to happen to any uncompleted tickets?");
        switch (promptOption("1: Move to next sprint for this team.\n2: Move to backlog\n", 2)) {
            case 1:
                manager.completeSprintNext(sprint_in);
                break;
            case 2:
                manager.completeSprintNull(sprint_in);
                break;
        }
    }

    private static void deleteSprint(SQLManager manager) throws SQLException {

        // sprint
        System.out.println("\nEnter sprint id: ");
        int sprint_in = promptInt();

        System.out.println("\nAre you sure?");
        if (promptYesNo()) {
            manager.dropSprint(sprint_in);
            PrettyUtils.printGreen("\nSprint deleted successfully!\n");
        } else {
            System.out.println("\nBacking out.\n");
        }
    }

    /**
     * Add a chosen ticket
     * 
     * @param manager SQLManager object
     * @throws SQLException
     */
    private static void addTicket(SQLManager manager) throws SQLException {

        // assignee
        printUsers(manager);
        System.out.println("\nEnter assignee username: ");
        String assignee_in = promptNonNull();
        // label
        System.out.println("\nEnter label priority: ");
        String label_in = promptLabel();
        // title
        System.out.println("\nEnter title: ");
        String title_in = promptNonNull();
        // description
        System.out.println("\nEnter description: ");
        String description_in = promptString();
        // type
        System.out.println("\nEnter type: ");
        int type_in = promptType();
        // team
        printTeams(manager);
        System.out.println("\nEnter team id: ");
        int team_in = promptInt();
        // status
        System.out.println("\nEnter status: ");
        int status_in = promptStatus();
        // branch
        System.out.println("\nEnter git branch: ");
        String branch_in = promptString();

        manager.createTicket(
                currentUsername,
                assignee_in,
                label_in,
                title_in,
                description_in,
                type_in,
                team_in, status_in,
                branch_in);
    }

    /**
     * Modify a chosen ticket
     * 
     * @param manager SQLManager object
     * @throws SQLException
     */
    private static void modifyTicket(SQLManager manager) throws SQLException {

        // ticket
        System.out.println("\nEnter ticket id: ");
        int ticket_in = promptInt();
        // title
        System.out.println("\nWould you like to modify the title?");
        String title_in = "NULL0";
        if (promptYesNo()) {
            System.out.println("\nEnter new title: ");
            title_in = promptNonNull();
        }
        // desc
        System.out.println("\nWould you like to modify the description?");
        String desc_in = "NULL0";
        if (promptYesNo()) {
            System.out.println("\nEnter new description: ");
            desc_in = promptString();
        }
        // assignee
        System.out.println("\nWould you like to modify the assignee?");
        String assignee_in = "NULL0";
        if (promptYesNo()) {
            printUsers(manager);
            System.out.println("\nEnter assignee username: ");
            assignee_in = promptNonNull();
        }
        // branch
        System.out.println("\nWould you like to modify the branch?");
        String branch_in = "NULL0";
        if (promptYesNo()) {
            System.out.println("\nEnter git branch: ");
            branch_in = promptString();
        }

        manager.modifyTicket(
                ticket_in,
                title_in,
                desc_in,
                assignee_in,
                branch_in);
    }

    /**
     * Deletes a chosen ticket
     * 
     * @param manager
     * @throws SQLException
     */
    private static void deleteTicket(SQLManager manager) throws SQLException {
        // ticket
        System.out.println("\nEnter ticket id: ");
        int ticket_in = promptInt();

        System.out.println("\nAre you sure?");
        if (promptYesNo()) {
            manager.dropTicket(ticket_in);
            PrettyUtils.printGreen("\nTicket deleted successfully!\n");
        } else {
            System.out.println("\nBacking out.\n");
        }
    }

    /**
     * Adds ticket to sprint
     * 
     * @param manager SQLManager object
     * @throws SQLException
     */
    private static void addTicketToSprint(SQLManager manager) throws SQLException {
        // ticket
        System.out.println("\nEnter ticket id: ");
        int ticket_in = promptInt();

        // sprint
        printSprints(manager);
        System.out.println("\nEnter sprint id: ");
        int sprint_in = promptInt();

        manager.addTicketToSprint(sprint_in, ticket_in);
    }

    /**
     * General prompt to get user input
     * 
     * @return String of user input
     */
    private static String prompt() {
        System.out.print("> ");
        return reader.nextLine();
    }

    /**
     * Ensures user response is a valid option
     * 
     * @param question  The question to be asked
     * @param optionCap The amount of options
     * @return Int representing option. To be handled
     */
    private static int promptOption(String question, int optionCap) {
        int value = 0;
        boolean invalidValue = true;

        if (!question.equals("")) {
            System.out.println("\n" + question);
        }

        while (invalidValue) {
            String input = prompt();
            try {
                if (!input.equals("")) {
                    int pendingValue = Integer.parseInt(input);
                    if ((pendingValue >= 1 && pendingValue <= optionCap) || optionCap == 0 && pendingValue > 0) {
                        value = pendingValue;
                        invalidValue = false;
                    } else {
                        PrettyUtils.printRed("Invalid Input!");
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
    private static String promptString() {
        String input = prompt();
        if (input.equals("")) {
            input = null;
        }
        return input;
    }

    /**
     * Prompts the user to enter a string that cannot be null
     * 
     * @return
     */
    private static String promptNonNull() {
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

    private static String promptPassword() {
        Console console = System.console();
        String password = null;

        boolean invalid = true;
        while (invalid) {
            System.out.print("> ");
            password = new String(console.readPassword());

            // password requirements here

            // length > 3
            if (password.length() >= 3) {
                invalid = false;
            } else {
                PrettyUtils.printRed("Password must be atleast 3 characters!");
            }
        }
        return password;
    }

    /**
     * Gets a yes or answer from the user
     * 
     * @return Boolean of user's answer. Yes: true, No: false
     */
    private static boolean promptYesNo() {
        return (promptOption("1: Yes.\n2: No.\n", 2) == 1);
    }

    /**
     * Gets an int and only an int from the user
     * 
     * @return Int
     */
    private static int promptInt() {
        return promptOption("", 0);
    }

    /**
     * Promps the user to enter a priority
     * 
     * @return The priority string
     */
    private static String promptLabel() {
        switch (promptOption("1: Low\n2: Medium\n3: High\n", 3)) {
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
        return (promptOption("1: Task\n2: Bug\n3: Story\n4: Epic\n", 4));
    }

    /**
     * Promps the user to enter a status
     * 
     * @return The status ID
     */
    private static int promptStatus() {
        return (promptOption("1: To-do\n2: In Progress\n3: Completed\n", 3));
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
     * Helper method for printing tickets by sprint id
     * 
     * @param manager   the SQLManager object to pass functions
     * @param sprint_id the sprint id of the tickets associated
     */
    private static void printTicketsBySprint(SQLManager manager, int sprintId) {
        PrettyUtils.wipe();
        try (ResultSet tickets = manager.getTicketsBySprint(sprintId)) {
            if (!tickets.isBeforeFirst()) {
                PrettyUtils.printRed("\nNo tickets found for sprint ID: " + sprintId);
                PrettyUtils.messageDelay(sprintId);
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
    private static void printTicketsNoSprint(SQLManager manager) {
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
     * Prints User table
     * 
     * @param manager SQLManager object
     */
    private static void printUsers(SQLManager manager) {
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
    private static void printTickets(SQLManager manager) {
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
    private static void printSprints(SQLManager manager) {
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
    private static void printTeams(SQLManager manager) {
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

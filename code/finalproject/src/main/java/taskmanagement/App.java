package taskmanagement;

import taskmanagement.util.*;

import java.sql.SQLException;
import java.util.Properties;

public class App {
    private static Prompter prompter;
    private static String currentUsername;

    public static void main(String[] args) {
        prompter = new Prompter();

        Properties props = new Properties();

        // admin login
        PrettyUtils.wipe();
        System.out.println("Database Connection [admin credentials needed!]\n");

        System.out.println("Enter postgres username: ");
        props.setProperty("user", prompter.promptNonNull());

        // password
        System.out.println("\nEnter postgres password: ");
        String password = prompter.promptPassword();
        props.setProperty("password", password);
        try {
            SQLManager manager = new SQLManager(props);
            // user login
            loginChoiceView(manager);

            manager.close();
        } catch (SQLException e) {
            System.out.println(e.toString());
        } finally {
            prompter.close();
        }
    }

    /**
     * Screen for logging in and logging out
     * 
     * @param manager SQLManager object
     * @throws SQLException
     */
    private static void loginChoiceView(SQLManager manager) throws SQLException {
        boolean inPage = true;
        while (inPage) {
            loginView(manager);

            // once view is over (logout option)
            PrettyUtils.wipe();
            System.out.println("Enter action:");
            switch (prompter.promptOption("1: Login.\n2: Exit.\n", 2)) {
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
     * @throws SQLException
     */
    private static void loginView(SQLManager manager) throws SQLException {
        int attempts = 0;
        boolean inPage = true;
        boolean isAuthenticated = false;
        boolean isAdmin = false;

        while (inPage) {
            PrettyUtils.wipe();
            System.out.println("***********************************************");
            System.out.println(" Welcome to Dawscorp's Task Management System! ");
            System.out.println("***********************************************\n");

            if (attempts > 0) {
                PrettyUtils.printRed("Invalid username or password! Please try again. (attempts: " + attempts + ")\n");
                System.out.println("Enter username (or enter 'cancel' to leave login screen):");
            } else {
                System.out.println("Enter username:");
            }

            currentUsername = prompter.promptCancellable();
            if (!currentUsername.equals("cancel")) {
                System.out.println("\nEnter password:");
                String password = prompter.promptPassword();
                isAuthenticated = manager.login(currentUsername, password);
                inPage = !isAuthenticated;
                isAdmin = manager.authenticateAdmin(currentUsername, password);
    
                if (!isAuthenticated) {
                    attempts++;
                }
            } else {
                inPage = false;
            }
        }

        PrettyUtils.wipe();
        
        // send user to appropriate view if authenticated
        if (isAuthenticated)  {
            if (isAdmin) {
                System.out.println("Authenticated as admin.\n");
            }
            PrettyUtils.printGreen("Login successful! Welcome " + currentUsername + "!\n");
            manager.setActive(currentUsername);
            prompter.promptEnter();
            if (isAdmin) {
                adminView(manager);
            } else {
                userView(manager);
            }
            logout(manager);
        }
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
        prompter.promptEnter();
    }

    /**
     * Function for admins to register new users in database users table
     * 
     * @param manager SQLManager object to user database functions
     * @throws SQLException
     */
    private static void registerUser(SQLManager manager) {
        PrettyUtils.wipe();

        System.out.println("\nStarting user registration process:");
        // username
        System.out.println("\nEnter username: ");
        String username = prompter.promptNonNull();
        // full name
        System.out.println("\nEnter full name: ");
        String fullName = prompter.promptNonNull();
        // pronouns
        System.out.println("\nEnter pronouns: ");
        String pronouns = prompter.promptString();
        // gitlab username
        System.out.println("\nEnter GitLab username: ");
        String gitlabUsername = prompter.promptString();
        // email
        System.out.println("\nEnter company email: ");
        String email = prompter.promptNonNull();
        // password
        System.out.println("\nEnter password: ");
        String password = prompter.promptPassword();
        System.out.println("Confirm password: ");
        String confirmPassword = prompter.promptPassword();

        if (!password.equals(confirmPassword)) {
            PrettyUtils.printRed("\nPasswords do not match. Registration cancelled.\n");
            return;
        }
        // teamm id
        TablePrinter.printTeams(manager);
        System.out.println("Enter team ID: ");
        int teamId = prompter.promptInt();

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
        if (prompter.promptYesNo()) {
            // correct details
            // registration action

            try {
                manager.registerUser(username, fullName, pronouns, gitlabUsername, email, password, teamId);
                // success
                PrettyUtils.printGreen("\nUser registered successfully!");
                prompter.promptEnter();
            } catch (SQLException e) {
                // failure
                PrettyUtils.printRed("\nUser could not be created!\n");
                PrettyUtils.printRed(e.getMessage());
                prompter.promptEnter();
            }
            
        } else {
            // incorrect details / backout
            PrettyUtils.printRed("\nRegistration cancelled.");
            prompter.promptEnter();
        }
    }

    /**
     * Function for updating password.
     * 
     * @param manager the SQLManger object the facilicates the database connection
     * @throws SQLException
     */
    private static void updatePassword(SQLManager manager) {
        System.out.println("\nEnter current password: ");
        String originalPassword = prompter.promptPassword();
        try {
            boolean isValid = manager.login(currentUsername, originalPassword);
            if (isValid) {
                System.out.println("\nEnter new password: ");
                String newPassword = prompter.promptPassword();
                System.out.println("Confirm password: ");
                String confirmPassword = prompter.promptPassword();
                if (!newPassword.equals(confirmPassword)) {
                    PrettyUtils.printRed("Invalid password! Going back.");
                    prompter.promptEnter();
                    return;
                }
    
                try {
                    manager.updatePassword(currentUsername, confirmPassword);
                    // success
                    PrettyUtils.printGreen("Password updated succesdfully!");
                    PrettyUtils.messageDelay(1);
                } catch (SQLException e) {
                    // failure
                    PrettyUtils.printRed("Password could not be updated!");
                    PrettyUtils.printRed(e.getMessage());
                    prompter.promptEnter();
                }
            } else {
                PrettyUtils.printRed("Password incorrect! Password update cancelled.");
                PrettyUtils.messageDelay(1);
            }
        } catch (SQLException e) {
            PrettyUtils.printRed("Something went wrong when trying to compare passwords!");
            PrettyUtils.printRed(e.getMessage());
            prompter.promptEnter();
        }
    }

    /**
     * View for admin users (with extra options)
     * 
     * @param manager SQLManager object to pass to functions
     * @throws SQLException
     */
    private static void adminView(SQLManager manager) {
        boolean inPage = true;
        while (inPage) {
            PrettyUtils.wipe();
            System.out.println("Admin view:");
            switch (prompter.promptOption(
                    "1: View sprints.\n2: View tasks.\n3: Register new user.\n4: Update password.\n5: Logout.", 5)) {
                case 1:
                    viewSprintsView(manager);
                    break;
                case 2:
                    viewTicketsView(manager);
                    break;
                case 3:
                    registerUser(manager);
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
            switch (prompter.promptOption("1: View sprints.\n2: View tickets.\n3: Update password.\n4: Logout.", 4)) {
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
    private static void viewTicketsView(SQLManager manager) {
        boolean inPage = true;
        PrettyUtils.wipe();
        TablePrinter.printTickets(manager);
        while (inPage) {
            switch (prompter.promptOption("1: Go back.\n2: Edit tickets.\n3: View tickets by status.", 3)) {
                case 1:
                    inPage = false;
                    break;
                case 2:
                    editTicketsView(manager);
                    PrettyUtils.wipe();
                    TablePrinter.printTickets(manager);
                    break;
                case 3:
                    statusTicketsView(manager);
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
    private static void editTicketsView(SQLManager manager) {
        boolean inPage = true;
        while (inPage) {
            PrettyUtils.wipe();
            System.out.println("[Edit Mode]");
            TablePrinter.printTickets(manager);
            switch (prompter.promptOption(
                    "1: Finish editing.\n2: Add ticket.\n3: Start ticket.\n4: Complete ticket.\n5: Modify ticket fields.\n6: Delete ticket.\n7: Add ticket to sprint.",
                    7)) {
                case 1:
                    inPage = false;
                    break;
                case 2:
                    System.out.println("\nCreate Ticket:");
                    try {
                        // TODO
                        addTicket(manager);
                        PrettyUtils.printGreen("\nTicket added successfully!\n");
                        prompter.promptEnter();
                    } catch (SQLException e) {
                        PrettyUtils.printRed("\nTicket not added!\n");
                        PrettyUtils.printRed(e.getMessage());
                        PrettyUtils.messageDelay(2);
                    }
                    break;
                case 3:
                    try {
                        System.out.println("\nEnter ticket id:");
                        manager.startTicket(prompter.promptInt());
                        PrettyUtils.printGreen("\nTicket started!\n");
                        prompter.promptEnter();
                    } catch (SQLException e) {
                        PrettyUtils.printRed("\nInvalid ticket id\n");
                        PrettyUtils.messageDelay(2);
                    }
                    break;
                case 4:
                    try {
                        System.out.println("\nEnter ticket id:");
                        manager.completeTicket(prompter.promptInt());
                        PrettyUtils.printGreen("\nTicket completed!\n");
                        prompter.promptEnter();
                    } catch (SQLException e) {
                        PrettyUtils.printRed("\nInvalid ticket id\n");
                        PrettyUtils.printRed(e.getMessage());
                        PrettyUtils.messageDelay(2);
                    }
                    break;
                case 5:
                    System.out.println("\nModify ticket:");
                    try {
                        modifyTicket(manager);
                        PrettyUtils.printGreen("\nTicket modified successfully!\n");
                        prompter.promptEnter();
                    } catch (SQLException e) {
                        PrettyUtils.printRed("\nTicket not modified!\n");
                        PrettyUtils.printRed(e.getMessage());
                        PrettyUtils.messageDelay(2);
                    }
                    break;
                case 6:
                    System.out.println("\nDelete ticket:");
                    try {
                        deleteTicket(manager);
                        prompter.promptEnter();
                    } catch (SQLException e) {
                        PrettyUtils.printRed("\nInvalid ticket id\n");
                        PrettyUtils.printRed(e.getMessage());
                        PrettyUtils.messageDelay(2);
                    }
                    break;
                case 7:
                    System.out.println("\nAdd ticket to sprint:");
                    try {
                        addTicketToSprint(manager);
                        prompter.promptEnter();
                        PrettyUtils.printGreen("\nTicket added to sprint successfully!\n");
                    } catch (SQLException e) {
                        PrettyUtils.printRed("\nTicket could not be added!\n");
                        PrettyUtils.printRed(e.getMessage());
                        PrettyUtils.messageDelay(2);
                    }
                    break;
            }
        }
    }

    private static void statusTicketsView(SQLManager manager) {
        System.out.println("\nEnter status:");
        TablePrinter.printTicketByStatus(manager, prompter.promptStatus());
    }

    /**
     * View for viewing sprints
     * 
     * @param manager SQLManager object
     */
    private static void viewSprintsView(SQLManager manager) {
        boolean inPage = true;
        while (inPage) {
            PrettyUtils.wipe();
            TablePrinter.printSprints(manager);
            switch (prompter.promptOption(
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
    private static void viewTicketsForSprint(SQLManager manager) {
        System.out.println("\nEnter sprint ID:");
        int sprintId = prompter.promptInt();
        TablePrinter.printTicketsBySprint(manager, sprintId);
        switch (prompter.promptOption("1: Go back.\n2: Edit tickets.", 2)) {
            case 1:
                break;
            case 2:
                editTicketsView(manager);
                break;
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
    private static void viewTicketsWithoutSprint(SQLManager manager) {
        boolean inPage = true;
        while (inPage) {
            TablePrinter.printTicketsNoSprint(manager);
            switch (prompter.promptOption("1: Go back.\n2: Edit tickets.", 2)) {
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
            TablePrinter.printSprints(manager);
            switch (prompter.promptOption(
                    "1: Finish editing.\n2: Add sprint.\n3: Start sprint.\n4: Complete sprint.\n5: Delete sprint.", 5)) {
                case 1:
                    inPage = false;
                    break;
                case 2:
                    System.out.println("\nCreate Sprint:");
                    try {
                        addSprint(manager);
                        PrettyUtils.printGreen("\nSprint added successfully!\n");
                        prompter.promptEnter();
                    } catch (SQLException e) {
                        PrettyUtils.printRed("\nSprint not added!\n");
                        PrettyUtils.printRed(e.getMessage());
                        PrettyUtils.messageDelay(2);
                    }
                    break;
                case 3:
                    System.out.println("\nStart sprint:");
                    try {
                        startSprint(manager);
                        PrettyUtils.printGreen("\nSprint started!\n");
                        prompter.promptEnter();
                    } catch (SQLException e) {
                        PrettyUtils.printRed("\nSprint could not be started\n");
                        PrettyUtils.printRed(e.getMessage());
                        PrettyUtils.messageDelay(2);
                    }
                    break;
                case 4:
                    System.out.println("\nComplete sprint:");
                    try {
                        completeSprint(manager);
                        PrettyUtils.printGreen("\nSprint completed!\n");
                        prompter.promptEnter();
                    } catch (SQLException e) {
                        PrettyUtils.printRed("\nSprint could not be completed\n");
                        PrettyUtils.printRed(e.getMessage());
                        PrettyUtils.messageDelay(2);
                    }
                    break;
                case 5:
                    System.out.println("\nDelete sprint:");
                    try {
                        deleteSprint(manager);
                        prompter.promptEnter();
                    } catch (SQLException e) {
                        PrettyUtils.printRed("\nSprint could not be deleted\n");
                        PrettyUtils.printRed(e.getMessage());
                        PrettyUtils.messageDelay(2);
                    }
                    break;

            }
        }
    }

    // TODO

    /**
     * Create a sprint
     * 
     * @param manager SQLManager object
     * @throws SQLException
     */
    private static void addSprint(SQLManager manager) throws SQLException {

        // name
        System.out.println("\nEnter sprint name: ");
        String name_in = prompter.promptNonNull();
        // team
        TablePrinter.printTeams(manager);
        System.out.println("\nEnter team id: ");
        int team_in = prompter.promptInt();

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
        int sprint_in = prompter.promptInt();
        // duration
        System.out.println("\nEnter duration (in days): ");
        int duration_in = prompter.promptInt();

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
        int sprint_in = prompter.promptInt();

        System.out.println("\nWhat would you like to happen to any uncompleted tickets?");
        switch (prompter.promptOption("1: Move to next sprint for this team.\n2: Move to backlog\n", 2)) {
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
        int sprint_in = prompter.promptInt();

        System.out.println("\nAre you sure?");
        if (prompter.promptYesNo()) {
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
        TablePrinter.printUsers(manager);
        System.out.println("\nEnter assignee username: ");
        String assignee_in = prompter.promptNonNull();
        // label
        System.out.println("\nEnter label priority: ");
        String label_in = prompter.promptLabel();
        // title
        System.out.println("\nEnter title: ");
        String title_in = prompter.promptNonNull();
        // description
        System.out.println("\nEnter description: ");
        String description_in = prompter.promptString();
        // type
        System.out.println("\nEnter type: ");
        int type_in = prompter.promptType();
        // team
        TablePrinter.printTeams(manager);
        System.out.println("\nEnter team id: ");
        int team_in = prompter.promptInt();
        // status
        System.out.println("\nEnter status: ");
        int status_in = prompter.promptStatus();
        // branch
        System.out.println("\nEnter git branch: ");
        String branch_in = prompter.promptString();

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
        int ticket_in = prompter.promptInt();
        // title
        System.out.println("\nWould you like to modify the title?");
        String title_in = "NULL0";
        if (prompter.promptYesNo()) {
            System.out.println("\nEnter new title: ");
            title_in = prompter.promptNonNull();
        }
        // desc
        System.out.println("\nWould you like to modify the description?");
        String desc_in = "NULL0";
        if (prompter.promptYesNo()) {
            System.out.println("\nEnter new description: ");
            desc_in = prompter.promptString();
        }
        // assignee
        System.out.println("\nWould you like to modify the assignee?");
        String assignee_in = "NULL0";
        if (prompter.promptYesNo()) {
            TablePrinter.printUsers(manager);
            System.out.println("\nEnter assignee username: ");
            assignee_in = prompter.promptNonNull();
        }
        // branch
        System.out.println("\nWould you like to modify the branch?");
        String branch_in = "NULL0";
        if (prompter.promptYesNo()) {
            System.out.println("\nEnter git branch: ");
            branch_in = prompter.promptString();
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
        int ticket_in = prompter.promptInt();

        System.out.println("\nAre you sure?");
        if (prompter.promptYesNo()) {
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
        int ticket_in = prompter.promptInt();

        // sprint
        TablePrinter.printSprints(manager);
        System.out.println("\nEnter sprint id: ");
        int sprint_in = prompter.promptInt();

        manager.addTicketToSprint(sprint_in, ticket_in);
    }

}

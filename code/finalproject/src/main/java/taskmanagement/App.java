/*
 * Project Name: Dawscorp Task Management System
 * Authors: Alessandro Chiby - 2343171
 *          Talon Dunbar - 2131651
 * Course: Database II
 * Date: 11-18-2024
 */

package taskmanagement;

import taskmanagement.util.*;

import java.sql.SQLException;
import java.util.Properties;

/**
 * Main app for the task management system
 */
public class App {
    private static Prompter prompter;
    private static String currentUsername;

    public static void main(String[] args) {
        prompter = new Prompter();
        databaseConnect();
        prompter.close();
    }

    /**
     * Admin connection to database
     */
    private static void databaseConnect() {
        Properties props = new Properties();

        boolean invalidConnection = true;
        int attempts = 0;

        while(invalidConnection) {

            // admin login
            PrettyUtils.wipe();
            System.out.println("Database Connection [admin credentials needed!]\n");

            if (attempts > 0) {
                PrettyUtils.printRed("Invalid username or password! Please try again. (attempts: " + attempts + ")\n");
                System.out.println("Enter postgres username (or enter 'cancel' to leave login screen):");
            } else {
                System.out.println("Enter postgres username:");
            }
            String user = prompter.promptCancellable();
            
            if (!user.equals("cancel")) {
                props.setProperty("user", user);
                // password
                System.out.println("\nEnter postgres password: ");
                String password = prompter.promptPassword();
                props.setProperty("password", password);
                
                try {
                    SQLManager manager = new SQLManager(props);
                    invalidConnection = false;
                    
                    // user login
                    loginChoiceView(manager);
                    
                    manager.close();
                } catch (SQLException e) {
                    attempts++;
                    PrettyUtils.printRed("Something went wrong.");
                    PrettyUtils.printError(e);
                    prompter.promptEnter();
                } 
            } else {
                invalidConnection = false; 
            }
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
            switch (prompter.promptOption("1: Login.\n0: Exit.", 1, true)) {
                case 1:
                    break;
                case 0:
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
        if (isAuthenticated) {
            if (isAdmin) {
                System.out.println("Authenticated as admin.\n");
            }
            PrettyUtils.printGreen("Login successful! Welcome " + currentUsername + "!\n");
            manager.setActive(currentUsername);
            PrettyUtils.messageDelay(1);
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
        PrettyUtils.messageDelay(1);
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
        String username = prompter.promptNonNullSpace();
        // full name
        System.out.println("\nEnter full name: ");
        String fullName = prompter.promptFullName();
        // pronouns
        System.out.println("\nEnter pronouns: ");
        String pronouns = prompter.promptString();
        // gitlab username
        System.out.println("\nEnter GitLab username: ");
        String gitlabUsername = prompter.promptGitlabUser();
        // email
        System.out.println("\nEnter company email: ");
        String email = prompter.promptEmail();
        // password
        System.out.println("\nEnter password: ");
        String password = prompter.promptPassword();
        System.out.println("\nConfirm password: ");
        String confirmPassword = prompter.promptPassword();

        if (!password.equals(confirmPassword)) {
            PrettyUtils.printRed("\nPasswords do not match. Registration cancelled.\n");
            prompter.promptEnter();
            return;
        }
        // team id
        TablePrinter.printTeams(manager);
        System.out.println("\nEnter team ID: ");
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
                PrettyUtils.messageDelay(1);
            } catch (SQLException e) {
                // failure
                PrettyUtils.printRed("\nUser could not be created!\n");
                PrettyUtils.printError(e);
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
     */
    private static void updatePassword(SQLManager manager) {
        System.out.println("\nEnter current password: ");
        String originalPassword = prompter.promptPassword();
        try {
            boolean isValid = manager.login(currentUsername, originalPassword);
            if (isValid) {
                System.out.println("\nEnter new password: ");
                String newPassword = prompter.promptPassword();
                if (newPassword.equals(originalPassword)) {
                    PrettyUtils.printRed("\nNew password must not match previous password. Password update cancelled.");
                    prompter.promptEnter();
                    return;
                }
                System.out.println("\nConfirm password: ");
                String confirmPassword = prompter.promptPassword();
                if (!newPassword.equals(confirmPassword)) {
                    PrettyUtils.printRed("\nConfirmation password must match! Password update cancelled.");
                    prompter.promptEnter();
                    return;
                }

                try {
                    manager.updatePassword(currentUsername, confirmPassword);
                    // success
                    PrettyUtils.printGreen("\nPassword updated succesdfully!");
                    PrettyUtils.messageDelay(1);
                } catch (SQLException e) {
                    // failure
                    PrettyUtils.printRed("\nPassword could not be updated!");
                    PrettyUtils.printError(e);
                    prompter.promptEnter();
                }
            } else {
                PrettyUtils.printRed("\nPassword incorrect! Password update cancelled.");
                prompter.promptEnter();
            }
        } catch (SQLException e) {
            PrettyUtils.printRed("\nSomething went wrong when trying to compare passwords!");
            PrettyUtils.printError(e);
            prompter.promptEnter();
        }
    }

    /**
     * View for admin users (with extra options)
     * 
     * @param manager SQLManager object to pass to functions
     */
    private static void adminView(SQLManager manager) {
        boolean inPage = true;
        while (inPage) {
            PrettyUtils.wipe();
            System.out.println("Admin Home:");
            switch (prompter.promptOption(
                    "1. View sprints.\n2: View tickets.\n3: View users.\n4: Update password.\n0: Logout.", 4,
                    true)) {
                case 0:
                    inPage = false;
                    break;
                case 1:
                    viewSprintsView(manager);
                    break;
                case 2:
                    viewTicketsView(manager);
                    break;
                case 3:
                    viewUsersViewAdmin(manager);
                    break;
                case 4:
                    updatePassword(manager);
                    break;
            }
        }
    }

    /**
     * View for users without admin privledges.
     * 
     * @param manager SQLManager object to pass functions
     */
    private static void userView(SQLManager manager) {
        boolean inPage = true;
        while (inPage) {
            PrettyUtils.wipe();
            System.out.println("User Home:");
            switch (prompter.promptOption(
                    "1: View sprints.\n2: View tickets.\n3: View users.\n4: Update password.\n0: Logout.", 4,
                    true)) {
                case 0:
                    inPage = false;
                    break;
                case 1:
                    viewSprintsView(manager);
                    break;
                case 2:
                    viewTicketsView(manager);
                    break;
                case 3:
                    viewUsersView(manager);
                    break;
                case 4:
                    updatePassword(manager);
                    break;
            }
        }
    }

    /**
     * Page for viewing users as admin (with registration option)
     * 
     * @param manager SQLManager object being passed around to get results
     */
    private static void viewUsersViewAdmin(SQLManager manager) {
        boolean inPage = true;
        while (inPage) {
        PrettyUtils.wipe();
        TablePrinter.printUsers(manager);
            switch (prompter.promptOption("1: Register new user.\n0: Go back.", 1, true)) {
                case 0:
                    inPage = false;
                    break;
                case 1:
                    registerUser(manager);
                    break;
            }
        }
    }

    /**
     * Page for viewing users
     * 
     * @param manager SQLManager object being passed around to get results
     */
    private static void viewUsersView(SQLManager manager) {
        PrettyUtils.wipe();
        TablePrinter.printUsers(manager);
        prompter.promptEnter();
    }

    /**
     * Page for viewing tasks
     * 
     * @param manager SQLManager object being passed around to get results
     */
    private static void viewTicketsView(SQLManager manager) {
        boolean inPage = true;
        PrettyUtils.wipe();
        TablePrinter.printTickets(manager);
        while (inPage) {
            switch (prompter.promptOption("1: Edit tickets.\n2: View tickets by status.\n0: Go back.", 2, true)) {
                case 0:
                    inPage = false;
                    break;
                case 1:
                    editTicketsView(manager);
                    PrettyUtils.wipe();
                    TablePrinter.printTickets(manager);
                    break;
                case 2:
                    statusTicketsView(manager);
                    break;
            }
        }
    }

    /**
     * Edit tickets screen
     * 
     * @param manager SQLManager object
     */
    private static void editTicketsView(SQLManager manager) {
        boolean inPage = true;
        while (inPage) {
            PrettyUtils.wipe();
            System.out.println("[Edit Mode]");
            TablePrinter.printTickets(manager);
            switch (prompter.promptOption(
                    "1: Add ticket.\n2: Start ticket.\n3: Complete ticket.\n4: Modify ticket fields.\n5: Delete ticket.\n6: Add ticket to sprint.\n0: Finish editing.",
                    6, true)) {
                case 0:
                    inPage = false;
                    break;
                case 1:
                    addTicket(manager);
                    break;
                case 2:
                    startTicket(manager);
                    break;
                case 3:
                    completeTicket(manager);
                    break;
                case 4:
                    modifyTicket(manager);
                    break;
                case 5:
                    deleteTicket(manager);
                    break;
                case 6:
                    addTicketToSprint(manager);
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
                    "1: Edit sprints.\n2: View tickets by sprint.\n3: View tickets without sprint.\n0: Go back.", 3,
                    true)) {
                case 0:
                    inPage = false;
                    break;
                case 1:
                    editSprintsView(manager);
                    break;
                case 2:
                    viewTicketsForSprint(manager);
                    break;
                case 3:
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
        PrettyUtils.wipe();
        TablePrinter.printTicketsBySprint(manager, sprintId);
        prompter.promptEnter();
    }

    /**
     * Retrieves and displays all tickets without a sprint ID.
     *
     * @param manager the SQLManager object to use functions
     */
    private static void viewTicketsWithoutSprint(SQLManager manager) {
        PrettyUtils.wipe();
        TablePrinter.printTicketsNoSprint(manager);
        prompter.promptEnter();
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
                    "1: Add sprint.\n2: Start sprint.\n3: Complete sprint.\n4: Delete sprint.\n0: Finish editing.", 4,
                    true)) {
                case 0:
                    inPage = false;
                    break;
                case 1:
                    addSprint(manager);
                    break;
                case 2:
                    startSprint(manager);
                    break;
                case 3:
                    completeSprint(manager);
                    break;
                case 4:
                    deleteSprint(manager);
                    break;

            }
        }
    }

    /**
     * Create a sprint
     * 
     * @param manager SQLManager object
     */
    private static void addSprint(SQLManager manager) {
        System.out.println("\nCreate Sprint:");

        // name
        System.out.println("\nEnter sprint name: ");
        String name_in = prompter.promptNonNull();
        // team
        TablePrinter.printTeams(manager);
        System.out.println("\nEnter team id: ");
        int team_in = prompter.promptInt();
        // duration
        System.out.println("\nEnter duration (in days): ");
        int duration_in = prompter.promptInt();

        try {
            manager.createSprint(team_in, name_in, duration_in);
            // success
            PrettyUtils.printGreen("\nSprint added successfully!\n");
            PrettyUtils.messageDelay(1);
        } catch (SQLException e) {
            // failure
            PrettyUtils.printRed("\nSprint not added!\n");
            PrettyUtils.printError(e);
            prompter.promptEnter();
        }
    }

    /**
     * Start a sprint
     * Sets the start date to current date and end date to {duration} days from now
     * 
     * @param manager SQLManager object
     */
    private static void startSprint(SQLManager manager) {
        System.out.println("\nStart Sprint:");

        // sprint
        System.out.println("\nEnter sprint id: ");
        int sprint_in = prompter.promptInt();

        try {
            manager.startSprint(sprint_in);
            // success
            PrettyUtils.printGreen("\nSprint started!\n");
            PrettyUtils.messageDelay(1);
        } catch (SQLException e) {
            // failure
            PrettyUtils.printRed("\nSprint could not be started\n");
            PrettyUtils.printError(e);
            prompter.promptEnter();
        }
    }

    /**
     * Complete a chosen sprint with 2 different options:
     * move uncompelted children to backlog or move them to the next sprint
     * 
     * @param manager SQLManager object
     */
    private static void completeSprint(SQLManager manager) {
        System.out.println("\nComplete Sprint:");

        // sprint
        System.out.println("\nEnter sprint id: ");
        int sprint_in = prompter.promptInt();

        System.out.println("\nWhat would you like to happen to any uncompleted tickets?");

        try {
            switch (prompter.promptOption("1: Move to next sprint for this team.\n2: Move to backlog\n", 2, false)) {
                case 1:
                    manager.completeSprintNext(sprint_in);
                    break;
                case 2:
                    manager.completeSprintNull(sprint_in);
                    break;
            }
            // success
            PrettyUtils.printGreen("\nSprint completed!\n");
            PrettyUtils.messageDelay(1);
        } catch (SQLException e) {
            // failure
            PrettyUtils.printRed("\nSprint could not be completed\n");
            PrettyUtils.printError(e);
            prompter.promptEnter();
        }
    }

    /**
     * Deletes a chosen sprint
     * 
     * @param manager SQLManager object
     */
    private static void deleteSprint(SQLManager manager) {
        System.out.println("\nDelete Sprint:");

        // sprint
        System.out.println("\nEnter sprint id: ");
        int sprint_in = prompter.promptInt();

        System.out.println("\nAre you sure?");
        if (prompter.promptYesNo()) {
            try {
                manager.dropSprint(sprint_in);
                // success
                PrettyUtils.printGreen("\nSprint deleted successfully!\n");
                PrettyUtils.messageDelay(1);
            } catch (SQLException e) {
                // failure
                PrettyUtils.printRed("\nSprint could not be deleted\n");
                PrettyUtils.printError(e);
                prompter.promptEnter();
            }
        } else {
            System.out.println("\nBacking out.\n");
            PrettyUtils.messageDelay(1);
        }
    }

    /**
     * Add a chosen ticket
     * 
     * @param manager SQLManager object
     */
    private static void addTicket(SQLManager manager) {
        System.out.println("\nCreate Ticket:");

        // assignee
        TablePrinter.printUsers(manager);
        System.out.println("\nEnter assignee username (not required): ");
        String assignee_in = prompter.promptStringSpace();
        // label
        System.out.println("\nEnter label priority (required): ");
        String label_in = prompter.promptLabel();
        // title
        System.out.println("\nEnter title (required): ");
        String title_in = prompter.promptNonNull();
        // description
        System.out.println("\nEnter description (not required): ");
        String description_in = prompter.promptString();
        // type
        System.out.println("\nEnter type (required): ");
        int type_in = prompter.promptType();
        // team
        TablePrinter.printTeams(manager);
        System.out.println("\nEnter team id (0 for no team): ");
        int team_in = prompter.promptOption("", 4, true);
        // status
        System.out.println("\nEnter status (required): ");
        int status_in = prompter.promptStatus();
        // branch
        System.out.println("\nEnter git branch (not required): ");
        String branch_in = prompter.promptStringSpace();
        try {
            manager.createTicket(
                    currentUsername,
                    assignee_in,
                    label_in,
                    title_in,
                    description_in,
                    type_in,
                    team_in, status_in,
                    branch_in);
            // success
            PrettyUtils.printGreen("\nTicket added successfully!\n");
            PrettyUtils.messageDelay(1);
        } catch (SQLException e) {
            // failure
            PrettyUtils.printRed("\nTicket not added!\n");
            PrettyUtils.printError(e);
            prompter.promptEnter();
        }

    }

    /**
     * Modify a chosen ticket
     * 
     * @param manager SQLManager object
     */
    private static void modifyTicket(SQLManager manager) {
        System.out.println("\nModify Ticket:");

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
            assignee_in = prompter.promptNonNullSpace();
        }
        // branch
        System.out.println("\nWould you like to modify the branch?");
        String branch_in = "NULL0";
        if (prompter.promptYesNo()) {
            System.out.println("\nEnter git branch: ");
            branch_in = prompter.promptStringSpace();
        }

        try {
            manager.modifyTicket(
                    ticket_in,
                    title_in,
                    desc_in,
                    assignee_in,
                    branch_in);
            // success
            PrettyUtils.printGreen("\nTicket modified successfully!\n");
            PrettyUtils.messageDelay(1);
        } catch (SQLException e) {
            // failure
            PrettyUtils.printRed("\nTicket not modified!\n");
            PrettyUtils.printError(e);
            prompter.promptEnter();
        }
    }

    /**
     * Starts a chosen ticket
     * 
     * @param manager SQLManager object
     */
    private static void startTicket(SQLManager manager) {
        System.out.println("\nStart Ticket:");

        System.out.println("\nEnter ticket id:");
        try {
            manager.startTicket(prompter.promptInt());
            PrettyUtils.printGreen("\nTicket started!\n");
            PrettyUtils.messageDelay(1);
        } catch (SQLException e) {
            PrettyUtils.printRed("\nTicket could not be started!\n");
            PrettyUtils.printError(e);
            prompter.promptEnter();
        }
    }

    /**
     * Completes a chosen ticket
     * 
     * @param manager SQLManager object
     */
    private static void completeTicket(SQLManager manager) {
        System.out.println("\nComplete Ticket:");

        System.out.println("\nEnter ticket id:");
        try {
            manager.completeTicket(prompter.promptInt());
            PrettyUtils.printGreen("\nTicket completed!\n");
            PrettyUtils.messageDelay(1);
        } catch (SQLException e) {
            PrettyUtils.printRed("\nInvalid could not be completed!\n");
            PrettyUtils.printError(e);
            prompter.promptEnter();
        }
    }

    /**
     * Deletes a chosen ticket
     * 
     * @param manager
     */
    private static void deleteTicket(SQLManager manager) {
        System.out.println("\nDelete Ticket:");

        // ticket
        System.out.println("\nEnter ticket id: ");
        int ticket_in = prompter.promptInt();

        System.out.println("\nAre you sure?");
        if (prompter.promptYesNo()) {
            try {
                manager.dropTicket(ticket_in);
                // success
                PrettyUtils.printGreen("\nTicket deleted successfully!\n");
                PrettyUtils.messageDelay(1);
            } catch (SQLException e) {
                // failure
                PrettyUtils.printRed("\nTicket could not be deleted\n");
                PrettyUtils.printError(e);
                prompter.promptEnter();
            }
        } else {
            System.out.println("\nBacking out.\n");
            PrettyUtils.messageDelay(1);
        }
    }

    /**
     * Adds ticket to sprint
     * 
     * @param manager SQLManager object
     */
    private static void addTicketToSprint(SQLManager manager) {
        System.out.println("\nAdd Ticket to Sprint:");

        // ticket
        System.out.println("\nEnter ticket id: ");
        int ticket_in = prompter.promptInt();

        // sprint
        TablePrinter.printSprints(manager);
        System.out.println("\nEnter sprint id: ");
        int sprint_in = prompter.promptInt();

        try {
            manager.addTicketToSprint(sprint_in, ticket_in);
            // success
            PrettyUtils.printGreen("\nTicket added to sprint!\n");
            PrettyUtils.messageDelay(1);
        } catch (SQLException e) {
            // failure
            PrettyUtils.printRed("\nTicket could not be added to sprint\n");
            PrettyUtils.printError(e);
            prompter.promptEnter();
        }
    }

}

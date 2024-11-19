# Task Management System for Dawscorp

## Created By

- Talon Dunbar
- Alessandro Chiby

---

## Project Overview

This **Task Management System** is designed for the fictional company **Dawscorp** to facilitate task organization, team collaboration, and sprint management.
This system mirrors the functionality of Jira boards by enabling users to create, assign, and manage tickets across sprints in a collaborative environment.

Key entities in the system include:

- **Users**: Contributors or administrators managing the workflow.
- **Teams**: Groups of users working together on sprints.
- **Tickets**: Divisions of work with types such as Epics, Stories, Tasks, and Bugs.
- **Sprints**: Time-bound collections of tasks managed by specific teams.

## Core Features

- **User Management**
  - Create user accounts.
  - Log in and authenticate.
  - Update password.
- **Ticket Management**
  - Create, modify, and delete tickets.
  - Assign tickets to users or teams.
  - Categorize tickets as Epics, Stories, Tasks, or Bugs.
- **Sprint Management**
  - Set up sprints.
  - Set sprint duration on creation.
  - Add, remove, and modify sprint tickets.
  - Mark sprints as completed.
    - Choose to set unfinished tickets to next sprint or backlog.

---

## Setup Instructions

Before you begin, ensure the following are installed:

- **PostgreSQL**
- **A SQL client** (pgAdmin, Datagrip)
- **Java JDK**
- **Maven**
- **Git**

### Steps to Setup

1. **Clone the repository**

The relative paths in the instructions align with the cloned repository's structure.

```bash
git clone https://gitlab.com/database8552045/taskmanagement.git
cd taskmanagement/code/finalproject/src/main/java/taskmanagement/
```

2. **Database Setup**

- Open the `SQLManager.java` file in your favourite text editor.
- **Modify the URL field (line 19)** to point to _your own_ PostgreSQL instance and database.
- Replace `<your-postgres-host>` and `<your-database-name>` with your actual database details:

```java
private static final String URL = "jdbc:postgresql://<your-postgres-host>/<your-database-name>";
```

For example:

```java
private static final String URL = "jdbc:postgresql://localhost:5432/mydatabase";
```

- Save the changes to the file.
- Navigate to the SQL directory.

```bash
cd ../../../../../../sql
```

Execute the SQL scripts in your database client **in the following order**:

- `TableCreation.sql`: Sets up the database tables.
- `DataInsert.sql`: Inserts initial data.
- `FunctionCreation.sql`: Creates necessary functions and procedures.

3. **Compile and Run the Application**

- Navigate to the Maven project directory:

```bash
cd ../code/finalproject/
```

- Compile the project and install dependencies:

```bash
mvn clean install
```

- Run the application:

```bash
mvn exec:java -Dexec.mainClass="taskmanagement.App"
```

4. **Log In**

- When the application starts, you will see the initial `Database Connection` page.

  - Enter your **PostgreSQL username and password** to establish a connection with your database.

- After successfully connecting, use the following credentials to explore the application's functionality:

  - **Standard User**:

    - Username: `db_kid`
    - Password: `dawscorp`

  - **Administrator**:
    - Username: `himi`
    - Password: `dawscorp`

5. **Have Fun**

- You can now start using the Dawscorp Task Management System!

---

## Design Choices

- **Admin-Only User Management**
  - Admins are the _only_ users with the ability to add new users.
  - Validation ensures that usernames, GitLab usernames, and emails do not contain spaces.
  - Validation ensures that emails end with `@dawscorp.qc.ca`.
  - Validation ensures that passwords are 3 or more characters in length.
- **Flexible Assignment**
  - Tickets are automatically assigned reporter on creation.
  - Users can _choose_ to include assignee on ticket creation.
  - Users can _choose_ to assign a team on ticket creation.
  - Ticket will default to unassigned assignee or team otherwise.
- **Sprint Deletion Behaviour**
  - Deleting a sprint automatically unassigns all its tickets and moves them to the backlog.
- **Sprint Completion Behaviour**
  - Completing a sprint is _final_.
  - You _cannot_ add tickets to a sprint that is completed.

---

## ERD Diagrams

### Updated ERD

![Entity Relationship Diagram](./assets/project-erd.jpeg)

### Original ERD

![Entity Relationship Diagram](./assets/old-project-erd.jpeg)

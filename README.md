# Task Management System for Dawscorp

## Created By

- Talon Dunbar
- Alessandro Chiby

---

## Project Overview

This **Task Management System** is designed for the fictional company **Dawscorp** to facilitate task organization, team collaboration, and sprint management.
This system mirrors the functionality of Jira boards by enabling users to create, assign, and manage tikcets across sprints in a collaborative environment.

Key entities in the system include:

- **Users**: Contributors or administrators managing the workflow.
- **Teams**: Groups of users working together on sprints.
- **Tickets**: Divisions of work with types such as Epics, Stories, Tasks, and Bugs.
- **Sprints**: Time-bound collections of task managed by specific teams.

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
  - Set sprint duration on start.
  - Add, remove, and modify sprint tickets.
  - Mark sprints as completed.
    - Choose to set unfinished tickets to next sprint or backlog.

---

## Setup Instructions

Before you begin, ensure the following are installed:

- **PostgreSQL**
- **A SQL client** (pgAdmin, Datagrip)
- **Java JDK**
- **Git**

### Steps to Setup

1. Clone the repository.

```bash
git clone https://gitlab.com/database8552045/taskmanagement.git
cd taskmanagement/sql
```

2. Database Setup

Execute the SQL scripts in your database client **in the following order**:

- `TableCreation.sql`: Sets up the database tables.
- `DataInsert.sql`: Inserts initial data.
- `FunctionCreation.sql`: Creates necessary functions and procedures.

3. Compile and Run the Applicaton

- Navigate to the application directory:

```bash
cd ../code/finalproject/src/main/java/taskmanagement/
```

- Compile the main application file:

```bash
javac App.java
```

- Run the applicaton:

```bash
java App
```

4. Log In

- Use the following credentials to explore functionality:
  - **Standard User**:
    - Username: `db_kid`
    - Password: `dawscorp`
  - **Administrator**:
    - Username: `himi`
    - Pasword: `dawscorp`

---

## Design Choices

- **Admin-Only User Management**
  - Admins are the _only_ users with the ability to add new users.
  - Validation to ensure username, gitlab username, and email do not contain spaces.
  - Validation to ensure email ends in `@dawscorp.qc.ca`.
  - Validation to ensure passwords are 3 or more characters in length.
- **Flexible Assignment**
  - Tickets are automatically assigned reporter on creation.
  - Users can _choose_ to include assignee on ticket creation.
  - Users can _choose_ to assign a team on ticket creation.
  - Ticket will default to unassigned assignee or team otherwise.
- **Sprint Deletion Behaviour**
  - Deleting a sprint automatically unassigns all its tickets and moves them to the backlog.
- **Sprint Completition Behaviour**
  - Completing a sprint is _final_.
  - You _cannot_ add tickets to a sprint that is completed.

---

## ERD Diagrams

### Updated ERD

![Entity Relationship Diagram](./assets/project-erd.jpeg)

### Original ERD

![Entity Relationship Diagram](./assets/old-project-erd.jpeg)

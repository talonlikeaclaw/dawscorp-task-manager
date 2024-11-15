# Task Management System for Dawscorp

## Created By:

- Talon Dunbar
- Alessandro Chiby

## Project Overview

This project is a task management system for the fictional company Dawscorp.
The project includes Users, Teams and the ability to assign or be assigned Tasks to complete Sprints of work.
This mirrors the functionality of Jira boards.

### Users

Users can be contributors or work, administrators for the application. Users can be part of many teams.
They are also able to report or be assigned to tickets.

### Teams

Teams are groups of users with a specific goal in mind that work together to complete sprints.

### Tickets

Tickets are divisions of work. They can have types such as Epics, Stories, Tasks, and Bugs.

### Sprints

Sprints are sets of work to be completed over a set timeline. They are team specific, and made up of tasks.

## Functionality

- **User Management**: Create user accounts, log in, and authenticate admins.
- **Ticket Management**: Create, modify, and assign tickets of various types.
- **Sprint Management**: Set up, start, and complete sprints, move tickets between sprints.

## Setup Instructions

- Prerequisites: PostgreSQL, SQL client, Git, Java, Java JDK.
- Clone the repository.
- Run the scripts in the following order in you DBMS software of choice:
  - `TableCreation.sql`: Sets up the database tables.
  - `DataInsert.sql`: Inserts initial data.
  - `FunctionCreation.sql`: Creates necessary functions and procedures.
- Change directory to `App.java`.
- Compile `App.java`.
  - `javac App.java`.
- Run `App.java`.
  - `java App.java`.
- Log in with your postgres database credentials.
- Log in as user: `db_kid` with password: `dawscorp` to see user functions.
- Logout.
- Log in as user: `himi` with password `dawscorp` to see admin functionality.

## Design Choices

- Admins are the only users with the ability to add new users.
- Ticket description automatically populates with ticket title.
- Tickets can be assigned to assignees and reporters, and/or teams.

## ERD Diagrams

### Updated ERD

![Entity Relationship Diagram](./assets/project-erd.jpeg)

### Original ERD

![Entity Relationship Diagram](./assets/old-project-erd.jpeg)

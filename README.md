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

- Prerequisites: PostgreSQL, SQL client, Git.
- Clone the repository.
- Run the scripts in the following order:
  - `TableCreation.sql`: Sets up the database tables.
  - `DataInsert.sql`: Inserts initial data.
  - `FunctionCreation.sql`: Creates necessary functions and procedures.

## ERD Diagrams

### Updated ERD

![Entity Relationship Diagram](./assets/project-erd.jpeg)

### Original ERD

![Entity Relationship Diagram](./assets/old-project-erd.jpeg)

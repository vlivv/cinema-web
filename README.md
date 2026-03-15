# Cinema Reservation System

This project is a simple Java EE web application for managing cinema reservations.  
It allows users to browse movies, view screenings, and reserve seats in a cinema hall.

The application is built using Java EE technologies and deployed on the WildFly application server.

## Project Structure

The project consists of three modules:

- **cinema** – EAR module that packages the whole application
- **cinema_web** – web module (WAR) containing JSF pages and web configuration
- **cinema_ejb** – EJB module (JAR) containing business logic and DAO classes

## Technologies Used

- Java
- Jakarta EE / Java EE
- JSF (Jakarta Server Faces)
- EJB
- JPA (Hibernate)
- WildFly Application Server
- MariaDB / MySQL
- Maven / Eclipse IDE

## Features

- Movie management
- Screening management
- Cinema hall and seat management
- Ticket reservation
- User and role management

## How to Run

1. Install **WildFly** application server.
2. Configure a **MariaDB/MySQL** database.
3. Create a datasource in WildFly (e.g. `CinemaDS`).
4. Deploy the `cinema.ear` application to the server.
5. Open the application in a browser: http://localhost:8080/cinema
   

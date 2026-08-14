BHotelSystem — Hotel Reservation Management System

A desktop hotel reservation management application built in Java Swing with a MySQL backend, developed as the COM 2301 Project Part A (Hotel Reservation Management System).

The application manages staff accounts, guests, rooms, reservations, room availability and maintenance records through a single tabbed dashboard.

Features

Login / Registration – staff (Manager / Receptionist) accounts with remember-me support

Dashboard – live totals for rooms, available rooms, reservations and revenue, plus recent reservations

Guest Management – add, search, update, delete and list guests

Room Management – add, search, update, delete and list rooms with price, type, status and description

Reservations – book, update and cancel reservations, with automatic night/amount calculation and date-overlap checking

Room Availability – check which rooms are free for a given date range and room type

Maintenance – add, search, update, delete and list maintenance records

Input validation – empty-field checks, email and phone format checks, numeric/date validation

Exception handling – graceful error dialogs instead of crashes

Tech Stack

Layer

Technology

Language

Java 21

GUI

Java Swing (NetBeans Form Designer)

Database

MySQL

Driver

mysql-connector-j (JDBC)

IDE

Apache NetBeans 30

Project Structure

BHotelSystem/
├── lib/
│   └── mysql-connector-j-9.7.0.jar
├── nbproject/              # NetBeans project configuration
├── src/com/bhotel/
│   ├── dao/                # Data Access Objects (JDBC)
│   │   ├── DBConnection.java
│   │   ├── DashboardDAO.java
│   │   ├── GuestDAO.java
│   │   ├── LoginDAO.java
│   │   ├── MaintenanceDAO.java
│   │   ├── ReservationDAO.java
│   │   └── RoomDAO.java
│   ├── gui/                # Swing forms
│   │   ├── Login.java
│   │   ├── Register.java
│   │   └── MainFrame.java
│   └── model/              # Entity classes
│       ├── Guest.java
│       ├── Maintenance.java
│       ├── Reservation.java
│       └── Room.java
└── README.md

Getting Started

Prerequisites

JDK 21 or newer

Apache NetBeans 30 (recommended)

MySQL server on localhost:3306 — via standalone MySQL or XAMPP

Option A — XAMPP (easiest)

Download and install XAMPP.

Open the XAMPP Control Panel and click Start next to MySQL.

Open phpMyAdmin in your browser: http://localhost/phpmyadmin

Click the SQL tab, paste the project's SQL script (creates the hotel_reservation_system database, tables and sample data) and press Go.

XAMPP's MySQL user is root with no password by default. See the "Connection credentials" note below — either set the root password to 1234 or change the password in DBConnection.java.

Option B — Standalone MySQL

Install MySQL Server (Community Server) and start the mysql service.

Load the project SQL script. From a terminal:

mysql -u root -p < path/to/schema.sql

or run the script through phpMyAdmin / MySQL Workbench.

Make sure your MySQL root password matches the value in DBConnection.java (default 1234).

Connection credentials

The app connects using these settings in src/com/bhotel/dao/DBConnection.java:

private static final String URL = "jdbc:mysql://localhost:3306/hotel_reservation_system";
private static final String USER = "root";
private static final String PASSWORD = "1234";

If your MySQL user/password is different (e.g. XAMPP root with an empty password), update USER and PASSWORD here and rebuild.

2. Run the Project

Open NetBeans → File → Open Project → select the BHotelSystem folder.

The MySQL connector jar is already in lib/ and linked in the project's classpath.

Make sure MySQL is running (XAMPP Start button on MySQL, or the Windows service).

Press Run (F6) or right-click the project → Run.

3. Run from the command line (no IDE required)

Windows (PowerShell):

javac -encoding UTF-8 -cp "lib\mysql-connector-j-9.7.0.jar" -d out (Get-ChildItem src -Recurse -Filter *.java).FullName
java -cp "out;lib\mysql-connector-j-9.7.0.jar" com.bhotel.gui.MainFrame

Linux / macOS:

javac -encoding UTF-8 -cp "lib/mysql-connector-j-9.7.0.jar" -d out $(find src -name "*.java")
java -cp "out:lib/mysql-connector-j-9.7.0.jar" com.bhotel.gui.MainFrame

Note: javac will emit warnings about the Java 21 source/target settings — they can be ignored. The app entry point is com.bhotel.gui.MainFrame (which opens the login screen first).

Default Login Accounts

From the sample data:

Username

Password

Role

admin.mgr

hashed_pw_1

Manager

r.mabasa

hashed_pw_2

Receptionist

You can also register a new account from the login screen.

Notes

The payments table exists in the database schema but is not part of the GUI; the assignment scope covers guests, rooms, reservations and availability.

Room prices come from the room_types.base_price column.

Dates must be entered in yyyy-MM-dd format (e.g. 2026-08-01).

Project Deliverables (COM 2301)

This application source code (GitHub repository)

Project report in PDF format (cover page, ERD, class diagram, use case diagram, GUI screenshots, testing, references)

License

For educational purposes — COM 2301 Project Part A.

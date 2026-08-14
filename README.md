# BHotelSystem — Hotel Reservation Management System

A desktop hotel reservation management application built in **Java Swing** with a **MySQL** backend, developed as the **COM 2301 Project Part A** (Hotel Reservation Management System).

The application manages staff accounts, guests, rooms, reservations, room availability and maintenance records through a single tabbed dashboard.

---

## Features

- **Login / Registration** – staff (Manager / Receptionist) accounts with remember-me support
- **Dashboard** – live totals for rooms, available rooms, reservations and revenue, plus recent reservations
- **Guest Management** – add, search, update, delete and list guests
- **Room Management** – add, search, update, delete and list rooms with price, type, status and description
- **Reservations** – book, update and cancel reservations, with automatic night/amount calculation and date-overlap checking
- **Room Availability** – check which rooms are free for a given date range and room type
- **Maintenance** – add, search, update, delete and list maintenance records
- **Input validation** – empty-field checks, email and phone format checks, numeric/date validation
- **Exception handling** – graceful error dialogs instead of crashes

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 21 |
| GUI | Java Swing (NetBeans Form Designer) |
| Database | MySQL |
| Driver | mysql-connector-j (JDBC) |
| IDE | Apache NetBeans 30 |

---

## Project Structure

```text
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

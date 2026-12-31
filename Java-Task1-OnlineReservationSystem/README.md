# Online Reservation System (Task 1)

A desktop train reservation and cancellation application built with **Java Swing**, **JDBC**, and **SQLite** for the **Oasis Infobyte Java Development Internship**.

## Features

- **User Authentication**
  - Login form verifying credentials against salted SHA-256 password hashes stored in SQLite.
  - Access denied message on invalid credentials.
  - Account registration dialog for creating new passenger accounts.
- **Reservation Form**
  - Fields for passenger name, train number, auto-populated train name, class type, date of journey, source station, and destination station.
  - Typing a valid train number automatically fills in the train name (and suggests its default route). A **Browse Trains** picker lists all seeded trains.
  - Full input validation: required fields, numeric 4–6 digit train numbers, strict `YYYY-MM-DD` date checking, past-date rejection, and source ≠ destination validation.
  - Generates a unique PNR (e.g., `PNR4829103`), saves the reservation with `PreparedStatement`, and shows a confirmation dialog with booking details.
- **Cancellation Form**
  - Enter a PNR number and click **Fetch Booking** to retrieve and inspect full reservation details.
  - **Confirm Cancellation** triggers an `"Are you sure?"` confirmation prompt before deleting the record from SQLite.
- **Bookings Tab**
  - Lists saved reservations in a table (filtered to the signed-in user by default, with a toggle for all bookings) and lets you jump directly to the cancellation tab for any selected row.

## Demo Accounts

The database (`reservation_system.db`) is created and seeded automatically on first launch:

| Username | Password | Role |
|---|---|---|
| `demo` | `demo123` | Demo Passenger |
| `admin` | `admin123` | System Administrator |

## Sample Train Numbers

| Train No | Train Name | Route |
|---|---|---|
| `12951` | Mumbai Rajdhani Express | Mumbai Central → New Delhi |
| `12301` | Howrah Rajdhani Express | Howrah Junction → New Delhi |
| `12009` | Mumbai Shatabdi Express | Mumbai Central → Ahmedabad Junction |
| `12627` | Karnataka Express | KSR Bengaluru → New Delhi |
| `12723` | Telangana Express | Hyderabad Deccan → New Delhi |
| `22436` | Vande Bharat Express | New Delhi → Varanasi Junction |

*(6 additional trains are seeded in `DatabaseManager.java`.)*

## Tech Stack

- **Language:** Java 21
- **GUI:** Java Swing
- **Database:** SQLite (`org.xerial:sqlite-jdbc`) via JDBC with `PreparedStatement`
- **Build Tool:** Apache Maven (with `maven-shade-plugin` for a runnable JAR)

## Project Structure

```text
Java-Task1-OnlineReservationSystem/
├── pom.xml
├── run.bat
├── README.md
└── src/main/java/com/oasis/reservation/
    ├── Main.java
    ├── db/
    │   ├── DatabaseManager.java
    │   ├── UserDAO.java
    │   ├── TrainDAO.java
    │   └── ReservationDAO.java
    ├── model/
    │   ├── User.java
    │   ├── Train.java
    │   └── Reservation.java
    ├── ui/
    │   ├── LoginFrame.java
    │   ├── RegisterDialog.java
    │   ├── MainFrame.java
    │   ├── ReservationPanel.java
    │   ├── CancellationPanel.java
    │   └── BookingsPanel.java
    └── util/
        ├── PasswordUtil.java
        ├── ValidationUtil.java
        └── UiTheme.java
```

## How to Run

### Using Maven

```bash
cd Java-Task1-OnlineReservationSystem
mvn package
java -jar target/online-reservation-system-1.0.0.jar
```

Or run directly with the exec plugin:

```bash
mvn exec:java
```

### On Windows

Double-click or run `run.bat` inside `Java-Task1-OnlineReservationSystem/`.

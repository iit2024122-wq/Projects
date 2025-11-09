# Bus Booking System

A desktop bus reservation application built with Java 17, Swing, and SQLite. It provides user authentication, bus search and booking workflows, admin management panels, and rich seed data for inter-city routes across India.

## Prerequisites

- **Java Development Kit (JDK) 17**
- **Apache Maven 3.9.9** (bundled under `tools/apache-maven-3.9.9`) with access to the internet to fetch dependencies
- **Windows PowerShell** (project scripts and commands assume PowerShell syntax)

> Maven is already vendored in the repository. Ensure the JDK is available on your `PATH` (e.g., via `java -version`).

## Building the Application

1. Open a PowerShell terminal in the project root 
2. Run the Maven wrapper build:

   ```powershell
   .\tools\apache-maven-3.9.9\bin\mvn.cmd clean package
   ```

   This compiles sources and produces a self-contained runnable JAR at `target\bus-booking-system-1.0-SNAPSHOT.jar`.

## Running the Application

After a successful build (or using the previously built artifact), launch the application:

```powershell
java -jar target\bus-booking-system-1.0-SNAPSHOT.jar
```

The first launch initializes the embedded SQLite database (`busbooking.db`) inside the project directory. It creates required tables, seeds an administrator account, and inserts sample bus routes across major Indian cities.

## Default Credentials

- **Admin**: `admin` / `admin123`
- **Standard User**: register via the login dialog or use seeded users (refer to `DatabaseInitializer.java` for the latest seed data).

## Key Features

- **User Authentication**: Register new users, login, and manage profiles.
- **Bus Search & Booking**: Filter by source/destination, view schedules, choose seats, and complete bookings.
- **Live Updates**: My Bookings tab refreshes immediately after each reservation.
- **Admin Tools**: Manage buses, view all bookings, and oversee user accounts.
- **Rich Seed Data**: Pre-populated inter-capital routes for easy testing.

## Project Structure

```
src/main/java/com/busbooking/
  db/                # Database connection & initialization
  dao/               # Data access interfaces and implementations
  model/             # Entity classes (User, Bus, Booking)
  service/           # Business logic for bookings, users, buses
  ui/                # Swing-based user interface components
resources/
  db/schema.sql      # Schema definition
  logback.xml        # Logging configuration
```

## Troubleshooting

- **Build Fails to Clean**: Ensure the application is closed before rerunning `mvn clean` (Windows locks the shaded JAR while running).
- **Database Locked Errors**: Confirm no other instances of the app or external tools are holding the SQLite file.
- **Missing JDK**: Install or configure JDK 17 and verify with `java -version`.

## Development Tips

- Use an IDE with Swing preview support for faster UI iterations.
- Log files reside under `logs/` and are managed by Logback.
- To reset seed data, delete `busbooking.db` and relaunch the app; the initializer will recreate the database.

## License

This project is intended for educational and demonstration purposes. Update this section with an appropriate license if you plan to distribute or open-source the application.

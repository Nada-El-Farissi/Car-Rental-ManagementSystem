
# Car Rental Management System

A desktop application developed using Java Swing and MySQL for managing customers, vehicles and rental operations.

This project was refactored as part of the Software Engineering course at Mohammed VI Polytechnic University.

- [Original project by Aivan Tuquero](https://github.com/aivantuquero/Car-Rental-ManagementSystem)
- [Refactoring documentation and metrics](REFACTORING_README.md)

## Technologies

- Java 17
- Java Swing
- MySQL
- Maven
- BCrypt
- JUnit
- Docker Compose
- GitHub Actions

## Installation

### Prerequisites

- Java 17
- Maven
- IntelliJ IDEA
- MySQL or Docker

### 1. Clone the repository

```bash
git clone https://github.com/Nada-El-Farissi/Car-Rental-ManagementSystem.git
cd Car-Rental-ManagementSystem
```

### 2. Open and build the project

Open the project in IntelliJ IDEA using the `pom.xml` file.

Run the following command from the project root:

```bash
mvn compile
```

Maven automatically manages the required dependencies. No manual JAR configuration is necessary.

### 3. Configure the database

Choose one of the following database setup options.

#### Option A — Local MySQL

Create a MySQL database named `rentcar_db` and import:

`Car Rental System/database/dumpFile.sql`

In IntelliJ IDEA, go to Run → Edit Configurations and configure the following environment variables for `AdminSetup` and `login`:

| Variable | Value |
|---|---|
| DB_USER | Your MySQL username |
| DB_PASSWORD | Your MySQL password |
| DB_URL | jdbc:mysql://localhost/rentcar_db |

The database connection is managed by the `DatabaseConnection` class. No Java source code modification is required.

#### Option B — Docker (Recommended)

Make sure Docker is installed and running.

Copy the environment configuration template:

```bash
cp .env.example .env
```

Replace the placeholder values in `.env` with your chosen passwords.

Start the database:

```bash
docker compose up -d
```

The database and its tables are automatically initialized during the first container startup.

Configure the following environment variables in the IntelliJ run configurations for `AdminSetup` and `login`:

| Variable | Value |
|---|---|
| DB_URL | jdbc:mysql://localhost:3307/rentcar_db |
| DB_USER | carrental |
| DB_PASSWORD | The MYSQL_PASSWORD value defined in .env |

The `.env` file is excluded from version control to protect database credentials.

To stop the database:

```bash
docker compose down
```

Database records are preserved through a persistent Docker volume.

Do not use `docker compose down -v` unless you intentionally want to delete the stored database data.

## Running the Application

### Initial administrator setup

For a new database installation:

1. Run `AdminSetup.java` with the configured environment variables.
2. Choose an administrator username and password.

The password is hashed using BCrypt before being stored in the database.

Administrator setup is only required when creating an account.

### Login

1. Run `login.java` with the configured environment variables.
2. Enter the administrator credentials.
3. After successful authentication, the dashboard opens.

## Features

### Dashboard

Provides access to customer management, car management and rental operations.

### Manage Customers

- Register customers.
- Search and display customer information.
- Update customer information.
- Delete customers.

### Manage Cars

- Register, search, update and delete vehicles.
- Display vehicle availability and renter information.
- Mark returned vehicles as available.
- Validate daily rental prices.

### Rent a Car

- Display registered customers and available vehicles.
- Book a vehicle using the customer ID and car ID.
- Prevent booking vehicles that are no longer available.

## Automated Testing

The project uses JUnit for unit and integration testing.

### Unit tests

Run:

```bash
mvn test
```

Database integration tests are skipped when the required test database configuration is absent.

### Integration tests

Create a separate MySQL database named `rentcar_test_db` and import `Car Rental System/database/dumpFile.sql`.

Configure the following environment variables in the terminal:

| Variable | Value |
|---|---|
| DB_URL | jdbc:mysql://localhost/rentcar_test_db |
| DB_USER | Your MySQL username |
| DB_PASSWORD | Your MySQL password |

Run:

```bash
mvn clean test
```

The separate test database prevents automated tests from modifying application data.

### Test results

| Test category | Passed tests |
|---|---:|
| Authentication unit tests | 4 |
| Car validation unit tests | 3 |
| Customer repository integration tests | 2 |
| Car repository and rental integration tests | 4 |
| **Total** | **13** |

All 13 automated tests passed with zero failures, errors or skipped tests when the test database was configured.

## Continuous Integration

GitHub Actions automatically builds and tests the application on every push to the main branch and every pull request targeting main.

The pipeline:

1. Configures Java 17.
2. Starts an isolated MySQL container.
3. Initializes the test database.
4. Builds the application and executes the automated tests.

The pipeline uses:

```bash
mvn -B clean verify
```

- [Workflow configuration](.github/workflows/ci.yml)
- [GitHub Actions results](https://github.com/Nada-El-Farissi/Car-Rental-ManagementSystem/actions)

## Refactoring Documentation

The identified problems, applied design principles, Facade design pattern, refactoring decisions and before/after software metrics are documented in:

[REFACTORING_README.md](REFACTORING_README.md)

## Credits

Original application developed by Aivan Tuquero.

Refactored by Nada El Farissi as part of the Software Engineering course, College of Computing, Mohammed VI Polytechnic University.

Academic year 2026–2027.

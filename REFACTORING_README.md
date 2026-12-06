
# Car Rental Management System — Refactoring Documentation

## 1. Objectives

The objective of this project is to improve the internal quality of an existing Java Swing and MySQL application while preserving its functionality and correcting identified bugs.

The refactoring focuses on:

- Identifying and reducing code smells.
- Applying SOLID and pragmatic design principles.
- Improving separation of concerns, cohesion and coupling.
- Improving maintainability, readability and testability.

## 2. Initial Code Analysis

The original application contains five main classes: `login`, `dashboard`, `CustomerPanel`, `CarsPanel` and `RentPanel`.

The following problems were identified:

| Problem | Affected classes | Principle or code smell |
|---|---|---|
| Presentation mixed with authentication logic | login | SRP |
| Presentation mixed with database operations | CustomerPanel, CarsPanel, RentPanel | SRP, low cohesion |
| Repeated database connection methods | CustomerPanel, CarsPanel, RentPanel | DRY |
| Hardcoded credentials | login and database-connected panels | Security |
| Public JFrame attributes | All five GUI classes | Encapsulation, information hiding |
| Long initialization methods | CustomerPanel, CarsPanel, RentPanel | Long Method |
| Repeated field-clearing operations | CustomerPanel, CarsPanel | DRY |
| Unclear variable names | GUI classes | POLA |
| Improper JDBC resource management | Database-connected panels | Resource management |
| Direct dependencies between GUI classes | GUI classes | Tight coupling |

A functional bug was also identified in the rental process: the booking operation did not verify whether a vehicle was still available.

## 3. Before-Refactoring Metrics

The original application was analysed using MetricsReloaded in IntelliJ IDEA.

### 3.1 Class Complexity

![Class complexity](screenshots/before-class-complexity.png)

### 3.2 Method Complexity

![Method complexity](screenshots/before-method-complexity.png)

### 3.3 Project Complexity

![Project complexity](screenshots/before-project-complexity.png)

### 3.4 Method Lines of Code

![Method LOC](screenshots/before-method-loc.png)

### 3.5 Class Lines of Code

![Class LOC](screenshots/before-class-loc.png)

### 3.6 Project Lines of Code

![Project LOC](screenshots/before-project-loc.png)

## 4. Refactoring Process

An incremental approach was followed. Each modification addresses an identified problem, and the affected functionality was verified throughout the process.

### 4.1 Centralizing Database Connections

**Problem:** Three GUI classes contained duplicated database connection logic and hardcoded credentials.

**Solution:** Introduced a dedicated `DatabaseConnection` class with a static `getConnection()` method. Database configuration is provided through the environment variables `DB_USER`, `DB_PASSWORD` and the optional `DB_URL`.

**Justification:** Centralizing connection logic applies DRY and SRP. Externalizing credentials improves security and allows database configuration without modifying Java source files.

### 4.2 Authentication Refactoring

**Problem:** The login class combined presentation and authentication logic and used hardcoded administrator credentials.

**Solution:**

- Introduced `AuthenticationService` to verify credentials.
- Created the `UserRepository` interface and its `MySQLUserRepository` implementation.
- Added a users table and BCrypt password hashing.
- Introduced `AdminSetup` for administrator account creation.

**Justification:** Separating presentation, authentication and data access applies SRP and improves cohesion. Depending on repository interfaces applies DIP, while constructor-based Dependency Injection allows authentication to be tested independently of MySQL.

### 4.3 Customer Management Refactoring

**Problem:** CustomerPanel combined GUI management, SQL operations and JDBC resource management.

**Solution:**

- Introduced `Customer`, `CustomerRepository` and `MySQLCustomerRepository`.
- Moved SQL operations outside the GUI.
- Used try-with-resources to automatically close JDBC resources.
- Introduced `clearFields()` to reduce duplicated code.

**Justification:** Separating responsibilities applies SRP, abstraction and modularity. Hiding SQL implementation details reduces coupling, while centralizing repeated operations applies DRY.

### 4.4 Car Management Refactoring

**Problem:** CarsPanel contained SQL operations, long methods, duplicated code and unclear variable names.

**Solution:**

- Introduced `Car`, `CarRepository` and `MySQLCarRepository`.
- Moved database operations outside the GUI.
- Extracted button actions into dedicated methods.
- Centralized form resetting and table refreshing.
- Improved variable naming and JDBC resource management.

**Justification:** These changes apply SRP, DRY and POLA. Separating responsibilities improves cohesion, while smaller methods improve readability and maintainability.

### 4.5 Rental Management Refactoring

**Problem:** RentPanel combined presentation, business logic and database access. Vehicles could also be booked when they were no longer available.

**Solution:** Applied the Facade design pattern by introducing `RentalService`.

The pattern participants are:

- **Client:** RentPanel.
- **Facade:** RentalService.
- **Subsystem:** CarRepository, CustomerRepository and their implementations.

The GUI performs booking through a single method:

```java
rentalService.bookCar(carId, customerId);
```

RentalService coordinates input validation, customer verification and vehicle booking.

A conditional SQL update prevents double booking by checking vehicle availability directly during the update. Rental status changes are restricted to booking and return operations.

**Justification:** The Facade pattern simplifies the booking interface and reduces coupling. Separating business logic from presentation applies SRP, while depending on repository interfaces applies DIP.

### 4.6 Rental Price Validation

**Problem:** The application accepted zero and negative rental prices.

**Solution:** Added validation in the Car class to reject non-positive prices when a price is provided.

**Justification:** Encapsulation ensures that the model protects the validity of its own data independently of the GUI.

This modification was implemented using Test-Driven Development (TDD).

### 4.7 GUI Encapsulation

**Problem:** All five GUI classes exposed their JFrame attributes publicly.

**Solution:** Made the attributes private and introduced a public `showWindow()` method.

Before:

```java
window.frame.setVisible(true);
```

After:

```java
window.showWindow();
```

**Justification:** This applies encapsulation, information hiding and abstraction by exposing the required operation without exposing the internal JFrame object.

Hardcoded button colors were also removed to improve compatibility with the platform's default Swing appearance.

## 5. Build and Infrastructure

### 5.1 Maven

Maven was introduced to automate compilation, dependency management, packaging and testing.

The project uses Java 17, MySQL Connector/J, BCrypt and JUnit.

The original rs2xml dependency was replaced with Swing's DefaultTableModel and removed from the project, simplifying dependency management in accordance with KISS.

### 5.2 Docker

Docker Compose provides a reproducible MySQL 8.4 environment.

- Automatic database initialization through the SQL script.
- Persistent volume for database records.
- Externalized credentials through a local `.env` file.
- Port 3307 to avoid conflicts with local MySQL installations.

Only the database was containerized, allowing the Swing application to run directly in the desktop environment.

Database connectivity and persistence were successfully verified.

### 5.3 Continuous Integration

GitHub Actions automatically builds and tests the application on pushes to main and pull requests targeting main.

The workflow:

1. Configures Java 17.
2. Starts an isolated MySQL container.
3. Initializes the test database.
4. Executes the Maven build and automated tests.

```bash
mvn -B clean verify
```

The workflow is defined in `.github/workflows/ci.yml`.

![Successful CI execution](screenshots/ci-build-success.png)

Continuous Deployment was not implemented because the project does not require automated releases or deployment to a production environment.

### 5.4 Web Services and API

A REST API was not introduced because the application is a standalone desktop system without a requirement to expose its functionality to remote clients.

This decision follows the KISS and YAGNI principles.

## 6. Software Testing

### 6.1 Test-Driven Development

TDD was applied during authentication development and rental price validation.

For rental price validation, the Red-Green-Refactor cycle was followed:

- **Red:** Write tests for positive, zero and negative prices. The invalid-price tests initially failed.
- **Green:** Implement validation until all tests pass.
- **Refactor:** Reuse the validation logic during object construction.

### 6.2 Unit Testing

AuthenticationService was tested using a repository stub, allowing authentication logic to be tested independently of MySQL.

The Car model was also tested independently to verify rental price validation.

### 6.3 Integration Testing

Integration tests verify customer and car database operations, vehicle availability, booking and return operations.

A separate database, `rentcar_test_db`, prevents tests from modifying application data.

### 6.4 Final Test Results

| Test category | Tests | Passed |
|---|---:|---:|
| Authentication | 4 | 4 |
| Customer repository | 2 | 2 |
| Car repository and rental operations | 4 | 4 |
| Rental price validation | 3 | 3 |
| **Total** | **13** | **13** |

All 13 automated tests passed with zero failures, errors or skipped tests.

Manual testing was also performed to verify authentication, GUI navigation and management panel functionality.

## 7. After-Refactoring Metrics

The final application was analysed using MetricsReloaded. Test sources were excluded from the measurements.

### 7.1 Class Complexity

![Class complexity](screenshots/after-class-complexity.png)

### 7.2 Method Complexity

![Method complexity](screenshots/after-method-complexity.png)

### 7.3 Project Complexity

![Project complexity](screenshots/after-project-complexity.png)

### 7.4 Method Lines of Code

![Method LOC](screenshots/after-method-loc.png)

### 7.5 Class Lines of Code

![Class LOC](screenshots/after-class-loc.png)

### 7.6 Project Lines of Code

![Project LOC](screenshots/after-project-loc.png)

## 8. Before and After Comparison

| Metric | Before | After |
|---|---:|---:|
| Java source LOC | 978 | 1430 |
| Average class LOC | 180.80 | 94.57 |
| Average cyclomatic complexity | 2.32 | 1.94 |
| Total cyclomatic complexity | 51 | 155 |
| Average WMC reported by MetricsReloaded | 9.40 | 8.86 |
| CarsPanel.initialize() LOC | 245 | 138 |
| RentPanel.initialize() LOC | 90 | 10 |
| CustomerPanel.initialize() LOC | 198 | 207 |
| Duplicated connection methods | 3 | 0 |

### 8.1 Results Analysis

- Average class size decreased by 47.7%.
- Average cyclomatic complexity decreased by 16.4%.
- Average WMC decreased by 5.7%.
- CarsPanel.initialize() was reduced by 43.7%.
- RentPanel.initialize() was reduced by 88.9%.
- Duplicated database connection implementations were eliminated.

Total code size and total cyclomatic complexity increased alongside the introduction of new classes, authentication mechanisms, validation logic and booking safeguards.

The objective was not simply to reduce the number of lines but to distribute responsibilities across smaller and more focused components.

### 8.2 Remaining Limitations

CustomerPanel.initialize() remains relatively long, and GUI classes remain directly dependent on one another.

These represent possible areas for future improvement.

## 9. Conclusion

The refactoring improved separation of concerns, encapsulation, cohesion and maintainability by applying SOLID and pragmatic design principles.

The Facade pattern simplified the booking workflow, while repository interfaces separated database access from presentation and business logic.

Maven, automated testing, GitHub Actions and Docker provide a more reproducible development environment.

The application preserves its main functionality, and all 13 automated tests pass successfully.

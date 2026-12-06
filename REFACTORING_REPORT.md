# Refactoring Report

## 1. Refactoring Objectives

The objective of this project is to improve the application's code while preserving its functionality by:

- Identifying and eliminating code smells.
- Applying SOLID principles.
- Improving the architecture of the software and separation of concerns.
- Improving code readability, maintainability and testability.
- Reducing code duplication.

## 3. Initial Code Analysis

Before refactoring, we analyze the existing classes to identify design and implementation problems.

### 3.1 login.java

This class is responsible for displaying the login interface and authenticating users.

Identified problems:

- Encapsulation: the "frame" attribute is public instead of private.
- Hardcoded credentials: the username and password are directly written in the source code, which is insecure.
- SRP violation: authentication logic and GUI management are handled by the same class, although they have different reasons to change.
- POLA: there are variable names such as "lblNewLabel_1" that do not clearly reflect their purpose.

### 3.2 dashboard.java

This class is responsible for displaying the main menu and navigating between application windows.

Identified problems:

- Encapsulation: the "frame" attribute is public instead of private.
- POLA: some variable names do not clearly reflect the purpose of the GUI components.
- Duplicated code (DRY violation): similar navigation logic is repeated in the button listeners.
- Tight coupling: the dashboard directly creates instances of other GUI classes.

### 3.3 CustomerPanel.java

This class manages customer creation, searching, updating and deletion.

Identified problems:

- Encapsulation: the "frame" attribute is public instead of private.
- SRP violation: GUI management and database operations are handled by the same class.
- Long method: the "initialize()" method is too long.
- Duplicated code (DRY violation): the code responsible for clearing input fields is repeated.
- Hardcoded credentials: database credentials are directly written in the "Connect()" method.
- Resource management: JDBC resources are not properly closed.
- Poor exception handling: some SQL exceptions are ignored.
- POLA: some variable and method names do not clearly reflect their purpose.

### 3.4 CarsPanel.java

This class manages car creation, searching, updating, deletion and availability.

Identified problems:

- Encapsulation: the "frame" attribute is public instead of private.
- SRP violation: GUI management and database operations are handled by the same class.
- Long method: the "initialize()" method is too long.
- Duplicated code (DRY violation): the "Connect()" method is identical to the one in CustomerPanel.java.
- Duplicated code (DRY violation): the code responsible for clearing input fields is repeated.
- Hardcoded credentials: database credentials are directly written in the "Connect()" method.
- Resource management: JDBC resources are not properly closed.
- Poor exception handling: some SQL exceptions are ignored.
- POLA: some variable names do not clearly reflect their purpose.

### 3.5 RentPanel.java

This class manages car rental operations and displays registered customers and available cars.

Identified problems:

- Encapsulation: the "frame" attribute is public instead of private.
- SRP violation: GUI management, business logic and database operations are handled by the same class.
- Long method: the "initialize()" method is too long.
- Duplicated code (DRY violation): the "Connect()" method is identical to the one in CustomerPanel.java and CarsPanel.java.
- Hardcoded credentials: database credentials are directly written in the "Connect()" method.
- Resource management: JDBC resources are not properly closed.
- POLA: some variable names do not clearly reflect their purpose.
- Logic problem: the booking operation does not verify that the selected car is still available, it only checks the ID.

## 4. Before-Refactoring Metrics

The original code was analysed using MetricsReloaded in IntelliJ IDEA.

### 4.1 Class Complexity

![Class complexity](screenshots/before-class-complexity.png)

### 4.2 Method Complexity

![Method complexity](screenshots/before-method-complexity.png)

### 4.3 Project Complexity

![Project complexity](screenshots/before-project-complexity.png)

### 4.4 Method Lines of Code

![Method LOC](screenshots/before-method-loc.png)

### 4.5 Class Lines of Code

![Class LOC](screenshots/before-class-loc.png)

### 4.6 Project Lines of Code

![Project LOC](screenshots/before-project-loc.png)

### 4.7 Code Duplication

By manually analyzing the code, the following duplications are identified:

- The same database connection method appears in three classes.
- Input field clearing is repeated in customer and car management operations.
- Similar navigation logic is repeated across GUI classes.


## 6. Refactoring Process


### 6.1 Migration to Maven

Objective:
- Standardize the build process.
- Simplify dependency management.
- Prepare the project for automated testing and CI/CD.

Changes made:
- Created a "pom.xml" file.
- Configured Java 17 and the existing project dependencies.
- Added JUnit for automated testing.
- Preserved the existing source directory structure.
- Created a ".gitignore" file to exclude generated files and local IDE configurations.

Design choice:
The rs2xml library is temporarily referenced as a local dependency to preserve the existing functionality during the migration.

Verification:
Both "mvn compile" and "mvn test" completed successfully. No automated tests have been implemented yet.

The application was also launched successfully after the Maven migration.


### 6.2 Centralizing Database Connections

Problems addressed:
- Duplicated database connection code (DRY violation).
- SRP violation.
- Hardcoded database credentials.

Changes made:
- Created a new class named DatabaseConnection.
- Centralized the database connection logic in the static "getConnection()" method.
- Replaced the duplicated connection implementations in CustomerPanel, CarsPanel and RentPanel with a call to this method.
- Externalized database credentials using environment variables (DB_USER and DB_PASSWORD).
- Removed the unnecessary explicit JDBC driver loading.

Testing:
All three panels were opened successfully before and after refactoring.

### 6.3 Refactoring Authentication

Problems addressed:
- SRP violation: authentication logic was directly implemented in the GUI.
- Hardcoded login credentials.

Changes made:
- Created an AuthenticationService class responsible for verifying credentials.
- Created a UserRepository interface and its MySQLUserRepository implementation.
- Added a "users" table to the database.
- Integrated BCrypt to store hashed passwords instead of plain text passwords.
- Created an AdminSetup utility for initial administrator account creation.
- Updated login.java to delegate authentication to AuthenticationService.

Principles applied:
- Single Responsibility Principle (SRP).
- Dependency Inversion Principle (DIP).
- Dependency Injection.
- Repository design pattern.
- Reuse principle through the BCrypt library.

Testing:
- Applied TDD to the authentication service.
- All four JUnit tests passed.
- Manual integration testing of the login interface, authentication service and database was performed.


### 6.4 Separating Customer Database Operations from the GUI

Problems addressed:
- SRP violation: GUI management and database operations were handled by the same class.
- Improper management of JDBC resources.
- Duplicated code for clearing input fields.
- Dependency on the rs2xml library.

Changes made:
- Created a Customer model to encapsulate customer data.
- Created a CustomerRepository interface and its MySQLCustomerRepository implementation.
- Moved all customer SQL operations outside CustomerPanel.
- Used try-with-resources to automatically close JDBC resources.
- Replaced DbUtils with the standard Java Swing DefaultTableModel.
- Extracted the repeated field-clearing code into a clearFields() method.
- Removed unnecessary JDBC attributes and the Connect() method from CustomerPanel.

Principles applied:
- Single Responsibility Principle (SRP).
- Dependency Inversion Principle (DIP).
- Repository design pattern.
- Encapsulation.
- DRY principle.
- Extract Method refactoring technique.

Testing:
- All four existing authentication unit tests passed.
- Customer creation, search, update, deletion and display were manually tested successfully.
- Created a separate test database named rentcar_test_db to isolate test data from application data.
- Made the database URL configurable through the optional DB_URL environment variable.
- Added two integration tests covering customer retrieval, creation, search, update and deletion.
- All six automated tests passed successfully.

### 6.5 Continuous Integration with GitHub Actions

Objectives:
- Automate the build and testing process.
- Detect regressions early.
- Verify that the project builds independently of the local development environment.

Changes made:
- Created a GitHub Actions workflow in `.github/workflows/ci.yml`.
- Configured automatic execution on pushes to main and pull requests targeting main.
- Configured Java 17 and Maven.
- Introduced a temporary MySQL Docker container for integration testing.
- Automated test database initialization and execution of unit and integration tests.

Verification:
The first workflow execution completed successfully in 50 seconds. All six automated tests passed, with zero failures, errors or skipped tests.

![Successful CI execution](screenshots/ci-build-success.png)


### 6.6 Database Containerization with Docker

Objectives:
- Simplify database installation and configuration.
- Provide a consistent and reproducible database environment.
- Reduce dependencies on local MySQL installations.

Changes made:
- Created a docker-compose.yml configuration using MySQL 8.4.
- Automated database initialization using the existing SQL script.
- Configured a persistent Docker volume.
- Externalized database credentials using a .env file.
- Updated .gitignore to exclude the .env file.
- Configured port 3307 to avoid conflicts with existing local MySQL installations.

Design choice:
Only the database was containerized because the Java Swing application requires a desktop graphical environment.

The existing configurable database connection was reused without additional Java code modifications.

Verification:
- The MySQL container was successfully started.
- The application successfully connected to the containerized database.
- Authentication and management panel access were verified.
- The administrator account remained available after removing and recreating the container, confirming data persistence.

### 6.7 Car Management Refactoring

**Initial problems:**
- Direct SQL operations inside the GUI.
- Mixed presentation and data access responsibilities.
- Duplicated code for refreshing the table and clearing input fields.
- Long initialization method.
- Unclear variable names.
- Dependency on DbUtils.

**Changes implemented:**
- Introduced a mutable Car model with an immutable identifier.
- Created the CarRepository interface and MySQLCarRepository implementation.
- Transferred all six database operations from CarsPanel to the repository.
- Introduced try-with-resources for database resource management.
- Replaced DbUtils with DefaultTableModel.
- Extracted button actions into dedicated methods.
- Centralized form resetting and table refreshing.
- Improved naming and input validation.

**Principles and patterns applied:**
- Single Responsibility Principle (SRP).
- Separation of Concerns.
- Encapsulation.
- Don't Repeat Yourself (DRY).
- Repository Design Pattern.

**Verification:**
Three integration tests were added to verify car retrieval, CRUD operations and rental availability management.

The availability test confirms that returning a car removes the assigned renter while preserving the last rental date.

All nine automated tests passed without failures, errors or skipped tests.

### 6.8 Rental Management Refactoring

**Initial problems:**
- Direct SQL operations inside RentPanel.
- Business logic mixed with presentation logic.
- Possibility of double booking.
- Inconsistent rental status and customer assignment.
- Dependency on the external rs2xml library.

**Changes implemented:**
- Introduced RentalService to manage booking rules and validation.
- Extended CarRepository with available car retrieval and booking operations.
- Reused CustomerRepository.
- Prevented double booking through a conditional SQL update.
- Prevented manual modification of rental status.
- Separated GUI initialization into smaller methods.
- Replaced DbUtils with DefaultTableModel.
- Removed the rs2xml dependency from Maven and deleted its JAR file.

**Principles applied:**
- Single Responsibility Principle.
- Dependency Inversion Principle.
- Dependency Injection.
- Repository Pattern.
- Separation of Concerns.
- Code reuse.

**Verification:**
Added an integration test covering successful booking, invalid customer ID rejection, repeated booking prevention and car return.

All ten automated tests passed locally, and Maven successfully packaged the application without the rs2xml dependency.

### 6.9 Test-Driven Development and Test Coverage

TDD was applied to rental price validation by writing
JUnit tests before implementing the validation logic.

The tests cover positive, negative and zero rental
prices using equivalence partitioning and boundary
value testing.

The validation logic was then implemented in the Car
class to satisfy the tests.

The automated test suite covers authentication,
customer management, car management, rental operations
and price validation.

All 13 automated tests passed successfully.

### 6.10 GUI Encapsulation and Button Visibility

- Changed public JFrame attributes to private in all five GUI classes.
- Introduced a public showWindow() method to control window visibility.
- Replaced direct access to JFrame attributes with method calls.
- Removed hardcoded button colors to improve compatibility with platform-specific Swing appearance.
- Preserved existing application functionality and navigation.


## 7. After-Refactoring Metrics

The final application was analysed using MetricsReloaded.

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
| Average WMC | 9.40 | 8.86 |
| CarsPanel.initialize() LOC | 245 | 138 |
| RentPanel.initialize() LOC | 90 | 10 |
| CustomerPanel.initialize() LOC | 198 | 207 |
| Duplicated connection methods | 3 | 0 |

### 8.1 Results Analysis

The average class size decreased by 47.7%, while
the average cyclomatic complexity decreased by 16.4%.

The initialization methods of CarsPanel and RentPanel
were significantly reduced through method extraction
and separation of responsibilities.

The total code size and total cyclomatic complexity
increased alongside the introduction of new classes,
validation logic, authentication and booking safeguards.

Database access and business logic are now separated
from presentation logic, improving maintainability
and testability.

### 8.2 Remaining Limitations

As we can see, CustomerPanel.initialize() remains relatively long
and could benefit from further method extraction.

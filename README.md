# Car-Rental-ManagementSystem
A Car Rental Management System built in Eclipse IDE using JAVA Swing and MYSQL


> This project was built using JavaSE 15 and has a compiler compliance level of JavaSE 11.


## How to install

1. Clone the original project using: `https://github.com/aivantuquero/Car-Rental-ManagementSystem.git`. 

Clone the refactored project using: `https://github.com/Nada-El-Farissi/Car-Rental-ManagementSystem.git`.

2. Create a MySQL database named `rentcar_db` and import the `dumpFile.sql` file located in `Car Rental System/database`.

   Configure the following environment variables in IntelliJ IDEA under Run → Edit Configurations, in the run configuration used to launch the application:

    - DB_USER: your MySQL username.
    - DB_PASSWORD: your MySQL password.

   The database connection is now managed by the DatabaseConnection class. No modification of the Java source code is required.


3. Make sure Java 17 and Maven are installed.

4. Open the project in IntelliJ IDEA and load it as a Maven project using the `pom.xml` file.

5. Run `mvn compile` from the project root to build the application.

   Maven manages all required project dependencies.
   No manual JAR configuration is required.



## How to use

### Initial administrator setup

For a new database installation:

1. Configure DB_USER and DB_PASSWORD in the IntelliJ run configuration for AdminSetup.
2. Run `AdminSetup.java`.
3. Choose an administrator username and a strong password.

The password is hashed using BCrypt before being stored in the database.

### Running the application

1. Run `login.java`.
2. Enter the administrator credentials created during the initial setup.
3. After successful authentication, the dashboard opens.

Administrator setup is only required when creating an account, not every time the application is launched.
     
# Features


## The dashboard

![image](https://user-images.githubusercontent.com/54162088/121797234-8e7e6f00-cc51-11eb-9f26-65e7bd50e325.png)

-The dashboard features three buttons namely, Manage Customers, Manage Cars, and Rent a car.

### Manage Customers
![image](https://user-images.githubusercontent.com/54162088/121797475-ebc6f000-cc52-11eb-8c9c-79c3a68fac43.png)

-This section of the system is where you access and register your customers.

### Manage Cars
![image](https://user-images.githubusercontent.com/54162088/121797503-2df03180-cc53-11eb-80f4-65fd2facbbad.png)

-This section of the system overlooks the whole system by showing all cars and their renter's name (if booked). This is also where you mark cars as available if the renter has given them back. This process can be done by searching the Car ID and clicking "Mark As Available"

-You can also register, delete, and edit cars in this section.

### Rent A Car
![image](https://user-images.githubusercontent.com/54162088/121798447-08febd00-cc59-11eb-86e8-30a7a28ab889.png)

-This section lets you book a car by choosing the customer ID and the desired car from the available cars.
-The right table only shows the available cars.

-*A project by Aivan Tuquero*

## Running Automated Tests

The project uses JUnit for unit and integration testing.

### Unit tests

Run the following command from the project root:

`mvn test`

Database integration tests are skipped if the test database is not configured.

### Integration tests

1. Create a separate MySQL database named `rentcar_test_db`.
2. Import `Car Rental System/database/dumpFile.sql` into this database.
3. Configure the following environment variables in the terminal:

   - `DB_URL=jdbc:mysql://localhost/rentcar_test_db`
   - `DB_USER`: your MySQL username.
   - `DB_PASSWORD`: your MySQL password.

4. Run `mvn test`.

The separate test database prevents automated tests from modifying actual application data.

### Test results

- Authentication unit tests: 4 passed.
- Car validation unit tests: 3 passed.
- Customer repository integration tests: 2 passed.
- Car and rental repository integration tests: 4 passed.
- Total: 13 tests passed, with no failures, errors
  or skipped tests.
## Continuous Integration

The project uses GitHub Actions to automatically build and test the application on every push to the main branch and every pull request targeting main.

The pipeline:
- Configures Java 17.
- Starts an isolated MySQL container.
- Initializes the test database.
- Builds the application using Maven.
- Executes unit and integration tests.

The initial pipeline execution completed successfully, with all six automated tests passing.
After the car management refactoring, the CI pipeline
successfully executed all nine automated tests.

The workflow configuration is available in `.github/workflows/ci.yml`.

## Alternative Database Setup Using Docker

The project supports running MySQL inside a Docker container.

Prerequisites:
- Docker Desktop
- Docker Compose

1. Copy the `.env.example` file to a new file named `.env` at the project root:
   ```bash
   cp .env.example .env
   ```
   Replace the placeholder values with your chosen passwords.
   The `.env` file is excluded from Git to protect database credentials.
2. Start the database using `docker compose up -d`.

3. Configure the following environment variables in the IntelliJ run configurations for `AdminSetup` and `login`:

   - `DB_URL=jdbc:mysql://localhost:3307/rentcar_db`
   - `DB_USER=carrental`
   - `DB_PASSWORD`: the value of MYSQL_PASSWORD defined in `.env`.

4. Run `AdminSetup.java` once to create an administrator account.

5. Run `login.java` to use the application normally.

The database and its tables are automatically initialized during the first container startup.

To stop and remove the container, run `docker compose down`. Database records are preserved through a persistent Docker volume.

Do not use `docker compose down -v` unless you intentionally want to delete the stored database data.
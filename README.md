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

   Maven manages the project dependencies, except for the existing rs2xml library, which is temporarily referenced from the dependencies folder.



# How to use


1. Run login.java and enter `admin` as username and password.

![image](https://user-images.githubusercontent.com/54162088/121797149-08fabf00-cc51-11eb-85cb-17bf9a5fb65f.png)

>You can configure the username and password in the source code.

2. After that, you will be greeted with a dashboard.
     
     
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



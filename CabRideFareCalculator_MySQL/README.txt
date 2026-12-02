CAB RIDE FARE CALCULATOR - JAVA + MYSQL

Requirements:
1. JDK 17 or later
2. MySQL Server
3. VS Code with Extension Pack for Java
4. Maven (VS Code can import the pom.xml project)

STEP 1: Create the database
- Open MySQL Workbench or MySQL command line.
- Open database.sql and run the complete script.
- This creates database cab_booking and its three tables.
- Two sample customers and two sample drivers are inserted.

STEP 2: Set your MySQL password
- Open src/main/java/com/cab/DBConnection.java
- Replace YOUR_MYSQL_PASSWORD with your actual MySQL root password.
- If your MySQL root account has no password, use an empty string: ""

STEP 3: Open in VS Code
- Extract the ZIP file.
- In VS Code choose File > Open Folder.
- Select the CabRideFareCalculator folder.
- Wait for Maven dependencies to download.
- Open Main.java and click Run.

STEP 4: Try the program
- Choose 1 to register a customer, or use sample customer ID 1 or 2.
- Choose 2 to register a driver, or use the sample drivers.
- Choose 3 to book a cab. The first available driver is assigned.
- Choose 4 to complete a trip. Enter the trip ID shown/available in MySQL.
- Choose 5 to view all trips.

FARE:
Base fare = Rs. 50
Rate = Rs. 15 per KM
Total = 50 + (distance * 15)

IMPORTANT:
- This is a beginner-friendly console project.
- Driver availability is stored in MySQL.
- A driver becomes unavailable when a trip is booked and available again when the trip is completed.
- JDBC PreparedStatement is used for database operations.
- Change the fare constants in Main.java if you want different rates.

 package com.cab;

import java.sql.*;
import java.util.Scanner;

public class Main {
    private static final Scanner sc = new Scanner(System.in);
    private static final double BASE_FARE = 50.0;
    private static final double RATE_PER_KM = 15.0;

    public static void main(String[] args) {
        try (Connection con = DBConnection.getConnection()) {
            System.out.println("Connected to MySQL successfully!");

            while (true) {
                System.out.println("\n===== CAB BOOKING SYSTEM =====");
                System.out.println("1. Register Customer");
                System.out.println("2. Register Driver");
                System.out.println("3. Book a Cab");
                System.out.println("4. Complete Trip");
                System.out.println("5. View All Trips");
                System.out.println("6. Exit");
                System.out.print("Enter choice: ");

                int choice = readInt();

                switch (choice) {
                    case 1 -> registerCustomer(con);
                    case 2 -> registerDriver(con);
                    case 3 -> bookCab(con);
                    case 4 -> completeTrip(con);
                    case 5 -> viewTrips(con);
                    case 6 -> {
                        System.out.println("Thank you for using Cab Booking System!");
                        return;
                    }
                    default -> System.out.println("Invalid choice. Try again.");
                }
            }
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            System.out.println("Check MySQL is running and DBConnection.java has the correct password.");
        }
    }

    private static int readInt() {
        while (!sc.hasNextInt()) {
            System.out.print("Please enter a number: ");
            sc.next();
        }
        int value = sc.nextInt();
        sc.nextLine();
        return value;
    }

    private static double readDouble() {
        while (!sc.hasNextDouble()) {
            System.out.print("Please enter a valid number: ");
            sc.next();
        }
        double value = sc.nextDouble();
        sc.nextLine();
        return value;
    }

    private static void registerCustomer(Connection con) throws SQLException {
        System.out.print("Enter customer name: ");
        String name = sc.nextLine();
        System.out.print("Enter phone number: ");
        String phone = sc.nextLine();

        String sql = "INSERT INTO customers(name, phone) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, phone);
            ps.executeUpdate();
            System.out.println("Customer registered successfully.");
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("This phone number is already registered.");
        }
    }

    private static void registerDriver(Connection con) throws SQLException {
        System.out.print("Enter driver name: ");
        String name = sc.nextLine();
        System.out.print("Enter cab number: ");
        String cabNumber = sc.nextLine();

        String sql = "INSERT INTO drivers(name, cab_number) VALUES (?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, cabNumber);
            ps.executeUpdate();
            System.out.println("Driver registered successfully.");
        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println("This cab number is already registered.");
        }
    }

    private static void bookCab(Connection con) throws SQLException {
        System.out.print("Enter customer ID: ");
        int customerId = readInt();

        String customerSql = "SELECT name FROM customers WHERE customer_id = ?";
        String customerName;
        try (PreparedStatement ps = con.prepareStatement(customerSql)) {
            ps.setInt(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Customer ID not found. Register the customer first.");
                    return;
                }
                customerName = rs.getString("name");
            }
        }

        System.out.print("Enter pickup location: ");
        String pickup = sc.nextLine();
        System.out.print("Enter destination: ");
        String destination = sc.nextLine();
        System.out.print("Enter distance in KM: ");
        double distance = readDouble();

        if (distance <= 0) {
            System.out.println("Distance must be greater than zero.");
            return;
        }

        int driverId;
        String driverName;
        String cabNumber;
        String driverSql = "SELECT driver_id, name, cab_number FROM drivers " +
                           "WHERE available = TRUE ORDER BY driver_id LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(driverSql);
             ResultSet rs = ps.executeQuery()) {
            if (!rs.next()) {
                System.out.println("No drivers are currently available.");
                return;
            }
            driverId = rs.getInt("driver_id");
            driverName = rs.getString("name");
            cabNumber = rs.getString("cab_number");
        }

        double fare = BASE_FARE + (distance * RATE_PER_KM);

        try {
            con.setAutoCommit(false);

            String insertTrip = "INSERT INTO trips(customer_id, driver_id, pickup, " +
                    "destination, distance, fare, status) VALUES (?, ?, ?, ?, ?, ?, 'BOOKED')";
            try (PreparedStatement ps = con.prepareStatement(insertTrip)) {
                ps.setInt(1, customerId);
                ps.setInt(2, driverId);
                ps.setString(3, pickup);
                ps.setString(4, destination);
                ps.setDouble(5, distance);
                ps.setDouble(6, fare);
                ps.executeUpdate();
            }

            String updateDriver = "UPDATE drivers SET available = FALSE WHERE driver_id = ?";
            try (PreparedStatement ps = con.prepareStatement(updateDriver)) {
                ps.setInt(1, driverId);
                ps.executeUpdate();
            }

            con.commit();
            System.out.println("\nCab booked successfully!");
            System.out.println("Customer: " + customerName);
            System.out.println("Driver: " + driverName);
            System.out.println("Cab Number: " + cabNumber);
            System.out.println("Estimated Fare: Rs. " + String.format("%.2f", fare));
        } catch (SQLException e) {
            con.rollback();
            throw e;
        } finally {
            con.setAutoCommit(true);
        }
    }

    private static void completeTrip(Connection con) throws SQLException {
        System.out.print("Enter trip ID: ");
        int tripId = readInt();

        String findTrip = "SELECT t.*, c.name AS customer_name, d.name AS driver_name, " +
                "d.cab_number FROM trips t JOIN customers c ON t.customer_id = c.customer_id " +
                "JOIN drivers d ON t.driver_id = d.driver_id WHERE t.trip_id = ? AND t.status = 'BOOKED'";

        try (PreparedStatement ps = con.prepareStatement(findTrip)) {
            ps.setInt(1, tripId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    System.out.println("Active trip not found.");
                    return;
                }

                int driverId = rs.getInt("driver_id");
                String updateTrip = "UPDATE trips SET status = 'COMPLETED' WHERE trip_id = ?";
                try (PreparedStatement update = con.prepareStatement(updateTrip)) {
                    update.setInt(1, tripId);
                    update.executeUpdate();
                }

                String freeDriver = "UPDATE drivers SET available = TRUE WHERE driver_id = ?";
                try (PreparedStatement update = con.prepareStatement(freeDriver)) {
                    update.setInt(1, driverId);
                    update.executeUpdate();
                }

                System.out.println("\n========== FINAL TRIP RECEIPT ==========");
                System.out.println("Trip ID: " + tripId);
                System.out.println("Customer: " + rs.getString("customer_name"));
                System.out.println("Driver: " + rs.getString("driver_name"));
                System.out.println("Cab Number: " + rs.getString("cab_number"));
                System.out.println("From: " + rs.getString("pickup"));
                System.out.println("To: " + rs.getString("destination"));
                System.out.println("Distance: " + rs.getDouble("distance") + " KM");
                System.out.println("Base Fare: Rs. " + BASE_FARE);
                System.out.println("Rate: Rs. " + RATE_PER_KM + " per KM");
                System.out.println("Total Fare: Rs. " + String.format("%.2f", rs.getDouble("fare")));
                System.out.println("Status: COMPLETED");
                System.out.println("========================================");
            }
        }
    }

    private static void viewTrips(Connection con) throws SQLException {
        String sql = "SELECT t.trip_id, c.name AS customer_name, d.name AS driver_name, " +
                "t.pickup, t.destination, t.distance, t.fare, t.status " +
                "FROM trips t JOIN customers c ON t.customer_id = c.customer_id " +
                "JOIN drivers d ON t.driver_id = d.driver_id ORDER BY t.trip_id";

        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            System.out.println("\n========== ALL TRIPS ==========");
            while (rs.next()) {
                System.out.println("Trip ID: " + rs.getInt("trip_id")
                        + " | Customer: " + rs.getString("customer_name")
                        + " | Driver: " + rs.getString("driver_name")
                        + " | " + rs.getString("pickup") + " to " + rs.getString("destination")
                        + " | Distance: " + rs.getDouble("distance") + " KM"
                        + " | Fare: Rs. " + String.format("%.2f", rs.getDouble("fare"))
                        + " | Status: " + rs.getString("status"));
            }
        }
    }
}

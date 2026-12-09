package org.example;

import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;

public class Main {

    public static void main(String[] args) {
        System.out.println("===== Employee Payroll Service (JDBC) =====");

        // UC1 - Check driver and DB connection
        checkDatabaseConnection();

        EmployeePayrollService service = new EmployeePayrollService();
        try {
            // UC2 - Retrieve all employee payroll data
            System.out.println("\n--- UC2: All Employees ---");
            List<EmployeePayrollData> employees = service.readEmployeePayrollData();
            employees.forEach(System.out::println);

            // UC3 - Update salary using Statement
            System.out.println("\n--- UC3: Update Terisa salary (Statement) ---");
            service.updateEmployeeSalary("Terisa", 3000000.00);
            System.out.println("In sync with DB: " + service.checkEmployeePayrollInSyncWithDB("Terisa"));

            // UC4 - Update salary using PreparedStatement
            System.out.println("\n--- UC4: Update Terisa salary (PreparedStatement) ---");
            service.updateEmployeeSalaryUsingPreparedStatement("Terisa", 3000000.00);
            System.out.println("In sync with DB: " + service.checkEmployeePayrollInSyncWithDB("Terisa"));

            // UC5 - Employees who joined in a date range
            System.out.println("\n--- UC5: Employees joined between 2018-01-01 and today ---");
            service.readEmployeePayrollForDateRange(LocalDate.of(2018, 1, 1), LocalDate.now())
                    .forEach(System.out::println);

            // UC6 - SUM, AVG, MIN, MAX, COUNT grouped by gender
            System.out.println("\n--- UC6: Salary stats by gender ---");
            for (AggregateFunction function : AggregateFunction.values()) {
                Map<String, Double> stats = service.readSalaryStatsByGender(function);
                System.out.println(function + " -> " + stats);
            }
        } catch (EmployeePayrollException e) {
            System.out.println("Error [" + e.getType() + "]: " + e.getMessage());
        }
    }

    private static void checkDatabaseConnection() {
        String jdbcURL = EmployeePayrollDBService.getEnv("DB_URL",
                "jdbc:mysql://localhost:3306/payroll_service?useSSL=false&allowPublicKeyRetrieval=true");
        String userName = EmployeePayrollDBService.getEnv("DB_USER", "root");
        String password = EmployeePayrollDBService.getEnv("DB_PASSWORD", "root");

        System.out.println("\n--- UC1: Database Connectivity ---");
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            System.out.println("Driver loaded!");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Cannot find the driver in the classpath!", e);
        }

        System.out.println("Registered drivers:");
        Enumeration<Driver> drivers = DriverManager.getDrivers();
        while (drivers.hasMoreElements()) {
            System.out.println("  " + drivers.nextElement().getClass().getName());
        }

        System.out.println("Connecting to database: " + jdbcURL);
        try (Connection connection = DriverManager.getConnection(jdbcURL, userName, password)) {
            System.out.println("Connection Established: " + connection);
        } catch (SQLException e) {
            System.out.println("Connection failed: " + e.getMessage());
        }
    }
}

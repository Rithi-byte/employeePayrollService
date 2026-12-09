package org.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.sql.PreparedStatement;

import static org.example.EmployeePayrollException.ExceptionType.*;

public class EmployeePayrollDBService {

    private static final String JDBC_URL = getEnv("DB_URL",
            "jdbc:mysql://localhost:3306/payroll_service?useSSL=false&allowPublicKeyRetrieval=true");
    private static final String USER = getEnv("DB_USER", "root");
    private static final String PASSWORD = getEnv("DB_PASSWORD", "root");

    static String getEnv(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.isEmpty()) ? defaultValue : value;
    }

    private Connection getConnection() throws EmployeePayrollException {
        try {
            return DriverManager.getConnection(JDBC_URL, USER, PASSWORD);
        } catch (SQLException e) {
            throw new EmployeePayrollException("Unable to connect to DB: " + e.getMessage(), CONNECTION_FAILED, e);
        }
    }

    // UC2 - retrieve all employee payroll data
    public List<EmployeePayrollData> readData() throws EmployeePayrollException {
        String sql = "SELECT * FROM employee_payroll";
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            return getEmployeePayrollData(resultSet);
        } catch (SQLException e) {
            throw new EmployeePayrollException("Unable to read payroll data", RETRIEVAL_FAILED, e);
        }
    }

    // ResultSet -> EmployeePayrollData mapping
    private List<EmployeePayrollData> getEmployeePayrollData(ResultSet resultSet) throws SQLException {
        List<EmployeePayrollData> list = new ArrayList<>();
        while (resultSet.next()) {
            list.add(new EmployeePayrollData(
                    resultSet.getInt("id"),
                    resultSet.getString("name"),
                    resultSet.getDouble("salary"),
                    resultSet.getDate("start").toLocalDate()));
        }
        return list;
    }

    // UC3 - update salary using Statement
    public int updateEmployeeData(String name, double salary) throws EmployeePayrollException {
        String sql = String.format(Locale.ROOT,
                "UPDATE employee_payroll SET salary = %.2f WHERE name = '%s'", salary, name);
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement()) {
            return statement.executeUpdate(sql);
        } catch (SQLException e) {
            throw new EmployeePayrollException("Unable to update salary", UPDATE_FAILED, e);
        }
    }

    // UC3 - retrieve employee by name
    public List<EmployeePayrollData> getEmployeePayrollData(String name) throws EmployeePayrollException {
        String sql = String.format("SELECT * FROM employee_payroll WHERE name = '%s'", name);
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            return getEmployeePayrollData(resultSet);
        } catch (SQLException e) {
            throw new EmployeePayrollException("Unable to read employee " + name, RETRIEVAL_FAILED, e);
        }
    }

    // UC4 - update salary using PreparedStatement
    public int updateEmployeeDataUsingPreparedStatement(String name, double salary) throws EmployeePayrollException {
        String sql = "UPDATE employee_payroll SET salary = ? WHERE name = ?";
        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setDouble(1, salary);
            preparedStatement.setString(2, name);
            return preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new EmployeePayrollException("Unable to update salary", UPDATE_FAILED, e);
        }
    }
}

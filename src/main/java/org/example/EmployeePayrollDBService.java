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
import java.sql.Date;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.example.EmployeePayrollException.ExceptionType.*;

public class EmployeePayrollDBService {

    // cachePrepStmts + useServerPrepStmts => PreparedStatement cached at Driver and DB level
    private static final String JDBC_URL = getEnv("DB_URL",
            "jdbc:mysql://localhost:3306/payroll_service?useSSL=false&allowPublicKeyRetrieval=true"
                    + "&cachePrepStmts=true&useServerPrepStmts=true");
    private static final String USER = getEnv("DB_USER", "root");
    private static final String PASSWORD = getEnv("DB_PASSWORD", "root");

    // Singleton so the PreparedStatement is cached in the program
    private static EmployeePayrollDBService instance;
    private Connection cachedConnection;
    private PreparedStatement employeeByNameStatement;

    private EmployeePayrollDBService() {
    }

    public static synchronized EmployeePayrollDBService getInstance() {
        if (instance == null)
            instance = new EmployeePayrollDBService();
        return instance;
    }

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

    // Refactor UC4 - retrieve employee by name using cached PreparedStatement
    public synchronized List<EmployeePayrollData> getEmployeePayrollData(String name) throws EmployeePayrollException {
        try {
            if (employeeByNameStatement == null)
                prepareStatementForEmployeeData();
            employeeByNameStatement.setString(1, name);
            try (ResultSet resultSet = employeeByNameStatement.executeQuery()) {
                return getEmployeePayrollData(resultSet);
            }
        } catch (SQLException e) {
            throw new EmployeePayrollException("Unable to read employee " + name, RETRIEVAL_FAILED, e);
        }
    }

    private void prepareStatementForEmployeeData() throws EmployeePayrollException, SQLException {
        cachedConnection = getConnection();
        employeeByNameStatement = cachedConnection.prepareStatement(
                "SELECT * FROM employee_payroll WHERE name = ?");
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

    // UC5 - employees who joined in a date range
    public List<EmployeePayrollData> getEmployeesForDateRange(LocalDate startDate, LocalDate endDate)
            throws EmployeePayrollException {
        String sql = "SELECT * FROM employee_payroll WHERE start BETWEEN ? AND ?";
        try (Connection connection = getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setDate(1, Date.valueOf(startDate));
            preparedStatement.setDate(2, Date.valueOf(endDate));
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                return getEmployeePayrollData(resultSet);
            }
        } catch (SQLException e) {
            throw new EmployeePayrollException("Unable to read employees for date range", RETRIEVAL_FAILED, e);
        }
    }

    // UC6 - SUM / AVG / MIN / MAX / COUNT grouped by gender
    public Map<String, Double> getSalaryStatsByGender(AggregateFunction function) throws EmployeePayrollException {
        String sql = "SELECT gender, " + function.name()
                + "(salary) AS result FROM employee_payroll GROUP BY gender";
        Map<String, Double> stats = new HashMap<>();
        try (Connection connection = getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            while (resultSet.next())
                stats.put(resultSet.getString("gender"), resultSet.getDouble("result"));
            return stats;
        } catch (SQLException e) {
            throw new EmployeePayrollException("Unable to compute " + function + " by gender", RETRIEVAL_FAILED, e);
        }
    }
}

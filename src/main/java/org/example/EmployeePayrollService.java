package org.example;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDate;
import java.util.Map;

public class EmployeePayrollService {
    private final EmployeePayrollDBService dbService;
    private List<EmployeePayrollData> employeePayrollList = new ArrayList<>();

    public EmployeePayrollService() {
        dbService = EmployeePayrollDBService.getInstance();
    }

    // UC2
    public List<EmployeePayrollData> readEmployeePayrollData() throws EmployeePayrollException {
        employeePayrollList = dbService.readData();
        return employeePayrollList;
    }

    // UC3
    public void updateEmployeeSalary(String name, double salary) throws EmployeePayrollException {
        int result = dbService.updateEmployeeData(name, salary);
        applySalaryUpdate(name, salary, result);
    }

    private void applySalaryUpdate(String name, double salary, int rowsUpdated) throws EmployeePayrollException {
        if (rowsUpdated == 0)
            throw new EmployeePayrollException("No employee named " + name,
                    EmployeePayrollException.ExceptionType.NO_SUCH_EMPLOYEE);
        EmployeePayrollData data = getEmployeePayrollData(name);
        if (data != null)
            data.setSalary(salary);
    }

    private EmployeePayrollData getEmployeePayrollData(String name) {
        return employeePayrollList.stream()
                .filter(e -> e.getName().equals(name))
                .findFirst()
                .orElse(null);
    }

    public boolean checkEmployeePayrollInSyncWithDB(String name) throws EmployeePayrollException {
        List<EmployeePayrollData> dbData = dbService.getEmployeePayrollData(name);
        return !dbData.isEmpty() && dbData.get(0).equals(getEmployeePayrollData(name));
    }

    // UC4
    public void updateEmployeeSalaryUsingPreparedStatement(String name, double salary) throws EmployeePayrollException {
        int result = dbService.updateEmployeeDataUsingPreparedStatement(name, salary);
        applySalaryUpdate(name, salary, result);
    }

    // UC5
    public List<EmployeePayrollData> readEmployeePayrollForDateRange(LocalDate startDate, LocalDate endDate)
            throws EmployeePayrollException {
        return dbService.getEmployeesForDateRange(startDate, endDate);
    }

    // UC6
    public Map<String, Double> readSalaryStatsByGender(AggregateFunction function) throws EmployeePayrollException {
        return dbService.getSalaryStatsByGender(function);
    }
}

package org.example;

import java.util.ArrayList;
import java.util.List;

public class EmployeePayrollService {
    private final EmployeePayrollDBService dbService;
    private List<EmployeePayrollData> employeePayrollList = new ArrayList<>();

    public EmployeePayrollService() {
        dbService = new EmployeePayrollDBService();
    }

    // UC2
    public List<EmployeePayrollData> readEmployeePayrollData() throws EmployeePayrollException {
        employeePayrollList = dbService.readData();
        return employeePayrollList;
    }
}

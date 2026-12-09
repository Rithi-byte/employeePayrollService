package org.example;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class EmployeePayrollServiceTest {
    private EmployeePayrollService service;

    @Before
    public void setUp() {
        service = new EmployeePayrollService();
    }

    // UC2
    @Test
    public void givenEmployeePayrollInDB_WhenRetrieved_ShouldMatchEmployeeCount() throws EmployeePayrollException {
        List<EmployeePayrollData> list = service.readEmployeePayrollData();
        assertEquals(3, list.size());
    }

    // UC3
    @Test
    public void givenNewSalaryForEmployee_WhenUpdated_ShouldSyncWithDB() throws EmployeePayrollException {
        service.readEmployeePayrollData();
        service.updateEmployeeSalary("Terisa", 3000000.00);
        assertTrue(service.checkEmployeePayrollInSyncWithDB("Terisa"));
    }
}

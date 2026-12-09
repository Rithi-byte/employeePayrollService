package org.example;

import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.time.LocalDate;
import java.util.Map;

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

    // UC4
    @Test
    public void givenNewSalaryForEmployee_WhenUpdatedUsingPreparedStatement_ShouldSyncWithDB()
            throws EmployeePayrollException {
        service.readEmployeePayrollData();
        service.updateEmployeeSalaryUsingPreparedStatement("Terisa", 3000000.00);
        assertTrue(service.checkEmployeePayrollInSyncWithDB("Terisa"));
    }

    @Test
    public void givenUnknownEmployee_WhenUpdated_ShouldThrowNoSuchEmployee() throws EmployeePayrollException {
        service.readEmployeePayrollData();
        try {
            service.updateEmployeeSalaryUsingPreparedStatement("Nobody", 100.0);
            fail("Expected EmployeePayrollException");
        } catch (EmployeePayrollException e) {
            assertEquals(EmployeePayrollException.ExceptionType.NO_SUCH_EMPLOYEE, e.getType());
        }
    }

    // UC5
    @Test
    public void givenDateRange_WhenRetrieved_ShouldMatchEmployeeCount() throws EmployeePayrollException {
        List<EmployeePayrollData> list =
                service.readEmployeePayrollForDateRange(LocalDate.of(2018, 1, 1), LocalDate.now());
        assertEquals(3, list.size());
    }

    // UC6
    @Test
    public void givenPayrollData_WhenSumByGender_ShouldReturnCorrectValue() throws EmployeePayrollException {
        Map<String, Double> stats = service.readSalaryStatsByGender(AggregateFunction.SUM);
        assertEquals(4000000.00, stats.get("M"), 0.01);
    }

    @Test
    public void givenPayrollData_WhenAvgByGender_ShouldReturnCorrectValue() throws EmployeePayrollException {
        Map<String, Double> stats = service.readSalaryStatsByGender(AggregateFunction.AVG);
        assertEquals(2000000.00, stats.get("M"), 0.01);
    }

    @Test
    public void givenPayrollData_WhenMinByGender_ShouldReturnCorrectValue() throws EmployeePayrollException {
        Map<String, Double> stats = service.readSalaryStatsByGender(AggregateFunction.MIN);
        assertEquals(1000000.00, stats.get("M"), 0.01);
    }

    @Test
    public void givenPayrollData_WhenMaxByGender_ShouldReturnCorrectValue() throws EmployeePayrollException {
        Map<String, Double> stats = service.readSalaryStatsByGender(AggregateFunction.MAX);
        assertEquals(3000000.00, stats.get("M"), 0.01);
    }

    @Test
    public void givenPayrollData_WhenCountByGender_ShouldReturnCorrectValue() throws EmployeePayrollException {
        Map<String, Double> stats = service.readSalaryStatsByGender(AggregateFunction.COUNT);
        assertEquals(2, stats.get("M"), 0.01);
        assertEquals(1, stats.get("F"), 0.01);
    }
}

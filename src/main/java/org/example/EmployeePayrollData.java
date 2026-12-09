package org.example;

import java.time.LocalDate;
import java.util.Objects;

public class EmployeePayrollData {
    private int id;
    private String name;
    private double salary;
    private LocalDate startDate;

    public EmployeePayrollData(int id, String name, double salary) {
        this.id = id;
        this.name = name;
        this.salary = salary;
    }

    // Start date added while keeping the old constructor (backward compatibility)
    public EmployeePayrollData(int id, String name, double salary, LocalDate startDate) {
        this(id, name, salary);
        this.startDate = startDate;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public double getSalary() { return salary; }
    public void setSalary(double salary) { this.salary = salary; }
    public LocalDate getStartDate() { return startDate; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        EmployeePayrollData that = (EmployeePayrollData) o;
        return id == that.id
                && Double.compare(that.salary, salary) == 0
                && Objects.equals(name, that.name)
                && Objects.equals(startDate, that.startDate);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, salary, startDate);
    }

    @Override
    public String toString() {
        return "EmployeePayrollData{id=" + id + ", name='" + name + "', salary=" + salary
                + ", startDate=" + startDate + "}";
    }
}

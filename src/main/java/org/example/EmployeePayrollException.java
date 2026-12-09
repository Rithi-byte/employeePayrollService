package org.example;

public class EmployeePayrollException extends Exception {

    public enum ExceptionType {
        CONNECTION_FAILED, RETRIEVAL_FAILED, UPDATE_FAILED, NO_SUCH_EMPLOYEE
    }

    private final ExceptionType type;

    public EmployeePayrollException(String message, ExceptionType type) {
        super(message);
        this.type = type;
    }

    public EmployeePayrollException(String message, ExceptionType type, Throwable cause) {
        super(message, cause);
        this.type = type;
    }

    public ExceptionType getType() {
        return type;
    }
}

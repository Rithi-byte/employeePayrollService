CREATE DATABASE IF NOT EXISTS payroll_service;
SHOW DATABASES;
USE payroll_service;

DROP TABLE IF EXISTS employee_payroll;
CREATE TABLE employee_payroll (
    id     INT UNSIGNED NOT NULL AUTO_INCREMENT,
    name   VARCHAR(150) NOT NULL,
    gender CHAR(1),
    salary DOUBLE       NOT NULL,
    start  DATE         NOT NULL,
    PRIMARY KEY (id)
);

INSERT INTO employee_payroll (name, gender, salary, start) VALUES
    ('Bill',    'M', 1000000.00, '2018-01-03'),
    ('Terisa',  'F', 2000000.00, '2019-11-13'),
    ('Charlie', 'M', 3000000.00, '2020-05-21');

SELECT * FROM employee_payroll;

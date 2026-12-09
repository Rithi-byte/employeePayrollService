# Employee Payroll Service – JDBC (Section 3)

Java application that manages Employee Payroll data in a MySQL `payroll_service`
database using JDBC (Statement, PreparedStatement, ResultSet).

## Use Cases
| UC | Description | Branch |
|----|-------------|--------|
| UC1 | Connect Java program to `payroll_service` DB, load driver, list drivers | `feature/UC1-db-connection` |
| UC2 | Retrieve employee payroll data into `EmployeePayrollData` objects | `feature/UC2-retrieve-payroll` |
| UC3 | Update Terisa's salary to 3000000.00 using `Statement` and sync with DB | `feature/UC3-update-salary-statement` |
| UC4 | Same update using `PreparedStatement` | `feature/UC4-update-salary-prepared-statement` |
| UC4 Refactor | Singleton DB service, cached PreparedStatement, reuse ResultSet mapping | `feature/UC4-refactor-singleton` |
| UC5 | Retrieve employees who joined in a date range | `feature/UC5-date-range` |
| UC6 | SUM, AVG, MIN, MAX, COUNT of salary grouped by gender | `feature/UC6-gender-aggregates` |

## Branching Strategy
- `main` – README / releases
- `develop` – integration branch (project skeleton)
- `feature/*` – one branch per use case, merged into `develop`

## Tech Stack
Java 8, Maven, MySQL 8, MySQL Connector/J, JUnit 4

## Setup
1. Run `sql/payroll_service.sql` in MySQL client:
   `mysql -u root -p < sql/payroll_service.sql`
2. Set DB credentials (optional, defaults: root/root):
   `DB_USER`, `DB_PASSWORD`, `DB_URL`
3. Run tests: `mvn test`
4. Run connectivity check: `mvn compile exec:java -Dexec.mainClass=com.bridgelabz.employeepayroll.DBDemo`
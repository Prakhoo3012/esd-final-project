-- create_employee.sql : Use Case 4.2 Employee CRUD (Academic ERP)
-- Only tables/columns are created here. Constraints are added in alter_employee.sql.
CREATE DATABASE IF NOT EXISTS academic_erp CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE academic_erp;

CREATE TABLE departments (
    department_id BIGINT       NOT NULL AUTO_INCREMENT,
    name          VARCHAR(100) NOT NULL,
    capacity      INT          NOT NULL,
    PRIMARY KEY (department_id)
) ENGINE=InnoDB;

CREATE TABLE employees (
    employee_id     BIGINT       NOT NULL AUTO_INCREMENT,
    employee_code   VARCHAR(20)  NOT NULL,   -- the business "employee id" (e.g. EMP00001), editable
    first_name      VARCHAR(50)  NOT NULL,
    last_name       VARCHAR(50)  NOT NULL,
    email           VARCHAR(100) NOT NULL,
    title           VARCHAR(100) NOT NULL,
    photograph_path VARCHAR(255) NULL,       -- file name on disk, NOT a blob
    department_id   BIGINT       NOT NULL,
    PRIMARY KEY (employee_id)
) ENGINE=InnoDB;

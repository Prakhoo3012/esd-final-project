-- alter_employee.sql : constraints, indexes and foreign keys
USE academic_erp;

ALTER TABLE departments
    ADD CONSTRAINT uk_departments_name UNIQUE (name),
    ADD CONSTRAINT ck_departments_capacity CHECK (capacity > 0);

ALTER TABLE employees
    ADD CONSTRAINT uk_employees_code  UNIQUE (employee_code),
    ADD CONSTRAINT uk_employees_email UNIQUE (email),
    ADD CONSTRAINT fk_employees_department FOREIGN KEY (department_id)
        REFERENCES departments (department_id)
        ON UPDATE CASCADE ON DELETE RESTRICT;

CREATE INDEX idx_employees_department ON employees (department_id);
CREATE INDEX idx_employees_name ON employees (last_name, first_name);

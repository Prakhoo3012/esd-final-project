-- insert_employee.sql : seed data. Replace the sample emails with REAL Google accounts for testing.
USE academic_erp;

INSERT INTO departments (name, capacity) VALUES
 ('Admin', 5), ('Accounts', 4), ('Outreach', 3), ('Estate', 3), ('Library', 2);

INSERT INTO employees (employee_code, first_name, last_name, email, title, photograph_path, department_id) VALUES
 ('EMP00001', 'Ravi',   'Kumar',  'ravi.kumar@example.com',   'Registrar',          NULL, 1),
 ('EMP00002', 'Anita',  'Sharma', 'anita.sharma@example.com', 'Accounts Officer',   NULL, 2),
 ('EMP00003', 'Suresh', 'Rao',    'suresh.rao@example.com',   'Outreach Executive', NULL, 3);

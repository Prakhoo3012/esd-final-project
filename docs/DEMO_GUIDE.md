# Deliverable 3 - Viva / Demo Guide (Use Case 4.2 Employee CRUD)

## A. Before the demo
- MySQL running, scripts executed, backend on :8080, frontend on :5173.
- Two Chrome profiles (or one normal + one incognito): ADMIN account and NORMAL USER account.
- Keep one department filled to capacity (Library has capacity 2; add 2 employees) for the capacity error.

## B. Normal flow (no errors)
1. Open http://localhost:5173 -> "Sign in with Google" using the ADMIN account -> badge shows ADMIN.
2. Register Employee: fill details, choose Outreach, upload a JPG -> success message, Employee Id auto-assigned (EMP0000x).
3. Search by name / filter by department; show seats chips (e.g. Outreach 2/3).
4. Edit: change title, upload a new photo, change Employee Id (EMP00099), move to another department -> success.
5. Delete an employee -> confirmation -> removed, seats count decreases, photo file removed from `backend/uploads`.
6. Show DB: `select * from employees;` -> photograph_path holds only a file name (no blob).

## C. Exception flow
| Action | Expected result | Where handled |
|--------|-----------------|---------------|
| Submit empty form / bad email / numeric name | field errors in red (client + server) | EmployeeForm.validate, EmployeeRequest annotations, GlobalExceptionHandler.bind |
| Duplicate email | 409 "An employee with this email already exists" | EmployeeService.create/update |
| Duplicate employee id on edit | 409 on employeeCode field | EmployeeService.update |
| Department full | 422 "Department 'X' is full" (create and department change) | EmployeeService.ensureCapacity |
| Upload .pdf / .gif / fake .jpg / >2 MB | 400 on photo field | FileStorageService.store, MaxUploadSizeExceeded handler |
| Edit/delete id that does not exist (call /api/employees/9999) | 404 JSON | EmployeeService.get |
| Backend stopped | "Cannot reach the server" banner | api.js |
| Not logged in, call /api/employees in browser | 401 JSON | SecurityConfig entry point |
| NORMAL user opens /api/employees | 403 JSON | SecurityConfig accessDeniedHandler |
No expected error produces a 500.

## D. Google OAuth + RBAC
1. Logout -> login with NORMAL account -> badge USER, read-only "my profile" page (matched by e-mail).
2. If that e-mail has no employee record -> friendly message (404 handled).
3. As USER open http://localhost:8080/api/employees -> 403.
4. Explain: Google verifies identity (OIDC); `SecurityConfig.oidcUserService` adds ROLE_ADMIN if e-mail is in
   `app.admin-emails`, else ROLE_USER; URL rules enforce roles; React only hides buttons for UX.

## E. "Where do I change X?" cheat sheet
| Change request | Files |
|----------------|-------|
| New employee field (e.g. phone) | create/alter SQL, `Employee.java`, `EmployeeRequest.java` (+validation), `EmployeeResponse.java`, `EmployeeService.apply`, `api.js toFormData`, `EmployeeForm.jsx`, `EmployeeAdmin.jsx` table |
| Change validation rule (name pattern, length) | `EmployeeRequest.java` and `validate()` in `EmployeeForm.jsx` |
| Change employee id format (EMP00001) | `EmployeeService.nextCode`, `EmployeeRepository.maxEmployeeNumber`, `EmployeeRequest.employeeCode` pattern |
| Change capacity rule | `EmployeeService.ensureCapacity` |
| Photo rules (size, types) | `FileStorageService`, `application.properties` (multipart limits), `EmployeeForm.validate` |
| Add/remove admins | `ADMIN_EMAILS` env variable / `app.admin-emails` |
| Add a new role (e.g. HR) | `SecurityConfig.oidcUserService` + `authorizeHttpRequests` rules, `App.jsx` role switch |
| New API endpoint | `EmployeeController` -> `EmployeeService` -> `EmployeeRepository` |
| New error type / status code | `ApiException` + `GlobalExceptionHandler` |
| CORS / frontend URL | `SecurityConfig.corsConfigurationSource`, `app.frontend-url`, `frontend/.env` |
| DB credentials / schema | `application.properties`, `database/*.sql` |

## F. Likely viva questions
- Why surrogate PK + `employee_code`? Employee id must be editable; changing a PK would cascade everywhere.
- How is race-condition on the last seat avoided? `findByIdForUpdate` (pessimistic row lock) inside a transaction.
- Why not store photo as blob? Smaller DB, faster backups; DB keeps only the file name; file name is a random UUID, validated by regex to prevent path traversal.
- Why `ddl-auto=validate`? Schema comes from SQL scripts (best practice), Hibernate only verifies the mapping.
- Why is CSRF disabled? Stateless-style JSON/multipart API with SameSite=Lax session cookie and CORS limited to the frontend origin; mention you would enable CSRF tokens for production.

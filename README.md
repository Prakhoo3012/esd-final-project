# Academic ERP - Use Case 4.2 : Employee CRUD (MT2026070)

Spring Boot 3 (Java 17) + MySQL 8 backend, React 18 (Vite) frontend, Google OAuth2 login with RBAC.

## Folder layout
- `backend/`   Spring Boot REST API
- `frontend/`  React app
- `database/`  create_employee.sql, alter_employee.sql, insert_employee.sql
- `docs/`      Deliverable 2 PDF + DEMO_GUIDE.md

## 1. Google OAuth setup (once)
1. https://console.cloud.google.com -> APIs & Services -> OAuth consent screen: External, add BOTH test accounts
   (admin account + normal user account) under "Test users".
2. Credentials -> Create OAuth client ID -> Web application.
   - Authorized JavaScript origin: `http://localhost:5173`
   - Authorized redirect URI: `http://localhost:8080/login/oauth2/code/google`
3. Copy the Client ID and Client Secret.

## 2. Database
```
mysql -u root -p < database/create_employee.sql
mysql -u root -p < database/alter_employee.sql
mysql -u root -p < database/insert_employee.sql
```
For the normal-user demo, edit `insert_employee.sql` (or add an employee in the UI) so one employee has the
e-mail of your NORMAL user Google account.

## 3. Backend
```
cd backend
export GOOGLE_CLIENT_ID=xxxx
export GOOGLE_CLIENT_SECRET=xxxx
export ADMIN_EMAILS=your.admin@gmail.com      # this account gets ROLE_ADMIN
export DB_USER=root DB_PASSWORD=yourpassword
mvn spring-boot:run
```
(Windows PowerShell: `$env:GOOGLE_CLIENT_ID="xxxx"` etc.)

## 4. Frontend
```
cd frontend
npm install
npm run dev        # http://localhost:5173
```

## Roles (RBAC)
| Role  | Who | Can do |
|-------|-----|--------|
| ADMIN | Google e-mail listed in `ADMIN_EMAILS` | register, list/search, modify (incl. employee id, photo, department), delete employees |
| USER  | any other Google account | view own employee record only (matched by e-mail); admin APIs return 403 |

## REST API
| Method | URL | Role | Purpose |
|--------|-----|------|---------|
| GET | /api/me | any | logged-in user + role |
| GET | /api/departments | any | drop-down data with seats used |
| GET | /api/employees?q=&departmentId=&page=&size= | ADMIN | list / search |
| GET | /api/employees/{id} | ADMIN | one employee |
| GET | /api/employees/me | any | own record |
| POST | /api/employees (multipart) | ADMIN | register |
| PUT | /api/employees/{id} (multipart) | ADMIN | modify |
| DELETE | /api/employees/{id} | ADMIN | delete |
| GET | /api/employees/photos/{file} | any | photograph file |

# Employee Management System (EMS)

A full-stack RBAC-based system for managing employees, leave requests, and
attendance — built with Spring Boot + React.

## Features

- **JWT authentication** — stateless login, no server-side sessions
- **Role-Based Access Control** — three roles (Admin, Manager, Employee), enforced
  both at the URL level (Spring Security) and at the row level (controllers check
  "is this your own data, or are you allowed to see everyone's?")
- **Leave workflow** — apply → pending → approved/rejected, with leave balance only
  deducted on approval, and a hard check against a manager approving more days than
  an employee has remaining
- **Attendance tracking** — daily check-in/check-out, with a DB constraint preventing
  duplicate check-ins for the same day
- **Manager hierarchy** — employees report to a manager (self-referencing FK), so a
  manager only ever sees their own team's pending requests, not the whole company's

## Tech stack

| Layer | Tech |
|---|---|
| Backend | Java 21, Spring Boot 3.3, Spring Security, Spring Data JPA |
| Auth | JWT (jjwt) |
| Database | H2 (in-memory, zero setup) — swappable to PostgreSQL |
| Frontend | React 18, React Router, Axios, Vite |

## Running it locally

### Backend
```bash
cd backend
mvn spring-boot:run
```
Runs on `http://localhost:8080`. Uses an in-memory H2 database by default — no DB
installation needed to try it out. Data resets on restart. To persist data, uncomment
the PostgreSQL block in `src/main/resources/application.properties` and comment out
the H2 block (you'll need Postgres running locally with a `ems_db` database created).

### Frontend
```bash
cd frontend
npm install
npm run dev
```
Runs on `http://localhost:5173`.

### Try it out
1. Start the backend with the first Admin's details set. Public sign-up only ever
   creates Employees:
   ```bash
   EMS_ADMIN_EMAIL=admin@example.com EMS_ADMIN_PASSWORD=<choose one> mvn spring-boot:run
   ```
2. Go to `http://localhost:5173/register` and register two people
3. As the Admin, make one a Manager and assign the other to them. There is no screen for
   this yet, so call the API with the Admin's token:
   ```bash
   curl -X PUT -H "Authorization: Bearer $TOKEN" "http://localhost:8080/api/employees/2?role=MANAGER"
   curl -X PUT -H "Authorization: Bearer $TOKEN" "http://localhost:8080/api/employees/3?managerId=2"
   ```
4. Log in as the Employee and apply for leave
5. Log in as the Manager and approve or reject it

## Project structure
```
backend/
  src/main/java/com/ems/
    model/         JPA entities (User, Employee, LeaveRequest, Attendance)
    repository/    Spring Data JPA repositories
    security/      JWT filter + utility
    config/        Spring Security config (this is where RBAC rules live)
    service/       Business logic (leave workflow, attendance rules)
    controller/    REST endpoints
    dto/           Request/response shapes (never expose entities directly)
    exception/     Centralized error handling
frontend/
  src/
    pages/         Login, Register, Dashboard, Employees, Leave, Attendance
    components/    Navbar, ProtectedRoute (frontend RBAC/route guarding)
    context/       AuthContext (holds JWT + user info in memory + localStorage)
    api/           Axios client with auto-attached JWT header
```

## Tests
```bash
cd backend
mvn verify
```
The tests start the real app with an in-memory database and call the API as an Admin,
a Manager and an Employee. They cover sign-up roles, the leave workflow and balance,
team-only access, attendance, and checking that no response contains a password hash.
They also run on every push through GitHub Actions.

## Next steps
- A screen for Admins to change roles and assign managers
- Pagination on the employee and leave tables
- Email notification when leave is approved or rejected
- Refresh tokens (the current JWT expires after 24 hours)
- Docker Compose for Postgres, backend and frontend together

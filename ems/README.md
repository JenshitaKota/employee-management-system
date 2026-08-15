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
1. Go to `http://localhost:5173/register`
2. Register an Admin account first (pick "Admin" in the role dropdown)
3. Register a Manager, then an Employee (you can set `managerId` via the API directly,
   or extend the register form to include a manager dropdown — good first feature to add)
4. Log in as the Employee → apply for leave
5. Log in as the Manager/Admin → approve or reject it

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

## Things worth extending (good "what would you add next" answers for interviews)
- Pagination on the employee/leave tables
- Email notification on leave approval/rejection
- A proper manager-picker dropdown at registration instead of raw `managerId`
- Refresh tokens (current JWT just expires after 24h, no silent refresh)
- Docker Compose file to spin up Postgres + backend + frontend together
- Unit tests for the service layer (LeaveService's balance-deduction logic is the
  best candidate — it has real edge cases: exact balance match, insufficient balance,
  approving after balance already changed)

---

## Resume bullet points (for you to adapt, not copy verbatim)

- Built a full-stack Employee Management System with **Spring Boot, Spring Security,
  and React**, implementing **JWT-based stateless authentication** and **three-tier
  Role-Based Access Control** (Admin/Manager/Employee) enforced at both the URL and
  row level.
- Designed a **relational schema** (PostgreSQL/JPA) modeling manager hierarchies via
  self-referencing foreign keys, with **transactional leave-balance logic** that
  prevents over-approval of leave days.
- Implemented a **REST API** with centralized exception handling and DTO-based
  responses to avoid entity-leakage and circular-serialization issues.
- Built a responsive **React frontend** with protected, role-aware routing and an
  Axios interceptor for automatic JWT attachment and session expiry handling.

Adjust the specifics once you've actually run it and added a feature or two of your
own — interviewers will ask "walk me through this" and "what would you change," and
you want real, first-hand answers, not memorized lines.

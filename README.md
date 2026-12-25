# Employee Management System

Simple Employee Management System (EMS) — Spring Boot backend + Vite React frontend.

## Demo
- Backend: Spring Boot (Maven)
- Frontend: Vite + React

## Tech stack
- Java 21, Spring Boot, Spring Security, Spring Data JPA, H2 (dev)
- Maven
- React + Vite, Axios
- Node.js (frontend)

## Local setup

Prereqs: Java 21, Maven, Node.js, npm

Backend

```bash
cd ems/backend
mvn clean package
java -jar target/employee-management-system-1.0.0.jar
```

Frontend

```bash
cd ems/frontend
npm install
npm run dev
# open http://localhost:5173
```

API

- POST `/api/auth/register` — register user
- POST `/api/auth/login` — returns JWT
- Attendance and leave endpoints under `/api/attendance` and `/api/leave`

Notes

- The backend uses an in-memory H2 DB for local testing by default. Data is not persisted across restarts.
- To change API URL for the frontend, set `VITE_API_URL` when starting the dev server.

Contributing

1. Fork
2. Create a branch
3. Open a PR

License

This project is licensed under the MIT License — see `LICENSE`.

## Screenshots

- Dashboard:

	![Dashboard](ems/frontend/screenshots/dashboard.png)

- Home / Login:

	![Home](ems/frontend/screenshots/home.png)

# InternTrack

**InternTrack** is a full-stack internship management system. It helps a company manage interns, line managers, tasks, attendance and progress reports in one place.

It has three user roles, each with its own dashboard:

| Role | What they can do |
|------|------------------|
| **System Admin** | Create and manage line managers, view and remove interns, view all attendance, see company-wide reports, manage settings |
| **Line Manager** | Assign tasks to their interns (with files), review submissions, confirm completed tasks, track attendance and progress |
| **Intern** | See assigned tasks, upload progress and completion files, mark attendance, view their own progress and performance |

---

## Features

- **Secure login with JWT** and role-based access (Spring Security + BCrypt password hashing)
- **Temporary passwords** for new accounts, with a forced password change on first login
- **Task workflow:** `TODO → IN_PROGRESS → COMPLETED → CONFIRMED` (plus `BLOCKED`)
- **File uploads** for task resources and task submissions (up to 5 files, 5 MB each)
- **Attendance tracking:** Present, Absent, Late, On Leave
- **Reports and charts** for admins, managers and interns, with monthly filters and **CSV export**
- **"Ask to Know" assistant:** a built-in helper that answers questions like *"what tasks are pending?"* based on your role
- **Email notifications** (optional) through a separate notification microservice:
  - intern is emailed when a task is assigned
  - line manager is emailed when an intern submits a task
  - intern is emailed when a task is confirmed
- Light/dark theme support in the UI

---

## Tech stack

| Part | Technology |
|------|------------|
| Frontend | React 19, Vite, React Router |
| Backend API | Java 21, Spring Boot 4, Spring Security, Spring Data JPA, JJWT |
| Notification service | Java, Spring Boot 3, Spring Mail (SMTP) |
| Database | MySQL |

---

## Project structure

```
InternTrack/
├── backend/                 # Main Spring Boot REST API (port 8081)
│   └── src/main/java/com/InternTrack/
│       ├── controller/      # REST endpoints
│       ├── service/         # Business logic
│       ├── repository/      # JPA repositories
│       ├── model/           # Database entities
│       ├── dto/             # Request / response objects
│       ├── security/        # JWT, login, password rules
│       ├── notification/    # Client that calls the notification service
│       └── config/          # Startup setup, error handling
├── notification-service/    # Email microservice (port 8082)
├── frontend/                # React app (port 5173)
│   └── src/components/      # SystemAdmin, LineManager, Intern, Auth, Common
├── docs/                    # Architecture diagrams
├── .env.example             # List of environment variables to set
└── README.md
```

---

## How it works

```
 React frontend (5173)
        │  REST + JWT
        ▼
 InternTrack backend (8081) ───── MySQL
        │  REST + API key (optional)
        ▼
 Notification service (8082) ───── SMTP email server
```

---

## Getting started

### 1. What you need

- **Java 21** or newer (the notification service is set to Java 26 in its `pom.xml`)
- **Maven 3.9+** (or use the included `mvnw` wrapper in `backend/`)
- **Node.js 20+** and npm
- **MySQL 8**

### 2. Clone the project

```bash
git clone https://github.com/<your-username>/InternTrack.git
cd InternTrack
```

### 3. Set up the database

Start MySQL. The app creates the `InternTrack` database and tables by itself on first run.
You only need to give it your MySQL username and password (next step).

### 4. Set environment variables

Copy `.env.example` and fill in your own values. Then set them in your terminal or in your IDE's run configuration.

**Windows (PowerShell):**

```powershell
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your-mysql-password"
$env:JWT_SECRET="a-long-random-string-of-at-least-32-characters"
```

**macOS / Linux:**

```bash
export DB_USERNAME=root
export DB_PASSWORD=your-mysql-password
export JWT_SECRET=a-long-random-string-of-at-least-32-characters
```

### 5. Run the backend

```bash
cd backend
./mvnw spring-boot:run        # Windows: mvnw.cmd spring-boot:run
```

The API starts at `http://localhost:8081`.

### 6. Run the frontend

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:5173` in your browser.

### 7. Log in

On first start, the backend creates a default System Admin account:

| Email | Password |
|-------|----------|
| `admin@interntrack.com` | `1234` |

> **Change this password right after your first login** (Profile page).

The admin creates line managers, and each line manager creates their own interns. Each new account gets a temporary password and must change it on first login.

### 8. (Optional) Turn on email notifications

See [`notification-service/README.md`](notification-service/README.md). In short:

1. Set the `MAIL_*` and `NOTIFICATION_SERVICE_API_KEY` variables.
2. Run `mvn spring-boot:run` inside `notification-service/`.
3. Set `NOTIFICATION_ENABLED=true` for the backend, using the same API key.

If email sending fails, tasks still save normally. The error is only logged.

---

## Environment variables

| Variable | Used by | Description | Default |
|----------|---------|-------------|---------|
| `DB_URL` | backend | MySQL JDBC URL | `jdbc:mysql://localhost:3306/InternTrack?createDatabaseIfNotExist=true` |
| `DB_USERNAME` | backend | MySQL user | `root` |
| `DB_PASSWORD` | backend | MySQL password | *(empty)* |
| `JWT_SECRET` | backend | Secret used to sign login tokens (min 32 chars) | dev-only value |
| `NOTIFICATION_ENABLED` | backend | Turn email notifications on/off | `false` |
| `NOTIFICATION_BASE_URL` | backend | Address of the notification service | `http://localhost:8082` |
| `NOTIFICATION_SERVICE_API_KEY` | both services | Shared secret between the two services | *(empty)* |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_FROM` | notification service | SMTP settings | see its README |
| `VITE_API_BASE_URL` | frontend | Backend API address | `http://localhost:8081/api` |

---

## Main API endpoints

All endpoints except login need the header `Authorization: Bearer <token>`.

| Method | Endpoint | Who | Purpose |
|--------|----------|-----|---------|
| POST | `/api/auth/login` | everyone | Log in, get a JWT |
| POST | `/api/auth/change-password` | all roles | Change password |
| GET / PUT | `/api/system-admin/me` | admin | View / update admin profile |
| POST / GET | `/api/line-manager` | admin | Create / list line managers |
| PUT / DELETE | `/api/line-manager/{id}` | admin | Update / delete a line manager |
| GET / PUT | `/api/line-manager/me` | manager | View / update own profile |
| POST | `/api/interns` | manager | Create an intern |
| GET | `/api/interns/all` | admin | List all interns |
| GET | `/api/interns/my-interns` | manager | List own interns |
| GET / PUT | `/api/interns/me` | intern | View / update own profile |
| DELETE | `/api/interns/{id}` | admin | Delete an intern |
| POST / GET | `/api/task` | manager | Create task (JSON or with files) / list tasks |
| GET / PUT / DELETE | `/api/task/{id}` | manager | View / edit / delete a task |
| PUT | `/api/task/{id}/confirm` | manager | Confirm a completed task |
| GET | `/api/task/my-tasks` | intern | List own tasks |
| PUT | `/api/task/{id}/status` | intern | Update task status |
| GET | `/api/task/{id}/submissions` | manager, intern | View submissions |
| PUT / GET | `/api/attendance/me` | intern | Mark / view own attendance |
| GET | `/api/attendance/all` | admin | View all attendance |
| GET | `/api/reports/admin` · `/manager` · `/me` | by role | Report data for charts |
| POST | `/api/assistant/ask` | all roles | Ask the built-in assistant |

---

## Architecture and roadmap

The diagrams in [`docs/`](docs/) show the **planned future design**:

- [System architecture](docs/system-architecture.png): the current Spring Boot app plus an AI chatbot service (Python, FastAPI, LangGraph, DeepSeek)
- [Microservices architecture](docs/microservices-architecture.png): splitting into User, Intern, Task and Chatbot services behind an API gateway

**Today**, the assistant is built into the Java backend and answers using rules, and email is the only separate microservice.

Planned next steps:

- [ ] AI chatbot microservice (FastAPI + LangGraph + DeepSeek)
- [ ] API gateway
- [ ] Docker Compose setup for one-command start
- [ ] More automated tests

---

## Running tests

```bash
cd backend && ./mvnw test
cd notification-service && mvn test
cd frontend && npm run lint
```

---

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE).

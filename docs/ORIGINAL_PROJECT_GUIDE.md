# Online Placement Management System — Simple Java 17 version

Final-year project | Amar Gaikwad

हा beginner-friendly full-stack project आहे. प्रत्येक feature ची HTML, JavaScript, Controller,
Service, Entity व Repository वेगळी ठेवली आहे. React, Lombok किंवा frontend build tool आवश्यक नाही.

## 1. Technology

- Frontend: HTML, CSS, plain JavaScript
- Backend: Java 17, Spring Boot 3.5.8, REST API
- Database: PostgreSQL (accounts, jobs, applications, tests, notification)
- ORM: Hibernate, Spring Data JPA
- MongoDB: AI history documents
- AI: Spring AI, Google Gemini (optional configuration)
- Security: Spring Security, signed JWT, BCrypt password hashing
- Build: Maven; deployment configuration: Docker Compose

## 2. Run in VS Code (Windows)

### Install
1. Java JDK 17 (not only JRE).
2. Apache Maven.
3. PostgreSQL with pgAdmin.
4. MongoDB Community Server, if you want AI history.
5. VS Code: Extension Pack for Java and Spring Boot Extension Pack.

Extract the ZIP. In VS Code choose **File > Open Folder** and select the folder containing
`pom.xml`. In Terminal > New Terminal (PowerShell), check:

```powershell
java -version
mvn -version
```

### Create PostgreSQL database
Open pgAdmin, connect to your local PostgreSQL server, open Query Tool for the default
`postgres` database, and run:

```sql
CREATE DATABASE placement_db;
```

Hibernate automatically creates the tables when Spring Boot starts.
The optional SQL script in `database/` adds explicit foreign keys after tables exist;
run it once only on a new development database if desired.

### Set environment variables
Use PowerShell in the project folder. Replace the two example passwords with your own.
The JWT secret is generated automatically below. Do not upload secrets to GitHub.

```powershell
$env:DB_USER = "postgres"
$env:DB_PASSWORD = "YOUR_POSTGRES_PASSWORD"
$env:ADMIN_EMAIL = "admin@placement.local"
$env:ADMIN_PASSWORD = "YOUR_OWN_ADMIN_PASSWORD_12_CHARS_OR_MORE"
$env:JWT_SECRET = [guid]::NewGuid().ToString() + [guid]::NewGuid().ToString()
$env:SEED_DEMO = "true"
mvn spring-boot:run
```

Use the password that you actually set during PostgreSQL installation. Admin account
is created on its first successful startup; later changing the environment variable
does not reset an existing admin password. SEED_DEMO creates 30 illustrative company
accounts/job listings on a fresh database; these are not verified vacancies. They do
not have shared login passwords. Register your own company for a complete recruiter demo.

Open **http://localhost:8080**. Do not open login.html using Live Server or directly
double-click the file: the frontend and REST API are both served by Spring Boot.

For login choose the correct role. Email/password must match your registered account.
Admin email is the value you set above and password is your own chosen admin password.

## 3. Demonstrate the complete workflow

1. Register a STUDENT and a COMPANY using separate email addresses.
2. Login as ADMIN using your configured admin email/password.
3. Open Manage Users, approve the new company.
4. Login as COMPANY; post a job with minimum CGPA.
5. Login as STUDENT; update profile (CGPA, graduation year), upload a valid PDF resume.
6. Search Jobs and apply to a job you are eligible for.
7. Login as COMPANY; open Applications; shortlist the student, set interview details or select.
8. Login as STUDENT; track application status, read notifications and complete an online MCQ test.
9. Login as ADMIN; view counts and export the CSV report.

Each action persists to PostgreSQL. Logout before switching roles. The JWT is kept
in sessionStorage (not the password).

## 4. Configure optional AI

Start MongoDB. By default its database URI is mongodb://localhost:27017/placement_ai_db.
Obtain your Google Gemini API key from Google AI Studio, read applicable terms and
usage limits, and keep it private. Stop Spring Boot using Ctrl+C. Then set:

```powershell
$env:MONGODB_URI = "mongodb://localhost:27017/placement_ai_db"
$env:GEMINI_API_KEY = "YOUR_GEMINI_API_KEY"
$env:AI_CHAT_MODEL = "google-genai"
$env:GEMINI_MODEL = "gemini-2.5-flash"
mvn spring-boot:run
```

Log in as a student and open AI Career Assistant. Options: career chat, resume feedback,
interview questions and job-match suggestions. Match uses the provided text, not an
automatic database-wide job ranking. For resume analysis the user must consent
to sending extracted PDF text to Gemini. MongoDB stores the AI result and metadata.
AI advice may be inaccurate; it never automatically selects or rejects students.
Without a valid key, core placement features still work and AI requests report that AI
is disabled. Model access and provider quota depend on your account.

## 5. File structure and learning order

```text
Online_Placement_Management_System_Simple_Java17/
  pom.xml
  Dockerfile
  compose.yaml
  .env.example
  database/
  src/main/java/com/placement/
    PlacementApplication.java
    entity/           # Database table classes
    repository/       # JPA CRUD interfaces
    service/          # Business logic
    controller/       # REST API endpoints
    config/           # Security and sample data
  src/main/resources/
    application.properties
    static/
      index.html, login.html, register.html
      student-dashboard.html, company-dashboard.html, admin-dashboard.html
      jobs.html, applications.html, resume.html, tests.html
      profile.html, notifications.html, ai.html, admin-users.html, reports.html
      css/styles.css
      js/common.js and feature-specific JavaScript files
  src/test/
```

Learn in this order:
1. `index.html`, `login.html`, `css/styles.css` — UI.
2. `js/auth.js`, `js/common.js` — form events and fetch() REST calls.
3. `entity/User.java` — PostgreSQL users table.
4. `repository/UserRepository.java` — save and find users.
5. `service/AuthService.java` — registration, BCrypt password and login logic.
6. `controller/AuthController.java` — REST endpoint receives the HTTP request.
7. `config/SecurityConfig.java` — JWT creation and validation.
8. `JobController`, `JobService`, `JobRepository` and `Job` — recruitment.
9. Resume, tests, admin, notifications and finally AI.

Example request journey:

```text
login.html
  -> auth.js (fetch POST /api/auth/login)
  -> AuthController
  -> AuthService
  -> UserRepository
  -> PostgreSQL
  <- JSON with signed JWT and user information
```

Entity = table mapping. Repository = database operations. Service = rules / logic.
Controller = request and response. Frontend = what the user sees.

## 6. Main API routes

| Method | Path | Purpose |
|---|---|---|
| POST | /api/auth/register | Register student/company |
| POST | /api/auth/login | Login and JWT |
| GET | /api/data | Role-specific dashboard data |
| PUT | /api/profile | Edit profile |
| POST | /api/jobs | Company posts job |
| PUT | /api/jobs/{id} | Edit job |
| POST | /api/jobs/{id}/apply | Student applies |
| PATCH | /api/applications/{id} | Update recruitment status |
| PATCH | /api/admin/users/{id} | Admin approves/blocks users |
| POST | /api/resume | Upload multipart PDF |
| GET | /api/resume/{studentId} | Authorized resume download |
| DELETE | /api/resume | Remove resume record |
| POST | /api/tests/{id}/start | Start timed assessment |
| GET | /api/tests/attempts/{id}/questions | Retrieve questions |
| POST | /api/tests/attempts/{id}/submit | Submit answers |
| POST | /api/notices/read | Mark notices read |
| POST | /api/ai | Ask Gemini |
| GET | /api/ai/history | MongoDB history |

## 7. Docker deployment (optional)

Install Docker Desktop and start it. Copy the template:

```powershell
Copy-Item .env.example .env
```

Edit the new .env file, fill DB_PASSWORD, MONGO_PASSWORD (URL-safe alphanumeric),
JWT_SECRET (32+ random characters), ADMIN_EMAIL, ADMIN_PASSWORD (12+ characters).
Set AI_CHAT_MODEL=google-genai and GEMINI_API_KEY only if AI is configured.
Then:

```powershell
docker compose up --build -d
docker compose logs -f app
```

Open http://localhost:8080. To stop: `docker compose down`. Do not add `-v` unless
you deliberately want to delete all persistent data. Production hosting needs TLS,
secret management, migrations, backups, monitoring, rate limits and regular updates.

This ZIP is a source-code edition, not itself a public deployment. GitHub Pages
cannot host Spring Boot, PostgreSQL or MongoDB. Use a Docker-capable server for
a public full-stack deployment.

## 8. Verification and limits

Run `mvn test` on a full JDK 17. The integration test uses a separate temporary H2
database and verifies account creation, admin approval, separate role permissions,
profile updates, PDF upload, applying, duplicate protection and shortlisting.
MongoDB and Gemini live credentials are not part of this test. Browser interactions
and deployment on your PC/cloud should be checked after local setup.

The project is educational, not yet a hardened public campus recruitment platform.
Email delivery, password reset, secure coding-question execution, test authoring UI,
and file-retention cleanup are not included. Notifications are in-app.
PDF files are stored in the uploads folder; deleting/replacing a resume may leave
unreferenced files for administrator cleanup. Back up this folder and the database.


Verification performed when preparing this ZIP: Java sources compiled targeting Java 17;
Spring Boot H2 workflow integration test: 1 passed, 0 failures, 0 errors.
All 12 frontend JavaScript files passed syntax checks. Local HTML file references were checked.
The test runtime here was Java 21 with a Java 17-targeting compiler, not a fresh local
PostgreSQL/MongoDB/Gemini installation.

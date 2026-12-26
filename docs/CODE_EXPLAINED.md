# Simple code learning guide — Marathi + English

## 1. Project architecture

User -> HTML form -> JavaScript fetch() -> Spring Boot Controller
-> Service -> Repository -> PostgreSQL -> JSON response -> UI

For AI: JavaScript -> CareerController -> CareerService -> AiService
-> Spring AI -> Gemini -> MongoDB (AI result history) -> UI.

Each layer has one purpose. Do not try to memorize every line at once.
Start with registration and login; then understand one full feature at a time.

## 2. Main folders

```text
Online_Placement_Management_System/
  pom.xml                          Maven dependencies and Java 17
  Dockerfile                       App container build
  compose.yaml                     App + PostgreSQL + MongoDB containers
  .env.example                     Empty examples for secrets
  database/
    postgresql_constraints.sql     Optional integrity constraints after tables exist
  src/main/java/com/placement/
    PlacementApplication.java      Starts Spring Boot
    config/                        Security and demo data
    entity/                        Database table objects
    repository/                    Database operations
    service/                       Business rules
    controller/                    REST API endpoints
  src/main/resources/
    application.properties         Port, database, security and AI settings
    static/
      *.html                       Web pages
      css/                         Page design
      js/                          UI behaviour and API requests
  src/test/                        Backend integration test
  tests/                           JavaScript logic tests
  docs/                            Learning guide and test checklist
```

## 3. Core Java backend — file-by-file

| File (entity/) | Meaning |
|---|---|
| User.java | Student, Company, Admin account, profile, password hash |
| Job.java | Job details, skills, company, required CGPA, open status |
| Application.java | Student applies to job, status, interview details |
| Resume.java | Uploaded PDF metadata and server file identifier |
| Quiz.java | Assessment title and settings |
| Question.java | MCQ question and choices |
| Attempt.java | Student test attempt, time, score |
| Notice.java | In-app notifications |

@Entity = Java class database table म्हणून map होते.
@Id = primary key; @GeneratedValue = database-generated ID.
@Repository / JpaRepository = database CRUD methods; Spring Data provides their implementation.

Each entity has a corresponding repository under repository/. For example:

- UserRepository: findByEmail
- JobRepository: findByCompanyId
- ApplicationRepository: findByStudentId and duplicate check
- ResumeRepository: findByStudentId
- QuizRepository, QuestionRepository, AttemptRepository, NoticeRepository: assessments and notifications

| Controller | Service | Work |
|---|---|---|
| AuthController | AuthService | Registration, role login and token |
| DashboardController | DashboardService | Role-based dashboard and profile |
| JobController | JobService | Job posting, editing, apply, status/interview |
| ResumeController | ResumeService | Validate PDF, upload/download/delete |
| TestController | TestService | Start quiz, fetch questions, submit and score |
| NoticeController | NoticeService | Read in-app notifications |
| AdminController | AdminService | Admin manages user approval and active state |
| CareerController | CareerService, AiService | Resume analysis, AI chat and AI history |

Other helpers:

- PortalSupport.java: checks active/approved accounts and allowed roles, finds jobs and adds notices.
- Input.java: checks request fields, strings and number ranges.
- ApiErrorHandler.java: handles exceptions and returns readable JSON errors.
- SecurityConfig.java: Spring Security, BCrypt, JWT issuing and JWT decoding.
- SeedData.java: creates initial admin if configured, sample assessments and optional demo jobs.

## 4. Simple login journey

1. login.html displays a form.
2. js/auth.js reads submitted email, password and role.
3. js/common.js uses fetch() to POST /api/auth/login.
4. AuthController receives the JSON.
5. AuthService finds the email via UserRepository and checks password using BCrypt.
6. Server returns a signed JWT. JS saves the JWT in sessionStorage.
7. Based on role, JS redirects to the appropriate dashboard.
8. Future API requests include Authorization: Bearer <token>.
9. Backend verifies the signature and checks the user's role, active and approved flags.

Passwords are hashed, not stored as plaintext. Role-based restrictions run in the backend,
not just the sidebar.

## 5. Frontend files

| HTML | JS | Purpose |
|---|---|---|
| index.html | Inline landing content | Home page, feature overview; links to login/register |
| login.html, register.html | auth.js | Auth forms |
| student-dashboard.html, company-dashboard.html, admin-dashboard.html | dashboard.js | Role overview |
| jobs.html | jobs.js | Search, apply, post/edit job |
| applications.html | applications.js | Track and update status |
| profile.html | profile.js | Edit student/company profile |
| resume.html | resume.js | Upload and download PDF |
| tests.html | tests.js | Timed assessments |
| notifications.html | notifications.js | In-app messages |
| admin-users.html | admin.js | Admin approval |
| reports.html | reports.js | Basic admin CSV |
| ai.html | ai.js | AI request form and history |
| readiness.html | readiness.js + readiness-model.js | Rule-based score and skill gaps |
| mock-interview.html | mock-interview.js + mock-interview-model.js | Interview practice and validated AI evaluation |
| resume-builder.html | resume-builder.js + resume-builder-model.js | Editable live preview and optional AI rewriting |
| career-tools.html | career-tools.js + career-tools-model.js | Five career tabs |
| interview-calendar.html | interview-calendar.js + career-tools-model.js | Interview month display and scheduling |
| admin-analytics.html | admin-analytics.js + career-tools-model.js | Live reports by cohort |

common.js = shared API helper, sidebar, login session and messages. Model JS files contain
functions that calculate or validate data. Other JS files handle clicks, UI and API calls.
Search for function names rather than trying to learn all code in a single day.

## 6. Important feature examples

### Apply for a job
jobs.js -> POST /api/jobs/{id}/apply -> JobController -> JobService.
JobService checks student role, job open status, CGPA, resume uploaded and duplicate
application. ApplicationRepository saves the application; Notification is created.

### Company schedules an interview
interview-calendar.js -> PATCH /api/applications/{id}.
The existing server verifies job ownership/company or admin role, validates status,
stores date/time details and sends a Notice. Student sees it through GET /api/data.

### Gemini request
career-tools.js or ai.js -> POST /api/ai -> CareerController -> CareerService -> AiService.
AiService calls the configured Spring AI ChatModel and inserts the generated result in
MongoDB. An uploaded resume requires consent before extraction and sending to AI.

### Admin analytics
GET /api/data returns admin-authorized records. career-tools-model.js counts distinct
students with Selected applications and computes cohort rates. admin-analytics.js
creates bars, tables and CSV. It does not insert fake statistics.

## 7. Study order (suggested)

1. HTML forms, CSS and basic JS events.
2. login/register and common.js (fetch, JSON).
3. Entity / Repository / Service / Controller with User.
4. Job and Application flow.
5. SecurityConfig and JWT.
6. Resume, tests and admin workflows.
7. Spring AI, MongoDB and advanced career tools.
8. Docker and deployment.

For viva: explain one request end-to-end, show data in pgAdmin and show the same result
in the dashboard. Be clear about actual implementation versus intended future features.

# AI-Powered Online Placement & Career Management System

**Final year project — Amar Gaikwad**

हे संपूर्ण source code आहे. वेगळे जुने frontend update ZIP लागणार नाहीत.
Java 17 + Spring Boot, HTML/CSS/JavaScript, PostgreSQL, MongoDB, Gemini, JWT आणि Docker
हेच आधीचे technology stack ठेवले आहे. Code feature-wise files मध्ये विभागला आहे.

## 1. Start here (Windows VS Code)

1. आधीचा चालू project Ctrl+C करून थांबव. जुन्या project चा backup ठेव.
2. Complete ZIP extract कर. VS Code > File > Open Folder मध्ये
   **Online_Placement_Management_System** (ज्यामध्ये pom.xml आहे) निवड.
3. तुझा PostgreSQL server सुरू असला पाहिजे. तू वापरत असलेला port 5433 default आहे.
   pgAdmin मध्ये placement_db आधीच असल्यास पुन्हा create करू नको.
   नवीन database आवश्यक असेल तर default postgres database च्या Query Tool मध्ये
   एकदाच `CREATE DATABASE placement_db;` run कर.
   Hibernate startup वेळी tables बनवते / update करते.

**Existing data:** हा ZIP तुझा database backup नाही. Existing PostgreSQL DB URL, user
आणि password वापरल्यास जुने accounts/jobs/applications राहतील. Existing resume PDF
files जुना project च्या uploads folder मध्ये आहेत. तो folder सुरक्षित ठेव आणि जुना
upload path वापर किंवा त्याची copy या नवीन project मध्ये uploads नावाने ठेव.
MongoDB चालू असल्यास जुना URI वापरल्याने पूर्वीची AI history राहील.
एकाच वेळी दोन्ही application instances चालवू नकोस.

### Configure PowerShell terminal

Terminal > New Terminal (PowerShell). खालील commands मध्ये placeholders बदलून तुझे
खरे settings वापर. Password/API key कोणालाही पाठवू नको; GitHub वर टाकू नको.

```powershell
$env:JDBC_URL = "jdbc:postgresql://localhost:5433/placement_db"
$env:DB_USER = "postgres"
$env:DB_PASSWORD = "YOUR_POSTGRES_PASSWORD"
$env:ADMIN_EMAIL = "admin@placement.local"
$env:ADMIN_PASSWORD = "YOUR_OWN_ADMIN_PASSWORD_12_CHARS_OR_MORE"
$env:JWT_SECRET = [guid]::NewGuid().ToString() + [guid]::NewGuid().ToString()
$env:SEED_DEMO = "true"
```

Admin account आधीपासून असेल तर त्याच email आणि password ने login कर.
ADMIN_PASSWORD बदलल्याने जुना account reset होत नाही. Fresh database मध्येच
नवीन admin तयार करण्यासाठी हा variable उपयोगी आहे.
Fresh database मध्ये SEED_DEMO=true दिल्यास 30 illustrative company/job records
बनतात. त्या वास्तविक verified vacancies नाहीत; demo companies ना shared password नाही.

### Option A — नवीन पूर्ण JAR build करून run कर (recommended)

```powershell
mvn -DskipTests package
java -jar target/placement-management-1.0.0.jar
```

जर mvn is not recognized आले तर VS Code मधील Maven Explorer मध्ये project
expand करून Lifecycle > package वापर. Java Extension Pack आणि Maven for Java
extensions असावेत. Build Success आल्यानंतर वरचा java -jar command त्याच PowerShell
terminal मध्ये चालव, जेथे environment variables सेट केले आहेत.
Deployment साठी नेहमी नवीन source पासून build केलेला JAR वापर.

### Option B — जुना working JAR वापर (नवीन build न करता local test)

या ZIP मधील Java backend हा आधीच चालू असलेल्या Simple Java17 project चाच आहे.
त्या project मधील target/placement-management-1.0.0.jar ची copy या नवीन folder
मधील target नावाच्या folder मध्ये ठेव. जुना JAR delete करू नको.
नंतर नवीन project root मधून, वरचे environment variables सेट करून:

```powershell
java -jar target/placement-management-1.0.0.jar "--spring.web.resources.static-locations=file:./src/main/resources/static/,classpath:/static/"
```

हे नवीन HTML/CSS/JS source directory मधून serve करेल. जुन्या JAR चे embedded
configuration वापरले जात असल्यामुळे JDBC_URL आणि इतर settings environment variables
मधूनच द्यावेत. ही पद्धत local testing साठी आहे, fresh production build साठी नाही.

### Open website

http://localhost:8080

Live Server वापरू नको. Spring Boot frontend आणि REST API दोन्ही serve करतो.
Login role निवड. Company account register झाल्यावर admin ने approve करणे आवश्यक आहे.

## 2. Gemini AI चालू कर

MongoDB service चालू ठेव. Running app Ctrl+C करून त्याच terminal मध्ये खालील सेट कर:

```powershell
$env:MONGODB_URI = "mongodb://127.0.0.1:27017/placement_ai_db"
$env:GEMINI_API_KEY = "YOUR_OWN_GEMINI_API_KEY"
$env:AI_CHAT_MODEL = "google-genai"
$env:GEMINI_MODEL = "gemini-2.5-flash"
```

Option A किंवा B मधील run command पुन्हा चालव. API key/AI model access आवश्यक आहे.
AI configured नसेल तरी core placement features, rule-based job matching, manual
resume builder, keyword checker, calendar, analytics आणि practice चालू शकतात.
AI result मध्ये चुका असू शकतात; तो final hiring decision नाही. Gemini calls ला
provider quota/charges लागू शकतात. AI history MongoDB मध्ये जतन होते.

## 3. Project features

| Role | Features |
|---|---|
| Student | Registration, login, profile, jobs, apply, application tracking, resume upload, tests, notifications |
| Student AI | Career chatbot, uploaded PDF analysis, career guidance, interview practice, resume builder, optional AI learning advice |
| Student career tools | Placement readiness, skill gap analysis, Career Copilot, job matching, eligibility, 30-day roadmap, resume keyword checker, coding output practice |
| Company | Registration, admin approval, job posting and editing, application tracking, resume download, shortlisting, interview scheduling, selection/rejection |
| Admin | User approval/activity, jobs, reports, company/student counts, interview calendar, live cohort analytics, CSV export and print |
| Platform | PostgreSQL persistence, JWT login, BCrypt password hashing, MongoDB AI history, Docker build |

Important: coding practice checks expected output (no compiler); resume checker is
keyword coverage (not an actual employer ATS); readiness is an educational formula;
branch/backlog filtering is not implemented. Calendar uses existing application records
and in-app notifications. Manual resume drafts and practice progress are not saved in
the server database. AI functionality requires configured Gemini and MongoDB.

## 4. Code शिकण्यासाठी

Read **docs/CODE_EXPLAINED.md** first. Each page has its own HTML and JS.
Backend is separated into Entity, Repository, Service and Controller.
There is no React, Node server, Lombok, frontend build tool or separately deployed frontend.

All advanced feature details are under docs/. The earlier README files are kept as
technical references; this complete ZIP already includes their files, so skip their
old patch installation steps.

## 5. Testing

```powershell
mvn test
```

Java tests use a separate H2 database. They do not reset your actual PostgreSQL database.
For the standalone JavaScript logic tests (if Node.js is installed):

```powershell
node tests/readiness-test.js
node tests/mock-interview-test.js
node tests/resume-builder-test.js
node tests/career-tools-test.js
```

See docs/TESTING_CHECKLIST.md. The previous unchanged Java backend passed its
H2 workflow test; this assembled ZIP could not rerun Maven in the current environment
because Maven dependencies were unavailable. All JS test suites, JS syntax and
local HTML references were rechecked. This is a source ZIP, not a prebuilt JAR.
Actual Windows setup, live Gemini, real database, responsive UI and production deployment
still require verification.

## 6. Docker / deployment

Dockerfile, compose.yaml and .env.example are included. For a separate container database,
copy .env.example to .env, fill the required secrets and use docker compose up --build -d.
It does not automatically connect to or migrate your existing Windows PostgreSQL DB.
Do not delete database volumes. Public deployment needs secure configuration, HTTPS,
rate limits, backups and security review. GitHub Pages cannot run this Spring Boot backend.
See docs/ORIGINAL_PROJECT_GUIDE.md for deployment configuration and API reference.

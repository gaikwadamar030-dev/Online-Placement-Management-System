# OPMS — Career Copilot & Final Features Update (Java 17)

This is a **cumulative frontend source-code update** for the existing simple Java 17
Spring Boot project already running on your computer. It includes all the previously
delivered Placement Readiness, Skill Gap, AI Mock Interview and AI Resume Builder files,
plus seven new modules. Your existing landing page, database, Java classes,
application.properties and credentials are not replaced.

## 1. Installation (Windows / VS Code)

1. Stop Spring Boot with Ctrl+C in the PowerShell terminal that currently runs it.
2. Extract the ZIP. Back up any personal edits to static/js/common.js.
3. Copy the extracted src folder into your existing project (the folder containing
   pom.xml). Merge folders and replace the files included in the update.
   Do not delete or overwrite the entire original project directory.
4. Use the same PowerShell terminal (retains your existing DB and AI environment variables).
   From the project root, run:

```powershell
java -jar target/placement-management-1.0.0.jar "--spring.web.resources.static-locations=file:./src/main/resources/static/,classpath:/static/"
```

5. Open http://localhost:8080 and sign in. Press Ctrl+F5 to refresh.
   For production deployment, package the project again so the new static files are included
   in the JAR. This frontend patch does not require a new database or Maven build for local use.

## 2. Seven new modules

### Student login → Career Copilot
URL: http://localhost:8080/career-tools.html

- Overview: chooses a target job from real open postings and displays readiness points,
  actual application counts, completed assessment counts, actionable next steps.
  Optional Gemini advice calls the existing AI endpoint after consent.
- Job Matching: compares listed skills with exact skill matching and common aliases,
  ranks open jobs, filters by readiness or application state, shows eligibility reasons
  and submits applications via the existing backend. Current eligibility rules are open job,
  minimum CGPA, resume uploaded and no duplicate application. Skills are advisory, not
  an approval or rejection decision. Branch/backlog rules are not supported by the
  current database and are not invented. Matching is rule-based, not AI.
- Learning Roadmap: generates a 30-day plan using up to five job skills, missing skills first;
  mark tasks complete and download as text. Progress is stored in sessionStorage per
  account and target plan, not the database; closing the tab may clear progress.
  Generate a separate AI plan through Gemini using voluntary consent.
- Resume Checker: paste resume text and compare target-job keywords locally.
  Shows matched and missing keywords with coverage percentage. No real ATS integration
  or guarantee of selection. Pasted text stays in the current page. For existing
  uploaded-PDF AI analysis, use the existing AI page.
- Coding Practice: 11 output-prediction questions (Java, SQL, JavaScript), answer
  checking and explanations. This is educational code tracing; it is not an online
  compiler or judge. Progress is current-page only. Run examples in your IDE or pgAdmin.

### Student, Company, Admin login → Interview Calendar
URL: http://localhost:8080/interview-calendar.html

- Student: see your own scheduled interviews in a month calendar and a date list.
- Company: see your own job applications. Select an Under Review, Shortlisted or
  Interview application, choose a future date/time and venue/meeting details, then save.
- Admin: same scheduling controls for all applications.
- Saving calls PATCH /api/applications/{id} with status Interview. Existing Spring Boot
  logic persists the interview and sends an in-app student notification. No email,
  external calendar event or meeting link is automatically created.
- Dates are stored as ISO UTC plus optional details within the existing interview
  string field (maximum 240 chars) and shown in the browser's local time zone.
  Older free-text interview details are displayed separately without guessing dates.
  Calendar lists active interviews only (Interview and Shortlisted statuses).
- The existing Applications page continues to support status changes and interview
  details. Use the new Calendar form for machine-readable date/time.

### Admin login → Advanced Analytics
URL: http://localhost:8080/admin-analytics.html

- Real application stage counts, distinct students selected, registered students,
  active approved companies and open jobs. Filter by department and graduation year.
- Department-wise placement rate: distinct students with a currently Selected application
  divided by all registered students in the selected cohort.
  Multiple selected applications from one student count once.
- CSV export includes filters, metrics, stages and department breakdown; browser Print
  report supports Save as PDF. No salary averages are computed from unstructured
  salary text, and no historical placement rates are inferred from graduation year.

## 3. Architecture

Frontend HTML / CSS / JavaScript
  -> JWT authenticated existing REST API (Java 17 Spring Boot)
  -> PostgreSQL: profiles, jobs, applications, interview details, assessments, notifications
  -> Spring AI / Gemini for optional planning and advice
  -> MongoDB: AI result history

The patch does not change the actual server-side authorization rules. It uses the
same authenticated REST endpoints as the original project. AI requests send selected
professional fields only and require an explicit checkbox. Gemini may produce errors
or inaccurate advice. Review its output. No sensitive resume text is transmitted by the
local keyword checker. If Gemini is unavailable, local tools still function.

## 4. New files

- career-tools.html, js/career-tools.js: student modules (five tabs).
- interview-calendar.html, js/interview-calendar.js: calendar and scheduling.
- admin-analytics.html, js/admin-analytics.js: reports, charts, CSV.
- js/career-tools-model.js: pure logic for job matching, keywords, roadmap, date format,
  analytics, CSV safety and coding exercises.
- css/career-tools.css: page layout, charts, calendar and responsive design.
- js/common.js: adds links to the existing role-based sidebar.

## 5. Testing checklist

Automated tests in the extracted ZIP, if Node.js is installed:
```powershell
node tests/career-tools-test.js
node tests/readiness-test.js
node tests/mock-interview-test.js
node tests/resume-builder-test.js
```
All four logic test suites and JavaScript syntax checks passed during preparation,
along with static HTML reference and sidebar checks. Live browser rendering, provider
responses and database integration on your computer still need testing.

Manual integration tests:
- Student: choose a target; compare job CGPA and skills; apply once; duplicate disabled.
- Student: check keywords with JavaScript but not Java; compare target skills.
- Student: check a roadmap day, switch tabs and verify progress; test AI advice with
  Gemini enabled and disabled.
- Student: answer a coding exercise correctly/incorrectly and view explanation.
- Company: select an application under review, schedule a future date, verify saved
  status and notification; log in as student to verify date in the calendar.
- Admin: filter by department/year; compare the numbers to original application records.
  Export CSV and inspect data; a student with two selected applications counts once.
- Verify all earlier Dashboard, Jobs, Resume, Tests, AI Career Assistant, Readiness,
  Mock Interview and Resume Builder pages still open.
- Check mobile viewport, keyboard navigation and PDF print.
- Production: review and test backend security, rate limits, deployment configuration,
  backups and data privacy before using real student data.

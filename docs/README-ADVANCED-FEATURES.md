# OPMS — Advanced Features + AI Mock Interview

This is a cumulative frontend update for the existing Simple Java17 Spring Boot project.
It includes the earlier Placement Readiness and Skill Gap Analysis pages, plus the new AI
Mock Interview page. No new database, Maven dependencies, or backend classes are required.

## Install in Windows VS Code

1. Stop the current project (Ctrl+C in the PowerShell terminal that runs your JAR).
2. Extract this ZIP in a temporary folder.
3. Copy its `src` folder to your existing project root (the folder containing pom.xml).
   Accept the folder merge. Back up any custom changes to static/js/common.js first.
   Replace common.js and previous readiness files. The newer home page/index.html,
   original styles.css, all other HTML pages, backend classes, credentials and database are untouched.
4. Use the **same PowerShell terminal** that has your DB and Gemini environment variables.
   Start the existing JAR with the static source location override:

```powershell
java -jar target/placement-management-1.0.0.jar "--spring.web.resources.static-locations=file:./src/main/resources/static/,classpath:/static/"
```

No Maven build is required for this local frontend update. An ordinary future Maven package build
will include the updated static files inside the new JAR.

5. Open http://localhost:8080, log in as a Student and press Ctrl+F5 to refresh.
6. Sidebar shows:
   - Placement Readiness: http://localhost:8080/readiness.html
   - AI Mock Interview: http://localhost:8080/mock-interview.html

## Demo the mock interview

1. Choose Core Java, Spring Boot, SQL & Databases, or HR Interview.
2. Choose Beginner or Intermediate.
3. Choose Practice questions (uses built-in questions) or Generate with Gemini
   (requests five questions from the configured AI service).
4. Click Start interview. Answer each of the five questions in your own words. Use Previous/Next
   or question number buttons to review/edit your answers. Answers are held in the browser until submission.
5. Click Submit for AI evaluation on the last question. If some questions are blank, the app
   asks if you want to continue. Blank answers are worth zero. At least one answer is required.
6. The existing Spring Boot /api/ai endpoint sends the questions and written answers to Gemini.
   The app validates the JSON from Gemini and calculates a total from five individual 0–10 scores.
7. The report shows a score out of 50, percentage, comments, model-answer approaches and recommended improvements.
   Download report exports a text file. Start another interview resets the session.
8. If Gemini or MongoDB is unavailable, the app displays an error and preserves the current answers for retry.
   It does not invent an AI score. If AI generates invalid JSON, choose Retry or use the practice question source.

## Privacy and limitations

Do not include contact data or sensitive personal information in your answers. Submitted questions
and answers are sent to Gemini only when the student requests AI evaluation. The AI-generated report
and question-generation responses are stored by the existing MongoDB AI history service. The raw answer
drafts are not separately persisted; reload/navigation can discard them. This is an educational
practice interview. Gemini scores are estimates and should not be used as hiring decisions. No
audio recording or automatic speech recognition is included.

## Current features

Placement Readiness is unchanged: deterministic score from profile completeness (20), resume
presence (20), assessment results (30), and required skill matching (30). Choose an open job
and see gaps, CGPA eligibility and a Gemini-generated study plan. This is preparation, not employment probability.

## File architecture

```text
mock-interview.html
css/mock-interview.css
js/mock-interview-model.js   # question bank, prompt creation and JSON validation
js/mock-interview.js         # session, answer navigation, API calls, report rendering/export
js/common.js                 # role-based sidebar adds readiness and mock interview links
readiness.html
css/readiness.css
js/readiness-model.js
js/readiness.js
```

Frontend uses the existing authenticated GET /api/data (Spring Boot and PostgreSQL) and POST /api/ai
(Spring AI, Gemini and MongoDB). Existing authentication, SQL database and user data are unchanged.

## Verification

Node.js:
```powershell
node tests/mock-interview-test.js
node tests/readiness-test.js
```

Both automated logic test suites passed during preparation. HTML references and JS syntax were checked.
Live AI provider/configured database and browser rendering still need verification on your PC.

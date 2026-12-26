# Online Placement Management System — AI Resume Builder update

This cumulative frontend update includes Placement Readiness, Skill Gap Analysis,
AI Mock Interview, and the new AI Resume Builder. No changes to the existing Java 17
backend, database, home page, original styles.css, or authentication are needed.

## Install in Windows VS Code

1. Stop the running project with Ctrl+C in its PowerShell terminal.
2. Extract this ZIP. Back up any custom edits to static/js/common.js first.
3. Copy the extracted src folder into the existing project folder containing pom.xml.
   Merge folders and replace the included files if prompted. Do not delete other files.
4. In the same PowerShell terminal where you already configured your database and Gemini
   environment variables, run:

```powershell
java -jar target/placement-management-1.0.0.jar "--spring.web.resources.static-locations=file:./src/main/resources/static/,classpath:/static/"
```

The override serves your updated HTML/CSS/JS from the source directory. You do not need
Maven for this update. If you later deploy a packaged JAR, rebuild it to include these files.

5. Open http://localhost:8080, log in as Student and press Ctrl+F5.
6. Click AI Resume Builder in the sidebar, or open http://localhost:8080/resume-builder.html.

## How to use

- Existing student profile details are prefilled through GET /api/data.
- Edit the personal, education, career summary, skills, projects, experience and
  certification fields. The live preview shows only filled sections.
- To improve the writing, review the privacy note and check the consent checkbox,
  then click Generate AI suggestions. This calls the existing POST /api/ai chat endpoint
  and uses Gemini to suggest summary, project and experience wording.
- Review the suggested wording. Apply or discard it. Check all facts yourself.
  Empty project/experience fields remain empty; AI is instructed not to invent experience.
- Click Print / Save as PDF. Select Save as PDF (or Microsoft Print to PDF),
  A4 paper, and turn off browser headers and footers. Save as your-name-resume.pdf.
- Optional: Open the existing Resume page and upload your new PDF. It is not uploaded automatically.

The manual builder and PDF print work without calling AI. If Gemini or MongoDB is
unavailable, AI suggestions display an error and leave your draft untouched.
The draft is held on the current browser page; refreshing or leaving the page discards it.
Edits to the resume do not overwrite the student profile. Contact fields, college,
links, CGPA, year and certifications are not included in the AI request; remove any
private information from professional free-text fields before sending. AI output is
stored through the existing MongoDB history service. The text-based one-column
format is intended for readability; no specific ATS compatibility or job selection
outcome is guaranteed.

## Files

- resume-builder.html: input form and live preview
- css/resume-builder.css: responsive styles and A4 print layout
- js/resume-builder-model.js: profile mapping, AI prompt and response validation
- js/resume-builder.js: preview, consent, AI API request, apply and print
- js/common.js: role-based navigation
- README-ADVANCED-FEATURES.md: earlier features and instructions

## Tests

From the extracted update folder, if Node.js is installed:

```powershell
node tests/resume-builder-test.js
node tests/mock-interview-test.js
node tests/readiness-test.js
```

The three automated logic suites passed during preparation. Live Gemini, MongoDB
and PDF printing must still be checked in your own running project.

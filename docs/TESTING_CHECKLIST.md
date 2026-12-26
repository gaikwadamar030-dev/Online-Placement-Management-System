# Complete project manual test checklist

This checklist is for your own local test database or demo accounts. Avoid using real
student information until security/privacy review is complete.

## Setup
- [ ] PostgreSQL connects at configured port 5433 and placement_db exists.
- [ ] Spring Boot starts at http://localhost:8080.
- [ ] MongoDB is reachable on 27017; Gemini uses valid API key.
- [ ] No secret in committed files; no production account credentials used as test data.

## Student / Company / Admin
- [ ] Register a new student with a unique email. Login succeeds with correct password.
- [ ] Incorrect password and incorrect role fail. Duplicate registration fails.
- [ ] Register company; login denied before admin approval.
- [ ] Admin approves company; company login succeeds.
- [ ] Company posts job; student sees matching title, company, CGPA and skills.
- [ ] Student updates profile; verify data persists after logout/login.
- [ ] Upload test PDF under 5 MB; wrong file type rejected; download works.
- [ ] Eligible student applies; duplicate application rejected.
- [ ] Company views only its applicants; unauthorized endpoint requests denied.
- [ ] Company shortlists student, schedules interview, student receives in-app notification.
- [ ] Student sees date and time in calendar; company can reschedule.
- [ ] Complete assessment; result persists and is reflected by readiness.
- [ ] Admin reports display actual counts; department and year filters are accurate.
- [ ] Distinct selected students counted once even with multiple selected applications.
- [ ] Admin exports CSV and prints report.

## Career and AI tools
- [ ] Choose a target job; skill fit differentiates Java and JavaScript.
- [ ] Job matching accurately reflects current backend eligibility rules.
- [ ] Roadmap shows 30 days; check progress while tab remains open.
- [ ] Resume builder imports profile, preview updates and Print / Save as PDF works.
- [ ] Resume keyword checker detects required skills from pasted text locally.
- [ ] Coding exercise checks correct/incorrect output and explains answer.
- [ ] Gemini career chat, resume analysis, mock interview, roadmap, advice, resume
      rewriting work with valid configuration. Review and consent before AI requests.
- [ ] AI disabled/error case: manual features remain usable and show understandable errors.
- [ ] AI history appears and contains only appropriate test material.

## Quality and deployment
- [ ] Test laptop/mobile widths and keyboard navigation.
- [ ] Test role restrictions, session expiration, malicious input and API errors.
- [ ] Back up PostgreSQL/MongoDB and uploads separately.
- [ ] Build new JAR from the complete source; do not deploy old JAR without new assets.
- [ ] Configure environment variables and secure HTTPS on chosen public host.
- [ ] Review authentication, authorization, CSRF assumptions, data retention, privacy,
      rate limits, migrations and monitoring before public hosting.

## Verification history
- Original Java backend: prior Java-17-targeted compile and H2 workflow test passed.
- Assembled ZIP: Java backend sources are unchanged. Current environment had no
  Maven parent/dependency cache, so a new Maven build/test could not be run.
- All four JavaScript logic suites and JavaScript syntax passed during assembly.
- Browser rendering, live provider, actual PostgreSQL/MongoDB, security review and
  public deployment are outstanding.

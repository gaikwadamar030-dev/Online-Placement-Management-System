-- Optional relational integrity hardening after Hibernate creates tables.
-- Execute ONCE on a new development database in pgAdmin. Review existing data first.
BEGIN;
ALTER TABLE jobs ADD CONSTRAINT fk_job_company FOREIGN KEY (company_id) REFERENCES users(id);
ALTER TABLE applications ADD CONSTRAINT fk_application_student FOREIGN KEY (student_id) REFERENCES users(id);
ALTER TABLE applications ADD CONSTRAINT fk_application_job FOREIGN KEY (job_id) REFERENCES jobs(id);
ALTER TABLE resumes ADD CONSTRAINT fk_resume_student FOREIGN KEY (student_id) REFERENCES users(id);
ALTER TABLE notifications ADD CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES users(id);
ALTER TABLE questions ADD CONSTRAINT fk_question_quiz FOREIGN KEY (quiz_id) REFERENCES assessments(id);
ALTER TABLE test_attempts ADD CONSTRAINT fk_attempt_student FOREIGN KEY (student_id) REFERENCES users(id);
ALTER TABLE test_attempts ADD CONSTRAINT fk_attempt_quiz FOREIGN KEY (quiz_id) REFERENCES assessments(id);
CREATE INDEX IF NOT EXISTS idx_jobs_company ON jobs(company_id);
CREATE INDEX IF NOT EXISTS idx_apps_job ON applications(job_id);
CREATE INDEX IF NOT EXISTS idx_notice_user ON notifications(user_id);
CREATE INDEX IF NOT EXISTS idx_questions_quiz ON questions(quiz_id);
CREATE INDEX IF NOT EXISTS idx_attempt_student ON test_attempts(student_id);
COMMIT;

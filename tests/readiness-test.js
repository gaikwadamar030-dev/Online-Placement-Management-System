const assert = require("node:assert/strict");
const { compareSkills, calculateTests, calculateReadiness } =
    require("../src/main/resources/static/js/readiness-model.js");

const job = { skills: "Java, Spring Boot, PostgreSQL, REST APIs" };
const profile = {
    college: "Example College", branch: "CSE", cgpa: 7,
    skills: "Java, SpringBoot, Postgres, Java, JavaScript"
};
const data = {
    user: profile, resume: { fileName: "resume.pdf" },
    tests: [{ id: 1 }, { id: 2 }],
    attempts: [
        { quizId: 1, score: 4, total: 5, completedAt: "2026-01-01T12:00:00Z" },
        { quizId: 1, score: 5, total: 5, completedAt: "2026-01-02T12:00:00Z" },
        { quizId: 2, score: 5, total: 5, completedAt: null }
    ]
};
const result = calculateReadiness(data, job);
assert.equal(result.profilePoints, 20);
assert.equal(result.resumePoints, 20);
assert.equal(result.tests.points, 15);
assert.equal(result.tests.completed, 1);
assert.equal(result.skillPoints, 23);
assert.equal(result.total, 78);
assert.deepEqual(result.skills.missing, ["REST APIs"]);
assert.equal(compareSkills("JavaScript", "Java").percent, 0);
assert.equal(compareSkills("Java, java", "JAVA, Java").percent, 100);
assert.equal(compareSkills("RESTful APIs, Mongo DB", "REST API; MongoDB").percent, 100);
assert.equal(compareSkills("Java", "").percent, null);
assert.equal(calculateReadiness(data, null).total, null);
assert.equal(calculateTests([], []).points, null);
assert.equal(calculateReadiness({user:{},resume:null,tests:[{id:1}],attempts:[]}, job).total, 0);
assert.equal(calculateReadiness({...data,user:{...profile,skills:job.skills},attempts:[{quizId:1,score:5,total:5,completedAt:"2026-01-01"},{quizId:2,score:5,total:5,completedAt:"2026-01-02"}]},job).total, 100);
console.log("All readiness logic tests passed.");

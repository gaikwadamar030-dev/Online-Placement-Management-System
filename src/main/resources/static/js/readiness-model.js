// Simple, explainable readiness rules. No random or invented scores.

// Normalize common spelling differences without confusing Java and JavaScript.
function normalizeSkill(value) {
    const skill = String(value || "").trim().toLowerCase().replace(/\s+/g, " ");
    const aliases = {
        "js": "javascript",
        "java script": "javascript",
        "springboot": "spring boot",
        "postgres": "postgresql",
        "postgre sql": "postgresql",
        "mongo db": "mongodb",
        "react.js": "react",
        "reactjs": "react",
        "nodejs": "node.js",
        "rest apis": "rest api",
        "restful api": "rest api",
        "restful apis": "rest api",
        "html5": "html",
        "css3": "css",
        "cpp": "c++"
    };
    return Object.hasOwn(aliases, skill) ? aliases[skill] : skill;
}

// Keep an original display name and remove duplicate skills.
function splitSkills(text) {
    const skills = new Map();
    for (const value of String(text || "").split(/[,;|\n·•]+/)) {
        const label = value.trim();
        const key = normalizeSkill(label);
        if (key && !skills.has(key)) skills.set(key, label);
    }
    return skills;
}

function compareSkills(studentText, jobText) {
    const student = splitSkills(studentText);
    const required = splitSkills(jobText);
    const matched = [];
    const missing = [];

    for (const [key, label] of required) {
        if (student.has(key)) matched.push(label);
        else missing.push(label);
    }

    const percent = required.size
        ? 100 * matched.length / required.size
        : null;
    return { matched, missing, percent };
}

// Use only the most recent completed attempt for every available assessment.
// An assessment the student has not yet attempted contributes zero.
function calculateTests(tests, attempts) {
    const availableIds = new Set(tests.map(test => String(test.id)));
    const latest = new Map();

    for (const attempt of attempts) {
        const id = String(attempt.quizId);
        if (!availableIds.has(id) || !attempt.completedAt || Number(attempt.total) <= 0) continue;

        const previous = latest.get(id);
        if (!previous || Date.parse(attempt.completedAt) >= Date.parse(previous.completedAt)) {
            latest.set(id, attempt);
        }
    }

    let total = 0;
    for (const attempt of latest.values()) {
        const ratio = Number(attempt.score) / Number(attempt.total);
        if (Number.isFinite(ratio)) total += Math.max(0, Math.min(1, ratio));
    }

    return {
        completed: latest.size,
        available: availableIds.size,
        points: availableIds.size ? Math.round(30 * total / availableIds.size) : null
    };
}

// Educational score for the selected role: 20 + 20 + 30 + 30 = 100.
function calculateReadiness(data, job) {
    const student = data.user;
    const fields = [
        Boolean(String(student.college || "").trim()),
        Boolean(String(student.branch || "").trim()),
        splitSkills(student.skills).size > 0,
        Number(student.cgpa) > 0
    ];

    const complete = fields.filter(Boolean).length;
    const profilePoints = 5 * complete;
    const resumePoints = data.resume ? 20 : 0;
    const tests = calculateTests(data.tests || [], data.attempts || []);
    const skills = compareSkills(student.skills, job?.skills);
    const skillPoints = skills.percent === null ? null : Math.round(30 * skills.percent / 100);

    // Only present a full score when the job and assessment criteria exist.
    const total = (tests.points === null || skillPoints === null)
        ? null : profilePoints + resumePoints + tests.points + skillPoints;

    return { complete, profilePoints, resumePoints, tests, skills, skillPoints, total };
}

// Allow the same scoring logic to be tested with Node.js on a developer's PC.
if (typeof module !== "undefined") {
    module.exports = { splitSkills, compareSkills, calculateTests, calculateReadiness };
}

const assert = require("node:assert/strict");
const {getPracticeQuestions,makeQuestionPrompt,parseQuestions,makeEvaluationPrompt,parseEvaluation} =
    require("../src/main/resources/static/js/mock-interview-model.js");

for (const topic of ["java", "spring", "sql", "hr"]) {
    for (const difficulty of ["beginner", "intermediate"]) {
        const questions = getPracticeQuestions(topic, difficulty);
        assert.equal(questions.length, 5);
        assert.equal(new Set(questions).size, 5);
    }
}
const questions = getPracticeQuestions("java", "beginner");
assert.throws(() => getPracticeQuestions("unknown", "beginner"));
assert.equal(parseQuestions(JSON.stringify({questions})).length, 5);
assert.equal(parseQuestions("```json\n"+JSON.stringify({questions})+"\n```").length, 5);
assert.throws(() => parseQuestions(JSON.stringify({questions:["Only one question?"]})));
assert.throws(() => parseQuestions(JSON.stringify({questions:Array(5).fill("Duplicate?")})));
const answers = ["Java answer", "Class example", "", "Encapsulation example", "ArrayList"];
const prompt = makeEvaluationPrompt("java", "beginner", questions, answers);
assert.ok(prompt.includes("Java answer"));
assert.ok(makeQuestionPrompt("sql", "beginner").includes("SQL and Databases"));
const reviews = Array.from({length:5}, (_,i) => ({
    index:i+1, score:8, feedback:"Review", example:"Example"
}));
const response = {overall:"Good progress", reviews, improvements:["Practice more"]};
const report = parseEvaluation(JSON.stringify(response), answers);
assert.equal(report.total,32);
assert.equal(report.max,50);
assert.equal(report.reviews[2].score,0);
assert.throws(() => parseEvaluation(JSON.stringify({...response,reviews:reviews.slice(0,4)}),answers));
assert.throws(() => parseEvaluation(JSON.stringify({...response,reviews:[{...reviews[0],score:12},...reviews.slice(1)]}),answers));
assert.throws(() => parseEvaluation(JSON.stringify({...response,reviews:[reviews[0],reviews[0],...reviews.slice(2)]}),answers));
assert.throws(() => parseEvaluation("AI provider unavailable",answers));
console.log("All mock interview logic tests passed.");

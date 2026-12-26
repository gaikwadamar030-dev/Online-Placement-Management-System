const assert = require("node:assert/strict");
const model = require("../src/main/resources/static/js/resume-builder-model.js");
const profile = model.fromProfile({
    name:"Test Student", email:"test@example.invalid", phone:"9999999999",
    college:"Test College", branch:"CSE", cgpa:6.85, graduationYear:2027,
    skills:["Java", "SQL"]
});
assert.equal(profile.fullName, "Test Student");
assert.equal(profile.skills, "Java, SQL");
assert.equal(profile.cgpa, "6.85");
assert.equal(model.fromProfile({cgpa:0, graduationYear:0}).cgpa, "");
assert.equal(model.clean({fullName:"x".repeat(120)}).fullName.length, 100);
const source = {...profile, target:"Backend Developer", github:"github.com/test",
    projects:"Placement Portal — REST APIs", experience:"", summary:"Fresher"};
const prompt = model.prompt(source);
for (const privateValue of [source.fullName, source.email, source.phone, source.college, source.github])
    assert.ok(!prompt.includes(privateValue));
assert.ok(prompt.includes(source.projects));
assert.ok(prompt.includes(source.skills));
const response = {
    summary:"Fresher with Java and SQL skills.",
    projects:"Placement Portal — developed REST APIs.",
    experience:"Invented internship"
};
const parsed = model.parseSuggestion(JSON.stringify(response), source);
assert.equal(parsed.summary, response.summary);
assert.equal(parsed.projects, response.projects);
assert.equal(parsed.experience, "");
assert.deepEqual(model.parseSuggestion("\x60\x60\x60json\n"+JSON.stringify(response)+"\n\x60\x60\x60", source), parsed);
assert.throws(() => model.parseSuggestion("not JSON", source));
assert.throws(() => model.parseSuggestion({summary:12, projects:"", experience:""}, source));
assert.throws(() => model.parseSuggestion({...response, summary:"a".repeat(601)}, source));
assert.equal(model.parseSuggestion({...response, projects:""}, source).projects, source.projects);
assert.equal(model.parseSuggestion(response, {...source, projects:""}).projects, "");
console.log("All resume builder logic tests passed.");

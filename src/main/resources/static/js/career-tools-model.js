// Reuse the exact skill normalization and readiness rules from the earlier update.
const CareerTools = (() => {
    const readiness = typeof module !== "undefined" ? require("./readiness-model.js") :
        { splitSkills, compareSkills, calculateReadiness };

    function rankJobs(data) {
        return data.jobs.filter(j => j.open).map(job => {
            const skills = readiness.compareSkills(data.user.skills, job.skills);
            const cgpaOK = Number(data.user.cgpa) >= Number(job.minCgpa);
            const applied = data.applications.some(a => String(a.jobId) === String(job.id));
            return {job, skills, cgpaOK, applied, ready:cgpaOK && Boolean(data.resume) && !applied};
        }).sort((a,b) => Number(b.ready)-Number(a.ready) ||
            (b.skills.percent ?? -1) - (a.skills.percent ?? -1));
    }

    // Match complete skill phrases, not substrings (e.g. Java != JavaScript).
    function keywordCoverage(text, required) {
        const keys = readiness.splitSkills(required);
        const content = String(text).normalize("NFKC").toLowerCase();
        const aliases = {
            javascript:["java script","js"], "spring boot":["springboot"],
            postgresql:["postgres","postgre sql"], mongodb:["mongo db"],
            "rest api":["rest apis","restful api","restful apis"],
            "node.js":["nodejs"], html:["html5"], css:["css3"], "c++":["cpp"]
        };
        const found = [], missing = [];
        for (const [key,label] of keys) {
            const matches = [key,...(aliases[key] || [])].some(term => {
                const escaped = term.replace(/[.*+?^${}()|[\]\\]/g,"\\$&").replace(/\s+/g,"\\s+");
                return new RegExp("(^|[^\\p{L}\\p{N}_+#.])"+escaped+"(?=$|[^\\p{L}\\p{N}_+#.]|\\.(?=\\s|$))","u").test(content);
            });
            (matches ? found : missing).push(label);
        }
        return {found,missing,percent:keys.size ? Math.round(100*found.length/keys.size) : null};
    }

    // A deterministic 30-day plan based on skills the student has not listed.
    function makeRoadmap(skillMatch, target) {
        const topics = [...skillMatch.missing, ...skillMatch.matched].slice(0,5);
        if (!topics.length) topics.push("Core concepts for " + target);
        const phases = [
            skill => "Learn " + skill + " fundamentals and write five key notes.",
            skill => "Try three beginner exercises using " + skill + ".",
            skill => "Implement a small " + skill + " example and explain the code.",
            skill => "Debug or improve yesterday’s " + skill + " example.",
            skill => "Answer five interview questions about " + skill + ".",
            skill => "Review " + skill + ", document the example and revise weak points."
        ];
        return Array.from({length:30}, (_,i) => ({
            day:i+1, topic:topics[Math.floor(i/6)%topics.length],
            task:phases[i%6](topics[Math.floor(i/6)%topics.length])
        }));
    }

    // A fixed, documented format fits the existing database interview column.
    function scheduleValue(localDate, details) {
        const date = new Date(localDate);
        if (!localDate || !Number.isFinite(date.getTime()) || date.getTime() <= Date.now())
            throw new Error("Choose a future interview date and time.");
        const clean = String(details || "").trim().replace(/\s+/g," ");
        const result = date.toISOString() + (clean ? " | " + clean : "");
        if (result.length > 240) throw new Error("Interview details are too long.");
        return result;
    }

    function parseSchedule(value) {
        const text = String(value || "");
        const pattern = /^(\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}\.\d{3}Z)(?: \| ([\s\S]*))?$/;
        const match = text.match(pattern);
        if (match && Number.isFinite(Date.parse(match[1]))) {
            return {date:new Date(match[1]),details:match[2] || ""};
        }
        return {date:null,details:text};
    }

    // Count distinct students selected, not the number of offers.
    function analytics(data, branch = "", year = "") {
        const students = data.users.filter(u => u.role === "STUDENT" &&
            (!branch || (u.branch || "").trim() === branch) &&
            (!year || String(u.graduationYear) === year));
        const ids = new Set(students.map(u => String(u.id)));
        const applications = data.applications.filter(a => ids.has(String(a.studentId)));
        const selected = new Set(applications.filter(a => a.status === "Selected").map(a => String(a.studentId)));
        const statuses = ["Applied","Under Review","Shortlisted","Interview","Selected","Rejected"];
        const counts = Object.fromEntries(statuses.map(s => [s,applications.filter(a=>a.status===s).length]));
        const departments = [...new Set(students.map(u=>(u.branch || "").trim() || "Not specified"))]
            .sort().map(name => {
                const members = students.filter(u=>((u.branch || "").trim() || "Not specified")===name);
                const placed = members.filter(u=>selected.has(String(u.id))).length;
                return {name,students:members.length,selected:placed,rate:Math.round(100*placed/members.length)};
            });
        return {students:students.length, selected:selected.size, applications:applications.length,
            rate:students.length ? Math.round(100*selected.size/students.length) : null,
            companies:data.users.filter(u=>u.role==="COMPANY" && u.active && u.approved).length,
            jobs:data.jobs.filter(j=>j.open).length, counts, departments};
    }

    // Excel-safe CSV: text fields cannot become spreadsheet formulas.
    function csvCell(value) {
        let s = String(value ?? "");
        if (/^[\s\uFEFF]*[=+\-@]/.test(s) || /^[\t\r\n]/.test(s)) s = "'" + s;
        return '"' + s.replace(/"/g,'""') + '"';
    }

    const exercises = [
        {id:1,topic:"Java",title:"Loop sum",code:"int sum = 0;\nfor (int i = 1; i <= 4; i++) {\n    sum += i;\n}\nSystem.out.println(sum);",question:"What is the output?",answer:"10",explanation:"The loop adds 1 + 2 + 3 + 4 = 10."},
        {id:2,topic:"Java",title:"Integer division",code:"int a = 7;\nint b = 2;\nSystem.out.println(a / b);",question:"What is the output?",answer:"3",explanation:"Both operands are int, so integer division removes the fractional part."},
        {id:3,topic:"Java",title:"Array index",code:"int[] a = {10, 20, 30};\nSystem.out.println(a[1]);",question:"What is the output?",answer:"20",explanation:"Java arrays are zero-indexed; index 1 is the second item."},
        {id:4,topic:"Java",title:"String length",code:'String name = "Java";\nSystem.out.println(name.length());',question:"What is the output?",answer:"4",explanation:"Java has four characters."},
        {id:5,topic:"Java",title:"Even numbers",code:"int count = 0;\nfor (int i = 1; i <= 6; i++) {\n    if (i % 2 == 0) count++;\n}\nSystem.out.println(count);",question:"What is the output?",answer:"3",explanation:"2, 4 and 6 satisfy the condition."},
        {id:6,topic:"SQL",title:"Count records",code:"-- marks table contains scores 40, 70, 90\nSELECT COUNT(*) FROM marks WHERE score >= 70;",question:"What number does the query return?",answer:"2",explanation:"Two rows, 70 and 90, meet the condition."},
        {id:7,topic:"SQL",title:"Distinct values",code:"-- city column contains Pune, Pune, Mumbai\nSELECT COUNT(DISTINCT city) FROM students;",question:"What number does the query return?",answer:"2",explanation:"DISTINCT removes duplicate city names."},
        {id:8,topic:"SQL",title:"Maximum score",code:"-- marks table contains scores 12, 30, 25\nSELECT MAX(score) FROM marks;",question:"What number does the query return?",answer:"30",explanation:"MAX returns the largest value."},
        {id:9,topic:"JavaScript",title:"Array length",code:"const list = [1, 2, 3];\nlist.push(4);\nconsole.log(list.length);",question:"What is the output?",answer:"4",explanation:"push adds a fourth element."},
        {id:10,topic:"JavaScript",title:"Strict equality",code:'console.log(5 === "5");',question:"What is the output?",answer:"false",explanation:"Strict equality compares both type and value."},
        {id:11,topic:"JavaScript",title:"Remainder",code:"console.log(17 % 5);",question:"What is the output?",answer:"2",explanation:"17 = 3 × 5 + 2."}
    ];
    function checkAnswer(exercise, answer) {
        return String(answer).trim() === exercise.answer;
    }

    return {rankJobs,keywordCoverage,makeRoadmap,scheduleValue,parseSchedule,analytics,csvCell,exercises,checkAnswer};
})();
if (typeof module !== "undefined") module.exports = CareerTools;

const assert = require("node:assert/strict");
const model = require("../src/main/resources/static/js/career-tools-model.js");
const data = {
    user:{id:1,role:"STUDENT",skills:"Java, SQL",cgpa:7.2},
    resume:{id:1},
    jobs:[
        {id:1,open:true,title:"Java Developer",company:"A",skills:"Java, SQL",minCgpa:7},
        {id:2,open:true,title:"Web Developer",company:"B",skills:"JavaScript",minCgpa:8},
        {id:3,open:false,title:"Closed",skills:"Java",minCgpa:0},
        {id:4,open:true,title:"Backend",skills:"Java, Spring Boot",minCgpa:6}
    ],
    applications:[{jobId:4,studentId:1,status:"Applied"}],
    users:[]
};
const matches=model.rankJobs(data);
assert.equal(matches.length,3);
assert.equal(matches[0].job.id,1);
assert.equal(matches[0].ready,true);
assert.equal(matches[0].skills.percent,100);
assert.equal(matches.find(x=>x.job.id===2).cgpaOK,false);
assert.equal(matches.find(x=>x.job.id===4).applied,true);
assert.ok(model.rankJobs({...data,resume:null}).every(x=>!x.ready));
const coverage=model.keywordCoverage("I know JavaScript, SQL. Springboot, C++, PostgreSQL and Node.js.", "Java, JavaScript, SQL, Spring Boot, C++, PostgreSQL, Node.js");
assert.deepEqual(coverage.missing,["Java"]);
assert.equal(coverage.percent,86);
assert.equal(model.keywordCoverage("PostgreSQL and JavaScript","SQL, Java").percent,0);
assert.equal(model.keywordCoverage("Anything","").percent,null);
assert.equal(model.keywordCoverage("Java. I know CSS3 and REST APIs.","Java, CSS, REST API").percent,100);
assert.equal(model.keywordCoverage("C# and C++","C, C#, C++").percent,67);
const plan=model.makeRoadmap({missing:["Spring Boot","Docker"],matched:["Java"]},"Java developer");
assert.equal(plan.length,30);
assert.equal(plan[0].topic,"Spring Boot");
assert.equal(plan[6].topic,"Docker");
assert.equal(plan[12].topic,"Java");
assert.equal(plan[29].day,30);
assert.equal(model.makeRoadmap({missing:[],matched:[]},"Developer").length,30);
const future=new Date(Date.now()+86400000).toISOString();
const saved=model.scheduleValue(future,"Campus room 5");
assert.equal(model.parseSchedule(saved).date.toISOString(),future);
assert.equal(model.parseSchedule(saved).details,"Campus room 5");
assert.equal(model.parseSchedule("Monday at 10am").date,null);
assert.throws(()=>model.scheduleValue("2000-01-01T00:00",""));
assert.throws(()=>model.scheduleValue(future,"a".repeat(240)));
const adminData={
    users:[{id:1,role:"STUDENT",branch:"CSE",graduationYear:2027},
        {id:2,role:"STUDENT",branch:"CSE",graduationYear:2027},
        {id:3,role:"STUDENT",branch:"IT",graduationYear:2026},
        {id:4,role:"COMPANY",active:true,approved:true},
        {id:5,role:"COMPANY",active:true,approved:false}],
    jobs:data.jobs,
    applications:[{studentId:1,status:"Selected"},{studentId:1,status:"Selected"},
        {studentId:2,status:"Applied"},{studentId:3,status:"Interview"}]
};
const stats=model.analytics(adminData);
assert.equal(stats.selected,1);
assert.equal(stats.counts.Selected,2);
assert.equal(stats.rate,33);
assert.equal(stats.companies,1);
assert.equal(stats.jobs,3);
assert.equal(model.analytics(adminData,"CSE","2027").rate,50);
assert.equal(model.analytics(adminData,"CSE","2026").rate,null);
assert.equal(model.csvCell("=SUM(1,2)"),'"\'=SUM(1,2)"');
assert.equal(model.csvCell('a"b'),'"a""b"');
assert.equal(model.exercises.length,11);
assert.ok(model.checkAnswer(model.exercises[0]," 10 "));
assert.ok(!model.checkAnswer(model.exercises[0],"20"));
console.log("All seven modules' shared logic tests passed.");

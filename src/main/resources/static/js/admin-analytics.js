let analyticsData;
let report;
const esc=escapeHtml;
const percent=n=>n===null?"N/A":n+"%";
function bar(label,value,total,suffix=""){
    const width=total?Math.min(100,100*value/total):0;
    return '<div class="chart-row"><div class="spread"><strong>'+esc(label)+'</strong><span>'+esc(value)+suffix+'</span></div>'+
        '<div class="meter"><div style="width:'+width+'%"></div></div></div>';
}
function renderAnalytics(){
    report=CareerTools.analytics(analyticsData,$("branchFilter").value,$("yearFilter").value);
    $("reportScope").textContent="Cohort: "+($("branchFilter").value||"All departments")+" · Graduation year: "+($("yearFilter").value||"All years");
    $("analyticsCards").innerHTML=cards([
        ["Registered students",report.students],["Distinct selected students",report.selected],
        ["Placement rate",percent(report.rate)],["Applications",report.applications],
        ["Active approved companies (all)",report.companies],["Open jobs (all)",report.jobs]
    ]);
    $("statusChart").innerHTML=Object.entries(report.counts).map(([label,count])=>bar(label,count,report.applications)).join("");
    $("departmentChart").innerHTML=report.departments.map(d=>bar(d.name,d.rate,100,"%")).join("")||"<p>No students in this cohort.</p>";
    $("departmentTable").innerHTML=report.departments.length?'<table><thead><tr><th>Department</th><th>Students</th><th>Selected</th><th>Rate</th></tr></thead><tbody>'+
        report.departments.map(d=>'<tr><td>'+esc(d.name)+'</td><td>'+d.students+'</td><td>'+d.selected+'</td><td>'+d.rate+'%</td></tr>').join("")+'</tbody></table>':"<p>No students found.</p>";
}
async function init(){
    analyticsData=await loadPage(["ADMIN"]);
    const students=analyticsData.users.filter(u=>u.role==="STUDENT");
    for(const branch of [...new Set(students.map(u=>(u.branch||"").trim()).filter(Boolean))].sort()) $("branchFilter").add(new Option(branch,branch));
    for(const year of [...new Set(students.map(u=>u.graduationYear).filter(Boolean))].sort()) $("yearFilter").add(new Option(year,year));
    $("branchFilter").onchange=renderAnalytics;$("yearFilter").onchange=renderAnalytics;
    $("exportAnalytics").onclick=()=>{
        const rows=[["Department filter",$("branchFilter").value||"All"],["Graduation year",$("yearFilter").value||"All"],
            ["Students",report.students],["Distinct selected students",report.selected],["Placement rate",percent(report.rate)],
            ["Applications",report.applications],["Active approved companies (all)",report.companies],["Open jobs (all)",report.jobs],
            [],["Application status","Count"],...Object.entries(report.counts),[],
            ["Department","Students","Selected","Rate"],...report.departments.map(d=>[d.name,d.students,d.selected,d.rate+"%"])];
        saveFile(new Blob(["\uFEFF"+rows.map(r=>r.map(CareerTools.csvCell).join(",")).join("\r\n")],{type:"text/csv;charset=utf-8"}),"placement-analytics.csv");
    };
    $("printAnalytics").onclick=()=>window.print();
    renderAnalytics();$("featureContent").hidden=false;showMessage("");
}
init().catch(handleError);

let calendarData;
let month = new Date();
month.setDate(1);
let saving=false;
const esc=escapeHtml;
const upcomingStatus = ["Under Review","Shortlisted","Interview"];
function interviews(){
    return calendarData.applications.filter(a=>a.status==="Interview" || (a.interview && a.status==="Shortlisted"))
        .map(a=>({...a,...CareerTools.parseSchedule(a.interview)}))
        .sort((a,b)=>(a.date?.getTime()??Infinity)-(b.date?.getTime()??Infinity));
}
function sameMonth(d){return d && d.getFullYear()===month.getFullYear() && d.getMonth()===month.getMonth();}
function dateLabel(d){return d.toLocaleString(undefined,{dateStyle:"medium",timeStyle:"short"});}
function eventCard(a){
    return '<article class="item"><h3>'+esc(a.title)+'</h3><p>'+esc(a.company)+(calendarData.user.role==="STUDENT"?"":" · "+esc(a.student))+'</p>'+
        '<p><strong>'+esc(a.date?dateLabel(a.date):"Date needs clarification")+'</strong></p>'+
        '<p>'+esc(a.details || "No additional details")+'</p></article>';
}
function renderCalendar(){
    const events=interviews(), monthly=events.filter(a=>sameMonth(a.date));
    $("calendarMonth").textContent=month.toLocaleString(undefined,{month:"long",year:"numeric"});
    let html=["Sun","Mon","Tue","Wed","Thu","Fri","Sat"].map(d=>'<div class="calendar-weekday">'+d+'</div>').join("");
    html+='<div></div>'.repeat(month.getDay());
    const last=new Date(month.getFullYear(),month.getMonth()+1,0).getDate(), today=new Date();
    for(let d=1;d<=last;d++){
        const count=monthly.filter(a=>a.date.getDate()===d).length;
        const isToday=sameMonth(today)&&today.getDate()===d;
        html+='<div class="calendar-cell'+(count?' has-event':'')+(isToday?' today':'')+'">'+d+(count?'<small>'+count+' interview'+(count===1?'':'s')+'</small>':'')+'</div>';
    }
    $("calendarGrid").innerHTML=html;
    $("monthInterviews").innerHTML=monthly.map(eventCard).join("")||"<p>No interviews scheduled for this month.</p>";
    $("allInterviews").innerHTML=events.map(eventCard).join("")||"<p>No interview details available.</p>";
}
function localValue(date){
    if(!date)return "";
    const pad=n=>String(n).padStart(2,"0");
    return date.getFullYear()+"-"+pad(date.getMonth()+1)+"-"+pad(date.getDate())+"T"+pad(date.getHours())+":"+pad(date.getMinutes());
}
function fillSchedule(){
    const row=calendarData.applications.find(a=>String(a.id)===$("scheduleApplication").value);
    const parsed=CareerTools.parseSchedule(row?.interview);
    $("interviewDate").value=localValue(parsed.date);
    $("interviewDetails").value=parsed.details.slice(0,210);
}
function renderSchedule(){
    const canSchedule=calendarData.user.role!=="STUDENT";
    $("schedulePanel").hidden=!canSchedule;
    if(!canSchedule)return;
    const select=$("scheduleApplication"),old=select.value;
    const rows=calendarData.applications.filter(a=>upcomingStatus.includes(a.status));
    select.replaceChildren(new Option("Choose an application",""),...rows.map(a=>new Option(a.student+" — "+a.title+" ("+a.status+")",a.id)));
    if(rows.some(a=>String(a.id)===old))select.value=old;
    $("scheduleSave").disabled=!rows.length;
    fillSchedule();
}
async function init(){
    calendarData=await loadPage();
    $("previousMonth").onclick=()=>{month.setMonth(month.getMonth()-1);renderCalendar();};
    $("nextMonth").onclick=()=>{month.setMonth(month.getMonth()+1);renderCalendar();};
    $("scheduleApplication").onchange=fillSchedule;
    $("scheduleForm").onsubmit=async e=>{
        e.preventDefault();if(saving || calendarData.user.role==="STUDENT")return;
        const id=$("scheduleApplication").value;
        const row=calendarData.applications.find(a=>String(a.id)===id);
        if(!row||!upcomingStatus.includes(row.status))return;
        try {
            const value=CareerTools.scheduleValue($("interviewDate").value,$("interviewDetails").value);
            if(!confirm("Set this application's status to Interview and notify the student?"))return;
            saving=true;$("scheduleSave").disabled=true;
            // Refresh once before saving, avoiding obvious stale application statuses.
            const fresh=await api("/data");
            const latest=fresh.applications.find(a=>String(a.id)===id);
            if(!latest || latest.status!==row.status || latest.interview!==row.interview) {
                calendarData=fresh;renderSchedule();renderCalendar();
                throw new Error("Application changed. Review it before scheduling again.");
            }
            await api("/applications/"+id,"PATCH",{status:"Interview",interview:value});
            calendarData=await api("/data");
            month=new Date(CareerTools.parseSchedule(value).date);month.setDate(1);
            renderSchedule();renderCalendar();showMessage("Interview saved. Student notified.");
        }catch(error){handleError(error);}finally{saving=false;$("scheduleSave").disabled=!calendarData.applications.some(a=>upcomingStatus.includes(a.status));}
    };
    renderCalendar();renderSchedule();$("featureContent").hidden=false;showMessage("");
}
init().catch(handleError);

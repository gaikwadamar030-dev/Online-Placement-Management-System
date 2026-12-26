let data;
const jobForm = $("jobForm");

async function init() {
    data = await loadPage();
    $("postPanel").hidden = data.user.role !== "COMPANY";
    for (const location of new Set(data.jobs.map(job => job.location))) {
        $("location").add(new Option(location, location));
    }
    renderJobs();
}

function renderJobs() {
    const search = $("search").value.toLowerCase();
    const location = $("location").value;
    const jobs = data.jobs.filter(job =>
        (job.title + " " + job.company + " " + job.skills).toLowerCase().includes(search) &&
        (!location || job.location === location));
    $("jobList").innerHTML = jobs.map(job => {
        let button;
        if (data.user.role === "STUDENT") {
            const applied = data.applications.some(a => a.jobId === job.id);
            button = '<button class="btn" data-apply="' + job.id + '"' +
                (applied ? " disabled>Applied" : ">Apply") + '</button>';
        } else {
            button = '<button class="btn outline" data-edit="' + job.id + '">Edit job</button>';
        }
        return '<article class="item"><h3>' + escapeHtml(job.title) + '</h3><p>' +
            escapeHtml(job.company) + ' · ' + escapeHtml(job.location) +
            '</p><p>' + escapeHtml(job.skills) + ' · ' + escapeHtml(job.salary) +
            '</p><p>Minimum CGPA: ' + job.minCgpa + ' · ' + escapeHtml(job.type) +
            ' · ' + (job.open ? "Open" : "Closed") + '</p><p>' +
            escapeHtml(job.description) + '</p>' + button + '</article>';
    }).join("") || "<p>No matching jobs.</p>";
}

$("search").oninput = renderJobs;
$("location").onchange = renderJobs;

$("jobList").onclick = async event => {
    const button = event.target.closest("button");
    if (!button) return;
    try {
        if (button.dataset.apply) {
            await api("/jobs/" + button.dataset.apply + "/apply", "POST");
            data = await api("/data");
            renderJobs();
            showMessage("Application submitted.");
        }
        if (button.dataset.edit) {
            const job = data.jobs.find(j => j.id === Number(button.dataset.edit));
            for (const name of ["id","title","location","skills","salary","type","minCgpa","description"]) {
                jobForm.elements.namedItem(name).value = job[name];
            }
            jobForm.elements.namedItem("open").checked = job.open;
            $("postPanel").hidden = false;
            $("jobFormTitle").textContent = "Edit job";
            $("postPanel").scrollIntoView();
        }
    } catch (error) {
        handleError(error);
    }
};

function clearForm() {
    jobForm.reset();
    jobForm.elements.namedItem("id").value = "";
    $("jobFormTitle").textContent = "Post a job";
    $("postPanel").hidden = data.user.role !== "COMPANY";
}

$("cancelEdit").onclick = clearForm;
jobForm.onsubmit = async event => {
    event.preventDefault();
    const job = formObject(jobForm);
    const id = job.id;
    delete job.id;
    job.open = jobForm.elements.namedItem("open").checked;
    job.minCgpa = Number(job.minCgpa);
    try {
        await api(id ? "/jobs/" + id : "/jobs", id ? "PUT" : "POST", job);
        data = await api("/data");
        if (![...$("location").options].some(option => option.value === job.location)) {
            $("location").add(new Option(job.location, job.location));
        }
        clearForm();
        renderJobs();
        showMessage("Job saved.");
    } catch (error) {
        handleError(error);
    }
};
init().catch(handleError);

let data;
const statuses = ["Applied","Under Review","Shortlisted","Interview","Selected","Rejected"];

async function init() {
    data = await loadPage();
    renderApplications();
}

function renderApplications() {
    const status = $("statusFilter").value;
    $("applicationList").innerHTML = data.applications
        .filter(app => !status || app.status === status)
        .map(app => {
            let actions = "";
            if (data.user.role !== "STUDENT") {
                actions = '<label>Update status</label><select class="status">' +
                    statuses.map(s => '<option' + (s === app.status ? " selected" : "") +
                    '>' + s + '</option>').join("") + '</select>' +
                    '<label>Interview details</label><input class="interview" value="' +
                    escapeHtml(app.interview) + '" placeholder="Date, time, venue">' +
                    '<button class="btn" data-update="' + app.id + '">Save status</button> ' +
                    '<button class="btn outline" data-resume="' + app.studentId + '">Download resume</button>';
            }
            return '<article class="item"><h3>' + escapeHtml(app.title) + '</h3><p>' +
                escapeHtml(app.company) + ' · ' + escapeHtml(app.student) +
                '</p><p class="badge">' + escapeHtml(app.status) + '</p><p>' +
                escapeHtml(app.interview) + '</p>' + actions + '</article>';
        }).join("") || "<p>No applications found.</p>";
}
$("statusFilter").onchange = renderApplications;
$("applicationList").onclick = async event => {
    const button = event.target.closest("button");
    if (!button) return;
    try {
        if (button.dataset.resume) await downloadResume(button.dataset.resume);
        if (button.dataset.update) {
            const item = button.closest(".item");
            await api("/applications/" + button.dataset.update, "PATCH", {
                status: item.querySelector(".status").value,
                interview: item.querySelector(".interview").value
            });
            data = await api("/data");
            renderApplications();
            showMessage("Application status updated.");
        }
    } catch (error) {
        handleError(error);
    }
};
init().catch(handleError);

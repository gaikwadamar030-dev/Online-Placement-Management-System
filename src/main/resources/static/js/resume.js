let data;
async function init() {
    data = await loadPage(["STUDENT"]);
    renderResume();
}

function renderResume() {
    const resume = data.resume;
    $("resumeInfo").innerHTML = resume ?
        '<p>' + escapeHtml(resume.fileName) + '</p>' +
        '<button class="btn" id="download">Download</button> ' +
        '<button class="btn outline" id="remove">Remove</button>' :
        "<p>No resume uploaded yet.</p>";

    if (resume) {
        $("download").onclick = () => downloadResume(data.user.id).catch(handleError);
        $("remove").onclick = async () => {
            if (!confirm("Remove your resume?")) return;
            try {
                await api("/resume", "DELETE");
                data = await api("/data");
                renderResume();
                showMessage("Resume removed.");
            } catch (error) {
                handleError(error);
            }
        };
    }
}

$("resumeForm").onsubmit = async event => {
    event.preventDefault();
    try {
        await api("/resume", "POST", new FormData(event.target));
        data = await api("/data");
        renderResume();
        showMessage("Resume uploaded.");
    } catch (error) {
        handleError(error);
    }
};
init().catch(handleError);

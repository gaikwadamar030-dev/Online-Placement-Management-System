async function init() {
    const data = await loadPage();
    const user = data.user;
    const applications = data.applications;
    const selected = applications.filter(a => a.status === "Selected").length;
    $("welcome").textContent = "Welcome, " + user.name + "!";

    let metrics = [
        ["Job postings", data.jobs.length],
        ["Applications", applications.length],
        ["Selected", selected],
        ["Interviews", applications.filter(a => a.status === "Interview").length]
    ];
    if (user.role === "STUDENT") {
        metrics = [["Available jobs", data.jobs.length], ["Applied jobs", applications.length],
            ["Tests taken", data.attempts.filter(a => a.completedAt).length], ["Selected", selected]];
    }
    if (user.role === "ADMIN") {
        metrics = [["Students", data.users.filter(u => u.role === "STUDENT").length],
            ["Companies", data.users.filter(u => u.role === "COMPANY").length],
            ["Jobs", data.jobs.length], ["Applications", applications.length]];
    }

    $("stats").innerHTML = cards(metrics);
    $("recent").innerHTML = data.jobs.slice(0, 5).map(job =>
        '<article class="item"><h3>' + escapeHtml(job.title) +
        '</h3><p>' + escapeHtml(job.company) + ' · ' + escapeHtml(job.location) +
        '</p></article>').join("") || "<p>No job postings yet.</p>";
}
init().catch(handleError);

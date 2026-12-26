async function init() {
    const data = await loadPage(["ADMIN"]);
    const rows = [
        ["Students", data.users.filter(u => u.role === "STUDENT").length],
        ["Companies", data.users.filter(u => u.role === "COMPANY").length],
        ["Jobs", data.jobs.length],
        ["Applications", data.applications.length],
        ["Selected", data.applications.filter(a => a.status === "Selected").length]
    ];
    $("reportStats").innerHTML = cards(rows);
    $("reportRows").innerHTML = data.applications.map(a =>
        '<article class="item"><strong>' + escapeHtml(a.student) + '</strong><p>' +
        escapeHtml(a.title) + ' · ' + escapeHtml(a.company) + ' · ' +
        escapeHtml(a.status) + '</p></article>').join("") || "<p>No applications yet.</p>";
    $("export").onclick = () => {
        const csv = "Metric,Count\n" + rows.map(row => row.join(",")).join("\n");
        saveFile(new Blob([csv], {type: "text/csv"}), "placement-report.csv");
    };
}
init().catch(handleError);

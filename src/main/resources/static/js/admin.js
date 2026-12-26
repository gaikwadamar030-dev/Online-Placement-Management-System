async function init() {
    const data = await loadPage(["ADMIN"]);
    $("userList").innerHTML = data.users.filter(u => u.role !== "ADMIN").map(u =>
        '<article class="item"><h3>' + escapeHtml(u.name) + '</h3><p>' +
        escapeHtml(u.email) + ' · ' + escapeHtml(u.role) + '</p>' +
        '<label class="check"><input type="checkbox" class="active"' +
        (u.active ? " checked" : "") + '> Active</label>' +
        '<label class="check"><input type="checkbox" class="approved"' +
        (u.approved ? " checked" : "") + '> Approved</label>' +
        '<button class="btn" data-user="' + u.id + '">Save user</button></article>'
    ).join("") || "<p>No students or companies registered.</p>";
}
$("userList").onclick = async event => {
    const button = event.target.closest("[data-user]");
    if (!button) return;
    const item = button.closest(".item");
    try {
        await api("/admin/users/" + button.dataset.user, "PATCH", {
            active: item.querySelector(".active").checked,
            approved: item.querySelector(".approved").checked
        });
        await init();
        showMessage("User updated.");
    } catch (error) {
        handleError(error);
    }
};
init().catch(handleError);

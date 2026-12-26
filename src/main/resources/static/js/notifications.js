async function init() {
    const data = await loadPage();
    $("noticeList").innerHTML = data.notices.map(notice =>
        '<article class="item"><strong>' + (notice.readFlag ? "Read" : "New") +
        '</strong><p>' + escapeHtml(notice.message) + '</p><small>' +
        escapeHtml(new Date(notice.createdAt).toLocaleString()) + '</small></article>'
    ).join("") || "<p>No notifications.</p>";
}
$("markRead").onclick = async () => {
    try {
        await api("/notices/read", "POST");
        await init();
        showMessage("Notifications marked as read.");
    } catch (error) {
        handleError(error);
    }
};
init().catch(handleError);

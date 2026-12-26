loadPage(["STUDENT"]).catch(handleError);

$("aiForm").onsubmit = async event => {
    event.preventDefault();
    const form = event.target;
    const request = formObject(form);
    request.consent = form.elements.namedItem("consent").checked;
    $("aiResult").textContent = "Waiting for AI response...";
    try {
        const response = await api("/ai", "POST", request);
        $("aiResult").textContent = response.result;
    } catch (error) {
        $("aiResult").textContent = "";
        handleError(error);
    }
};
$("loadHistory").onclick = async () => {
    try {
        const history = await api("/ai/history");
        $("history").innerHTML = history.map(item =>
            '<article class="item"><strong>' + escapeHtml(item.type) + '</strong><pre>' +
            escapeHtml(item.result) + '</pre></article>').join("") || "<p>No AI history.</p>";
    } catch (error) {
        handleError(error);
    }
};

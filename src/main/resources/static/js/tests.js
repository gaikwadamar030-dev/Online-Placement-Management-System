let data;
let attempt;
let timer;
let submitting = false;

async function init() {
    data = await loadPage(["STUDENT"]);
    $("testList").innerHTML = data.tests.map(test =>
        '<article class="item"><h3>' + escapeHtml(test.title) + '</h3><p>' +
        test.minutes + ' minutes</p><button class="btn" data-start="' + test.id +
        '">Start test</button></article>').join("") || "<p>No tests available.</p>";
    renderResults();
}

function renderResults() {
    $("results").innerHTML = data.attempts.filter(a => a.completedAt).map(a => {
        const test = data.tests.find(t => t.id === a.quizId);
        return '<article class="item"><p>' + escapeHtml(test?.title || "Test") + ': ' + a.score + '/' + a.total +
            '</p><button type="button" class="btn" data-review="' + a.id + '">Review answers</button></article>';
    }).join("") || "<p>No completed attempts.</p>";
}

$("testList").onclick = async event => {
    const button = event.target.closest("[data-start]");
    if (!button || attempt) return;
    try {
        $("reviewPanel").hidden = true;
        const id = Number(button.dataset.start);
        attempt = await api("/tests/" + id + "/start", "POST");
        const questions = await api("/tests/attempts/" + attempt.id + "/questions");
        $("quizTitle").textContent = data.tests.find(t => t.id === id).title;
        $("questions").innerHTML = questions.map((q, index) =>
            '<fieldset><legend>' + (index + 1) + '. ' + escapeHtml(q.prompt) +
            '</legend>' + [q.optionA,q.optionB,q.optionC,q.optionD].map((option, n) =>
                '<label class="check"><input type="radio" name="' + q.id +
                '" value="' + n + '"> ' + escapeHtml(option) + '</label>').join("") +
            '</fieldset>').join("");
        $("quizPanel").hidden = false;
        function tick() {
            const seconds = Math.max(0, Math.ceil((Date.parse(attempt.deadline) - Date.now()) / 1000));
            $("timer").textContent = "Time left: " + Math.floor(seconds / 60) +
                ":" + String(seconds % 60).padStart(2, "0");
            if (seconds === 0) submitTest();
        }
        timer = setInterval(tick, 500);
        tick();
        $("quizPanel").scrollIntoView();
    } catch (error) {
        attempt = null;
        handleError(error);
    }
};

async function submitTest() {
    if (!attempt || submitting) return;
    submitting = true;
    clearInterval(timer);
    const answers = formObject($("quizForm"));
    try {
        const result = await api("/tests/attempts/" + attempt.id + "/submit", "POST", answers);
        attempt = null;
        $("quizPanel").hidden = true;
        renderReview(result);
        data = await api("/data");
        renderResults();
        showMessage("Test completed. Score: " + result.score + "/" + result.total);
    } catch (error) {
        handleError(error);
    } finally {
        submitting = false;
    }
}
$("quizForm").onsubmit = event => {
    event.preventDefault();
    submitTest();
};
function renderReview(result) {
    $("reviewPanel").hidden = false;
    const review = Array.isArray(result.review) ? result.review : [];
    const right = review.filter(q => q.status === "CORRECT").length;
    const wrong = review.filter(q => q.status === "INCORRECT").length;
    const skipped = review.filter(q => q.status === "UNANSWERED").length;
    $("reviewSummary").textContent = "Score: " + result.score + "/" + result.total +
        (review.length ? " • Correct: " + right + " • Incorrect: " + wrong + " • Unanswered: " + skipped : "");
    $("reviewQuestions").innerHTML = review.length ? review.map((q, i) => {
        const status = q.status === "CORRECT" ? "✓ Correct" : q.status === "INCORRECT" ? "✗ Incorrect" : "— Unanswered";
        const color = q.status === "CORRECT" ? "#16734b" : q.status === "INCORRECT" ? "#b42318" : "#626b77";
        return '<article class="item"><h3>' + (i + 1) + '. ' + escapeHtml(q.prompt) +
            '</h3><p style="font-weight:700;color:' + color + '">' + status + '</p><p>Your answer: ' +
            escapeHtml(q.selectedAnswer ?? "Not answered") + '</p><p>Correct answer: ' +
            escapeHtml(q.correctAnswer) + '</p>' + (q.explanation ? '<p>Explanation: ' +
            escapeHtml(q.explanation) + '</p>' : '') + '</article>';
    }).join("") : "<p>Detailed review was not recorded for this older attempt.</p>";
    $("reviewPanel").scrollIntoView();
}

$("results").onclick = async event => {
    const button = event.target.closest("[data-review]");
    if (!button || attempt) return;
    try {
        const result = await api("/tests/attempts/" + Number(button.dataset.review) + "/review");
        renderReview(result);
    } catch (error) {
        handleError(error);
    }
};
init().catch(handleError);

// Reuses the project's authenticated /api/data and /api/ai endpoints.
let questions = [];
let answers = [];
let questionIndex = 0;
let interviewTopic;
let interviewDifficulty;
let feedback;
let busy = false;

async function initInterview() {
    await loadPage(["STUDENT"]);
    $("setup").hidden = false;
    $("message").textContent = "";
    $("start").onclick = startInterview;
    $("previous").onclick = () => moveQuestion(questionIndex - 1);
    $("next").onclick = () => moveQuestion(questionIndex + 1);
    $("answer").oninput = saveAnswer;
    $("submitInterview").onclick = submitInterview;
    $("cancel").onclick = () => {
        if (!answers.some(answer => answer.trim()) || confirm("Discard this unfinished interview?")) resetInterview();
    };
    $("newInterview").onclick = resetInterview;
    $("downloadReport").onclick = downloadInterviewReport;
}

function setStatus(id, message, error = false) {
    $(id).textContent = message;
    $(id).className = error ? "error" : "";
}

async function startInterview() {
    if (busy) return;
    busy = true;
    $("start").disabled = true;
    ["topic", "difficulty", "source"].forEach(id => $(id).disabled = true);

    interviewTopic = $("topic").value;
    interviewDifficulty = $("difficulty").value;
    try {
        if ($("source").value === "ai") {
            setStatus("setupStatus", "Generating interview questions with Gemini...");
            const result = await api("/ai", "POST", {
                type: "interview",
                input: makeQuestionPrompt(interviewTopic, interviewDifficulty),
                consent: false
            });
            questions = parseQuestions(result.result);
        } else {
            questions = getPracticeQuestions(interviewTopic, interviewDifficulty);
        }

        answers = questions.map(() => "");
        questionIndex = 0;
        feedback = null;
        $("setup").hidden = true;
        $("report").hidden = true;
        $("session").hidden = false;
        $("sessionTopic").textContent = topics[interviewTopic] + " · " + interviewDifficulty;
        setStatus("setupStatus", "");
        setStatus("evaluationStatus", "");
        renderQuestion();
    } catch (error) {
        setStatus("setupStatus", error.message + " You can retry or choose practice questions.", true);
    } finally {
        busy = false;
        $("start").disabled = false;
        ["topic", "difficulty", "source"].forEach(id => $(id).disabled = false);
        if (!$("session").hidden) updateProgress();
    }
}

function renderQuestion() {
    $("questionNumber").textContent = "Question " + (questionIndex + 1);
    $("questionText").textContent = questions[questionIndex];
    $("answer").value = answers[questionIndex];
    $("progressLabel").textContent = "Question " + (questionIndex + 1) + " of " + questions.length;
    $("previous").disabled = questionIndex === 0;
    $("next").hidden = questionIndex === questions.length - 1;
    $("submitInterview").hidden = questionIndex !== questions.length - 1;
    updateProgress();
}

function saveAnswer() {
    answers[questionIndex] = $("answer").value.slice(0, 1500);
    updateProgress();
}

function updateProgress() {
    const count = answers.filter(answer => answer.trim()).length;
    $("characterCount").textContent = $("answer").value.length + " / 1500 characters";
    $("answeredCount").textContent = count + " / " + questions.length;
    $("answerProgress").max = questions.length;
    $("answerProgress").value = count;

    $("questionNav").replaceChildren();
    questions.forEach((question, index) => {
        const button = document.createElement("button");
        button.type = "button";
        button.textContent = index + 1;
        button.className = index === questionIndex ? "current" : answers[index].trim() ? "answered" : "";
        button.setAttribute("aria-label", "Question " + (index + 1) + (answers[index].trim() ? ", answered" : ", unanswered"));
        if (index === questionIndex) button.setAttribute("aria-current", "step");
        button.disabled = busy;
        button.onclick = () => moveQuestion(index);
        $("questionNav").append(button);
    });
}

function moveQuestion(index) {
    if (busy || index < 0 || index >= questions.length) return;
    saveAnswer();
    questionIndex = index;
    renderQuestion();
}

function setSessionBusy(value) {
    busy = value;
    $("answer").disabled = value;
    $("previous").disabled = value || questionIndex === 0;
    $("next").disabled = value;
    $("submitInterview").disabled = value;
    $("cancel").disabled = value;
    updateProgress();
}

async function submitInterview() {
    if (busy) return;
    saveAnswer();
    if (!answers.some(answer => answer.trim())) {
        setStatus("evaluationStatus", "Answer at least one question before submitting.", true);
        return;
    }
    const unanswered = answers.filter(answer => !answer.trim()).length;
    if (unanswered && !confirm(unanswered + " questions are unanswered and will score zero. Submit anyway?")) return;

    setSessionBusy(true);
    setStatus("evaluationStatus", "Gemini is reviewing your answers...");
    try {
        const result = await api("/ai", "POST", {
            type: "interview",
            input: makeEvaluationPrompt(interviewTopic, interviewDifficulty, questions, answers),
            consent: false
        });
        feedback = parseEvaluation(result.result, answers);
        renderReport();
        $("session").hidden = true;
        $("report").hidden = false;
        $("report").scrollIntoView({ block: "start" });
        setStatus("evaluationStatus", "");
    } catch (error) {
        // Do not discard the answers or invent a score if Gemini is unavailable.
        setStatus("evaluationStatus", error.message + " Your answers are still available. Retry evaluation.", true);
    } finally {
        setSessionBusy(false);
    }
}

function addText(parent, tag, text, className = "") {
    const node = document.createElement(tag);
    node.textContent = text;
    if (className) node.className = className;
    parent.append(node);
    return node;
}

function renderReport() {
    $("reportTopic").textContent = topics[interviewTopic] + " · " + interviewDifficulty;
    $("totalScore").textContent = feedback.total + " / " + feedback.max;
    $("scorePercent").textContent = Math.round(100 * feedback.total / feedback.max) + "%";
    $("overallFeedback").textContent = feedback.overall;
    $("questionReviews").replaceChildren();

    for (const review of feedback.reviews) {
        const card = document.createElement("article");
        card.className = "review";
        const header = document.createElement("div");
        header.className = "review-title";
        addText(header, "h3", review.index + ". " + questions[review.index - 1]);
        addText(header, "span", review.score + " / 10");
        card.append(header);
        addText(card, "p", "Your answer", "review-label");
        addText(card, "p", answers[review.index - 1] || "Not answered", "student-answer");
        addText(card, "p", "AI feedback", "review-label");
        addText(card, "p", review.feedback);
        addText(card, "p", "Suggested answer approach", "review-label");
        addText(card, "p", review.example);
        $("questionReviews").append(card);
    }
    $("improvements").replaceChildren();
    for (const suggestion of feedback.improvements) addText($("improvements"), "li", suggestion);
}

function downloadInterviewReport() {
    if (!feedback) return;
    const parts = [
        "PLACEMENT PORTAL — AI MOCK INTERVIEW REPORT",
        "Topic: " + topics[interviewTopic] + " (" + interviewDifficulty + ")",
        "AI practice score: " + feedback.total + " / " + feedback.max,
        "Educational feedback only. Not an official hiring assessment.",
        "",
        "Overall feedback: " + feedback.overall
    ];
    for (const review of feedback.reviews) {
        parts.push(
            "",
            review.index + ". " + questions[review.index - 1],
            "Score: " + review.score + " / 10",
            "Answer: " + (answers[review.index - 1] || "Not answered"),
            "Feedback: " + review.feedback,
            "Suggested answer approach: " + review.example
        );
    }
    parts.push("", "Recommended improvements:", ...feedback.improvements.map(item => "- " + item));
    saveFile(new Blob([parts.join("\n")], {type: "text/plain;charset=utf-8"}), "mock-interview-report.txt");
}

function resetInterview() {
    if (busy) return;
    questions = [];
    answers = [];
    feedback = null;
    questionIndex = 0;
    $("setup").hidden = false;
    $("session").hidden = true;
    $("report").hidden = true;
    setStatus("setupStatus", "");
    setStatus("evaluationStatus", "");
    $("setup").scrollIntoView({ block: "start" });
}

initInterview().catch(handleError);

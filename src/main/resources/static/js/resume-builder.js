// Page behaviour: live resume preview, optional AI rewriting and PDF printing.
let draftSuggestion = null;
let suggestionSource = "";
let isGenerating = false;

function readResume() {
    return ResumeBuilder.clean(formObject($("resumeForm")));
}

function addText(parent, tag, value, className = "") {
    const element = document.createElement(tag);
    element.textContent = value;
    if (className) element.className = className;
    parent.appendChild(element);
    return element;
}

function addSection(paper, title, value, entries = false) {
    if (!value) return;
    const section = document.createElement("section");
    addText(section, "h2", title);
    if (entries) {
        const ul = document.createElement("ul");
        value.split("\n").map(line => line.trim()).filter(Boolean).forEach(line =>
            addText(ul, "li", line.replace(/^[-•]\s*/, "")));
        section.appendChild(ul);
    } else {
        addText(section, "p", value);
    }
    paper.appendChild(section);
}

function renderResume() {
    const d = readResume();
    const paper = $("resumePaper");
    paper.replaceChildren();
    addText(paper, "h1", d.fullName || "Your Name");
    if (d.target) addText(paper, "p", d.target, "resume-role");
    const contact = [d.email, d.phone, d.city, d.github, d.linkedin].filter(Boolean);
    if (contact.length) addText(paper, "p", contact.join(" | "), "resume-contact");
    addSection(paper, "Career Summary", d.summary);
    addSection(paper, "Technical Skills", d.skills);
    if (d.degree || d.college || d.cgpa || d.year) {
        const education = document.createElement("section");
        addText(education, "h2", "Education");
        if (d.degree) addText(education, "p", d.degree, "education-title");
        if (d.college) addText(education, "p", d.college);
        const facts = [d.cgpa && "CGPA: " + d.cgpa, d.year && "Graduation: " + d.year].filter(Boolean);
        if (facts.length) addText(education, "p", facts.join(" | "));
        paper.appendChild(education);
    }
    addSection(paper, "Projects", d.projects, true);
    addSection(paper, "Internship / Experience", d.experience, true);
    addSection(paper, "Certifications / Achievements", d.certificates, true);
    $("printResume").disabled = !d.fullName;
}

function clearSuggestion() {
    draftSuggestion = null;
    suggestionSource = "";
    $("suggestions").hidden = true;
    $("suggestionList").replaceChildren();
}

function updateAIButton() {
    $("improve").disabled = isGenerating || !$("aiConsent").checked;
}

async function generateSuggestion() {
    if (isGenerating || !$("aiConsent").checked) return;
    const source = readResume();
    if (![source.summary, source.skills, source.projects, source.experience].some(Boolean)) {
        $("aiStatus").textContent = "Add your skills, projects, experience or summary first.";
        return;
    }
    clearSuggestion();
    isGenerating = true;
    updateAIButton();
    $("aiStatus").textContent = "Gemini is preparing suggestions...";
    try {
        const response = await api("/ai", "POST", {
            type:"chat", input:ResumeBuilder.prompt(source), consent:false
        });
        if (JSON.stringify(source) !== JSON.stringify(readResume()) || !$("aiConsent").checked) {
            $("aiStatus").textContent = "Your draft or consent changed. Generate suggestions again.";
            return;
        }
        draftSuggestion = ResumeBuilder.parseSuggestion(response.result, source);
        suggestionSource = JSON.stringify(source);
        const labels = {summary:"Career summary", projects:"Projects", experience:"Internship / Experience"};
        for (const key of ResumeBuilder.improvedFields) {
            if (draftSuggestion[key]) {
                addText($("suggestionList"), "h4", labels[key]);
                addText($("suggestionList"), "p", draftSuggestion[key]);
            }
        }
        $("suggestions").hidden = false;
        $("aiStatus").textContent = "Review the suggestions before applying.";
    } catch (error) {
        $("aiStatus").textContent = "AI suggestions unavailable: " + error.message;
    } finally {
        isGenerating = false;
        updateAIButton();
    }
}

async function initResumeBuilder() {
    const data = await loadPage(["STUDENT"]);
    const profile = ResumeBuilder.fromProfile(data.user);
    for (const [field, value] of Object.entries(profile)) $(field).value = value;
    $("resumeForm").addEventListener("submit", event => event.preventDefault());
    $("resumeForm").addEventListener("input", () => {
        if (draftSuggestion) {
            clearSuggestion();
            $("aiStatus").textContent = "Draft changed. Generate new suggestions if needed.";
        }
        renderResume();
    });
    $("aiConsent").addEventListener("change", () => {
        if (!$("aiConsent").checked) clearSuggestion();
        updateAIButton();
    });
    $("improve").onclick = generateSuggestion;
    $("applySuggestion").onclick = () => {
        if (!draftSuggestion || suggestionSource !== JSON.stringify(readResume()) || !$("aiConsent").checked) return;
        for (const [field, value] of Object.entries(draftSuggestion)) $(field).value = value;
        clearSuggestion();
        renderResume();
        $("aiStatus").textContent = "Suggestions applied. You can still edit every field.";
    };
    $("discardSuggestion").onclick = () => {
        clearSuggestion();
        $("aiStatus").textContent = "Suggestions discarded. Your draft is unchanged.";
    };
    $("printResume").onclick = () => {
        if ($("resumeForm").reportValidity()) {
            renderResume();
            window.print();
        }
    };
    renderResume();
    $("message").textContent = "";
    $("builderLayout").hidden = false;
}
initResumeBuilder().catch(handleError);

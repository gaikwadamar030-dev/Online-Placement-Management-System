// Shared functions. All page scripts use these functions.
const tokenKey = "placementToken";
const $ = id => document.getElementById(id);

function escapeHtml(value) {
    return String(value ?? "").replace(/[&<>"']/g, char =>
        ({"&":"&amp;", "<":"&lt;", ">":"&gt;", '"':"&quot;", "'":"&#39;"}[char]));
}

function showMessage(message, error = false) {
    $("message").textContent = message;
    $("message").className = error ? "error" : "success";
}

// Send a request to the Spring Boot REST API.
async function api(path, method = "GET", body) {
    const headers = {};
    const token = sessionStorage.getItem(tokenKey);

    if (token) headers.Authorization = "Bearer " + token;
    if (body !== undefined && !(body instanceof FormData)) {
        headers["Content-Type"] = "application/json";
        body = JSON.stringify(body);
    }

    const response = await fetch("/api" + path, { method, headers, body });
    if (!response.ok) {
        const error = await response.json().catch(() => ({}));
        if (response.status === 401 && !path.startsWith("/auth/")) {
            logout();
        }
        throw new Error(error.message || "Request failed (" + response.status + ")");
    }
    return response.json();
}

function formObject(form) {
    return Object.fromEntries(new FormData(form));
}

function dashboardUrl(role) {
    return role.toLowerCase() + "-dashboard.html";
}

function logout() {
    sessionStorage.removeItem(tokenKey);
    location.href = "login.html";
}

// Load the current account, data and role-specific sidebar.
async function loadPage(roles = ["STUDENT", "COMPANY", "ADMIN"]) {
    if (!sessionStorage.getItem(tokenKey)) {
        logout();
        throw new Error("Please login.");
    }

    const data = await api("/data");
    const role = data.user.role;
    if (!roles.includes(role)) {
        location.href = dashboardUrl(role);
        throw new Error("Access denied.");
    }

    $("userName").textContent = data.user.name;
    let links = [
        ["Dashboard", dashboardUrl(role)],
        ["Jobs", "jobs.html"],
        ["Applications", "applications.html"],
        ["Profile", "profile.html"],
        ["Notifications", "notifications.html"],
        ["Interview Calendar", "interview-calendar.html"]
    ];
    if (role === "STUDENT") {
        links.push(["Resume", "resume.html"], ["Online Tests", "tests.html"],
                   ["Placement Readiness", "readiness.html"],
                   ["AI Mock Interview", "mock-interview.html"],
                   ["AI Resume Builder", "resume-builder.html"],
                   ["Career Copilot", "career-tools.html"],
                   ["AI Career Assistant", "ai.html"]);
    }
    if (role === "ADMIN") {
        links.push(["Manage Users", "admin-users.html"], ["Reports", "reports.html"], ["Advanced Analytics", "admin-analytics.html"]);
    }

    const current = location.pathname.split("/").pop();
    $("sidebar").innerHTML = '<a class="brand" href="' + dashboardUrl(role) +
        '">🎓 Placement Portal</a>' + links.map(([label, href]) =>
        '<a class="' + (current === href ? "active" : "") + '" href="' +
        href + '">' + label + '</a>').join("") +
        '<button class="logout" id="logout">Logout</button>';
    $("logout").onclick = logout;
    $("menuButton").onclick = () => $("sidebar").classList.toggle("open");
    return data;
}

function handleError(error) {
    showMessage(error.message, true);
}

function cards(items) {
    return items.map(([label, number]) =>
        '<article class="stat"><small>' + escapeHtml(label) +
        '</small><h2>' + escapeHtml(number) + '</h2></article>').join("");
}

function saveFile(blob, name) {
    const url = URL.createObjectURL(blob);
    const link = document.createElement("a");
    link.href = url;
    link.download = name;
    link.click();
    setTimeout(() => URL.revokeObjectURL(url), 1000);
}

async function downloadResume(studentId) {
    const response = await fetch("/api/resume/" + studentId, {
        headers: { Authorization: "Bearer " + sessionStorage.getItem(tokenKey) }
    });
    if (!response.ok) throw new Error("Resume not available.");
    saveFile(await response.blob(), "resume.pdf");
}

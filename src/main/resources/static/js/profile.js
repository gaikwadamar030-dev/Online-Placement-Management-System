async function init() {
    const data = await loadPage();
    const form = $("profileForm");
    const student = data.user.role === "STUDENT";
    $("academicFields").hidden = !student;
    for (const field of form.elements) {
        if (field.name && data.user[field.name] != null) {
            field.value = data.user[field.name];
        }
    }
    if (student) {
        form.elements.namedItem("cgpa").required = true;
        form.elements.namedItem("graduationYear").required = true;
    }
    form.onsubmit = async event => {
        event.preventDefault();
        try {
            await api("/profile", "PUT", formObject(form));
            showMessage("Profile saved.");
        } catch (error) {
            handleError(error);
        }
    };
}
init().catch(handleError);

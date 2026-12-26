// Login and registration use separate HTML forms.
const login = $("loginForm");
if (login) {
    login.onsubmit = async event => {
        event.preventDefault();
        try {
            const result = await api("/auth/login", "POST", formObject(login));
            sessionStorage.setItem(tokenKey, result.token);
            location.href = dashboardUrl(result.user.role);
        } catch (error) {
            handleError(error);
        }
    };
}

const register = $("registerForm");
if (register) {
    register.onsubmit = async event => {
        event.preventDefault();
        const data = formObject(register);

        if (data.password !== data.confirm) {
            showMessage("Passwords do not match.", true);
            return;
        }
        delete data.confirm;
        try {
            const result = await api("/auth/register", "POST", data);
            showMessage(result.message);
            register.reset();
        } catch (error) {
            handleError(error);
        }
    };
}

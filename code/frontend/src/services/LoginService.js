import { apiFetch } from "../api/client";

const LoginService = {
    login: async (username, password) => {
        return await apiFetch("/user/login", {
            method: "POST",
            body: JSON.stringify({ username, password }),
        });
    },

    getUser: async () => {
        return await apiFetch("/user", {
            method: "GET",
        });
    },

    logout: async () => {
        return await apiFetch("/user/logout", {
            method: "POST",
        });
    },
};

export default LoginService;

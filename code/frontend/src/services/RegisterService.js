import { apiFetch } from "../api/client"; // Pfad ggf. anpassen

/**
 * Service to handle new user registration.
 * Uses apiFetch for consistent error handling.
 */
const RegisterService = {
    register: async (username, password) => {
        return await apiFetch("/user/register", {
            method: "POST",
            body: JSON.stringify({ username, password }),
        });
    },
};

export default RegisterService;

import { apiFetch } from "../api/client";

/**
 * Service layer for authentication and session-related user operations.
 *
 * <p>
 * This service acts as a thin abstraction over {@link apiFetch} and
 * communicates with the backend authentication endpoints.
 * It is responsible for:
 * </p>
 *
 * <ul>
 *   <li>Authenticating users via username and password.</li>
 *   <li>Retrieving the currently authenticated user's profile.</li>
 *   <li>Triggering logout and session invalidation.</li>
 * </ul>
 *
 * <p>
 * All methods return Promises and rely on {@link apiFetch} for
 * centralized error handling and cookie-based session management.
 * </p>
 */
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

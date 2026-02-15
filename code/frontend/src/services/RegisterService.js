import { apiFetch } from "../api/client"; // Pfad ggf. anpassen

/**
 * Service layer responsible for user registration.
 *
 * <p>
 * This service acts as a thin abstraction over {@link apiFetch}
 * and communicates with the backend registration endpoint.
 * </p>
 *
 * <p>
 * Responsibilities:
 * </p>
 * <ul>
 *   <li>Sending username and password to the backend.</li>
 *   <li>Delegating error handling to the centralized {@link apiFetch} client.</li>
 * </ul>
 *
 * <p>
 * Session handling and error normalization are managed by {@link apiFetch}.
 * </p>
 */
const RegisterService = {

    /**
     * Registers a new user account.
     *
     * @async
     * @param {string} username - Desired unique username.
     * @param {string} password - Plain-text password.
     * @returns {Promise<Object>} The created user entity returned by the backend.
     *
     * @throws {ApiError} If:
     * - Username already exists (409 Conflict)
     * - Validation fails (400 Bad Request)
     * - Backend request fails
     */
    register: async (username, password) => {
        return await apiFetch("/user/register", {
            method: "POST",
            body: JSON.stringify({ username, password }),
        });
    },
};

export default RegisterService;

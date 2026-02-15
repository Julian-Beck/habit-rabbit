import { apiFetch } from "./client";

/**
 * Service to handle deletion of user.
 * Uses apiFetch for consistent error handling.
 */
const DeleteService = {
    delete: async (userId, password) => {
        return await apiFetch("/user", {
            method: "DELETE",
            body: JSON.stringify({ userId, password }),
        });
    },
};

export default DeleteService;

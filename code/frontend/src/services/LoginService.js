// auth.js
/**
 * Service to handle authentication and user profile retrieval.
 * * It interacts with the backend authentication endpoints and manages
 * session-based communication using HTTP cookies.
 */
const AuthService = {
    /**
     * Authenticates a user with the backend.
     * * This method sends a POST request with credentials. Upon success,
     * the backend typically sets a secure HttpOnly session cookie.
     * * @async
     * @param {string} username - The user's unique username.
     * @param {string} password - The user's password.
     * @throws {Error} If the response is not 'ok' or the network request fails.
     * @returns {Promise<Object>} A promise that resolves to the authenticated user data.
     */
    login: async (username, password) => {
        try {
            let tmp = JSON.stringify({ username, password });
            const response = await fetch(`${process.env.REACT_APP_BACKEND_URL}/api/user/login`, {
                method: 'POST',
                credentials: 'include',
                headers: {
                    'Content-Type': 'application/json',
                },
                body: tmp,
            });

            if (!response.ok) {
                throw new Error(`Error: ${response.statusText}`);
            }

            const data = await response.json();
            const debug = response.headers;
            return data; // Handle the response data (e.g., token, user info)
        } catch (error) {
            console.error('Login failed:', error);
            throw error; // Re-throw the error for further handling
        }
    },
    /**
     * Retrieves the profile of the currently logged-in user.
     * * This call depends on the presence of a valid session cookie.
     * If the cookie is missing or expired, the backend will return an unauthorized error.
     * * @async
     * @throws {Error} If the session is invalid or the backend is unreachable.
     * @returns {Promise<Object>} A promise that resolves to the current user's data (e.g., habits, streak).
     */
    getUser: async () => {
        try {
            const response = await fetch(`${process.env.REACT_APP_BACKEND_URL}/api/user`, {
                method: 'GET',
                credentials: 'include',
                headers: {
                    'Content-Type': 'application/json',
                }
            });

            if (!response.ok) {
                throw new Error(`Error: ${response.statusText}`);
            }

            return await response.json();
        } catch (error) {
            console.error('Data retrieval failed:', error);
            throw error; // Re-throw the error for further handling
        }
    },
};

export default AuthService;

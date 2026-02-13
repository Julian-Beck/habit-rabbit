/**
 * Service to handle new user registration.
 * * This service interacts with the user registration endpoint of the backend.
 * Upon successful registration, the backend typically prepares the user account
 * for its first login or establishes a session.
 */
const RegisterService = {
    /**
     * Sends a registration request to the backend.
     * * This method takes the user's desired credentials, stringifies them,
     * and sends them via a POST request. It uses 'credentials: include' to
     * ensure that the backend can set initial session cookies if necessary.
     * * @async
     * @param {string} username - The desired username for the new account.
     * @param {string} password - The chosen password for the account.
     * @throws {Error} If the server returns a non-OK status (e.g., 400 Bad Request, 409 Conflict).
     * @returns {Promise<Object>} A promise that resolves to the newly created user data.
     */
    register: async (username, password) => {
        try {
            let tmp = JSON.stringify({ username, password });
            const response = await fetch(`${process.env.REACT_APP_BACKEND_URL}/api/user/register`, {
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
            return data;
        } catch (error) {
            console.error('Login failed:', error);
            throw error;
        }
    }
}

export default RegisterService;
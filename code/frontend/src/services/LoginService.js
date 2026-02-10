// auth.js

const AuthService = {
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

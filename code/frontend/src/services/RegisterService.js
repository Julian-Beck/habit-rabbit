const RegisterService = {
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
            return data; // Handle the response data (e.g., token, user info)
        } catch (error) {
            console.error('Login failed:', error);
            throw error; // Re-throw the error for further handling
        }
    }
}

export default RegisterService;
/* import { useHistory } from 'react-router-dom';

function LoginUI() {
    return (
        <div>
            <div>
                <label>username:</label>
                <input id="username" name="username" />
            </div>
            <div>
                <label>password:</label>
                <input id="password" name="password"/>
            </div>
            <button onClick={handleSubmit}>Login</button>
        </div>
    );

    const history = useHistory();

    async function handleSubmit() {
        const username = document.getElementById("username").textContent;
        const password = document.getElementById("password").textContent;

        try {
            const result = await login(username, password);
            // Handle success
            console.log('Login Successful:', result);
            history.push('/main'); // Redirect to the main page
        } catch (error) {
            setError('Login failed. Please check your credentials.');
        }
    }
}


const login = async (email, password) => {
    try {
        const response = await fetch('https://your-backend-api.com/login', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ email, password }),
        });

        if (!response.ok) {
            throw new Error(`Error: ${response.statusText}`);
        }

        const data = await response.json();

        // Check for token validity
        if (data.token) {
            // Save the token to localStorage or context
            localStorage.setItem('token', data.token);
            return data; // You can return the user data as needed
        } else {
            throw new Error('No token received');
        }
    } catch (error) {
        console.error('Login failed:', error);
        throw error; // Re-throw the error for further handling
    }
};
export default LoginUI; */
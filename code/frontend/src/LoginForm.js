import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom'; // Import useHistory for navigation

const LoginForm = () => {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [error, setError] = useState(null);

    const login = async (username, password) => {
        try {
            let tmp = JSON.stringify({ username, password });
            const response = await fetch('http://localhost:8080/api/user/login', {
                method: 'POST',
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
    };

    const handleSubmit = async (event) => {
        event.preventDefault();
        setError(null); // Reset error state

        try {
            const result = await login(username, password);
            // Handle success
            console.log('Login Successful:', result);
            // history = useNavigate();
            // history.push('/main'); // Redirect to the main page
        } catch (error) {
            setError('Login failed. Please check your credentials.');
        }
    };

    return (
        <form onSubmit={handleSubmit}>
            <div>
                <label>Username:</label>
                <input
                    type="text"
                    value={username}
                    onChange={(e) => setUsername(e.target.value)}
                    required
                />
            </div>
            <div>
                <label>Password:</label>
                <input
                    type="password"
                    value={password}
                    onChange={(e) => setPassword(e.target.value)}
                    required
                />
            </div>
            <button type="submit">Login</button>
            {error && <p>{error}</p>}
        </form>
    );    
};


export default LoginForm;
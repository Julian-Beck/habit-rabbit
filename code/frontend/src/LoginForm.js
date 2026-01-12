import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom'; // Import useHistory for navigation

const LoginForm = () => {
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [stateMessage, setStateMessage] = useState('');
    const [user, setUser] = useState(null);

    const navigate = useNavigate();

    const login = async (username, password) => {
        try {
            let tmp = JSON.stringify({ username, password });
            const response = await fetch('http://localhost:8080/api/user/login', {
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
    };

    const getUser = async () => {
        try {
            const response = await fetch('http://localhost:8080/api/user', {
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
    };

    const handleSubmit = async (event) => {
        event.preventDefault();
        setStateMessage(null); // Reset error state

        try {
            const result = await login(username, password);
            // Handle success
            console.log('Login Successful:', result);
            setStateMessage('Login Successful: ' + JSON.stringify(result))
            // history = useNavigate();
            // history.push('/main'); // Redirect to the main page
            navigate("/home");
        } catch (error) {
            setStateMessage('Login failed. Please check your credentials.');
        }
    };

    const handleClickGetUser = async (event) => {
        event.preventDefault();
        setStateMessage(null); // Reset error state

        try {
            const user = await getUser();
            setUser(user);
            console.log(user);
        } catch (error) {
            setStateMessage('Data retrieval failed.');
        }
    };

    return (
        <div>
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
                {stateMessage && <p>{stateMessage}</p>}
            </form>
            <button onClick={handleClickGetUser}>
                getLoggedInUser
            </button>
            {user && <p>{JSON.stringify(user)}</p>}
        </div>
    );
};


export default LoginForm;
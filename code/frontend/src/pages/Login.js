import React, { useState } from 'react';
import '../styles/login.css';
import loginService from '../services/LoginService'
import { useNavigate } from 'react-router-dom';

const LoginUI = () => {    
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [stateMessage, setStateMessage] = useState('');

    const navigate = useNavigate();

    console.log("API URL:", process.env.REACT_APP_BACKEND_URL);


    const handleSubmit = async (event) => {
        event.preventDefault();
        setStateMessage(null); // Reset error state

        try {
            const result = await loginService.login(username, password);
            // Handle success
            console.log('Login Successful:', result);
            setStateMessage('Login Successful: ' + JSON.stringify(result))
            navigate('/');
        } catch (error) {
            setStateMessage('Login failed. Please check your credentials.');
        }
    };

    const handleClickRegister = async (event) => {
        event.preventDefault();
        // Route to register page
        navigate('/register');
    }

    return (
        <div>
            <form class="bar" onSubmit={handleSubmit}>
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
                <div class="flex-reverse">
                    <button type="submit">Login</button>
                    {stateMessage && <p>{stateMessage}</p>}
                    <button onClick={handleClickRegister}>Register</button>
                </div>
            </form>
        </div>
    );

};

export default LoginUI;
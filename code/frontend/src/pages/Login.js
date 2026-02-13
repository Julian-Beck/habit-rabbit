import React, { useState } from 'react';
import '../styles/login.css';
import loginService from '../services/LoginService'
import { useNavigate } from 'react-router-dom';
/**
 * Component for user authentication.
 * * Provides a form for users to enter their credentials and log in to the application.
 * It coordinates with the `loginService` for backend communication and handles
 * navigation to the dashboard or registration page.
 * * @component
 * @returns {JSX.Element} The rendered login form and action buttons.
 */
const LoginUI = () => {    
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [stateMessage, setStateMessage] = useState('');

    const navigate = useNavigate();

    console.log("API URL:", process.env.REACT_APP_BACKEND_URL);


    const handleSubmit = async (event) => {
        event.preventDefault();
        setStateMessage(null);

        try {
            const result = await loginService.login(username, password);
            console.log('Login Successful:', result);
            setStateMessage('Login Successful: ' + JSON.stringify(result))
            navigate('/');
        } catch (error) {
            setStateMessage('Login failed. Please check your credentials.');
        }
    };

    const handleClickRegister = async (event) => {
        event.preventDefault();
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
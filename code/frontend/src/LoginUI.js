import React, { useState } from 'react';
import './login.css';
import loginService from './LoginService'

const LoginUI = () => {    
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [stateMessage, setStateMessage] = useState('');

    const handleSubmit = async (event) => {
        event.preventDefault();
        setStateMessage(null); // Reset error state

        try {
            const result = await loginService.login(username, password);
            // Handle success
            console.log('Login Successful:', result);
            setStateMessage('Login Successful: ' + JSON.stringify(result))
            // history = useNavigate();
            // history.push('/main'); // Redirect to the main page
        } catch (error) {
            setStateMessage('Login failed. Please check your credentials.');
        }
    };

    const handleClickGetUser = async (event) => {
        event.preventDefault();
        setStateMessage(null); // Reset error state

        try {
            const user = await loginService.getUser();
            setUser(user);
            console.log(user);
        } catch (error) {
            setStateMessage('Data retrieval failed.');
        }
    };

    const handleClickRegister = async (event) => {
        event.preventDefault();
        // Route to register page
        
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
                <div>
                    <button onClick={handleClickRegister}>Register</button>
                    {stateMessage && <p>{stateMessage}</p>}
                    <button type="submit">Login</button>
                </div>
            </form>
        </div>
    );

};

export default LoginUI;
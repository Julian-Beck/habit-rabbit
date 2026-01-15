import React, { useState } from 'react';
import "./login.css"
import registerService from './RegisterService'
import { useNavigate } from 'react-router-dom';

const RegisterUI = () => {    
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [passwordDupliacte, setPasswordDuplicate] = useState('');
    const [stateMessage, setStateMessage] = useState('');

    const navigate = useNavigate();

    const handleClickAlreadyRegistered = (event) => {
        // back to login page
        navigate('/login');
    }

    const handleSubmit = async (event) => {
        if (password !== passwordDupliacte) {
            throw Error("Faulty password")
        }
        registerService.register(username, password)
        event.preventDefault();
        setStateMessage(null); // Reset error state

        try {
            const result = await registerService.register(username, password);
            // Handle success
            console.log('Registration successful:', result);
            setStateMessage('Registration successful: ' + JSON.stringify(result))
            navigate('/login')
        } catch (error) {
            setStateMessage('Registration failed. Please check your credentials.');
        }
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
                    <label>Password again:</label>
                    <input
                        type="password"
                        value={passwordDupliacte}
                        onChange={(e) => setPasswordDuplicate(e.target.value)}
                        required
                    />
                </div>
                <div>
                    <button onClick={handleClickAlreadyRegistered}>Already Registered</button>
                    {stateMessage && <p>{stateMessage}</p>}
                    <button type="submit">Register</button>
                </div>
            </form>
        </div>
    );
};

export default RegisterUI;
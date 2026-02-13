import React, { useState } from 'react';
import "../styles/login.css"
import registerService from '../services/RegisterService'
import { useNavigate } from 'react-router-dom';
/**
 * Component for user registration.
 * * Provides a form for new users to create an account. It includes field validation
 * for password confirmation and interfaces with the `registerService` to persist
 * user data to the backend.
 * * @component
 * @returns {JSX.Element} The rendered registration form.
 */
function RegisterUI() {    
    const [username, setUsername] = useState('');
    const [password, setPassword] = useState('');
    const [passwordDupliacte, setPasswordDuplicate] = useState('');
    const [stateMessage, setStateMessage] = useState('');

    const navigate = useNavigate();

    const handleClickAlreadyRegistered = (event) => {
        navigate('/login');
    }

    const handleSubmit = async (event) => {
        if (password !== passwordDupliacte) {
            throw Error("Faulty password")
        }
        event.preventDefault();
        setStateMessage(null);

        try {
            const result = await registerService.register(username, password);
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
                <div class="flex-reverse">
                    <button type="submit">Register</button>
                    {stateMessage && <p>{stateMessage}</p>}
                    <button onClick={handleClickAlreadyRegistered}>Already Registered</button>
                </div>
            </form>
        </div>
    );
};

export default RegisterUI;
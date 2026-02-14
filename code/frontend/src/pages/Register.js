import React, { useState } from "react";
import "../styles/login.css";
import registerService from "../services/RegisterService";
import { useNavigate } from "react-router-dom";

function RegisterUI() {
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [passwordDuplicate, setPasswordDuplicate] = useState("");
    const [stateMessage, setStateMessage] = useState("");

    const navigate = useNavigate();

    const handleClickAlreadyRegistered = (event) => {
        event.preventDefault();
        navigate("/login");
    };

    const handleSubmit = async (event) => {
        event.preventDefault();
        setStateMessage("");

        if (password !== passwordDuplicate) {
            setStateMessage("Passwords do not match.");
            return;
        }

        try {
            await registerService.register(username, password);
            setStateMessage("Registration successful!");
            navigate("/login");
        } catch (error) {
            if (error?.status === 409) {
                setStateMessage("Username already exists.");
                return;
            }

            if (error?.status === 400 && error?.fieldErrors) {
                setStateMessage("Please check your input.");
                return;
            }

            setStateMessage(error?.message || "Registration failed. Please try again.");
        }
    };

    return (
        <div>
            <form className="bar" onSubmit={handleSubmit}>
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
                        value={passwordDuplicate}
                        onChange={(e) => setPasswordDuplicate(e.target.value)}
                        required
                    />
                </div>

                <div className="flex-reverse">
                    <button type="submit">Register</button>
                    {stateMessage && <p>{stateMessage}</p>}
                    <button type="button" onClick={handleClickAlreadyRegistered}>
                        Already Registered
                    </button>
                </div>
            </form>
        </div>
    );
}

export default RegisterUI;

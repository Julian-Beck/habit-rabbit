import React, { useState } from "react";
import "../styles/login.css";
import loginService from "../services/LoginService";
import { useNavigate } from "react-router-dom";

const LoginUI = () => {
    const [username, setUsername] = useState("");
    const [password, setPassword] = useState("");
    const [stateMessage, setStateMessage] = useState("");

    const navigate = useNavigate();

    const handleSubmit = async (event) => {
        event.preventDefault();
        setStateMessage("");

        try {
            await loginService.login(username, password);
            setStateMessage("Login successful!");
            navigate("/");
        } catch (error) {
            // apiFetch(ApiError) Support:
            if (error?.status === 401) {
                setStateMessage("Login failed. Please check your credentials.");
                return;
            }

            if (error?.status === 400 && error?.fieldErrors) {
                // Optional: du könntest fieldErrors konkret anzeigen
                setStateMessage("Please check your input.");
                return;
            }

            setStateMessage(error?.message || "Login failed. Please try again.");
        }
    };

    const handleClickRegister = (event) => {
        event.preventDefault();
        navigate("/register");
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

                <div className="flex-reverse">
                    <button type="submit">Login</button>
                    {stateMessage && <p>{stateMessage}</p>}
                    <button type="button" onClick={handleClickRegister}>
                        Register
                    </button>
                </div>
            </form>
        </div>
    );
};

export default LoginUI;

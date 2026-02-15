import React, { useState } from "react";
import "../styles/login.css";
import loginService from "../services/LoginService";
import { useNavigate } from "react-router-dom";

/**
 * Login view for authenticating existing users.
 *
 * <p>
 * Responsibilities:
 * <ul>
 *   <li>Captures username and password input.</li>
 *   <li>Calls {@code loginService.login(...)} to authenticate the user.</li>
 *   <li>Handles API error responses (401, 400 with validation errors, generic failures).</li>
 *   <li>Redirects to the dashboard ("/") after successful login.</li>
 *   <li>Provides navigation to the registration page.</li>
 * </ul>
 * </p>
 *
 * @component
 * @returns {JSX.Element}
 * A login form with authentication handling and navigation.
 */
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

            if (error?.status === 401) {
                setStateMessage("Login failed. Please check your credentials.");
                return;
            }

            if (error?.status === 400 && error?.fieldErrors) {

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

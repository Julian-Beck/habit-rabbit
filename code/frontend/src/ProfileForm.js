import React, {useEffect, useState} from "react";
import { useNavigate } from 'react-router-dom';

const ProfileForm = () => {
    const [stateMessage, setStateMessage] = useState("");
    const [user, setUser] = useState(null);

    const navigate = useNavigate();

    const getUser = async () => {
        try {
            const response = await fetch("http://localhost:8080/api/user/get", {
                method: "GET",
                credentials: "include",
                headers: {
                    "Content-Type": "application/json",
                },
            });

            if (!response.ok) {
                throw new Error(`Error: ${response.statusText}`);
            }

            return await response.json();
        } catch (error) {
            console.error("Data retrieval failed:", error);
            throw error;
        }
    };

    const logout = async () => {
        const response = await fetch("http://localhost:8080/api/user/logout", {
            method: "POST",
            credentials: "include",
            headers: { "Content-Type": "application/json" },
        });

        const text = await response.text();

        if (!response.ok) {
            throw new Error(text || response.statusText);
        }

        return text;
    };

    useEffect(() => {
        getUser()
            .then(setUser)
            .catch(() => setUser(null));
    }, []);

    const handleClickLogout = async (event) => {
        event.preventDefault();
        setStateMessage(null);

        try {
            const msg = await logout();
            setUser(null);
            setStateMessage(msg || "Logged out successfully!");
            navigate("/");
        } catch (error) {
            setStateMessage("Logout failed.");
        }
    };

    return (
        <div>
            <h2>User Profile</h2>

            {user ? <p>Logged in as: <b>{user.username}</b></p> : <p>Not logged in</p>}
            <button onClick={handleClickLogout} style={{ marginLeft: "10px" }}>
                logout
            </button>

            {stateMessage && <p>{stateMessage}</p>}

            {user && (
                <div style={{ marginTop: "10px" }}>
                    <p><b>Username:</b> {user.username}</p>

                    {/* show everything (useful while developing) */}
                    <p><b>Raw:</b> {JSON.stringify(user)}</p>
                </div>
            )}
        </div>
    );
};

export default ProfileForm;

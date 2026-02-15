import React, {useEffect, useState} from "react";
import { useNavigate } from "react-router-dom";

/**
 * Displays the user profile and provides account-level actions (logout, account deletion).
 *
 * <p>
 * Features:
 * <ul>
 *   <li>Displays the current username if a user is present</li>
 *   <li>Logs out the user by calling the backend logout endpoint and navigating to {@code /login}</li>
 *   <li>Allows account deletion with a confirmation UI and password input, then navigates to {@code /register}</li>
 * </ul>
 * </p>
 *
 * @component
 * @param {Object} props
 * Component props.
 *
 * @param {Object|null|undefined} props.user
 * The authenticated user entity passed from the parent component (may be {@code null}).
 *
 * @param {number|string} [props.user.id]
 * User identifier.
 *
 * @param {string} [props.user.name]
 * Username displayed in the profile UI.
 *
 * @returns {JSX.Element}
 * The rendered profile view including action buttons and status messages.
 */
const ProfileUI = ({user: propUser}) => {
    const [user, setUser] = useState(propUser);

    const [stateMessage, setStateMessage] = useState("");
    const [deletePassword, setDeletePassword] = useState("");
    const [deleteStateMessage, setDeleteStateMessage] = useState("");

    const navigate = useNavigate();

    const [confirmData, setConfirmData] = useState({ username: "", password: "" });
    const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);


    useEffect(() => {
        setUser(propUser);
    }, [propUser]);

    const logout = async () => {
        const res = await fetch(`${process.env.REACT_APP_BACKEND_URL}/api/user/logout`, {
            method: "POST",
            credentials: "include",
            headers: { "Content-Type": "application/json" },
        });

        const text = await res.text();
        if (!res.ok) throw new Error(text || res.statusText);
        return text;
    };


    const handleClickLogout = async (event) => {
        event.preventDefault();
        setStateMessage(null);

        try {
            const msg = await logout();
            setUser(null);
            setStateMessage(msg || "Logged out successfully!");
            navigate("/login");
        } catch (error) {
            setStateMessage(error.message || "Logout failed.");
        }
    };

    const deleteUser = async (event) => {
        const res = await fetch(`${process.env.REACT_APP_BACKEND_URL}/api/user`, {
            method: "DELETE",
            credentials: "include",
            headers: {"Content-Type": "application/json" },
            body: JSON.stringify({username: user.name, password: deletePassword}),
        });

        const text = await res.text();
        if (!res.ok) throw new Error(text || res.statusText);
        console.log("DELETE /api/user status:", res.status);
        return text;
    }

    const handleClickDelete = async (event) => {
        event.preventDefault();
        setDeleteStateMessage(null);
        console.log(confirmData)

        if (!confirmData.username || !confirmData.password) {
            setDeleteStateMessage("Wrong password.");
            return;
        }

        try {
            const msg = await deleteUser(confirmData);

            setDeleteStateMessage(msg || "Account deleted successfully!");
            navigate("/register");
        } catch (error) {
            setDeleteStateMessage("Error: " + error.message);
        }
    }

    useEffect(() => {
        if (user) setConfirmData({ username: user.name, password: deletePassword });
    }, [user, deletePassword]);


    return (
        <div>
            {user ? (
                <p>
                    Username: <b>{user.name}</b>
                </p>
            ) : (
                <p>Not logged in</p>
            )}

            <button className="button-19-small" onClick={handleClickLogout} style={{color: "grey" }}>
                logout
            </button>

            {/* TODO: Refactor "Account Delete" to seperate Component/File */}
            <button
                onClick={() => setShowDeleteConfirm(!showDeleteConfirm)}
                className="button-19-small button-delete account"
            >
                {showDeleteConfirm ? "Cancel" : "Delete Account"}
            </button>

            {showDeleteConfirm && (
                <div style={{ marginTop: "20px", padding: "10px", border: "1px solid red" }}>
                    <h4>Confirm Delete Account</h4>
                    <label>Username: <b>{user.name}</b></label>
                    <br/>
                    <input
                        type="password"
                        placeholder="Password"
                        onChange={(e) => setDeletePassword(e.target.value)}

                    /><br/>
                    <button onClick={handleClickDelete} style={{ backgroundColor: "red", color: "white" }}>
                        Delete Account
                    </button>
                    <p>{deleteStateMessage}</p>
                </div>
            )}

            {stateMessage && <p>{stateMessage}</p>}
        </div>
    );
};

export default ProfileUI;

import React, {useEffect, useState} from "react";
import { useNavigate } from "react-router-dom";

const REWARDS = [
    { id: "r1", title: "Rabbit 1", unlockAt: 3, img: "/rewards/rabbit_1.jpg" },
    { id: "r2", title: "Rabbit 2", unlockAt: 6, img: "/rewards/rabbit_2.png" },
    { id: "r3", title: "Rabbit 3", unlockAt: 10, img: "/rewards/rabbit_3.png" },
];

function RewardStrip({ totalDone }) {
    return (
        <div style={{ marginTop: 10 }}>
            <div style={{ marginBottom: 6 }}>
                Checked habits count: <b>{totalDone}</b>
            </div>

            <div
                style={{
                    display: "flex",
                    gap: 12,
                    overflowX: "auto",
                    padding: "8px 4px",
                    border: "1px solid #ddd",
                    borderRadius: 12,
                }}
            >
                {REWARDS.map((r) => {
                    const unlocked = totalDone >= r.unlockAt;
                    return (
                        <div
                            key={r.id}
                            style={{
                                minWidth: 110,
                                flex: "0 0 auto",
                                textAlign: "center",
                                opacity: unlocked ? 1 : 0.35,
                            }}
                            title={unlocked ? "Unlocked" : `Unlock at ${r.unlockAt}`}
                        >
                            <img
                                src={r.img}
                                alt={r.title}
                                style={{
                                    width: 90,
                                    height: 90,
                                    objectFit: "contain",
                                    filter: unlocked ? "none" : "grayscale(1)",
                                }}
                            />
                            <div style={{ fontSize: 12 }}>
                                <b>{r.title}</b>
                                <div>{unlocked ? "Unlocked" : `At ${r.unlockAt}`}</div>
                            </div>
                        </div>
                    );
                })}
            </div>
        </div>
    );
}

const ProfileUI = () => {
    const [stateMessage, setStateMessage] = useState("");
    const [user, setUser] = useState(null);
    const [deletePassword, setDeletePassword] = useState("");
    const [deleteStateMessage, setDeleteStateMessage] = useState("");
    const [totalDone, setTotalDone] = useState(0);

    const navigate = useNavigate();

    const [confirmData, setConfirmData] = useState({ username: "", password: "" });
    const [showDeleteConfirm, setShowDeleteConfirm] = useState(false);

    const getUser = async () => {
        const res = await fetch("http://localhost:8080/api/user", {
            method: "GET",
            credentials: "include",
            headers: { "Content-Type": "application/json" },
        });

        if (!res.ok) throw new Error(await res.text());
        console.log("GET /api/user status:", res.status);
        return await res.json();
    };
    useEffect(() => {
        getUser()
            .then((u) => {
                console.log("user object:", u);
                setUser(u);
            })
            .catch((e) => {
                console.log("getUser failed:", e);
                setUser(null);
            });
    }, []);


    const getTotalDoneCount = async () => {
        const res = await fetch("http://localhost:8080/api/tracker/done/count", {
            method: "GET",
            credentials: "include",
        });

        const text = await res.text();
        if (!res.ok) throw new Error(text || res.statusText);

        return Number(text);
    };

    const logout = async () => {
        const res = await fetch("http://localhost:8080/api/user/logout", {
            method: "POST",
            credentials: "include",
            headers: { "Content-Type": "application/json" },
        });

        const text = await res.text();
        if (!res.ok) throw new Error(text || res.statusText);
        return text;
    };

    useEffect(() => {
        (async () => {
            try {
                const u = await getUser();
                setUser(u);

                const count = await getTotalDoneCount();
                setTotalDone(Number.isFinite(count) ? count : 0);
            } catch {
                setUser(null);
                setTotalDone(0);
            }
        })();
    }, []);

    const handleClickLogout = async (event) => {
        event.preventDefault();
        setStateMessage(null);

        try {
            const msg = await logout();
            setUser(null);
            setTotalDone(0);
            setStateMessage(msg || "Logged out successfully!");
            navigate("/login");
        } catch (error) {
            setStateMessage(error.message || "Logout failed.");
        }
    };

    const deleteUser = async (event) => {
        const res = await fetch("http://localhost:8080/api/user/delete", {
            method: "DELETE",
            credentials: "include",
            headers: {"Content-Type": "application/json" },
            body: JSON.stringify({username: user.name, password: deletePassword}),
        });

        const text = await res.text();
        if (!res.ok) throw new Error(text || res.statusText);
        console.log("DELETE /api/user/delete status:", res.status);
        return text ? JSON.parse(text) : null;
    }

    const handleClickDelete = async (event) => {
        event.preventDefault();
        setDeleteStateMessage(null);

        if (!confirmData.username || !confirmData.password) {
            setDeleteStateMessage("Please enter your password to delete your account.");
            return;
        }

        try {
            const msg = await deleteUser(confirmData);
            setUser(null);
            setDeleteStateMessage(msg || "Account deleted successfully!");
            navigate("/register");
        } catch (error) {
            setDeleteStateMessage("Error: " + error.message);
        }
    }

    return (
        <div>
            <h2>User Profile</h2>

            {user ? (
                <p>
                    Logged in as: <b>{user.name}</b>
                </p>
            ) : (
                <p>Not logged in</p>
            )}

            <button onClick={handleClickLogout} style={{ marginLeft: "10px" }}>
                logout
            </button>
            <button
                onClick={() => setShowDeleteConfirm(!showDeleteConfirm)}
                style={{ marginLeft: "10px", color: "red" }}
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
                        onChange={(e) => {
                            setDeletePassword(e.target.value)
                            setConfirmData({...confirmData, password: deletePassword})
                        }}
                    /><br/>
                    <button onClick={handleClickDelete} style={{ backgroundColor: "red", color: "white" }}>
                        Delete Account
                    </button>
                    <p>{deleteStateMessage}</p>
                </div>
            )}

            {stateMessage && <p>{stateMessage}</p>}

            {user && (
                <div style={{ marginTop: "10px" }}>
                    <p>
                        <b>Username:</b> {user.name}
                    </p>
                </div>
            )}

            <h3>Your Habit Rabbits</h3>
            <RewardStrip totalDone={totalDone} />
        </div>
    );
};

export default ProfileUI;

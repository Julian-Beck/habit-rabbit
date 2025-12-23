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
        (async () => {
            try {
                const u = await getUser();
                setUser(u);

                const c = await getCompletedCount();
                setCompletedCount(c);
            } catch {
                setUser(null);
                setCompletedCount(0);
            }
        })();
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

    const [completedCount, setCompletedCount] = useState(0);

    const getCompletedCount = async () => {
        const res = await fetch("http://localhost:8080/api/habit/stats", {
            method: "GET",
            credentials: "include",
        });
        if (!res.ok) throw new Error(await res.text());
        return await res.json(); // integer
    };

    const REWARDS = [
        { id: "r1", title: "Rabbit 1", unlockAt: 3, img: "./public/rewards/rabbit_1.jpg" },
        { id: "r2", title: "Rabbit 2", unlockAt: 6, img: "./public/rewards/rabbit_2.png" },
        { id: "r3", title: "Rabbit 3", unlockAt: 10, img: "./public/rewards/rabbit_3.png" },
    ];

    function RewardStrip({ completedCount}) {
        return (
            <div style={{ marginTop: 10 }}>
                <div style={{ marginBottom: 6 }}>
                    Completed habits: <b>{completedCount}</b>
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
                        const unlocked = completedCount >= r.unlockAt;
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
            <h3>Your Habit Rabbits</h3>
            <RewardStrip completedCount={completedCount} />
        </div>
    );
};

export default ProfileForm;

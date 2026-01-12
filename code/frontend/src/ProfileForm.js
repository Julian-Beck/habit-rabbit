import React, { useEffect, useState } from "react";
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

const ProfileForm = () => {
    const [stateMessage, setStateMessage] = useState("");
    const [user, setUser] = useState(null);
    const [totalDone, setTotalDone] = useState(0);

    const navigate = useNavigate();

    const getUser = async () => {
        const res = await fetch("http://localhost:8080/api/user", {
            method: "GET",
            credentials: "include",
            headers: { "Content-Type": "application/json" },
        });

        if (!res.ok) throw new Error(await res.text());
        return await res.json();
    };

    const getTotalDoneCount = async () => {
        const res = await fetch("http://localhost:8080/api/tracker/done/count", {
            method: "GET",
            credentials: "include",
        });

        const text = await res.text();
        if (!res.ok) throw new Error(text || res.statusText);

        // backend returns a number, text will be like "5"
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

    return (
        <div>
            <h2>User Profile</h2>

            {user ? (
                <p>
                    Logged in as: <b>{user.username}</b>
                </p>
            ) : (
                <p>Not logged in</p>
            )}

            <button onClick={handleClickLogout} style={{ marginLeft: "10px" }}>
                logout
            </button>

            {stateMessage && <p>{stateMessage}</p>}

            {user && (
                <div style={{ marginTop: "10px" }}>
                    <p>
                        <b>Username:</b> {user.username}
                    </p>
                </div>
            )}

            <h3>Your Habit Rabbits</h3>
            <RewardStrip totalDone={totalDone} />
        </div>
    );
};

export default ProfileForm;

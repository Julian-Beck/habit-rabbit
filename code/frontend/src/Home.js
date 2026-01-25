import React, { useEffect, useState } from "react";
import ProfileUI from "./ProfileUI";
import HabitList from "./components/habits/HabitList";
import Navbar from "./UIs/Navbar";
import RewardStrip from "./UIs/RewardStrip";
import StreakUI from "./UIs/StreakUI";
import CurrentRabbit from "./UIs/CurrentRabbit";
import ProgressBar from "./UIs/ProgressBar";
import { useNavigate } from "react-router-dom";

function Home() {
    const navigate = useNavigate();
    const [user, setUser] = useState(undefined);
    const [error, setError] = useState("");

    useEffect(() => {
        (async () => {
            setError("");
            try {
                const res = await fetch("/api/user", {
                    method: "GET",
                    credentials: "include",
                });

                console.log("GET /api/user status:", res.status);

                if (!res.ok) {
                    // z.B. 401 => nicht eingeloggt
                    setUser(null);
                    return;
                }

                const data = await res.json();
                setUser(data);
            } catch (e) {
                console.error("GET /api/user failed:", e);
                setUser(null);
                setError("Backend nicht erreichbar oder Request fehlgeschlagen.");
            }
        })();
    }, []);

    //Loading
    if (user === undefined) {
        return <div>Loading...</div>;
    }

    //Not logged in
    if (user === null) {
        return (
            <div style={{ padding: 16 }}>
                <h2>Not logged in</h2>
                {error && <p style={{ color: "red" }}>{error}</p>}
                <button onClick={() => navigate("/login")}>Go to Login</button>
            </div>
        );
    }

    //Logged in
    return (
        <div>
            <h1>Homepage</h1>

            <Navbar components={[ProfileUI, HabitList]} />

            <h3>Your Habit Rabbits</h3>

            <StreakUI streak={user.loginStreak} />

            <RewardStrip />

            <h3>Your current Level</h3>
            <ProgressBar />
            <CurrentRabbit />
        </div>
    );
}

export default Home;

import React, { useEffect, useState } from "react";
import Navbar from "../components/helper/Navbar";
import RewardStrip from "../components/progress/RewardStrip";
import StreakUI from "../components/progress/Streak";
import CurrentRabbit from "../components/progress/CurrentRabbit";
import ProgressBar from "../components/progress/ProgressBar";
import { useNavigate } from "react-router-dom";
import {getTotalDoneCount} from "../services/RabbitLevelService";

function Home() {
    const navigate = useNavigate();
    const [user, setUser] = useState(undefined);
    const [totalDone, setTotalDone] = useState(undefined);
    const [error, setError] = useState("");

    // AI generated: memory leak fixed with AbortControllor
    useEffect(() => {
        const ac = new AbortController();
        (async () => {
            setError("");
            try {
                const res = await fetch("/api/user", {
                    method: "GET",
                    credentials: "include",
                    signal: ac.signal,
                });

                console.log("GET /api/user status:", res.status);

                if (!res.ok) {
                    if (!ac.signal.aborted) setUser(null);
                    return;
                }

                const data = await res.json();
                if (!ac.signal.aborted) setUser(data);
            } catch (e) {
                if (ac.signal.aborted) return;
                console.error("GET /api/user failed:", e);
                setUser(null);
                setError("Backend nicht erreichbar oder Request fehlgeschlagen.");
            }
        })();
        (async () => {
            try {
                const count = await getTotalDoneCount();
                setTotalDone(Number.isFinite(count) ? count : 0);
            } catch {
                setTotalDone(0);
            }
        })();

        return () => ac.abort();
    }, [user, totalDone]);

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

            <Navbar user={user} />

            <h3>Your Habit Rabbits</h3>

            <StreakUI loginstreak={user.loginStreak} />

            <RewardStrip totalDone={totalDone}/>

            <h3>Your current Level</h3>
            <ProgressBar totalDone={totalDone}/>
            <CurrentRabbit totalDone={totalDone}/>
        </div>
    );
}

export default Home;

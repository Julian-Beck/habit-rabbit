import React, { useEffect, useState } from "react";
import Navbar from "../components/helper/Navbar";
import RewardStrip from "../components/progress/RewardStrip";
import StreakUI from "../components/progress/Streak";
import CurrentRabbit from "../components/progress/CurrentRabbit";
import ProgressBar from "../components/progress/ProgressBar";
import { useNavigate } from "react-router-dom";
import {getTotalDoneCount} from "../services/RabbitLevelService";
import "../styles/home.css"
/**
 * The Home/Dashboard component of the HabitRabbit application.
 * * This component acts as the central data orchestrator for authenticated users.
 * It performs several critical tasks:
 * 1. Session Validation: Checks if a user is logged in via the backend API.
 * 2. Data Fetching: Retrieves the user's profile, habits, and total habit completion count.
 * 3. State Management: Distributes fetched data to sub-components like Navbar, Progress bars, and Reward strips.
 * 4. Guarding: Redirects or shows an "Unauthorized" view if no valid session is found.
 * * @component
 * @returns {JSX.Element} The rendered dashboard layout or a loading/unauthorized state.
 */
function Home() {
    const navigate = useNavigate();
    const [user, setUser] = useState(undefined);
    const [totalDone, setTotalDone] = useState(undefined);
    const [error, setError] = useState("");

        const fetchAllData = async (signal) => {
            try {
                const base = process.env.REACT_APP_BACKEND_URL || "";
                const res = await fetch(`${base}/api/user`, {
                    method: "GET",
                    credentials: "include",
                    signal: signal,
                });

                if (res.ok) {
                    const data = await res.json();
                    setUser(data);
                } else if (res.status === 401 || res.status === 403) {
                    setUser(null);
                }

                const count = await getTotalDoneCount();
                setTotalDone(Number.isFinite(count) ? count : 0);
            } catch (e) {
                if (e.name !== 'AbortError') setUser(null);
            }
        };

        useEffect(() => {
            const ac = new AbortController();
            fetchAllData(ac.signal);
            return () => ac.abort();
        }, []);

        if (user === undefined) return <div>Loading...</div>;


    if (user === null) {
        return (
            <div style={{ padding: 16 }}>
                <h2>Not logged in</h2>
                {error && <p style={{ color: "red" }}>{error}</p>}
                <button onClick={() => navigate("/login")}>Go to Login</button>
            </div>
        );
    }

    return (
        <div className="dashboard-container">
            <h1>HabitRabbit</h1>

            <div className="main-content-layout">
                <div className="left-column">
                    <Navbar user={user} onDataChanged={() => fetchAllData()} />
                    <h3>Your Habit Rabbits</h3>
                    <RewardStrip totalDone={totalDone}/>

                    <h3>Your current Level</h3>
                    <ProgressBar totalDone={totalDone}/>
                </div>

                <div className="right-column">
                    <CurrentRabbit totalDone={totalDone}/>
                    <StreakUI loginstreak={user.loginStreak} />
                </div>
            </div>
        </div>
    );
}

export default Home;

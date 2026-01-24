import React, { useEffect, useState } from "react";
import ProfileUI from "./ProfileUI";
import HabitList from "./components/habits/HabitList";
import Navbar from "./UIs/Navbar";
import RewardStrip from "./UIs/RewardStrip"
import StreakUI from "./UIs/StreakUI";
import CurrentRabbit from "./UIs/CurrentRabbit";
import ProgressBar from "./UIs/ProgressBar";

function Home() {
    // user api aufruf
    const [user, setUser] = useState(null);


    //  user beim app-Start laden
    useEffect(() => {
        fetch("/api/user", {
            method: "GET",
            credentials: "include"
        })
            .then(async res => {
                console.log("GET /api/user status:", res.status);

                if (!res.ok) throw new Error("Not logged in");
                return res.json();
            })
            .then(data => {
                setUser(data);
            })
            .catch((e) => {
                console.error("GET /api/user failed:", e);
                setUser(null);
            });
    }, []);


    if (!user) {
        return <div>Loading...</div>;
    }

    return (
        <div>
            <h1>Homepage</h1>

            <Navbar components={[ProfileUI, HabitList]} />

            <h3>Your Habit Rabbits</h3>

            {/* hier ist der "streak" */}
            <StreakUI streak= {user.loginStreak} />

            <RewardStrip />

            <h3>Your current Level</h3>
            <ProgressBar />
            <CurrentRabbit />
        </div>
    );
}

export default Home;
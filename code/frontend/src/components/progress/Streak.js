import React, { useState, useEffect } from "react";
import "../../styles/login.css";

const StreakUI = ({ loginstreak: streak }) => {

    const [currentStreak, setCurrentStreak] = useState(streak);

    // falls sich der Streak von außen ändert (API Call)
    useEffect(() => {
        setCurrentStreak(streak);
    }, [streak]);

    return (
        <div className="streak-container">
            🔥 {currentStreak} {currentStreak === 1 ? "Tag" : "Tage"} in Folge
        </div>
    );
};

export default StreakUI;

import React, { useState, useEffect } from "react";
import "../../styles/login.css";
/**
 * A simple UI component that displays the user's daily login streak.
 * * It visualizes how many consecutive days the user has opened the application
 * using a "fire" emoji and dynamic pluralization for the day counter.
 * * @component
 * @param {Object} props - Component properties.
 * @param {number} props.loginstreak - The current streak count passed from the parent/backend.
 * @returns {JSX.Element} A container displaying the streak count and the "fire" icon.
 */
const StreakUI = ({ loginstreak: streak }) => {

    const [currentStreak, setCurrentStreak] = useState(streak);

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

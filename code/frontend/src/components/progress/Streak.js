import React, { useState, useEffect } from "react";
import "../../styles/login.css";

/**
 * Displays the user's current daily login streak.
 *
 * <p>
 * The component visualizes the number of consecutive days the user
 * has opened the application. It automatically updates when the
 * {@code loginstreak} prop changes and handles singular/plural formatting.
 * </p>
 *
 * @component
 * @param {Object} props
 * Component props.
 *
 * @param {number} props.loginstreak
 * Current number of consecutive login days (provided by the backend).
 *
 * @returns {JSX.Element}
 * A styled container showing the streak count with a flame indicator.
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

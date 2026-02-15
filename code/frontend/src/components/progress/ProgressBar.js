import React, {useEffect, useState} from "react";
import { useRabbitProgress } from "../../services/RabbitLevelService";
/**
 * A progress bar component that visualizes the user's journey to the next rabbit unlock.
 * * This component leverages the `useRabbitProgress` custom hook to calculate
 * the current level, percentage of progress, and the next milestone.
 * * @component
 * @param {Object} props - Component properties.
 * @param {number} props.totalDone - The total number of habits completed by the user.
 * @returns {JSX.Element} A UI section containing level info, a progress bar, and unlock requirements.
 */
function ProgressBar({totalDone: done}) {
    const { level, progressToNext, nextUnlockAt, error } = useRabbitProgress(done);

    const [lastLevel, setLastLevel] = useState(level);

    useEffect(() => {
        if (level > lastLevel && lastLevel !== undefined) {
            alert(`🎉 Congratulations! You have reached Level ${level}! 🐰`);
        }
        setLastLevel(level);
    }, [level, lastLevel]);

    return (
        <div>
            <div>
                Level: <b>{level}</b>
            </div>

            <progress value={progressToNext} max={100} style={{ width: "100%" }} />

            <div style={{ fontSize: 12, marginTop: 6 }}>
                Next rabbit at: <b>{nextUnlockAt}</b>
            </div>

            {error && <div style={{ color: "red" }}>{error}</div>}
        </div>
    );
}

export default ProgressBar;

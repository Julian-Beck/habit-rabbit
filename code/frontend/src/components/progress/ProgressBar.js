import React, {useEffect, useState} from "react";
import { useRabbitProgress } from "../../services/RabbitLevelService";

/**
 * Displays a visual progress indicator for the user's rabbit reward level.
 *
 * <p>
 * This component uses the {@link useRabbitProgress} custom hook to compute:
 * </p>
 * <ul>
 *   <li>The current level based on completed habits</li>
 *   <li>The percentage progress (0–100) toward the next level</li>
 *   <li>The required check-in count for the next unlock milestone</li>
 *   <li>An optional error state</li>
 * </ul>
 *
 * <p>
 * If the level increases compared to the previous render,
 * a congratulatory alert is shown to notify the user of the level-up.
 * </p>
 *
 * @component
 * @param {Object} props Component properties.
 * @param {number} props.totalDone
 * Total number of completed habit entries used to calculate level progress.
 *
 * @returns {JSX.Element}
 * A section containing the current level, a progress bar, and the next unlock target.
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

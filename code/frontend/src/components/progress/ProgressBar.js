import React, { useEffect } from "react";
import { useRabbitProgress } from "../../services/RabbitLevelService";

function ProgressBar({totalDone: done}) {
    const { count, level, progressToNext, nextUnlockAt, error } = useRabbitProgress(done);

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

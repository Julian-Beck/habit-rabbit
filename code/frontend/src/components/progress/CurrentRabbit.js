import React, { useEffect, useState } from "react";
import { REWARDS, getRabbitLevelFromCount } from "../../services/RabbitLevelService";

function CurrentRabbit({totalDone: done}) {
    const [totalDone, setTotalDone] = useState(done);
    const [level, setLevel] = useState(0);
    const [error, setError] = useState("");

    useEffect(() => {
        setTotalDone(done);
    }, [done]);

    // level 0 = noch nichts freigeschaltet
    if (error) return <p style={{ color: "red" }}>{error}</p>;

    if (level === 0) {
        const first = REWARDS[0];
        return (
            <div>
                <h3>Current Rabbit</h3>
                <p>No rabbit unlocked yet. First rabbit at <b>{first.unlockAt}</b> check-ins.</p>
                <p>Total check-ins: <b>{totalDone}</b></p>
            </div>
        );
    }

    // level 1 => REWARDS[0], level 2 => REWARDS[1], ...
    const currentReward = REWARDS[level - 1];

    return (
        <div>
            <h3>Current Rabbit</h3>

            <div>
                <img
                    src={currentReward.img}
                    alt={currentReward.title}
                    style={{ width: 120, height: 120, borderRadius: 12, border: "1px solid #ddd" }}
                />
                <div>
                    <div>
                        <b>{currentReward.title}</b>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default CurrentRabbit;

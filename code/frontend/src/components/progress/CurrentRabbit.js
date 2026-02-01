import React, { useEffect, useState } from "react";
import { REWARDS, getRabbitLevelFromCount } from "../../services/RabbitLevelService";

function CurrentRabbit({totalDone: done}) {
    const [totalDone, setTotalDone] = useState(done);
    const level = getRabbitLevelFromCount(totalDone);

    useEffect(() => {
        setTotalDone(done);
    }, [done]);

    if (level === 0) {
        const first = REWARDS[0];
        return (
            <div>
                <h3>Current Rabbit</h3>
                <p>No rabbit unlocked yet. First rabbit at <b>{first.unlockAt}</b> check-ins.</p>
            </div>
        );
    }
    const currentReward = REWARDS[level - 1];

    return (
        <div>
            <h3>Current Rabbit</h3>

            <div>
                <img
                    src={currentReward.img}
                    alt={currentReward.title}
                    style={{ width: 400, height: 500, borderRadius: 20, border: "1px solid #ddd", marginBottom: 20, }}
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

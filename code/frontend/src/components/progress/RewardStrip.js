import React, {useEffect, useState} from "react";
import {getTotalDoneCount, REWARDS} from "../../services/RabbitLevelService";
import "../../styles/rewardStrip.css";

function RewardStrip({totalDone: done}) {
    const [totalDone, setTotalDone] = useState(done);

    useEffect(() => {
            setTotalDone(done)
        }, [done]);

    return (
        <div className="reward-strip-container">
            <div className="reward-strip-heading">
                Checked habits count: <b>{totalDone}</b>
            </div>

            <div className="reward-strip-content">
                {REWARDS.map((r) => {
                    const unlocked = totalDone >= r.unlockAt;
                    return (
                        <div className="reward-strip-text"
                        style={{opacity: unlocked ? 1 : 0.35}}
                            key={r.id}
                            title={unlocked ? "Unlocked" : `Unlock at ${r.unlockAt}`}
                        >
                            <div className="reward-strip-img-background">
                            <img className="reward-strip-img"
                                src={r.img}
                                alt={r.title}
                                 style={{filter: unlocked ? "none" : "grayscale(1)"}}
                            />
                            </div>
                            <div style={{ fontSize: 12 }}>
                                <b>{r.title}</b>
                                <div>{unlocked ? "Unlocked" : `At ${r.unlockAt}`}</div>
                            </div>
                        </div>
                    );
                })}
            </div>
        </div>
    );
}

export default RewardStrip;
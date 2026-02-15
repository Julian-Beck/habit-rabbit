import React, {useEffect, useState} from "react";
import {getTotalDoneCount, REWARDS} from "../../services/RabbitLevelService";
import "../../styles/rewardStrip.css";

/**
 * Renders a horizontal reward strip showing all rabbit rewards and the user's unlock progress.
 *
 * <p>
 * Rewards are sourced from {@link REWARDS}. Each item is displayed as:
 * </p>
 * <ul>
 *   <li><b>Unlocked</b> if {@code totalDone >= reward.unlockAt} (full opacity, normal colors)</li>
 *   <li><b>Locked</b> otherwise (reduced opacity, grayscale image) with its unlock requirement</li>
 * </ul>
 *
 * @component
 * @param {Object} props
 * Component props.
 *
 * @param {number} props.totalDone
 * Total number of completed habit entries (check-ins) used to determine which rewards are unlocked.
 *
 * @returns {JSX.Element}
 * The rendered reward overview strip.
 */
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
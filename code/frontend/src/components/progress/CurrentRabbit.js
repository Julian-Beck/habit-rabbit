import React, { useEffect, useState } from "react";
import { REWARDS, getRabbitLevelFromCount } from "../../services/RabbitLevelService";

/**
 * Displays the user's current "Rabbit" reward based on total completed check-ins.
 *
 * <p>
 * The component derives a reward level via {@link getRabbitLevelFromCount} using {@code totalDone}.
 * If the computed level is {@code 0}, no reward is unlocked yet and the UI shows the first unlock
 * requirement from {@link REWARDS}.
 * Otherwise, it displays the corresponding rabbit image and title for the current level.
 * </p>
 *
 * @component
 * @param {Object} props
 * Component props.
 *
 * @param {number} props.totalDone
 * Total number of completed habit entries (check-ins) for the user.
 *
 * @returns {JSX.Element}
 * The rendered current reward view (or a "not unlocked yet" message).
 */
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

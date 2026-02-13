import React, { useEffect, useState } from "react";
import { REWARDS, getRabbitLevelFromCount } from "../../services/RabbitLevelService";
/**
 * Component that displays the user's current "Rabbit" reward based on their progress.
 * * It uses the total count of completed habit entries to determine the user's level
 * and displays the corresponding rabbit image and title. If no habits have been
 * completed yet, it shows a message indicating the requirement for the first unlock.
 * * @component
 * @param {Object} props - Component properties.
 * @param {number} props.totalDone - The total number of completed habits (check-ins) for the user.
 * @returns {JSX.Element} The rendered CurrentRabbit component.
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

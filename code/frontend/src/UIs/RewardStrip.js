import React, {useEffect, useState} from "react";
import {getTotalDoneCount, REWARDS} from "../Services/RabbitLevelService";

function RewardStrip() {
    const [totalDone, setTotalDone] = useState(0);

    useEffect(() => {
            (async () => {
                try {
                    const count = await getTotalDoneCount();
                    setTotalDone(Number.isFinite(count) ? count : 0);
                } catch {
                    setTotalDone(0);
                }
            })();
        }, []);

    return (
        <div style={{ marginTop: 10 }}>
            <div style={{ marginBottom: 6 }}>
                Checked habits count: <b>{totalDone}</b>
            </div>

            <div
                style={{
                    display: "flex",
                    gap: 12,
                    overflowX: "auto",
                    padding: "8px 4px",
                    border: "1px solid #ddd",
                    borderRadius: 12,
                }}
            >
                {REWARDS.map((r) => {
                    const unlocked = totalDone >= r.unlockAt;
                    return (
                        <div
                            key={r.id}
                            style={{
                                minWidth: 110,
                                flex: "0 0 auto",
                                textAlign: "center",
                                opacity: unlocked ? 1 : 0.35,
                            }}
                            title={unlocked ? "Unlocked" : `Unlock at ${r.unlockAt}`}
                        >
                            <img
                                src={r.img}
                                alt={r.title}
                                style={{
                                    width: 90,
                                    height: 90,
                                    objectFit: "contain",
                                    filter: unlocked ? "none" : "grayscale(1)",
                                }}
                            />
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
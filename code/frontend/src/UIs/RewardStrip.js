import React, {useEffect, useState} from "react";

const REWARDS = [
    { id: "r1", title: "Rabbit 1", unlockAt: 3, img: "/rewards/rabbit_1.jpg" },
    { id: "r2", title: "Rabbit 2", unlockAt: 6, img: "/rewards/rabbit_2.png" },
    { id: "r3", title: "Rabbit 3", unlockAt: 10, img: "/rewards/rabbit_3.png" },
];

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


    const getTotalDoneCount = async () => {
        const res = await fetch("http://localhost:8080/api/tracker/done/count", {
            method: "GET",
            credentials: "include",
        });

        const text = await res.text();
        if (!res.ok) throw new Error(text || res.statusText);

        return Number(text);
    };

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
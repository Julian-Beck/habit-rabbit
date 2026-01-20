import {useEffect, useState} from "react";

export const REWARDS = [
    { id: "r1", title: "Rabbit 1", unlockAt: 3, img: "/rewards/rabbit_1.jpg" },
    { id: "r2", title: "Rabbit 2", unlockAt: 6, img: "/rewards/rabbit_2.png" },
    { id: "r3", title: "Rabbit 3", unlockAt: 10, img: "/rewards/rabbit_3.png" },
];

export async function getTotalDoneCount() {
    const res = await fetch("http://localhost:8080/api/tracker/done/count", {
        method: "GET",
        credentials: "include",
    });

    const text = await res.text();
    if (!res.ok) throw new Error(text || res.statusText);

    return Number(text);
}

// Level anhand unlockAt
export function getRabbitLevelFromCount(count) {
    if (!Number.isFinite(count) || count <= 0) return 0;

    let level = 0;
    for (const r of REWARDS) {
        if (count >= r.unlockAt) level++;
    }
    return level; // 0..REWARDS.length
}

export function useRabbitProgress() {
    const [count, setCount] = useState(0);
    const [level, setLevel] = useState(0);
    const [error, setError] = useState("");

    useEffect(() => {
        (async () => {
            try {
                setError("");
                const c = await getTotalDoneCount();
                setCount(c);
                setLevel(getRabbitLevelFromCount(c));
            } catch (e) {
                setCount(0);
                setLevel(0);
                setError(e.message || "Could not load progress");
            }
        })();
    }, []);

    // Progress bis zum nächsten Reward
    const nextUnlockAt = REWARDS[level]?.unlockAt ?? (REWARDS[REWARDS.length - 1]?.unlockAt ?? 1);
    const prevUnlockAt = level === 0 ? 0 : REWARDS[level - 1].unlockAt;

    const progressToNext = nextUnlockAt === prevUnlockAt
        ? 100
        : Math.min(
            100,
            Math.max(0, ((count - prevUnlockAt) / (nextUnlockAt - prevUnlockAt)) * 100)
        );

    return { count, level, progressToNext, nextUnlockAt, error };
}
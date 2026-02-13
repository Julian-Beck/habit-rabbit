import {useEffect, useState} from "react";
/**
 * Configuration array for the gamification system.
 * Defines milestones, titles, and image paths for the rabbit rewards.
 * @type {Array<{id: string, title: string, unlockAt: number, img: string}>}
 */
export const REWARDS = [
    { id: "r1", title: "Rabbit 1", unlockAt: 3, img: "/rewards/rabbit_1.jpg" },
    { id: "r2", title: "Rabbit 2", unlockAt: 6, img: "/rewards/rabbit_2.png" },
    { id: "r3", title: "Rabbit 3", unlockAt: 10, img: "/rewards/rabbit_3.png" },
];

/**
 * Fetches the total number of completed habits (check-ins) across all time for the current user.
 * * @async
 * @throws {Error} If the server response is not OK.
 * @returns {Promise<number>} The total count of completed habit entries.
 */
export async function getTotalDoneCount() {
    const res = await fetch(`${process.env.REACT_APP_BACKEND_URL}/api/tracker/done/count`, {
        method: "GET",
        credentials: "include",
    });

    const text = await res.text();
    if (!res.ok) throw new Error(text || res.statusText);

    return Number(text);
}

/**
 * Calculates the current rabbit level based on the provided check-in count.
 * Matches the count against the 'unlockAt' milestones in the REWARDS array.
 * * @param {number} count - The current total number of completions.
 * @returns {number} The current level (0 to total number of rewards).
 */
export function getRabbitLevelFromCount(count) {
    if (!Number.isFinite(count) || count <= 0) return 0;

    let level = 0;
    for (const r of REWARDS) {
        if (count >= r.unlockAt) level++;
    }
    return level; // 0..REWARDS.length
}

/**
 * A Custom Hook that provides comprehensive progress data for the UI.
 * * This hook calculates:
 * - Current count and level.
 * - Percentage progress to the next milestone.
 * - The value of the next unlock milestone.
 * * @param {number} done - The total done count passed from a parent component or state.
 * @returns {Object} Progress data including count, level, progressToNext (%), nextUnlockAt, and error.
 */
export function useRabbitProgress(done) {
    const [count, setCount] = useState(done);
    const [level, setLevel] = useState(0);
    const [error, setError] = useState("");

    useEffect(() => {
        try {
            setError("");
            setCount(done)
            setLevel(getRabbitLevelFromCount(count));
        } catch (e) {
            setCount(0);
            setLevel(0);
            setError(e.message || "Could not load progress");
        }
    
    }, [done]);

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
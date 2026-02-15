import {useEffect, useState} from "react";
/**
 * Static configuration for the HabitRabbit reward system.
 *
 * <p>
 * Each entry represents a rabbit milestone that becomes unlocked
 * once the user reaches the defined {@code unlockAt} check-in count.
 * </p>
 *
 * <ul>
 *   <li>{@code id} – Unique identifier of the reward.</li>
 *   <li>{@code title} – Display title of the rabbit.</li>
 *   <li>{@code unlockAt} – Required total habit completions to unlock.</li>
 *   <li>{@code img} – Relative path to the reward image asset.</li>
 * </ul>
 *
 * <p>
 * The order of this array defines the logical progression of levels.
 * </p>
 *
 * @type {Array<{id: string, title: string, unlockAt: number, img: string}>}
 */
export const REWARDS = [
    { id: "r1", title: "Rabbit 1", unlockAt: 3, img: "/rewards/rabbit_1.jpg" },
    { id: "r2", title: "Rabbit 2", unlockAt: 6, img: "/rewards/rabbit_2.png" },
    { id: "r3", title: "Rabbit 3", unlockAt: 10, img: "/rewards/rabbit_3.png" },
];

/**
 * Retrieves the total number of completed habit entries for the
 * currently authenticated user.
 *
 * <p>
 * This value is used for:
 * </p>
 * <ul>
 *   <li>Determining the current rabbit level</li>
 *   <li>Calculating progress percentage</li>
 *   <li>Rendering reward states in the UI</li>
 * </ul>
 *
 * <p>
 * Uses cookie-based session authentication via {@code credentials: "include"}.
 * </p>
 *
 * @async
 * @throws {Error} If the HTTP request fails or the backend returns a non-OK status.
 * @returns {Promise<number>} Total number of completed habits.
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
 * Computes the user's current rabbit level based on total habit completions.
 *
 * <p>
 * The function iterates through {@link REWARDS} and counts how many
 * milestones have been reached.
 * </p>
 *
 * <p>
 * Level 0 indicates that no milestone has been unlocked yet.
 * </p>
 *
 * @param {number} count Total number of completed habits.
 * @returns {number} Current level in the range {@code 0..REWARDS.length}.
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
 * Custom React Hook that calculates comprehensive rabbit progression data.
 *
 * <p>
 * This hook encapsulates all gamification logic required by the UI:
 * </p>
 *
 * <ul>
 *   <li>Current rabbit level</li>
 *   <li>Next milestone unlock value</li>
 *   <li>Percentage progress toward the next unlock</li>
 *   <li>Error state handling</li>
 * </ul>
 *
 * <p>
 * The calculation automatically updates whenever the {@code done}
 * value changes.
 * </p>
 *
 * @param {number} done Total completed habit count.
 * @returns {{
 *   done: number,
 *   level: number,
 *   progressToNext: number,
 *   nextUnlockAt: number,
 *   error: string
 * }}
 * Progress state object for UI consumption.
 */
export function useRabbitProgress(done) {
    const [level, setLevel] = useState(0);
    const [error, setError] = useState("");

    useEffect(() => {
        try {
            setError("");
            setLevel(getRabbitLevelFromCount(done));
        } catch (e) {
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
            Math.max(0, ((done - prevUnlockAt) / (nextUnlockAt - prevUnlockAt)) * 100)
        );

    return { done, level, progressToNext, nextUnlockAt, error };
}
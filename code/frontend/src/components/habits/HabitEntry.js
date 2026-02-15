import React, { useEffect, useState } from "react";
import "../../styles/login.css";
import "../../styles/index.css"

/**
 * Component representing a single row in the habit table.
 *
 * <p>
 * Manages the "done for today" state locally by querying the tracker endpoints
 * and allows toggling the completion state as well as deleting the habit.
 * </p>
 *
 * @component
 * @param {Object} props
 * Component props.
 *
 * @param {Object} props.habit
 * Habit entity data.
 *
 * @param {number|string} props.habit.id
 * Unique identifier of the habit.
 *
 * @param {string} props.habit.name
 * Display name of the habit.
 *
 * @param {Object} [props.habit.category]
 * Category object associated with the habit (if present).
 *
 * @param {string} [props.habit.category.name]
 * Display name of the category.
 *
 * @param {"DAILY"|"WEEKLY"|string} props.habit.frequency
 * Frequency of the habit.
 *
 * @param {function(number|string): (Promise<void>|void)} [props.onDelete]
 * Optional callback invoked when the user confirms deletion.
 * Receives the habit id; parent component is responsible for the API call and list update.
 *
 * @returns {JSX.Element}
 * A table row representing the habit.
 */

const HabitEntry = ({ habit, onDelete }) => {
    const [isDone, setIsDone] = useState(false);
    const [isDeleting, setIsDeleting] = useState(false);

    const getDoneForToday = async () => {
        const res = await fetch(`${process.env.REACT_APP_BACKEND_URL}/api/tracker/done/${habit.id}`, {
            method: "GET",
            credentials: "include",
        });
        if (!res.ok) throw new Error(`habit: ${habit.id} not found`);
        return await res.json();
    };

    useEffect(() => {
        (async () => {
            try {
                const u = await getDoneForToday();
                setIsDone(u);
            } catch {
                setIsDone(false);
            }
        })();
    }, [habit.id]);

    const markHabitAsDoneForToday = async () => {
        const res = await fetch(`${process.env.REACT_APP_BACKEND_URL}/api/tracker/done/${habit.id}`, {
            method: "POST",
            credentials: "include",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ habitId: habit.id }),
        });
        if (!res.ok) throw new Error();
        return await res.text();
    };

    const markHabitAsNotDoneForToday = async () => {
        const res = await fetch(`${process.env.REACT_APP_BACKEND_URL}/api/tracker/undo/${habit.id}`, {
            method: "POST",
            credentials: "include",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ habitId: habit.id }),
        });
        if (!res.ok) throw new Error();
        return await res.text();
    };

    const handleChange = async (e) => {
        const newStatus = e.target.checked;
        setIsDone(newStatus);

        try {
            if (newStatus) {
                await markHabitAsDoneForToday();
            } else {
                await markHabitAsNotDoneForToday();
            }
        } catch (err) {
            console.error(err);
            setIsDone(!newStatus);
        }
    };

    const formatFrequency = (frequency) => {
        if (!frequency) return "";
        return frequency.charAt(0) + frequency.slice(1).toLowerCase();
    };

    const handleDeleteClick = async () => {
        if (!onDelete) return;

        const ok = window.confirm(`Permanently delete Habit "${habit.name}" ?`);
        if (!ok) return;

        try {
            setIsDeleting(true);
            await onDelete(habit.id);
        } finally {
            setIsDeleting(false);
        }
    };

    return (
        <tr className="habits-entry">
            <td>{habit.name}</td>
            <td>{habit.category?.name || "-"}</td>
            <td>{formatFrequency(habit.frequency)}</td>
            <td>
                <input type="checkbox" checked={!!isDone} onChange={handleChange} />
            </td>
            <td>
                <button
                    className="button-19-small button-delete"
                    type="button"
                    onClick={handleDeleteClick}
                    disabled={isDeleting}
                    style={{
                        cursor: isDeleting ? "not-allowed" : "pointer",
                    }}
                >
                    {isDeleting ? "Deleting..." : "Delete"}
                </button>
            </td>
        </tr>
    );
};

export default HabitEntry;

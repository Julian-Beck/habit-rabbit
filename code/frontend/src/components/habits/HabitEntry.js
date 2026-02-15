import React, { useEffect, useState } from "react";
import "../../styles/login.css";
import "../../styles/index.css"

/**
 * Component representing a single row in the habit table.
 * * Manages its own "done" state for the current day and handles interactions
 * like checking/unchecking a habit and triggering deletion.
 * * @component
 * @param {Object} habit - The habit entity data.
 * @param {number|string} habit.id - Unique ID of the habit.
 * @param {string} habit.name - Name of the habit.
 * @param {Object} [habit.category] - Category object associated with the habit.
 * @param {string} habit.frequency - Frequency of the habit (e.g., "DAILY").
 * @param {Function} onDelete - Callback function to handle habit deletion from the parent list.
 * @param onHabitChecked - The function for reloading if habit got checked / unchecked.
 * @returns {JSX.Element} A table row representing the habit.
 */
const HabitEntry = ({ habit, onDelete, onHabitChecked}) => {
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
        else onHabitChecked();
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
        else onHabitChecked();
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

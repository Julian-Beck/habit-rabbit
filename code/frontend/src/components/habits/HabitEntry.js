import React, { useEffect, useState } from "react";
import "../../styles/login.css";

const HabitEntry = ({ habit, onDelete }) => {
    const [isDone, setIsDone] = useState(false);
    const [isDeleting, setIsDeleting] = useState(false);

    const getDoneForToday = async () => {
        const res = await fetch(`http://localhost:8080/api/tracker/done/${habit.id}`, {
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
        // eslint-disable-next-line react-hooks/exhaustive-deps
    }, [habit.id]);

    const markHabitAsDoneForToday = async () => {
        const res = await fetch(`http://localhost:8080/api/tracker/done/${habit.id}`, {
            method: "POST",
            credentials: "include",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ habitId: habit.id }),
        });
        if (!res.ok) throw new Error();
        return await res.text();
    };

    const markHabitAsNotDoneForToday = async () => {
        const res = await fetch(`http://localhost:8080/api/tracker/undo/${habit.id}`, {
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

        const ok = window.confirm(`Habit "${habit.name}" wirklich löschen?`);
        if (!ok) return;

        try {
            setIsDeleting(true);
            await onDelete(habit.id);
        } finally {
            setIsDeleting(false);
        }
    };

    return (
        <tr>
            <td>{habit.name}</td>
            <td>{habit.category?.name || "-"}</td>
            <td>{formatFrequency(habit.frequency)}</td>
            <td>
                <input type="checkbox" checked={!!isDone} onChange={handleChange} />
            </td>
            <td>
                <button
                    type="button"
                    onClick={handleDeleteClick}
                    disabled={isDeleting}
                    style={{
                        padding: "6px 10px",
                        borderRadius: 8,
                        border: "1px solid rgba(255,255,255,0.15)",
                        background: "rgba(239,68,68,0.15)",
                        color: "#FCA5A5",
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

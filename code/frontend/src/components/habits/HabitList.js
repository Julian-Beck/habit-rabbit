import React, { useCallback, useEffect, useState } from "react";
import HabitEntry from "../../UIs/HabitEntry";
import CreateHabitButton from "./CreateHabitButton";
import { getAllHabits, deleteHabit } from "../../api/habits";
import "../../styles/table.css";

const HabitList = () => {
    const [habits, setHabits] = useState([]);
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState(null);

    const fetchHabits = useCallback(async () => {
        try {
            setIsLoading(true);
            setError(null);
            const data = await getAllHabits();
            setHabits(Array.isArray(data) ? data : []);
        } catch (err) {
            setError(err.message || "Habits konnten nicht geladen werden");
        } finally {
            setIsLoading(false);
        }
    }, []);

    const handleDeleteHabit = useCallback(
        async (habitId) => {
            try {
                setError(null);
                await deleteHabit(habitId);
                await fetchHabits(); // refresh list
            } catch (err) {
                setError(err.message || "Habit konnte nicht gelöscht werden");
            }
        },
        [fetchHabits]
    );

    useEffect(() => {
        fetchHabits();
    }, [fetchHabits]);

    if (isLoading) return <div>Loading</div>;
    if (error) return <div>Error: {error}</div>;

    return (
        <div>
            <table>
                <thead>
                <tr>
                    <th>Name</th>
                    <th>Category</th>
                    <th>Frequency</th>
                    <th>Done</th>
                    <th>Delete</th>
                </tr>
                </thead>
                <tbody>
                {habits.map((habit) => (
                    <HabitEntry
                        key={habit.id}
                        habit={habit}
                        onDelete={handleDeleteHabit}
                    />
                ))}
                </tbody>
            </table>

            <CreateHabitButton onHabitCreated={fetchHabits} />
        </div>
    );
};

export default HabitList;


import React, { useCallback, useEffect, useState } from "react";
import HabitEntry from "../../UIs/HabitEntry";
import CreateHabitButton from "./CreateHabitButton";
import { getAllHabits } from "../../api/habits";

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
                    <th>ID</th>
                    <th>Name</th>
                    <th>Description</th>
                    <th>Category</th>
                    <th>Frequency</th>
                </tr>
                </thead>
                <tbody>
                {habits.map((habit) => (
                    <HabitEntry key={habit.id} habit={habit} />
                ))}
                </tbody>
            </table>

            <CreateHabitButton onHabitCreated={fetchHabits} />
        </div>
    );
};

export default HabitList;

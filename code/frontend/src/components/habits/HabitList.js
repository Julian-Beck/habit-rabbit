import React, { useCallback, useEffect, useMemo, useState } from "react";
import HabitEntry from "../../UIs/HabitEntry";
import CreateHabitButton from "./CreateHabitButton";
import { getAllHabits, deleteHabit } from "../../api/habits";
import "../../styles/table.css";

const HabitList = () => {
    const [habits, setHabits] = useState([]);
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState(null);

    // ✅ Filter States
    const [categoryFilter, setCategoryFilter] = useState("ALL"); // "ALL" oder categoryId (String)
    const [frequencyFilter, setFrequencyFilter] = useState("ALL"); // "ALL" | "DAILY" | "WEEKLY"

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

    // ✅ Category Optionen aus Habits ableiten
    const categoryOptions = useMemo(() => {
        const map = new Map(); // id -> name
        for (const h of habits) {
            const c = h?.category;
            if (c?.id != null) {
                map.set(String(c.id), c.name || `Category ${c.id}`);
            }
        }
        return Array.from(map.entries())
            .map(([id, name]) => ({ id, name }))
            .sort((a, b) => (a.name || "").localeCompare(b.name || ""));
    }, [habits]);

    // ✅ Visible Habits: Filter + immer alphabetisch
    const visibleHabits = useMemo(() => {
        let list = [...habits];

        // 1) Category filter
        if (categoryFilter !== "ALL") {
            list = list.filter((h) => String(h?.category?.id) === categoryFilter);
        }

        // 2) Frequency filter
        if (frequencyFilter !== "ALL") {
            list = list.filter((h) => h?.frequency === frequencyFilter);
        }

        // 3) Default: alphabetisch
        list.sort((a, b) => (a?.name || "").localeCompare(b?.name || ""));

        return list;
    }, [habits, categoryFilter, frequencyFilter]);

    if (isLoading) return <div>Loading</div>;
    if (error) return <div>Error: {error}</div>;

    return (
        <div>
            {/* ✅ Filter-Bar */}
            <div style={{ display: "flex", gap: 12, alignItems: "center", margin: "12px 0" }}>
                <div>
                    <label style={{ marginRight: 8 }}>Category:</label>
                    <select value={categoryFilter} onChange={(e) => setCategoryFilter(e.target.value)}>
                        <option value="ALL">All</option>
                        {categoryOptions.map((c) => (
                            <option key={c.id} value={c.id}>
                                {c.name}
                            </option>
                        ))}
                    </select>
                </div>

                <div>
                    <label style={{ marginRight: 8 }}>Frequency:</label>
                    <select value={frequencyFilter} onChange={(e) => setFrequencyFilter(e.target.value)}>
                        <option value="ALL">All</option>
                        <option value="DAILY">Daily</option>
                        <option value="WEEKLY">Weekly</option>
                    </select>
                </div>

                <button
                    type="button"
                    onClick={() => {
                        setCategoryFilter("ALL");
                        setFrequencyFilter("ALL");
                    }}
                    style={{ marginLeft: "auto" }}
                >
                    Reset
                </button>
            </div>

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
                {visibleHabits.map((habit) => (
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

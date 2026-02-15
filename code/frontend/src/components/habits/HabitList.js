import React, { useCallback, useEffect, useMemo, useState } from "react";
import HabitEntry from "./HabitEntry";
import CreateHabitButton from "./CreateHabitButton";
import { deleteHabit } from "../../services/habits";
import "../../styles/table.css";
import "../../styles/index.css"

/**
 * Component that displays a list of habits in a table with filtering and sorting capabilities.
 * * Features:
 * - Filter by Category (dynamically derived from habit data)
 * - Filter by Frequency (Daily/Weekly)
 * - Automatic alphabetical sorting
 * - Deletion management
 * * @component
 * @param {Object} props - Component properties.
 * @param {Array<Object>} props.habits - Array of habit entities passed from the parent component.
 * @returns {JSX.Element} A container with filters and a table of filtered habits.
 */
const HabitList = ({ habits: propHabits , onHabitChecked: onHabitChecked}) => {
    const [habits, setHabits] = useState([]);
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState(null);

    const [categoryFilter, setCategoryFilter] = useState("ALL"); // "ALL" oder categoryId (String)
    const [frequencyFilter, setFrequencyFilter] = useState("ALL"); // "ALL" | "DAILY" | "WEEKLY"

    const handleDeleteHabit = useCallback(
        async (habitId) => {
            try {
                setError(null);
                await deleteHabit(habitId);
            } catch (err) {
                setError(err.message || "Habit could not be deleted");
            }
        },
        []
    );

    useEffect(() => {
        setHabits(propHabits || []);
        setIsLoading(false);
    }, [propHabits]);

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

    const visibleHabits = useMemo(() => {
        let list = [...habits];

        if (categoryFilter !== "ALL") {
            list = list.filter((h) => String(h?.category?.id) === categoryFilter);
        }

        if (frequencyFilter !== "ALL") {
            list = list.filter((h) => h?.frequency === frequencyFilter);
        }

        list.sort((a, b) => (a?.name || "").localeCompare(b?.name || ""));

        return list;
    }, [habits, categoryFilter, frequencyFilter]);

    if (isLoading) return <div>Loading</div>;
    if (error) return <div>Error: {error}</div>;

    return (
        <div>
            <div style={{ display: "flex", gap: 12, alignItems: "center", margin: "12px 0" }}>
                <div>
                    <label style={{ marginRight: 8 }}>Category:</label>
                    <select className="habit-filter" value={categoryFilter} onChange={(e) => setCategoryFilter(e.target.value)}>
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
                    <select className="habit-filter" value={frequencyFilter} onChange={(e) => setFrequencyFilter(e.target.value)}>
                        <option value="ALL">All</option>
                        <option value="DAILY">Daily</option>
                        <option value="WEEKLY">Weekly</option>
                    </select>
                </div>

                <button className="button-19-small"
                    onClick={() => {
                        setCategoryFilter("ALL");
                        setFrequencyFilter("ALL");
                    }}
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
                        onHabitChecked={onHabitChecked}
                    />
                ))}
                </tbody>
            </table>

            <CreateHabitButton onHabitCreated={console.log('created')} />
        </div>
    );
};

export default HabitList;

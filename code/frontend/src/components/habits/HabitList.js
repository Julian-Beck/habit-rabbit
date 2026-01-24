import React, { useState, useEffect } from 'react';
import "../../styles/login.css"
import { useNavigate } from 'react-router-dom';
import HabitEntry from "../../UIs/HabitEntry"
import CreateHabitButton from './CreateHabitButton';
import { getAllHabits } from "../../api/habits";


const HabitList = ({user}) => {
    const navigate = useNavigate();

    const [habits, setHabits] = useState([]);
  
    // State to track loading and error
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState(null);


    useEffect(() => {
        const fetchHabits = async () => {
            try {
                setIsLoading(true);
                const data = await getAllHabits();
                setHabits(data);
            } catch (err) {
                setError(err.message);
            } finally {
                setIsLoading(false);
            }
        };

        fetchHabits();
    }, []);

    // Handle loading state
  if (isLoading) {
    return <div>Loading</div>;
  }

  // Handle error state
  if (error) {
    return <div>Error: {error}</div>;
  }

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
                <HabitEntry
                  key={habit.id}
                  habit={habit}
                />
              ))}
            </tbody>
        </table>
          <CreateHabitButton/>
      </div>
  );
};

export default HabitList;
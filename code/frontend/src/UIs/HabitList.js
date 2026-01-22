import React, { useState, useEffect } from 'react';
import "../styles/login.css"
import { useNavigate } from 'react-router-dom';
import HabitEntry from "./HabitEntry"
import CreateHabitButton from '../CreateHabitButton';

const HabitList = ({user}) => {
    const navigate = useNavigate();

    const [habits, setHabits] = useState([]);
  
    // State to track loading and error
    const [isLoading, setIsLoading] = useState(true);
    const [error, setError] = useState(null);


    useEffect(() => {
        // Function to fetch habits
        const fetchhabits = async () => {
            try {
                setIsLoading(true);
                const response = await fetch('http://localhost:8080/api/habit/all', {
                    method: 'GET',
                    credentials: 'include',
                    headers: {
                        'Content-Type': 'application/json',
                    }
                });

                if (!response.ok) {
                    throw new Error(`Error: ${response.statusText}`);
                }

                const data = await response.json();
                
                // Update state with fetched habits
                setHabits(data);
                setIsLoading(false);
            } catch (err) {
                setError(err.message);
                setIsLoading(false);
            }
        };

        // Call the fetch function
        fetchhabits();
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
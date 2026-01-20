import React, { useState } from 'react';
import "../styles/login.css"
import registerService from '../Services/RegisterService'
import { useNavigate } from 'react-router-dom';

const HabitEntry = ({ habit }) => {   

    return (
        <div>
            <p>{habit.id}. {habit.name}: {habit.description} (category: {habit.category.name})</p>
        </div>
    );
};

export default HabitEntry;
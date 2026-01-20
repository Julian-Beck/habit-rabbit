import React, { useState } from 'react';
import "../styles/login.css"
import registerService from '../Services/RegisterService'
import { useNavigate } from 'react-router-dom';

const HabitEntry = ({ habit }) => {   

    return (
        <tr>
            <td>{habit.id}.</td>
            <td>{habit.name}:</td>
            <td>{habit.description} </td>
            <td>(category: {habit.category.name})</td>
        </tr>
    );
};

export default HabitEntry;
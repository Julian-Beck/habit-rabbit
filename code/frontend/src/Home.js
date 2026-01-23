import React, { useEffect, useState } from "react";
import ProfileUI from "./ProfileUI";
import HabitList from "./components/habits/HabitList";
import Navbar from "./UIs/Navbar";
import RewardStrip from "./UIs/RewardStrip"

function Home() {
    return (
        <div>
            <h1>Homepage</h1>
            <Navbar
                components={[ProfileUI, HabitList]}
            />

            <h3>Your Habit Rabbits</h3>
            <RewardStrip />
        </div>  
    );
}

export default Home;
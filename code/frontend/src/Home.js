import React, { useEffect, useState } from "react";
import ProfileUI from "./ProfileUI";
import HabitList from "./UIs/HabitList";
import Navbar from "./UIs/Navbar";
import RewardStrip from "./UIs/RewardStrip"
import ProgressBar from "./UIs/ProgressBar";

function Home() {
    return (
        <div>
            <h1>Homepage</h1>
            <Navbar
                components={[ProfileUI, HabitList]}
            />

            <h3>Your Habit Rabbits</h3>
            <RewardStrip />
            <ProgressBar />
        </div>  
    );
}

export default Home;
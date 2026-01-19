import React from "react";
import ProfileUI from "./ProfileUI";
import HabitList from "./UIs/HabitList";
import Navbar from "./UIs/Navbar";
import RewardStrip from "./UIs/RewardStrip";
import ProgressBar from "./UIs/ProgressBar";
import CurrentRabbit from "./UIs/CurrentRabbit";

function Home() {
    return (
        <div>
            <h1>Homepage</h1>
            <Navbar
                components={[ProfileUI, HabitList]}
            />

            <h3>Your Habit Rabbits</h3>
            <RewardStrip />
            <h3>Your current Level</h3>
            <ProgressBar />
            <CurrentRabbit />
        </div>  
    );
}

export default Home;
import React from "react";
import { Routes, Route } from "react-router-dom";
import LoginForm from "./LoginForm";
import Home from "./Home";

function App() {
    return (
        <Routes>
            <Route path="/" element={<LoginForm />} />
            <Route path="/home" element={<Home />} />
        </Routes>
    );
}

export default App;

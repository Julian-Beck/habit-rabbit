import './styles/App.css';
import LoginUI from "./pages/Login";
import RegisterUI from "./pages/Register";
import Home from './pages/Home';
import { Routes, Route } from 'react-router-dom';

/**
 * The root component of the HabitRabbit frontend application.
 * This component sets up the main layout and defines the client-side routing
 * using React Router. It maps specific URL paths to their respective page components.
 * @component Home, RegisterUI, LoginUI
 * @returns {JSX.Element} The rendered application layout with routed components.
 */
function App() {
    return (
        <div className="App">
            <header className="App-header">
                <Routes>
                    <Route path="/" element={<Home />} />
                    <Route path="/register" element={<RegisterUI />} />
                    <Route path="/login" element={<LoginUI />} />
                </Routes>
            </header>
        </div>
    );
}

export default App;

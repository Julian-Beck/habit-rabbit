import './styles/App.css';
import LoginUI from "./pages/Login";
import RegisterUI from "./pages/Register";
import Home from './pages/Home';
import { Routes, Route } from 'react-router-dom';

/**
 * Root component of the HabitRabbit frontend application.
 *
 * <p>
 * Defines the top-level layout and configures client-side routing using React Router.
 * Each route maps a URL path to its corresponding page component.
 * </p>
 *
 * <p>Routes:</p>
 * <ul>
 *   <li><b>/</b> → {@link Home}</li>
 *   <li><b>/register</b> → {@link RegisterUI}</li>
 *   <li><b>/login</b> → {@link LoginUI}</li>
 * </ul>
 *
 * @returns {JSX.Element} Application layout containing the router configuration.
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

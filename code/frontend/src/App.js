import './styles/App.css';
import LoginUI from "./pages/Login";
import RegisterUI from "./pages/Register";
import Home from './pages/Home';
import { Routes, Route } from 'react-router-dom';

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

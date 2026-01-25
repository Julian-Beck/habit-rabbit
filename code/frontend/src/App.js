import './styles/App.css';
import LoginUI from "./UIs/LoginUI";
import RegisterUI from "./UIs/RegisterUI";
import Home from './Home';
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

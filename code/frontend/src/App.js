import { BrowserRouter, Routes, Route, Link } from 'react-router-dom';
import './App.css';
import LoginUI from "./LoginUI";
import RegisterUI from './RegisterUI';
import Home from './Home';

function App() {
  return (
    <div className="App">
      <header className="App-header">
        <BrowserRouter>
          {/* Routes */}
          <Routes>
            <Route path="/" element={<Home />} />
            <Route path="/login" element={<LoginUI />} />
            <Route path="/register" element={<RegisterUI />} />
          </Routes>
        </BrowserRouter>
        </header>
    </div>
  );
}

export default App;

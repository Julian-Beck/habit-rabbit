import logo from './logo.svg';
import './App.css';
import LoginUI from "./LoginUI";

function App() {
  return (
    <div className="App">
      <header className="App-header">
        <img src={logo} className="App-logo" alt="logo" />
        <LoginUI></LoginUI>
      </header>
    </div>
  );
}

export default App;

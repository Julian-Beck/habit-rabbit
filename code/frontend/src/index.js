import React from 'react';
import ReactDOM from 'react-dom/client';
import './styles/index.css';
import App from './App';
import reportWebVitals from './reportWebVitals';
import { BrowserRouter } from "react-router-dom";

/**
 * Application entry point for the HabitRabbit frontend.
 *
 * <p>
 * This file bootstraps the React application and mounts it into the
 * root DOM element. It wraps the application with:
 * </p>
 *
 * <ul>
 *   <li>{@link React.StrictMode} – Enables additional runtime checks in development.</li>
 *   <li>{@link BrowserRouter} – Provides client-side routing via React Router.</li>
 * </ul>
 *
 * <p>
 * It also initializes optional performance measurement using
 * {@code reportWebVitals}.
 * </p>
 */
const root = ReactDOM.createRoot(document.getElementById('root'));
root.render(
  <React.StrictMode>
    <BrowserRouter>
        <App />
    </BrowserRouter>
  </React.StrictMode>
);

// If you want to start measuring performance in your app, pass a function
// to log results (for example: reportWebVitals(console.log))
// or send to an analytics endpoint. Learn more: https://bit.ly/CRA-vitals
reportWebVitals();

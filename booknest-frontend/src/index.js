// index.js - React application entry point
import React from 'react';
import ReactDOM from 'react-dom/client';
import './index.css';
import './App.css';
import App from './App';

/**
 * ReactDOM.createRoot() is the React 18 way to mount the app.
 * It attaches the React component tree to the <div id="root">
 * element in public/index.html.
 */
const root = ReactDOM.createRoot(document.getElementById('root'));
root.render(
  // StrictMode helps catch bugs by rendering components twice in development
  <React.StrictMode>
    <App />
  </React.StrictMode>
);

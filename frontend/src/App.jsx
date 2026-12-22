import React from 'react';
import { BrowserRouter } from 'react-router-dom';
import { SUPPORTED_COINS } from './utils/supportedCoins';

/**
 * Root React component wrapped with BrowserRouter.
 * Phase 1 (feature/fe-auth-and-layout) will mount AppRoutes inside BrowserRouter.
 */
function App() {
  return (
    <BrowserRouter>
      <div className="setup-shell">
        <div className="setup-card">
          <span className="setup-badge">Phase 0 • Monorepo Scaffold Ready</span>
          <h1 className="setup-title">Crypto Portfolio Tracker</h1>
          <p className="setup-subtitle">
            Full-stack React + Vite frontend and Spring Boot backend foundation is initialized
            and ready for Phase 1 authentication and feature branches.
          </p>
          <div className="setup-coins">
            {SUPPORTED_COINS.map((coin) => (
              <span key={coin.coinId} className="coin-pill">
                {coin.symbol}
              </span>
            ))}
          </div>
        </div>
      </div>
    </BrowserRouter>
  );
}

export default App;

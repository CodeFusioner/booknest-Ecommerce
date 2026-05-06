// =============================================================
// AuthContext.js - Global Authentication State
// =============================================================
//
// React Context lets us share state (like "who is logged in")
// across the entire app WITHOUT passing props through every component.
//
// Think of it like a global variable, but React-friendly.
//
// Usage:
//   const { user, login, logout } = useAuth();

import React, { createContext, useContext, useState, useEffect } from 'react';
import { authAPI } from '../services/api';

// Step 1: Create the context
// This creates a "container" for our auth data
const AuthContext = createContext(null);

/**
 * AuthProvider - Wraps the entire app to provide auth state.
 *
 * Any component inside <AuthProvider> can call useAuth()
 * to access the logged-in user's data.
 */
export const AuthProvider = ({ children }) => {
  // State: current logged-in user (null if not logged in)
  const [user, setUser] = useState(null);

  // State: loading flag (true while we check localStorage on startup)
  const [loading, setLoading] = useState(true);

  /**
   * On app startup, check if there's a saved login in localStorage.
   * This restores the session when the user refreshes the page.
   */
  useEffect(() => {
    const token = localStorage.getItem('token');
    const savedUser = localStorage.getItem('user');

    const restoreSession = async () => {
      if (!(token && savedUser)) {
        setLoading(false);
        return;
      }

      try {
        const parsedUser = JSON.parse(savedUser);
        await authAPI.validateToken(token);
        setUser(parsedUser);
      } catch {
        localStorage.clear();
        setUser(null);
      } finally {
        setLoading(false);
      }
    };

    restoreSession();
  }, []);

  /**
   * login() - Called after successful API login/register.
   *
   * @param {object} userData - { userId, email, fullName, role, token }
   */
  const login = (userData) => {
    setUser(userData);
    // Persist to localStorage so session survives page refresh
    localStorage.setItem('token', userData.token);
    localStorage.setItem('user', JSON.stringify(userData));
  };

  /**
   * logout() - Clears all auth state and redirects to home.
   */
  const logout = () => {
    authAPI.logout().catch(() => {});
    setUser(null);
    localStorage.clear(); // Remove token and user data
    window.location.href = '/'; // Redirect to home page
  };

  /**
   * isAdmin() - Helper to check if the current user is an admin.
   * Used to show/hide admin-only navigation links and pages.
   */
  const isAdmin = () => user?.role === 'ADMIN';

  /**
   * isLoggedIn() - Helper to check if someone is logged in.
   */
  const isLoggedIn = () => !!user; // !! converts to boolean

  // The value object contains everything components can access
  const value = {
    user,       // The logged-in user object (or null)
    loading,    // True while checking localStorage on startup
    login,      // Function to log in
    logout,     // Function to log out
    isAdmin,    // Function: returns true if user is admin
    isLoggedIn, // Function: returns true if logged in
  };

  // Don't render children until we've checked localStorage
  if (loading) {
    return (
      <div style={{ display:'flex', justifyContent:'center', alignItems:'center', height:'100vh' }}>
        <div className="spinner" />
      </div>
    );
  }

  return (
    <AuthContext.Provider value={value}>
      {children}
    </AuthContext.Provider>
  );
};

/**
 * useAuth() - Custom hook for easy access to auth context.
 *
 * Usage in any component:
 *   const { user, logout } = useAuth();
 *
 * Throws an error if used outside of <AuthProvider>
 * (which helps catch bugs early).
 */
export const useAuth = () => {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error('useAuth must be used within an AuthProvider. Check your App.js!');
  }
  return context;
};

export default AuthContext;

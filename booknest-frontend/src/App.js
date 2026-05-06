// =============================================================
// App.js - Root Component with React Router Setup
// =============================================================
//
// This file defines all the URL routes for the BookNest app.
// React Router maps URL paths to specific page components.
//
// Route structure:
//   /                    → HomePage (public)
//   /login               → LoginPage (public)
//   /register            → RegisterPage (public)
//   /books               → BooksPage (public)
//   /books/:id           → BookDetailPage (public)
//   /cart                → CartPage (requires login)
//   /wishlist            → WishlistPage (requires login)
//   /checkout            → CheckoutPage (requires login)
//   /orders              → OrdersPage (requires login)
//   /profile             → ProfilePage (requires login)
//   /wallet              → WalletPage (requires login)
//   /notifications       → NotificationsPage (requires login)
//   /admin/*             → Admin pages (requires ADMIN role)

import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import { Toaster } from 'react-hot-toast';

import { AuthProvider, useAuth } from './context/AuthContext';

// Layout
import Navbar from './components/common/Navbar';
import Footer from './components/common/Footer';

// Public pages
import HomePage        from './pages/customer/HomePage';
import BooksPage       from './pages/customer/BooksPage';
import BookDetailPage  from './pages/customer/BookDetailPage';
import LoginPage       from './pages/auth/LoginPage';
import RegisterPage    from './pages/auth/RegisterPage';

// Customer (protected) pages
import CartPage          from './pages/customer/CartPage';
import WishlistPage      from './pages/customer/WishlistPage';
import CheckoutPage      from './pages/customer/CheckoutPage';
import OrdersPage        from './pages/customer/OrdersPage';
import ProfilePage       from './pages/customer/ProfilePage';
import WalletPage        from './pages/customer/WalletPage';
import NotificationsPage from './pages/customer/NotificationsPage';
import PaymentPage       from './pages/customer/PaymentPage';

// Admin pages
import AdminDashboard   from './pages/admin/AdminDashboard';
import AdminBooks       from './pages/admin/AdminBooks';
import AdminOrders      from './pages/admin/AdminOrders';
import AdminUsers       from './pages/admin/AdminUsers';
import AdminReviews     from './pages/admin/AdminReviews';
import AdminInventory   from './pages/admin/AdminInventory';

import './App.css';

// =============================================================
// ProtectedRoute - Prevents unauthenticated access
// =============================================================
/**
 * ProtectedRoute wraps routes that need login.
 * If the user is not logged in, they are redirected to /login.
 * If adminOnly=true and the user is not an admin, redirect to /.
 */
const ProtectedRoute = ({ children, adminOnly = false }) => {
  const { isLoggedIn, isAdmin } = useAuth();

  if (!isLoggedIn()) {
    // Not logged in → redirect to login page
    // "replace" replaces the current history entry instead of adding one
    return <Navigate to="/login" replace />;
  }

  if (adminOnly && !isAdmin()) {
    // Logged in but not admin → redirect to home
    return <Navigate to="/" replace />;
  }

  // Authorized → render the component
  return children;
};

// =============================================================
// AppContent - The actual app layout
// =============================================================
// Separated from App so it can use useAuth() hook
// (which requires being inside <AuthProvider>)
const AppContent = () => {
  return (
    <Router>
      <div className="app-shell">
        <Navbar />
        <main className="page-shell">
          <Routes>
            <Route path="/"          element={<HomePage />} />
            <Route path="/books"     element={<BooksPage />} />
            <Route path="/books/:id" element={<BookDetailPage />} />
            <Route path="/login"     element={<LoginPage />} />
            <Route path="/register"  element={<RegisterPage />} />

            {/* ── Customer Protected Routes ── */}
            <Route path="/cart" element={
              <ProtectedRoute><CartPage /></ProtectedRoute>
            }/>
            <Route path="/wishlist" element={
              <ProtectedRoute><WishlistPage /></ProtectedRoute>
            }/>
            <Route path="/checkout" element={
              <ProtectedRoute><CheckoutPage /></ProtectedRoute>
            }/>
            <Route path="/payment" element={
              <ProtectedRoute><PaymentPage /></ProtectedRoute>
            }/>
            <Route path="/orders" element={
              <ProtectedRoute><OrdersPage /></ProtectedRoute>
            }/>
            <Route path="/profile" element={
              <ProtectedRoute><ProfilePage /></ProtectedRoute>
            }/>
            <Route path="/wallet" element={
              <ProtectedRoute><WalletPage /></ProtectedRoute>
            }/>
            <Route path="/notifications" element={
              <ProtectedRoute><NotificationsPage /></ProtectedRoute>
            }/>

            {/* ── Admin Protected Routes ── */}
            <Route path="/admin" element={
              <ProtectedRoute adminOnly><AdminDashboard /></ProtectedRoute>
            }/>
            <Route path="/admin/books" element={
              <ProtectedRoute adminOnly><AdminBooks /></ProtectedRoute>
            }/>
            <Route path="/admin/orders" element={
              <ProtectedRoute adminOnly><AdminOrders /></ProtectedRoute>
            }/>
            <Route path="/admin/users" element={
              <ProtectedRoute adminOnly><AdminUsers /></ProtectedRoute>
            }/>
            <Route path="/admin/reviews" element={
              <ProtectedRoute adminOnly><AdminReviews /></ProtectedRoute>
            }/>
            <Route path="/admin/inventory" element={
              <ProtectedRoute adminOnly><AdminInventory /></ProtectedRoute>
            }/>

            <Route path="*" element={
              <div className="mx-auto flex min-h-[70vh] max-w-3xl flex-col items-center justify-center px-4 text-center">
                <div className="rounded-full bg-rose-50 px-5 py-2 text-sm font-semibold uppercase tracking-[0.25em] text-rose-600">404</div>
                <h1 className="mt-6 font-display text-5xl font-bold tracking-tight text-slate-950 sm:text-6xl">Page not found</h1>
                <p className="mt-4 text-base text-slate-500">The page you are looking for does not exist or may have moved.</p>
                <a href="/" className="mt-8 rounded-full bg-slate-900 px-6 py-3.5 text-sm font-semibold text-white transition hover:bg-teal-700">
                  Back to Home
                </a>
              </div>
            }/>
          </Routes>
        </main>

        <Footer />
      </div>

      <Toaster
        position="top-right"
        toastOptions={{
          duration: 3000,
          style: {
            background: '#0f172a',
            color: '#fff',
            borderRadius: '1rem',
            padding: '14px 16px',
          },
          success: { style: { background: '#0f766e' } },
          error: { style: { background: '#dc2626' } },
        }}
      />
    </Router>
  );
};

// =============================================================
// App - Root component, wraps everything in AuthProvider
// =============================================================
function App() {
  return (
    <AuthProvider>
      <AppContent />
    </AuthProvider>
  );
}

export default App;

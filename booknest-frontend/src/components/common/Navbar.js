// =============================================================
// Navbar.js - Top navigation bar
// =============================================================
import React, { useState, useEffect } from 'react';
import { Link, useLocation, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import { notificationAPI } from '../../services/api';
import { FiBell, FiBookOpen, FiCreditCard, FiHeart, FiMenu, FiSearch, FiShoppingCart, FiUser, FiX } from 'react-icons/fi';
import './Navbar.css';

const Navbar = () => {
  const { user, logout, isLoggedIn, isAdmin } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [unreadCount, setUnreadCount] = useState(0);
  const [menuOpen, setMenuOpen] = useState(false);
  const [searchQ, setSearchQ] = useState('');

  // Fetch unread notification count whenever the logged-in user changes
  useEffect(() => {
    if (isLoggedIn() && !isAdmin() && user?.userId) {
      notificationAPI.getUnreadCount(user.userId)
        .then(res => setUnreadCount(res.data.count))
        .catch(() => setUnreadCount(0)); // Fail silently — badge shows 0
    } else {
      setUnreadCount(0);
    }
  }, [user?.userId]); // Re-run when userId changes (login/logout)

  useEffect(() => {
    setMenuOpen(false);
  }, [location.pathname, location.search]);

  const handleLogout = () => {
    logout();
    navigate('/');
  };

  const handleSearch = (e) => {
    e.preventDefault();
    if (searchQ.trim()) {
      navigate(`/books?q=${encodeURIComponent(searchQ)}`);
    } else {
      navigate('/books');
    }
  };

  const commonLink =
    'inline-flex items-center gap-2 rounded-full px-4 py-2 text-sm font-medium text-slate-600 transition hover:bg-slate-100 hover:text-slate-900';
  const authButton =
    'inline-flex items-center justify-center rounded-full px-4 py-2 text-sm font-semibold transition duration-200';

  return (
    <nav className="sticky top-0 z-50 border-b border-white/70 bg-white/75 backdrop-blur-xl">
      <div className="mx-auto flex max-w-7xl flex-wrap items-center gap-4 px-4 py-4 sm:px-6 lg:px-8">
        <Link to="/" className="flex items-center gap-3">
          <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-slate-900 text-lg text-white shadow-lg shadow-slate-900/20">
            📚
          </div>
          <div>
            <p className="font-display text-xl font-bold tracking-tight text-slate-950">BookNest</p>
            <p className="text-xs text-slate-500">Discover. Read. Belong.</p>
          </div>
        </Link>

        <button
          className="ml-auto inline-flex h-11 w-11 items-center justify-center rounded-2xl border border-slate-200 bg-white text-slate-700 shadow-sm transition hover:border-slate-300 hover:text-slate-950 lg:hidden"
          onClick={() => setMenuOpen(!menuOpen)}
          aria-label="Toggle menu"
        >
          {menuOpen ? <FiX className="text-lg" /> : <FiMenu className="text-lg" />}
        </button>

        <div className={`${menuOpen ? 'flex' : 'hidden'} w-full flex-col gap-4 lg:flex lg:w-auto lg:flex-1 lg:flex-row lg:items-center`}>
          <form onSubmit={handleSearch} className="w-full lg:mx-6 lg:max-w-xl lg:flex-1">
            <div className="flex items-center gap-3 rounded-full border border-slate-200 bg-slate-50 px-4 py-3 shadow-sm transition focus-within:border-teal-500 focus-within:bg-white focus-within:shadow-md">
              <FiSearch className="shrink-0 text-slate-400" />
              <input
                type="text"
                value={searchQ}
                onChange={(e) => setSearchQ(e.target.value)}
                placeholder="Search books, authors, genres..."
                className="w-full border-0 bg-transparent text-sm text-slate-700 outline-none placeholder:text-slate-400"
              />
              <button
                type="submit"
                className="hidden rounded-full bg-slate-900 px-4 py-2 text-sm font-semibold text-white transition hover:bg-slate-700 sm:inline-flex"
              >
                Search
              </button>
            </div>
          </form>

          <div className="flex flex-col gap-2 lg:flex-row lg:items-center lg:gap-1">
            <Link to="/books" className={commonLink}>
              <FiBookOpen />
              Browse Books
            </Link>

            {isLoggedIn() && !isAdmin() && (
              <>
                <Link to="/cart" className={commonLink}>
                  <FiShoppingCart />
                  Cart
                </Link>
                <Link to="/wishlist" className={commonLink}>
                  <FiHeart />
                  Wishlist
                </Link>
                <Link to="/orders" className={commonLink}>
                  <span>📦</span>
                  Orders
                </Link>
                <Link to="/wallet" className={commonLink}>
                  <FiCreditCard />
                  Wallet
                </Link>
                <Link to="/notifications" className={`${commonLink} justify-between`}>
                  <span className="inline-flex items-center gap-2">
                    <FiBell />
                    Notifications
                  </span>
                  {unreadCount > 0 && (
                    <span className="inline-flex min-w-[1.5rem] items-center justify-center rounded-full bg-orange-500 px-2 py-0.5 text-xs font-bold text-white">
                      {unreadCount}
                    </span>
                  )}
                </Link>
              </>
            )}

            {isAdmin() && (
              <>
                <Link to="/admin" className={commonLink}>📊 Dashboard</Link>
                <Link to="/admin/books" className={commonLink}>📚 Books</Link>
                <Link to="/admin/orders" className={commonLink}>📦 Orders</Link>
                <Link to="/admin/users" className={commonLink}>👥 Users</Link>
              </>
            )}
          </div>

          {isLoggedIn() ? (
            <div className="flex flex-col gap-3 border-t border-slate-200 pt-4 lg:ml-auto lg:flex-row lg:items-center lg:border-t-0 lg:pt-0">
              <Link
                to={isAdmin() ? '/admin' : '/profile'}
                className="inline-flex items-center gap-3 rounded-full border border-slate-200 bg-white px-3 py-2 text-sm font-semibold text-slate-700 shadow-sm"
              >
                <span className="inline-flex h-9 w-9 items-center justify-center rounded-full bg-teal-50 text-teal-700">
                  <FiUser />
                </span>
                {user.fullName?.split(' ')[0]}
              </Link>
              <button className={`${authButton} border border-slate-200 bg-white text-slate-700 hover:border-slate-300 hover:text-slate-900`} onClick={handleLogout}>
                Logout
              </button>
            </div>
          ) : (
            <div className="flex flex-col gap-3 border-t border-slate-200 pt-4 lg:ml-auto lg:flex-row lg:items-center lg:border-t-0 lg:pt-0">
              <Link to="/login" className={`${authButton} border border-slate-200 bg-white text-slate-700 hover:border-slate-300 hover:text-slate-900`}>
                Login
              </Link>
              <Link to="/register" className={`${authButton} bg-slate-900 text-white shadow-lg shadow-slate-900/15 hover:-translate-y-0.5 hover:bg-slate-700`}>
                Sign Up
              </Link>
            </div>
          )}
        </div>
      </div>
    </nav>
  );
};

export default Navbar;

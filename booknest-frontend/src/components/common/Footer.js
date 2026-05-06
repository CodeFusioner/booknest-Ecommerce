// Footer.js
import React from 'react';
import { Link } from 'react-router-dom';
import './Footer.css';

const Footer = () => (
  <footer className="mt-20 border-t border-slate-200/80 bg-slate-950 text-slate-200">
    <div className="mx-auto grid max-w-7xl gap-10 px-4 py-14 sm:px-6 lg:grid-cols-[1.2fr_repeat(3,minmax(0,1fr))] lg:px-8">
      <div>
        <div className="mb-4 flex items-center gap-3">
          <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-white/10 text-lg">
            📚
          </div>
          <div>
            <h3 className="font-display text-2xl font-bold text-white">BookNest</h3>
            <p className="text-sm text-slate-400">Discover. Read. Belong.</p>
          </div>
        </div>
        <p className="max-w-sm text-sm leading-7 text-slate-400">
          A cozy home for readers to discover standout titles, build wishlists, and order books with confidence.
        </p>
      </div>

      <div className="space-y-4">
        <h4 className="font-display text-lg font-semibold text-white">Shop</h4>
        <div className="flex flex-col gap-3 text-sm text-slate-400">
          <Link to="/books" className="transition hover:text-white">All Books</Link>
          <Link to="/books/genre/Fiction" className="transition hover:text-white">Fiction</Link>
          <Link to="/books/genre/Science" className="transition hover:text-white">Science</Link>
          <Link to="/books/genre/History" className="transition hover:text-white">History</Link>
        </div>
      </div>

      <div className="space-y-4">
        <h4 className="font-display text-lg font-semibold text-white">Account</h4>
        <div className="flex flex-col gap-3 text-sm text-slate-400">
          <Link to="/profile" className="transition hover:text-white">Profile</Link>
          <Link to="/orders" className="transition hover:text-white">My Orders</Link>
          <Link to="/wallet" className="transition hover:text-white">Wallet</Link>
          <Link to="/wishlist" className="transition hover:text-white">Wishlist</Link>
        </div>
      </div>

      <div className="space-y-4">
        <h4 className="font-display text-lg font-semibold text-white">Help</h4>
        <div className="flex flex-col gap-3 text-sm text-slate-400">
          <a href="#" className="transition hover:text-white">Contact Us</a>
          <a href="#" className="transition hover:text-white">FAQs</a>
          <a href="#" className="transition hover:text-white">Return Policy</a>
          <a href="#" className="transition hover:text-white">Privacy Policy</a>
        </div>
      </div>
    </div>

    <div className="border-t border-white/10">
      <div className="mx-auto flex max-w-7xl flex-col gap-2 px-4 py-5 text-sm text-slate-400 sm:px-6 lg:flex-row lg:items-center lg:justify-between lg:px-8">
        <p>© 2026 BookNest. All rights reserved.</p>
        <p>Built with React and Spring Boot.</p>
      </div>
    </div>
  </footer>
);
export default Footer;

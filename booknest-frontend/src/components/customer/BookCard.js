// BookCard.js - Reusable book card shown on listings pages
import React from 'react';
import { useNavigate } from 'react-router-dom';
import { FiArrowRight, FiStar } from 'react-icons/fi';
import './BookCard.css';

/**
 * BookCard - displays a book's cover, title, author, price, and rating.
 * Clicking the card navigates to the book's detail page.
 *
 * Props:
 *   book - the book object from the API
 */
const BookCard = ({ book }) => {
  const navigate = useNavigate();

  // Generate star string from numeric rating (e.g. 4.2 → "★★★★☆")
  const renderStars = (rating) => {
    const full  = Math.floor(rating);
    const empty = 5 - Math.ceil(rating);
    return '★'.repeat(full) + (rating % 1 >= 0.5 ? '½' : '') + '☆'.repeat(empty);
  };

  const placeholderImg = `https://via.placeholder.com/300x400/2c3e50/ffffff?text=${encodeURIComponent(book.title?.substring(0,10) || 'Book')}`;

  return (
    <div
      className="group cursor-pointer overflow-hidden rounded-[1.75rem] border border-white/70 bg-white/90 shadow-card transition duration-300 hover:-translate-y-1.5 hover:shadow-soft"
      onClick={() => navigate(`/books/${book.bookId}`)}
    >
      <div className="relative overflow-hidden bg-slate-100">
        <img
          src={book.coverImageUrl || placeholderImg}
          alt={book.title}
          className="h-72 w-full object-cover transition duration-500 group-hover:scale-105"
          onError={e => { e.target.src = placeholderImg; }}
        />
        {book.stock === 0 && (
          <span className="absolute left-4 top-4 rounded-full bg-rose-500 px-3 py-1 text-xs font-semibold text-white shadow-lg">
            Out of Stock
          </span>
        )}
        {book.featured && (
          <span className="absolute right-4 top-4 rounded-full bg-amber-400 px-3 py-1 text-xs font-semibold text-slate-950 shadow-lg">
            Featured
          </span>
        )}
      </div>

      <div className="space-y-4 p-5">
        <div className="flex items-center justify-between gap-3">
          <p className="rounded-full bg-teal-50 px-3 py-1 text-xs font-semibold uppercase tracking-[0.2em] text-teal-700">
            {book.genre || 'General'}
          </p>
          {book.rating > 0 && (
            <div className="inline-flex items-center gap-1 rounded-full bg-amber-50 px-2.5 py-1 text-xs font-semibold text-amber-700">
              <FiStar className="fill-current" />
              {book.rating?.toFixed(1)}
            </div>
          )}
        </div>

        <div>
          <h3 className="min-h-[3.5rem] text-lg font-bold tracking-tight text-slate-950" title={book.title}>
            {book.title}
          </h3>
          <p className="mt-1 text-sm text-slate-500">by {book.author}</p>
        </div>

        {book.rating > 0 && (
          <div className="flex items-center gap-2 text-sm text-slate-500">
            <span className="text-amber-500">{renderStars(book.rating)}</span>
            <span>({book.reviewCount || 0} reviews)</span>
          </div>
        )}

        <div className="flex items-center justify-between gap-3 border-t border-slate-100 pt-4">
          <div>
            <p className="text-xs uppercase tracking-[0.2em] text-slate-400">Price</p>
            <span className="text-2xl font-bold tracking-tight text-slate-950">₹{book.price?.toFixed(2)}</span>
          </div>
          <button
            className="inline-flex items-center gap-2 rounded-full bg-slate-900 px-4 py-2.5 text-sm font-semibold text-white transition hover:bg-teal-700"
            onClick={e => {
              e.stopPropagation(); // Don't navigate when clicking button
              navigate(`/books/${book.bookId}`);
            }}
          >
            View
            <FiArrowRight />
          </button>
        </div>
      </div>
    </div>
  );
};

export default BookCard;

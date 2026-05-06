// BookDetailPage.js - Full book page with reviews and add-to-cart
import React, { useState, useEffect } from 'react';
import { Link, useParams, useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { bookAPI, cartAPI, wishlistAPI, reviewAPI } from '../../services/api';
import { useAuth } from '../../context/AuthContext';
import LoadingSkeleton from '../../components/common/LoadingSkeleton';
import './BookDetailPage.css';

const BookDetailPage = () => {
  const { id } = useParams();
  const navigate = useNavigate();
  const { user, isLoggedIn } = useAuth();

  const [book, setBook] = useState(null);
  const [reviews, setReviews] = useState([]);
  const [avgRating, setAvgRating] = useState(null);
  const [loading, setLoading] = useState(true);
  const [qty, setQty] = useState(1);
  const [adding, setAdding] = useState(false);
  const [myReview, setMyReview] = useState({ rating: 5, comment: '' });
  const [submitting, setSubmitting] = useState(false);

  const loadReviews = async () => {
    const [reviewRes, avgRes] = await Promise.all([
      reviewAPI.getByBook(id),
      reviewAPI.getAvgRating(id),
    ]);
    setReviews(reviewRes.data);
    setAvgRating(avgRes.data.averageRating);
  };

  useEffect(() => {
    Promise.all([
      bookAPI.getBookById(id),
      reviewAPI.getByBook(id),
      reviewAPI.getAvgRating(id),
    ]).then(([bookRes, reviewRes, avgRes]) => {
      setBook(bookRes.data);
      setReviews(reviewRes.data);
      setAvgRating(avgRes.data.averageRating);
    }).catch(() => navigate('/books'))
      .finally(() => setLoading(false));
  }, [id]);

  const renderStars = (rating) => {
    return Array.from({ length: 5 }, (_, i) => (
      <span key={i} className={`${i < rating ? 'text-amber-500' : 'text-slate-200'} text-xl`}>★</span>
    ));
  };

  const addToCart = async () => {
    if (!isLoggedIn()) { toast.error('Please login to add to cart'); navigate('/login'); return; }
    setAdding(true);
    try {
      await cartAPI.addItem(user.userId, {
        bookId: book.bookId, bookTitle: book.title,
        price: book.price, coverImageUrl: book.coverImageUrl,
        author: book.author, quantity: qty
      });
      toast.success(`${book.title} added to cart! 🛒`);
    } catch (err) {
      toast.error(err.response?.data?.error || 'Failed to add to cart');
    } finally { setAdding(false); }
  };

  const addToWishlist = async () => {
    if (!isLoggedIn()) { toast.error('Please login to use wishlist'); navigate('/login'); return; }
    try {
      await wishlistAPI.addBook(user.userId, {
        bookId: book.bookId, bookTitle: book.title,
        author: book.author, coverImageUrl: book.coverImageUrl, bookPrice: book.price
      });
      toast.success('Added to wishlist ❤️');
    } catch (err) {
      toast.error(err.response?.data?.error || 'Already in wishlist');
    }
  };

  const submitReview = async (e) => {
    e.preventDefault();
    if (!isLoggedIn()) { toast.error('Please login to review'); return; }
    setSubmitting(true);
    try {
      await reviewAPI.addReview({
        bookId: parseInt(id), userId: user.userId,
        userName: user.fullName, rating: myReview.rating,
        comment: myReview.comment, verified: true
      });
      await loadReviews();
      toast.success('Review submitted and sent for approval.');
      setMyReview({ rating: 5, comment: '' });
    } catch (err) {
      toast.error(err.response?.data?.error || 'Failed to submit review');
    } finally { setSubmitting(false); }
  };

  if (loading) return <LoadingSkeleton type="detail" />;
  if (!book) return <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8"><p>Book not found.</p></div>;

  const placeholder = `https://via.placeholder.com/400x550/2c3e50/ffffff?text=${encodeURIComponent(book.title?.substring(0,12) || 'Book')}`;

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
      <div className="grid gap-8 lg:grid-cols-[0.88fr_1.12fr] lg:items-start">
        <div className="rounded-[2rem] border border-white/70 bg-white/85 p-5 shadow-soft backdrop-blur">
          <img
            src={book.coverImageUrl || placeholder}
            alt={book.title}
            className="h-[420px] w-full rounded-[1.5rem] object-cover shadow-card sm:h-[520px]"
            onError={e => { e.target.src = placeholder; }}
          />
          <div className="mt-6 space-y-4">
            <div className="inline-flex items-center rounded-full border border-slate-200 bg-slate-50 p-1 shadow-sm">
              <button className="flex h-11 w-11 items-center justify-center rounded-full text-lg text-slate-700 transition hover:bg-white" onClick={() => setQty(q => Math.max(1, q - 1))}>−</button>
              <span className="min-w-[3rem] text-center text-sm font-semibold text-slate-900">{qty}</span>
              <button className="flex h-11 w-11 items-center justify-center rounded-full text-lg text-slate-700 transition hover:bg-white" onClick={() => setQty(q => Math.min(book.stock, q + 1))}>+</button>
            </div>
            <button className="w-full rounded-full bg-slate-900 px-6 py-3.5 text-sm font-semibold text-white transition hover:-translate-y-0.5 hover:bg-teal-700 disabled:cursor-not-allowed disabled:opacity-60" onClick={addToCart} disabled={adding || book.stock === 0}>
              {book.stock === 0 ? 'Out of Stock' : adding ? 'Adding...' : 'Add to Cart'}
            </button>
            <button className="w-full rounded-full border border-slate-200 bg-white px-6 py-3.5 text-sm font-semibold text-slate-700 transition hover:border-slate-300 hover:text-slate-950" onClick={addToWishlist}>
              Add to Wishlist
            </button>
          </div>
        </div>

        <div className="rounded-[2rem] border border-white/70 bg-white/85 p-6 shadow-soft backdrop-blur sm:p-8">
          <div className="mb-4 flex flex-wrap items-center gap-3">
            <span className="rounded-full bg-teal-50 px-4 py-2 text-xs font-semibold uppercase tracking-[0.2em] text-teal-700">{book.genre}</span>
            <span className={`rounded-full px-4 py-2 text-xs font-semibold uppercase tracking-[0.2em] ${book.stock > 0 ? 'bg-emerald-50 text-emerald-700' : 'bg-rose-50 text-rose-700'}`}>
              {book.stock > 0 ? `In Stock (${book.stock})` : 'Out of Stock'}
            </span>
          </div>

          <h1 className="font-display text-4xl font-bold tracking-tight text-slate-950">{book.title}</h1>
          <p className="mt-3 text-lg text-slate-500">
            by{' '}
            <Link to={`/books?author=${encodeURIComponent(book.author)}`} className="font-semibold text-teal-700 hover:text-teal-800">
              {book.author}
            </Link>
          </p>

          {(book.rating > 0 || avgRating > 0) && (
            <div className="mt-5 flex flex-wrap items-center gap-3">
              <div className="flex items-center gap-1">{renderStars(Math.round(avgRating || book.rating || 0))}</div>
              <span className="text-sm text-slate-500">{(avgRating || book.rating || 0)?.toFixed?.(1) || '0.0'} / 5 ({book.reviewCount || reviews.length} reviews)</span>
            </div>
          )}

          <div className="mt-6 rounded-[1.5rem] bg-slate-950 p-5 text-white">
            <p className="text-sm uppercase tracking-[0.2em] text-slate-300">Price</p>
            <p className="mt-1 text-4xl font-bold tracking-tight">₹{book.price?.toFixed(2)}</p>
          </div>

          <div className="mt-6 grid gap-3 sm:grid-cols-2">
            {book.publisher && <div className="rounded-[1.25rem] bg-slate-50 p-4 text-sm text-slate-600"><span className="block text-xs uppercase tracking-[0.2em] text-slate-400">Publisher</span><span className="mt-2 block font-medium text-slate-900">{book.publisher}</span></div>}
            {book.publishedDate && <div className="rounded-[1.25rem] bg-slate-50 p-4 text-sm text-slate-600"><span className="block text-xs uppercase tracking-[0.2em] text-slate-400">Published</span><span className="mt-2 block font-medium text-slate-900">{book.publishedDate}</span></div>}
            {book.pages && <div className="rounded-[1.25rem] bg-slate-50 p-4 text-sm text-slate-600"><span className="block text-xs uppercase tracking-[0.2em] text-slate-400">Format</span><span className="mt-2 block font-medium text-slate-900">{book.pages} pages{book.language ? ` • ${book.language}` : ''}</span></div>}
            {book.isbn && <div className="rounded-[1.25rem] bg-slate-50 p-4 text-sm text-slate-600"><span className="block text-xs uppercase tracking-[0.2em] text-slate-400">ISBN</span><span className="mt-2 block font-medium text-slate-900">{book.isbn}</span></div>}
          </div>

          {book.description && (
            <div className="mt-8">
              <h3 className="font-display text-2xl font-bold tracking-tight text-slate-950">About this book</h3>
              <p className="mt-3 text-sm leading-8 text-slate-600">{book.description}</p>
            </div>
          )}
        </div>
      </div>

      <div className="mt-10 space-y-6">
        <div>
          <p className="text-sm font-semibold uppercase tracking-[0.25em] text-teal-700">Reviews</p>
          <h2 className="font-display text-3xl font-bold tracking-tight text-slate-950">Customer Reviews ({reviews.length})</h2>
        </div>

        {isLoggedIn() && (
          <div className="rounded-[2rem] border border-white/70 bg-white/85 p-6 shadow-card backdrop-blur sm:p-8">
            <h3 className="font-display text-2xl font-bold text-slate-950">Write a review</h3>
            <form onSubmit={submitReview} className="mt-5 space-y-5">
              <div>
                <label className="mb-2 block text-sm font-medium text-slate-700">Your Rating</label>
                <div className="flex items-center gap-2">
                  {[1, 2, 3, 4, 5].map(s => (
                    <span
                      key={s}
                      className={`cursor-pointer text-4xl transition ${s <= myReview.rating ? 'text-amber-500' : 'text-slate-200 hover:text-amber-300'}`}
                      onClick={() => setMyReview(r => ({ ...r, rating: s }))}
                    >
                      ★
                    </span>
                  ))}
                </div>
              </div>
              <div>
                <label className="mb-2 block text-sm font-medium text-slate-700">Your Review</label>
                <textarea
                  className="min-h-[140px] w-full rounded-[1.5rem] border border-slate-200 bg-slate-50 px-4 py-3.5 text-sm text-slate-700 outline-none transition focus:border-teal-500 focus:bg-white focus:ring-4 focus:ring-teal-100"
                  rows={4}
                  value={myReview.comment}
                  onChange={e => setMyReview(r => ({ ...r, comment: e.target.value }))}
                  placeholder="Share your thoughts about this book..."
                  required
                />
              </div>
              <button type="submit" className="rounded-full bg-slate-900 px-6 py-3.5 text-sm font-semibold text-white transition hover:bg-teal-700 disabled:cursor-not-allowed disabled:opacity-70" disabled={submitting}>
                {submitting ? 'Submitting...' : 'Submit Review'}
              </button>
            </form>
          </div>
        )}

        {reviews.length === 0 ? (
          <div className="rounded-[2rem] border border-dashed border-slate-300 bg-white/70 px-6 py-14 text-center shadow-sm">
            <p className="font-display text-2xl font-bold text-slate-950">No reviews yet</p>
            <p className="mt-2 text-sm text-slate-500">Be the first to share what you thought about this book.</p>
          </div>
        ) : (
          <div className="grid gap-4">
            {reviews.map(r => (
              <div key={r.reviewId} className="rounded-[1.75rem] border border-white/70 bg-white/85 p-5 shadow-card backdrop-blur">
                <div className="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
                  <div>
                    <div className="flex flex-wrap items-center gap-2">
                      <strong className="text-slate-950">{r.userName || 'Anonymous'}</strong>
                      {r.verified && <span className="rounded-full bg-emerald-50 px-3 py-1 text-xs font-semibold text-emerald-700">Verified Purchase</span>}
                    </div>
                    <div className="mt-2 flex items-center gap-1">{renderStars(r.rating)}</div>
                  </div>
                  <span className="text-sm text-slate-400">{new Date(r.reviewDate).toLocaleDateString('en-IN', { year:'numeric', month:'short', day:'numeric' })}</span>
                </div>
                <p className="mt-4 text-sm leading-7 text-slate-600">{r.comment}</p>
              </div>
            ))}
          </div>
        )}
      </div>
    </div>
  );
};

export default BookDetailPage;

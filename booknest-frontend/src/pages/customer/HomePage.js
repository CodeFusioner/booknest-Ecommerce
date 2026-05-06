// HomePage.js - Landing page with hero, featured books, new arrivals
import React, { useState, useEffect } from 'react';
import { useNavigate, Link } from 'react-router-dom';
import { bookAPI } from '../../services/api';
import LoadingSkeleton from '../../components/common/LoadingSkeleton';
import BookCard from '../../components/customer/BookCard';
import './HomePage.css';

const HomePage = () => {
  const navigate = useNavigate();
  const [featured, setFeatured] = useState([]);
  const [newArrivals, setNewArrivals] = useState([]);
  const [topRated, setTopRated] = useState([]);
  const [genres, setGenres] = useState([]);
  const [searchQ, setSearchQ] = useState('');
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      bookAPI.getFeatured(),
      bookAPI.getNewArrivals(),
      bookAPI.getTopRated(),
      bookAPI.getAllGenres(),
    ]).then(([feat, newArr, top, gen]) => {
      setFeatured(feat.data.slice(0, 4));
      setNewArrivals(newArr.data.slice(0, 8));
      setTopRated(top.data.slice(0, 4));
      setGenres(gen.data.slice(0, 8));
    }).catch(console.error)
      .finally(() => setLoading(false));
  }, []);

  const handleSearch = (e) => {
    e.preventDefault();
    if (searchQ.trim()) navigate(`/books?q=${encodeURIComponent(searchQ)}`);
  };

  if (loading) {
    return (
      <div className="space-y-10 py-6">
        <LoadingSkeleton type="hero" />
        <div className="mx-auto max-w-7xl px-4 sm:px-6 lg:px-8">
          <LoadingSkeleton count={8} />
        </div>
      </div>
    );
  }

  return (
    <div className="pb-10">
      <section className="mx-auto max-w-7xl px-4 pt-8 sm:px-6 lg:px-8">
        <div className="overflow-hidden rounded-[2.25rem] border border-white/70 bg-[linear-gradient(135deg,#0f172a_0%,#134e4a_54%,#f97316_160%)] px-6 py-10 text-white shadow-soft sm:px-10 lg:grid lg:grid-cols-[1.15fr_0.85fr] lg:items-center lg:gap-12 lg:px-14 lg:py-16">
          <div>
            <div className="mb-5 inline-flex rounded-full border border-white/15 bg-white/10 px-4 py-2 text-xs font-semibold uppercase tracking-[0.3em] text-slate-100">
              Curated for modern readers
            </div>
            <h1 className="font-display text-4xl font-bold leading-tight tracking-tight sm:text-5xl lg:text-6xl">
              Discover your next
              <span className="block text-amber-300">favourite book</span>
            </h1>
            <p className="mt-5 max-w-2xl text-base leading-8 text-slate-200 sm:text-lg">
              Thousands of titles, standout pricing, and a calmer way to browse the stories you will want to keep.
            </p>
            <form className="mt-8 flex flex-col gap-3 sm:flex-row" onSubmit={handleSearch}>
              <div className="flex-1 rounded-full border border-white/15 bg-white/95 px-5 py-4 shadow-lg">
                <input
                  type="text"
                  value={searchQ}
                  onChange={e => setSearchQ(e.target.value)}
                  placeholder="Search books, authors, ISBN..."
                  className="w-full border-0 bg-transparent text-sm text-slate-800 outline-none placeholder:text-slate-400"
                />
              </div>
              <button type="submit" className="rounded-full bg-white px-6 py-4 text-sm font-semibold text-slate-950 transition hover:-translate-y-0.5 hover:bg-slate-100">
                Search Catalog
              </button>
            </form>
            <div className="mt-5 flex flex-wrap items-center gap-3">
              <Link to="/books" className="rounded-full bg-white/10 px-5 py-3 text-sm font-semibold text-white transition hover:bg-white/20">
                Browse All Books
              </Link>
              <div className="rounded-full border border-white/15 bg-white/10 px-5 py-3 text-sm text-slate-100">
                10,000+ books across every major genre
              </div>
            </div>
          </div>

          <div className="mt-10 grid gap-4 sm:grid-cols-2 lg:mt-0">
            {[
              { stat: '4.8/5', label: 'Reader satisfaction' },
              { stat: '48h', label: 'Fastest dispatch window' },
              { stat: '500+', label: 'Fresh releases monthly' },
              { stat: '24/7', label: 'Order tracking access' },
            ].map((item) => (
              <div key={item.label} className="rounded-[1.75rem] border border-white/10 bg-white/10 p-5 backdrop-blur">
                <p className="font-display text-3xl font-bold text-white">{item.stat}</p>
                <p className="mt-2 text-sm text-slate-200">{item.label}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {genres.length > 0 && (
        <section className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
          <div className="mb-5">
            <p className="text-sm font-semibold uppercase tracking-[0.25em] text-teal-700">Explore faster</p>
            <h2 className="font-display text-3xl font-bold tracking-tight text-slate-950">Browse by genre</h2>
          </div>
          <div className="flex flex-wrap gap-3">
            {genres.map(g => (
              <Link
                key={g}
                to={`/books?genre=${encodeURIComponent(g)}`}
                className="rounded-full border border-slate-200 bg-white px-4 py-2.5 text-sm font-medium text-slate-700 shadow-sm transition hover:-translate-y-0.5 hover:border-teal-200 hover:text-teal-700"
              >
                {g}
              </Link>
            ))}
          </div>
        </section>
      )}

      {featured.length > 0 && (
        <section className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
          <div className="mb-6 flex items-end justify-between gap-4">
            <div>
              <p className="text-sm font-semibold uppercase tracking-[0.25em] text-orange-600">Editor picks</p>
              <h2 className="font-display text-3xl font-bold tracking-tight text-slate-950">Featured books</h2>
            </div>
            <Link to="/books" className="text-sm font-semibold text-slate-700 transition hover:text-teal-700">See all</Link>
          </div>
          <div className="grid gap-6 sm:grid-cols-2 xl:grid-cols-4">
            {featured.map(book => <BookCard key={book.bookId} book={book} />)}
          </div>
        </section>
      )}

      {newArrivals.length > 0 && (
        <section className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
          <div className="mb-6 flex items-end justify-between gap-4">
            <div>
              <p className="text-sm font-semibold uppercase tracking-[0.25em] text-sky-700">Just landed</p>
              <h2 className="font-display text-3xl font-bold tracking-tight text-slate-950">New arrivals</h2>
            </div>
            <Link to="/books" className="text-sm font-semibold text-slate-700 transition hover:text-teal-700">See all</Link>
          </div>
          <div className="grid gap-6 sm:grid-cols-2 xl:grid-cols-4">
            {newArrivals.slice(0, 8).map(book => <BookCard key={book.bookId} book={book} />)}
          </div>
        </section>
      )}

      {topRated.length > 0 && (
        <section className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
          <div className="mb-6 flex items-end justify-between gap-4">
            <div>
              <p className="text-sm font-semibold uppercase tracking-[0.25em] text-amber-600">Loved by readers</p>
              <h2 className="font-display text-3xl font-bold tracking-tight text-slate-950">Top rated</h2>
            </div>
            <Link to="/books" className="text-sm font-semibold text-slate-700 transition hover:text-teal-700">See all</Link>
          </div>
          <div className="grid gap-6 sm:grid-cols-2 xl:grid-cols-4">
            {topRated.map(book => <BookCard key={book.bookId} book={book} />)}
          </div>
        </section>
      )}

      <section className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
        <div className="overflow-hidden rounded-[2rem] border border-white/70 bg-white/85 px-6 py-8 shadow-soft backdrop-blur sm:px-8 lg:px-10">
          <div className="mb-8 flex flex-col gap-3 sm:flex-row sm:items-end sm:justify-between">
            <div>
              <p className="text-sm font-semibold uppercase tracking-[0.25em] text-teal-700">Why BookNest</p>
              <h2 className="font-display text-3xl font-bold tracking-tight text-slate-950">A cleaner way to shop for books</h2>
            </div>
            <p className="max-w-xl text-sm leading-7 text-slate-500">
              Everything you need for a dependable reading experience, from discovery to delivery.
            </p>
          </div>
          <div className="grid gap-5 md:grid-cols-2 xl:grid-cols-4">
            {[
              { icon:'📦', title:'Fast Delivery', desc:'Get your books delivered in 2-5 business days' },
              { icon:'💳', title:'Secure Payments', desc:'Pay safely via Razorpay, wallet, or Cash on Delivery' },
              { icon:'🔄', title:'Easy Returns', desc:'Hassle-free returns within 7 days of delivery' },
              { icon:'📚', title:'Huge Collection', desc:'Over 10,000 books across all genres' },
            ].map(f => (
              <div key={f.title} className="rounded-[1.5rem] border border-slate-100 bg-slate-50/80 p-5 transition hover:-translate-y-1 hover:bg-white hover:shadow-card">
                <div className="mb-4 flex h-12 w-12 items-center justify-center rounded-2xl bg-white text-2xl shadow-sm">
                  {f.icon}
                </div>
                <h3 className="text-lg font-semibold text-slate-950">{f.title}</h3>
                <p className="mt-2 text-sm leading-7 text-slate-500">{f.desc}</p>
              </div>
            ))}
          </div>
        </div>
      </section>
    </div>
  );
};

export default HomePage;

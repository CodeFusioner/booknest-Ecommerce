// BooksPage.js - Browse all books with search and genre/author filtering
import React, { useState, useEffect } from 'react';
import { useSearchParams } from 'react-router-dom';
import { bookAPI } from '../../services/api';
import LoadingSkeleton from '../../components/common/LoadingSkeleton';
import BookCard from '../../components/customer/BookCard';
import './BooksPage.css';

const BooksPage = () => {
  const [searchParams] = useSearchParams();

  const urlSearch = searchParams.get('q') || '';
  const urlGenre = searchParams.get('genre') || '';
  const urlAuthor = searchParams.get('author') || '';

  const [books, setBooks] = useState([]);
  const [genres, setGenres] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState(urlSearch);
  const [activeGenre, setActiveGenre] = useState(urlGenre);
  const [activeAuthor, setActiveAuthor] = useState(urlAuthor);
  const [sortBy, setSortBy] = useState('newest');

  useEffect(() => {
    setSearch(urlSearch);
    setActiveGenre(urlGenre);
    setActiveAuthor(urlAuthor);
  }, [urlSearch, urlGenre, urlAuthor]);

  useEffect(() => {
    bookAPI.getAllGenres().then(r => setGenres(r.data)).catch(console.error);
  }, []);

  useEffect(() => {
    setLoading(true);
    const fetchBooks = async () => {
      try {
        let res;
        if (search.trim()) res = await bookAPI.searchBooks(search);
        else if (activeAuthor) res = await bookAPI.getByAuthor(activeAuthor);
        else if (activeGenre) res = await bookAPI.getByGenre(activeGenre);
        else res = await bookAPI.getAllBooks();
        setBooks(res.data);
      } catch (e) {
        console.error(e);
      } finally {
        setLoading(false);
      }
    };
    fetchBooks();
  }, [search, activeGenre, activeAuthor]);

  const sorted = [...books].sort((a, b) => {
    if (sortBy === 'price-asc') return a.price - b.price;
    if (sortBy === 'price-desc') return b.price - a.price;
    if (sortBy === 'rating') return b.rating - a.rating;
    if (sortBy === 'title') return a.title.localeCompare(b.title);
    return new Date(b.addedAt) - new Date(a.addedAt);
  });

  const handleSearchSubmit = (e) => {
    e.preventDefault();
    setActiveGenre('');
    setActiveAuthor('');
  };

  const handleGenreClick = (g) => {
    setActiveGenre(g === activeGenre ? '' : g);
    setActiveAuthor('');
    setSearch('');
  };

  const clearFilters = () => {
    setSearch('');
    setActiveGenre('');
    setActiveAuthor('');
  };

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
      <div className="mb-8 overflow-hidden rounded-[2rem] border border-white/70 bg-white/85 p-6 shadow-soft backdrop-blur sm:p-8">
        <div className="flex flex-col gap-6 lg:flex-row lg:items-end lg:justify-between">
          <div>
            <p className="text-sm font-semibold uppercase tracking-[0.25em] text-teal-700">Catalog</p>
            <h1 className="font-display text-4xl font-bold tracking-tight text-slate-950">Browse books</h1>
            <p className="mt-2 text-sm text-slate-500 sm:text-base">
              {books.length} book{books.length !== 1 ? 's' : ''} found
              {activeGenre && ` in "${activeGenre}"`}
              {activeAuthor && ` by "${activeAuthor}"`}
              {search && ` for "${search}"`}
            </p>
          </div>

          <form onSubmit={handleSearchSubmit} className="flex w-full flex-col gap-3 sm:flex-row lg:max-w-xl">
            <input
              type="text"
              value={search}
              onChange={e => setSearch(e.target.value)}
              placeholder="Search by title, author, ISBN..."
              className="w-full rounded-full border border-slate-200 bg-slate-50 px-5 py-3.5 text-sm text-slate-700 outline-none transition focus:border-teal-500 focus:bg-white focus:ring-4 focus:ring-teal-100"
            />
            {(search || activeGenre || activeAuthor) && (
              <button
                type="button"
                className="rounded-full border border-slate-200 bg-white px-5 py-3 text-sm font-semibold text-slate-700 transition hover:border-slate-300 hover:text-slate-950"
                onClick={clearFilters}
              >
                Clear
              </button>
            )}
          </form>
        </div>

        <div className="mt-6 flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
          <div className="flex flex-wrap gap-3">
            <button
              className={`rounded-full px-4 py-2.5 text-sm font-medium transition ${!activeGenre ? 'bg-slate-900 text-white shadow-lg shadow-slate-900/10' : 'border border-slate-200 bg-white text-slate-700 hover:border-teal-200 hover:text-teal-700'}`}
              onClick={() => handleGenreClick('')}
            >
              All
            </button>
            {genres.map(g => (
              <button
                key={g}
                className={`rounded-full px-4 py-2.5 text-sm font-medium transition ${activeGenre === g ? 'bg-teal-600 text-white shadow-lg shadow-teal-600/20' : 'border border-slate-200 bg-white text-slate-700 hover:border-teal-200 hover:text-teal-700'}`}
                onClick={() => handleGenreClick(g)}
              >
                {g}
              </button>
            ))}
          </div>

          <div className="flex items-center gap-3">
            <span className="text-sm text-slate-500">{sorted.length} results</span>
            <select
              className="rounded-full border border-slate-200 bg-white px-4 py-3 text-sm text-slate-700 outline-none transition focus:border-teal-500"
              value={sortBy}
              onChange={e => setSortBy(e.target.value)}
            >
              <option value="newest">Newest First</option>
              <option value="price-asc">Price: Low to High</option>
              <option value="price-desc">Price: High to Low</option>
              <option value="rating">Highest Rated</option>
              <option value="title">A → Z</option>
            </select>
          </div>
        </div>
      </div>

      {loading ? (
        <LoadingSkeleton count={8} />
      ) : sorted.length === 0 ? (
        <div className="rounded-[2rem] border border-dashed border-slate-300 bg-white/70 px-6 py-16 text-center shadow-sm">
          <p className="font-display text-2xl font-bold text-slate-900">No books found</p>
          <p className="mt-2 text-sm text-slate-500">Try a different search term or switch to another genre or author.</p>
        </div>
      ) : (
        <div className="grid gap-6 sm:grid-cols-2 xl:grid-cols-4">
          {sorted.map(book => <BookCard key={book.bookId} book={book} />)}
        </div>
      )}
    </div>
  );
};

export default BooksPage;

// AdminInventory.js - Monitor and update book stock levels
import React, { useState, useEffect } from 'react';
import toast from 'react-hot-toast';
import { bookAPI } from '../../services/api';

const AdminInventory = () => {
  const [books, setBooks]     = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch]   = useState('');
  const [filter, setFilter]   = useState('ALL'); // ALL | LOW | OUT
  // Map of bookId → qty input value for inline stock update
  const [stockInputs, setStockInputs] = useState({});

  useEffect(() => {
    bookAPI.getAllBooks()
      .then(r => setBooks(r.data))
      .finally(() => setLoading(false));
  }, []);

  const updateStock = async (bookId, currentStock) => {
    const delta = parseInt(stockInputs[bookId]);
    if (isNaN(delta)) { toast.error('Enter a valid quantity'); return; }
    try {
      // delta is the CHANGE: positive = add, negative = remove
      await bookAPI.updateStock(bookId, delta);
      setBooks(b => b.map(x =>
        x.bookId === bookId ? { ...x, stock: Math.max(0, x.stock + delta) } : x
      ));
      setStockInputs(s => ({ ...s, [bookId]: '' }));
      toast.success('Stock updated');
    } catch (err) {
      toast.error(err.response?.data?.error || 'Stock update failed');
    }
  };

  const filtered = books
    .filter(b => {
      if (filter === 'OUT') return b.stock === 0;
      if (filter === 'LOW') return b.stock > 0 && b.stock <= 5;
      return true;
    })
    .filter(b =>
      b.title?.toLowerCase().includes(search.toLowerCase()) ||
      b.author?.toLowerCase().includes(search.toLowerCase())
    );

  const outCount = books.filter(b => b.stock === 0).length;
  const lowCount = books.filter(b => b.stock > 0 && b.stock <= 5).length;

  if (loading) return <div className="loading-wrap"><div className="spinner"/></div>;

  return (
    <div className="admin-page container page-pad">
      <h1 className="page-title">📉 Inventory Management</h1>

      {/* Summary badges */}
      <div style={{ display: 'flex', gap: 16, marginBottom: 24 }}>
        <div className="card card-body" style={{ textAlign: 'center', minWidth: 140 }}>
          <div style={{ fontSize: '1.6rem', fontWeight: 800 }}>{books.length}</div>
          <div style={{ color: 'var(--text-muted)', fontSize: '0.85rem' }}>Total Books</div>
        </div>
        <div className="card card-body" style={{ textAlign: 'center', minWidth: 140, borderLeft: '4px solid #f39c12' }}>
          <div style={{ fontSize: '1.6rem', fontWeight: 800, color: '#f39c12' }}>{lowCount}</div>
          <div style={{ color: 'var(--text-muted)', fontSize: '0.85rem' }}>Low Stock (≤5)</div>
        </div>
        <div className="card card-body" style={{ textAlign: 'center', minWidth: 140, borderLeft: '4px solid var(--secondary)' }}>
          <div style={{ fontSize: '1.6rem', fontWeight: 800, color: 'var(--secondary)' }}>{outCount}</div>
          <div style={{ color: 'var(--text-muted)', fontSize: '0.85rem' }}>Out of Stock</div>
        </div>
      </div>

      {/* Filters + search */}
      <div style={{ display: 'flex', gap: 12, marginBottom: 20, flexWrap: 'wrap' }}>
        <input
          className="form-control"
          style={{ maxWidth: 320 }}
          placeholder="Search books..."
          value={search}
          onChange={e => setSearch(e.target.value)}
        />
        {[
          { value: 'ALL', label: 'All' },
          { value: 'LOW', label: '⚠️ Low Stock' },
          { value: 'OUT', label: '❌ Out of Stock' },
        ].map(f => (
          <button
            key={f.value}
            className={`btn btn-sm ${filter === f.value ? 'btn-primary' : 'btn-outline'}`}
            onClick={() => setFilter(f.value)}
          >
            {f.label}
          </button>
        ))}
      </div>

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>Cover</th>
              <th>Title</th>
              <th>Author</th>
              <th>Genre</th>
              <th>Current Stock</th>
              <th>Add / Remove Stock</th>
            </tr>
          </thead>
          <tbody>
            {filtered.map(book => (
              <tr key={book.bookId}>
                <td>
                  <img
                    src={book.coverImageUrl || `https://via.placeholder.com/40x55/2c3e50/fff?text=B`}
                    alt=""
                    style={{ width: 36, height: 50, objectFit: 'cover', borderRadius: 4 }}
                  />
                </td>
                <td style={{ maxWidth: 200 }}>
                  <strong style={{
                    display: 'block', whiteSpace: 'nowrap',
                    overflow: 'hidden', textOverflow: 'ellipsis'
                  }}>
                    {book.title}
                  </strong>
                </td>
                <td style={{ fontSize: '0.88rem' }}>{book.author}</td>
                <td>
                  <span className="badge badge-primary">{book.genre}</span>
                </td>
                <td>
                  <span className={`badge ${
                    book.stock === 0   ? 'badge-danger'  :
                    book.stock <= 5    ? 'badge-warning' : 'badge-success'
                  }`}>
                    {book.stock === 0 ? '❌ Out of Stock' : `${book.stock} units`}
                  </span>
                </td>
                <td>
                  {/* Inline stock adjustment */}
                  <div style={{ display: 'flex', gap: 6, alignItems: 'center' }}>
                    <input
                      type="number"
                      className="form-control"
                      style={{ width: 90, padding: '6px 10px', fontSize: '0.88rem' }}
                      placeholder="±qty"
                      value={stockInputs[book.bookId] || ''}
                      onChange={e => setStockInputs(s => ({
                        ...s, [book.bookId]: e.target.value
                      }))}
                    />
                    <button
                      className="btn btn-sm btn-success"
                      onClick={() => updateStock(book.bookId, book.stock)}
                    >
                      Update
                    </button>
                  </div>
                  <p style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginTop: 3 }}>
                    +10 to add, -10 to remove
                  </p>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};

export default AdminInventory;

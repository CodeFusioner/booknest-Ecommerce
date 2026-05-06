// WishlistPage.js
import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { wishlistAPI } from '../../services/api';
import { useAuth } from '../../context/AuthContext';

const WishlistPage = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [wishlist, setWishlist] = useState(null);
  const [loading, setLoading] = useState(true);
  const [clearing, setClearing] = useState(false);

  const loadWishlist = () => {
    setLoading(true);
    wishlistAPI.getWishlist(user.userId)
      .then(r => setWishlist(r.data))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadWishlist();
  }, []);

  const removeItem = async (itemId) => {
    try {
      const r = await wishlistAPI.removeBook(user.userId, itemId);
      setWishlist(r.data);
      toast.success('Removed from wishlist');
    } catch {
      toast.error('Failed to remove');
    }
  };

  const clearAll = async () => {
    if (!window.confirm('Clear your entire wishlist?')) return;
    setClearing(true);
    try {
      await wishlistAPI.clearWishlist(user.userId);
      setWishlist(prev => ({ ...prev, items: [] }));
      toast.success('Wishlist cleared');
    } catch {
      toast.error('Failed to clear wishlist');
    } finally {
      setClearing(false);
    }
  };

  const moveToCart = async (item) => {
    try {
      const r = await wishlistAPI.moveToCart(user.userId, item.itemId);
      setWishlist(r.data);
      toast.success('Moved to cart 🛒');
    } catch {
      toast.error('Failed to move to cart');
    }
  };

  if (loading) return <div className="loading-wrap"><div className="spinner"/></div>;
  const items = wishlist?.items || [];

  return (
    <div className="container page-pad">
      <div style={{display:'flex',justifyContent:'space-between',alignItems:'center',gap:12,flexWrap:'wrap',marginBottom:24}}>
        <div>
          <h1 className="page-title">❤️ My Wishlist</h1>
          <p className="page-subtitle">{items.length} saved book{items.length !== 1 ? 's' : ''}</p>
        </div>
        {items.length > 0 && (
          <button className="btn btn-sm btn-outline" onClick={clearAll} disabled={clearing}>
            {clearing ? 'Clearing...' : 'Clear Wishlist'}
          </button>
        )}
      </div>

      {items.length === 0 ? (
        <div className="card card-body" style={{textAlign:'center', padding:'80px 20px'}}>
          <p style={{fontSize:'1.2rem', color:'#64748b', marginBottom:24}}>Your wishlist is empty.</p>
          <button className="btn btn-primary btn-lg" onClick={() => navigate('/books')}>Discover Books</button>
        </div>
      ) : (
        <div className="grid-4">
          {items.map(item => (
            <div key={item.itemId} className="card">
              <img
                src={item.coverImageUrl || 'https://via.placeholder.com/300x200/2c3e50/fff?text=Book'}
                alt={item.bookTitle}
                style={{width:'100%', height:220, objectFit:'cover', cursor:'pointer'}}
                onClick={() => navigate(`/books/${item.bookId}`)}
              />
              <div className="card-body">
                <h3 style={{fontSize:'1rem', marginBottom:4, fontWeight:700}}>{item.bookTitle}</h3>
                <p style={{color:'#64748b', fontSize:'0.9rem', marginBottom:10}}>{item.author}</p>
                <p style={{fontWeight:800, color:'#ea580c', marginBottom:14}}>₹{item.bookPrice?.toFixed(2)}</p>
                <div style={{display:'flex', gap:8, flexWrap:'wrap'}}>
                  <button className="btn btn-primary btn-sm" onClick={() => moveToCart(item)}>Move to Cart</button>
                  <button className="btn btn-danger btn-sm" onClick={() => removeItem(item.itemId)}>Remove</button>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default WishlistPage;

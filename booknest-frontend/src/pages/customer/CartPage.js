// CartPage.js - Shopping cart
import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { cartAPI } from '../../services/api';
import { useAuth } from '../../context/AuthContext';
import LoadingSkeleton from '../../components/common/LoadingSkeleton';

const CartPage = () => {
  const { user } = useAuth();
  const navigate = useNavigate();
  const [cart, setCart] = useState(null);
  const [summaryTotal, setSummaryTotal] = useState(0);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    loadCart();
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  const loadCart = () => {
    setLoading(true);
    Promise.all([
      cartAPI.getCart(user.userId),
      cartAPI.getTotal(user.userId),
    ])
      .then(([cartRes, totalRes]) => {
        setCart(cartRes.data);
        setSummaryTotal(totalRes.data.total || 0);
      })
      .catch(() => toast.error('Failed to load cart'))
      .finally(() => setLoading(false));
  };

  const remove = async (itemId) => {
    try {
      const r = await cartAPI.removeItem(user.userId, itemId);
      setCart(r.data);
      setSummaryTotal(r.data.totalPrice || 0);
      toast.success('Removed');
    } catch {
      toast.error('Failed to remove');
    }
  };

  const updateQty = async (itemId, qty) => {
    try {
      const r = await cartAPI.updateQuantity(user.userId, itemId, qty);
      setCart(r.data);
      setSummaryTotal(r.data.totalPrice || 0);
    } catch {
      toast.error('Failed to update');
    }
  };

  if (loading) {
    return (
      <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
        <LoadingSkeleton type="list" count={3} />
      </div>
    );
  }

  const items = cart?.items || [];

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
      <div className="mb-8">
        <p className="text-sm font-semibold uppercase tracking-[0.25em] text-teal-700">Shopping bag</p>
        <h1 className="font-display text-4xl font-bold tracking-tight text-slate-950">Your cart</h1>
        <p className="mt-2 text-sm text-slate-500">Review items, adjust quantities, and continue to checkout.</p>
      </div>

      {items.length === 0 ? (
        <div className="rounded-[2rem] border border-dashed border-slate-300 bg-white/80 px-6 py-20 text-center shadow-sm">
          <p className="font-display text-3xl font-bold text-slate-950">Your cart is empty</p>
          <p className="mt-2 text-sm text-slate-500">Add a few books to get your next order started.</p>
          <button
            className="mt-8 rounded-full bg-slate-900 px-6 py-3.5 text-sm font-semibold text-white transition hover:bg-teal-700"
            onClick={() => navigate('/books')}
          >
            Browse Books
          </button>
        </div>
      ) : (
        <div className="grid gap-8 lg:grid-cols-[1.25fr_0.75fr] lg:items-start">
          <div className="space-y-4">
            {items.map(item => (
              <div key={item.itemId} className="rounded-[1.75rem] border border-white/70 bg-white/85 p-4 shadow-card backdrop-blur sm:p-5">
                <div className="flex flex-col gap-5 sm:flex-row sm:items-center">
                  <img
                    src={item.coverImageUrl || 'https://via.placeholder.com/80x110/2c3e50/fff?text=Book'}
                    alt={item.bookTitle}
                    className="h-28 w-20 rounded-2xl object-cover shadow-sm"
                  />
                  <div className="flex-1">
                    <div className="flex flex-col gap-3 sm:flex-row sm:items-start sm:justify-between">
                      <div>
                        <h3 className="text-xl font-semibold text-slate-950">{item.bookTitle}</h3>
                        <p className="mt-1 text-sm text-slate-500">{item.author}</p>
                      </div>
                      <p className="text-2xl font-bold tracking-tight text-slate-950">₹{(item.price * item.quantity).toFixed(2)}</p>
                    </div>

                    <div className="mt-4 flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
                      <div className="inline-flex items-center rounded-full border border-slate-200 bg-slate-50 p-1 shadow-sm">
                        <button
                          className="flex h-10 w-10 items-center justify-center rounded-full text-lg text-slate-700 transition hover:bg-white disabled:cursor-not-allowed disabled:opacity-40"
                          onClick={() => updateQty(item.itemId, item.quantity - 1)}
                          disabled={item.quantity <= 1}
                        >
                          −
                        </button>
                        <span className="min-w-[3rem] text-center text-sm font-semibold text-slate-900">{item.quantity}</span>
                        <button
                          className="flex h-10 w-10 items-center justify-center rounded-full text-lg text-slate-700 transition hover:bg-white"
                          onClick={() => updateQty(item.itemId, item.quantity + 1)}
                        >
                          +
                        </button>
                      </div>

                      <button
                        className="rounded-full border border-rose-200 bg-rose-50 px-4 py-2.5 text-sm font-semibold text-rose-600 transition hover:bg-rose-100"
                        onClick={() => remove(item.itemId)}
                      >
                        Remove
                      </button>
                    </div>
                  </div>
                </div>
              </div>
            ))}
          </div>

          <div className="rounded-[2rem] border border-white/70 bg-slate-950 p-6 text-white shadow-soft lg:sticky lg:top-28">
            <h2 className="font-display text-2xl font-bold">Order Summary</h2>
            <div className="mt-6 space-y-3">
              {items.map(i => (
                <div key={i.itemId} className="flex items-start justify-between gap-4 text-sm text-slate-300">
                  <span>{i.bookTitle} × {i.quantity}</span>
                  <span className="shrink-0 text-white">₹{(i.price * i.quantity).toFixed(2)}</span>
                </div>
              ))}
            </div>
            <div className="my-6 h-px bg-white/10" />
            <div className="flex items-center justify-between">
              <span className="text-sm uppercase tracking-[0.2em] text-slate-400">Total</span>
              <span className="text-3xl font-bold tracking-tight">₹{summaryTotal?.toFixed(2)}</span>
            </div>
            <button
              className="mt-6 w-full rounded-full bg-white px-6 py-3.5 text-sm font-semibold text-slate-950 transition hover:-translate-y-0.5 hover:bg-slate-100"
              onClick={() => navigate('/checkout')}
            >
              Proceed to Checkout
            </button>
          </div>
        </div>
      )}
    </div>
  );
};

export default CartPage;

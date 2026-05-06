import React, { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { orderAPI } from '../../services/api';
import { useAuth } from '../../context/AuthContext';

const statusColors = {
  PLACED: 'badge-warning',
  CONFIRMED: 'badge-info',
  DISPATCHED: 'badge-primary',
  DELIVERED: 'badge-success',
  CANCELLED: 'badge-danger',
};

const OrdersPage = () => {
  const { user } = useAuth();
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchId, setSearchId] = useState('');
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [downloadingId, setDownloadingId] = useState(null);

  useEffect(() => {
    orderAPI.getOrdersByUser(user.userId)
      .then((r) => setOrders(r.data))
      .finally(() => setLoading(false));
  }, [user.userId]);

  const cancelOrder = async (orderId) => {
    if (!window.confirm('Cancel this order?')) return;
    try {
      await orderAPI.cancelOrder(orderId, user.userId);
      setOrders((items) => items.map((item) => item.orderId === orderId ? { ...item, orderStatus: 'CANCELLED' } : item));
      if (selectedOrder?.orderId === orderId) {
        setSelectedOrder((prev) => ({ ...prev, orderStatus: 'CANCELLED' }));
      }
      toast.success('Order cancelled');
    } catch (err) {
      toast.error(err.response?.data?.error || 'Cannot cancel');
    }
  };

  const lookupOrder = async () => {
    if (!searchId.trim()) return;
    try {
      const res = await orderAPI.getOrderById(searchId.trim());
      if (res.data.userId !== user.userId) {
        toast.error('This order does not belong to your account');
        return;
      }
      setSelectedOrder(res.data);
    } catch {
      toast.error('Order not found');
    }
  };

  const downloadInvoice = async (orderId) => {
    setDownloadingId(orderId);
    try {
      const res = await orderAPI.downloadInvoice(orderId);
      const url = window.URL.createObjectURL(new Blob([res.data], { type: 'application/pdf' }));
      const link = document.createElement('a');
      link.href = url;
      link.download = `booknest-invoice-${orderId}.pdf`;
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.URL.revokeObjectURL(url);
      toast.success('Invoice downloaded');
    } catch {
      toast.error('Failed to download invoice');
    } finally {
      setDownloadingId(null);
    }
  };

  if (loading) return <div className="loading-wrap"><div className="spinner" /></div>;

  const activeOrder = selectedOrder || null;

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
      <div className="mb-8 flex flex-wrap items-end justify-between gap-4">
        <div>
          <p className="text-sm font-semibold uppercase tracking-[0.25em] text-teal-700">Orders</p>
          <h1 className="font-display text-4xl font-bold tracking-tight text-slate-950">Track your purchases</h1>
          <p className="mt-2 text-sm text-slate-500">Review status updates, open order summaries, and download invoices.</p>
        </div>
        <div className="flex gap-3">
          <input
            className="rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm text-slate-700 outline-none transition focus:border-teal-500 focus:ring-4 focus:ring-teal-100"
            style={{ width: 180 }}
            placeholder="Order ID"
            value={searchId}
            onChange={(e) => setSearchId(e.target.value)}
          />
          <button className="rounded-full border border-slate-200 bg-white px-5 py-3 text-sm font-semibold text-slate-700 transition hover:border-slate-300" onClick={lookupOrder}>Find Order</button>
        </div>
      </div>

      {activeOrder && (
        <div className="mb-6 rounded-[2rem] border border-teal-200 bg-white/85 p-6 shadow-card backdrop-blur">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div>
              <h2 className="font-display text-2xl font-bold text-slate-950">Order #{activeOrder.orderId}</h2>
              <p className="mt-2 text-sm text-slate-500">{new Date(activeOrder.orderDate).toLocaleString('en-IN')}</p>
            </div>
            <div className="flex flex-wrap items-center gap-2">
              <span className={`badge ${statusColors[activeOrder.orderStatus] || 'badge-primary'}`}>{activeOrder.orderStatus}</span>
              <button className="rounded-full border border-slate-200 bg-white px-4 py-2 text-xs font-semibold text-slate-700" onClick={() => setSelectedOrder(null)}>Close</button>
            </div>
          </div>

          <div className="mt-6 grid gap-6 lg:grid-cols-[1fr_0.95fr]">
            <div className="rounded-[1.5rem] bg-slate-50 p-5">
              <h3 className="text-sm font-semibold uppercase tracking-[0.2em] text-slate-500">Items</h3>
              <div className="mt-4 space-y-4">
                {activeOrder.items?.map((item) => (
                  <div key={item.itemId} className="flex items-center gap-3 border-b border-slate-200 pb-4 last:border-none last:pb-0">
                    <img src={item.coverImageUrl || 'https://via.placeholder.com/50x70/2c3e50/fff?text=Book'} alt={item.bookTitle} className="h-16 w-12 rounded-lg object-cover" />
                    <div className="flex-1">
                      <p className="font-semibold text-slate-950">{item.bookTitle}</p>
                      <p className="text-sm text-slate-500">Qty: {item.quantity} × ₹{item.price?.toFixed(2)}</p>
                    </div>
                    <span className="font-semibold text-slate-950">₹{(item.price * item.quantity).toFixed(2)}</span>
                  </div>
                ))}
              </div>
            </div>

            <div className="rounded-[1.5rem] bg-slate-950 p-5 text-white">
              <h3 className="text-sm font-semibold uppercase tracking-[0.2em] text-slate-400">Delivery</h3>
              <p className="mt-4 text-sm leading-7 text-slate-200">
                {activeOrder.deliveryAddress?.recipientName}<br />
                {activeOrder.deliveryAddress?.flatNumber ? `${activeOrder.deliveryAddress.flatNumber}, ` : ''}{activeOrder.deliveryAddress?.streetAddress}<br />
                {activeOrder.deliveryAddress?.city}, {activeOrder.deliveryAddress?.state} - {activeOrder.deliveryAddress?.pincode}<br />
                {activeOrder.deliveryAddress?.country}<br />
                {activeOrder.deliveryAddress?.mobileNumber}
              </p>
              <div className="mt-6 flex items-center justify-between text-sm text-slate-300">
                <span>Payment</span>
                <strong className="text-white">{activeOrder.modeOfPayment}</strong>
              </div>
              <div className="mt-3 flex items-center justify-between text-sm text-slate-300">
                <span>Total</span>
                <strong className="text-xl text-white">₹{activeOrder.amountPaid?.toFixed(2)}</strong>
              </div>
            </div>
          </div>
        </div>
      )}

      {orders.length === 0 ? (
        <div className="rounded-[2rem] border border-dashed border-slate-300 bg-white/70 px-6 py-16 text-center">
          <p className="font-display text-2xl font-bold text-slate-950">No orders yet</p>
          <p className="mt-2 text-sm text-slate-500">Your first BookNest order will appear here.</p>
        </div>
      ) : (
        <div className="space-y-5">
          {orders.map((order) => (
            <div key={order.orderId} className="rounded-[2rem] border border-white/70 bg-white/85 p-6 shadow-card backdrop-blur">
              <div className="flex flex-wrap items-start justify-between gap-4">
                <div>
                  <h3 className="font-display text-2xl font-bold text-slate-950">Order #{order.orderId}</h3>
                  <p className="mt-2 text-sm text-slate-500">{new Date(order.orderDate).toLocaleString('en-IN')}</p>
                </div>
                <div className="flex flex-wrap items-center gap-3">
                  <span className={`badge ${statusColors[order.orderStatus] || 'badge-primary'}`}>{order.orderStatus}</span>
                  <span className="text-xl font-bold text-orange-600">₹{order.amountPaid?.toFixed(2)}</span>
                </div>
              </div>

              <div className="mt-5 grid gap-3 sm:grid-cols-2 xl:grid-cols-3">
                {order.items?.map((item) => (
                  <div key={item.itemId} className="rounded-[1.25rem] border border-slate-200 bg-slate-50/70 p-4">
                    <p className="font-semibold text-slate-950">{item.bookTitle}</p>
                    <p className="mt-1 text-sm text-slate-500">Qty: {item.quantity} × ₹{item.price?.toFixed(2)}</p>
                  </div>
                ))}
              </div>

              <div className="mt-6 flex flex-wrap items-center justify-between gap-3">
                <p className="text-sm text-slate-500">Payment: <strong className="text-slate-900">{order.modeOfPayment}</strong></p>
                <div className="flex flex-wrap gap-2">
                  <button className="rounded-full border border-slate-200 bg-white px-5 py-2.5 text-xs font-semibold text-slate-700 transition hover:border-slate-300" onClick={() => setSelectedOrder(order)}>View Summary</button>
                  <button className="rounded-full border border-slate-200 bg-white px-5 py-2.5 text-xs font-semibold text-slate-700 transition hover:border-slate-300 disabled:opacity-60" onClick={() => downloadInvoice(order.orderId)} disabled={downloadingId === order.orderId}>
                    {downloadingId === order.orderId ? 'Downloading...' : 'Download Invoice'}
                  </button>
                  {(order.orderStatus === 'PLACED' || order.orderStatus === 'CONFIRMED') && (
                    <button className="rounded-full bg-rose-50 px-5 py-2.5 text-xs font-semibold text-rose-700 transition hover:bg-rose-100" onClick={() => cancelOrder(order.orderId)}>Cancel Order</button>
                  )}
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
};

export default OrdersPage;

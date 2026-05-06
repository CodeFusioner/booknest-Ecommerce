// AdminOrders.js
import React, { useState, useEffect } from 'react';
import toast from 'react-hot-toast';
import { orderAPI } from '../../services/api';

const STATUSES = ['PLACED','CONFIRMED','DISPATCHED','DELIVERED','CANCELLED'];
const statusColors = {
  PLACED:'badge-warning',
  CONFIRMED:'badge-info',
  DISPATCHED:'badge-primary',
  DELIVERED:'badge-success',
  CANCELLED:'badge-danger'
};

const AdminOrders = () => {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const [filter, setFilter] = useState('ALL');
  const [search, setSearch] = useState('');
  const [selectedOrder, setSelectedOrder] = useState(null);

  const loadOrders = () => {
    setLoading(true);
    orderAPI.getAllOrders()
      .then(r => setOrders(r.data))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadOrders();
  }, []);

  const changeStatus = async (orderId, status) => {
    try {
      const res = await orderAPI.changeStatus(orderId, status);
      setOrders(items => items.map(item => item.orderId === orderId ? res.data : item));
      if (selectedOrder?.orderId === orderId) setSelectedOrder(res.data);
      toast.success('Status updated');
    } catch {
      toast.error('Failed');
    }
  };

  const lookupOrder = async () => {
    if (!search.trim()) return;
    try {
      const res = await orderAPI.getOrderById(search.trim());
      setSelectedOrder(res.data);
    } catch {
      toast.error('Order not found');
    }
  };

  const deleteOrder = async (orderId) => {
    if (!window.confirm(`Delete order #${orderId}?`)) return;
    try {
      await orderAPI.deleteOrder(orderId);
      setOrders(items => items.filter(item => item.orderId !== orderId));
      if (selectedOrder?.orderId === orderId) setSelectedOrder(null);
      toast.success('Order deleted');
    } catch {
      toast.error('Failed to delete order');
    }
  };

  const filtered = orders.filter(o => (filter === 'ALL' || o.orderStatus === filter) && (search === '' || String(o.orderId).includes(search)));

  if (loading) return <div className="loading-wrap"><div className="spinner"/></div>;

  return (
    <div className="admin-page container page-pad">
      <h1 className="page-title">📦 Manage Orders</h1>
      <div style={{display:'flex', gap:12, marginBottom:20, flexWrap:'wrap'}}>
        <input className="form-control" style={{maxWidth:220}} placeholder="Search by Order ID..." value={search} onChange={e => setSearch(e.target.value)} />
        <button className="btn btn-sm btn-outline" onClick={lookupOrder}>Fetch Exact Order</button>
        <div style={{display:'flex', gap:6, flexWrap:'wrap'}}>
          {['ALL',...STATUSES].map(s => (
            <button key={s} className={`btn btn-sm ${filter === s ? 'btn-primary' : 'btn-outline'}`} onClick={() => setFilter(s)}>{s}</button>
          ))}
        </div>
      </div>

      {selectedOrder && (
        <div className="card card-body" style={{marginBottom:20,borderLeft:'4px solid #0f766e'}}>
          <div style={{display:'flex',justifyContent:'space-between',gap:12,flexWrap:'wrap'}}>
            <div>
              <h3 style={{margin:'0 0 6px'}}>Order #{selectedOrder.orderId}</h3>
              <p className="text-muted">User #{selectedOrder.userId} • {new Date(selectedOrder.orderDate).toLocaleString('en-IN')}</p>
            </div>
            <div style={{display:'flex',gap:8,flexWrap:'wrap'}}>
              <span className={`badge ${statusColors[selectedOrder.orderStatus] || 'badge-primary'}`}>{selectedOrder.orderStatus}</span>
              <button className="btn btn-sm btn-outline" onClick={() => setSelectedOrder(null)}>Close</button>
            </div>
          </div>
          <p style={{marginTop:12}}>Payment: <strong>{selectedOrder.modeOfPayment}</strong> • Amount: <strong>₹{selectedOrder.amountPaid?.toFixed(2)}</strong></p>
        </div>
      )}

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Customer</th>
              <th>Items</th>
              <th>Amount</th>
              <th>Payment</th>
              <th>Date</th>
              <th>Status</th>
              <th>Update Status</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {filtered.map(o => (
              <tr key={o.orderId}>
                <td><strong>#{o.orderId}</strong></td>
                <td>User #{o.userId}</td>
                <td>{o.items?.length || 0} items</td>
                <td style={{fontWeight:700}}>₹{o.amountPaid?.toFixed(2)}</td>
                <td>{o.modeOfPayment}</td>
                <td style={{fontSize:'0.82rem'}}>{new Date(o.orderDate).toLocaleDateString('en-IN')}</td>
                <td><span className={`badge ${statusColors[o.orderStatus] || 'badge-primary'}`}>{o.orderStatus}</span></td>
                <td>
                  <select className="form-control" style={{padding:'4px 8px',fontSize:'0.85rem',width:140}} value={o.orderStatus} onChange={e => changeStatus(o.orderId, e.target.value)}>
                    {STATUSES.map(s => <option key={s} value={s}>{s}</option>)}
                  </select>
                </td>
                <td>
                  <div style={{display:'flex',gap:6,flexWrap:'wrap'}}>
                    <button className="btn btn-sm btn-outline" onClick={() => setSelectedOrder(o)}>View</button>
                    <button className="btn btn-sm btn-danger" onClick={() => deleteOrder(o.orderId)}>Delete</button>
                  </div>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};

export default AdminOrders;

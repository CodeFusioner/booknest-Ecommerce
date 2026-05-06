// AdminDashboard.js - Overview with stats and service operations
import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import toast from 'react-hot-toast';
import { orderAPI, bookAPI, authAPI, cartAPI, walletAPI, wishlistAPI, notificationAPI } from '../../services/api';
import './AdminPages.css';

const AdminDashboard = () => {
  const [analytics, setAnalytics] = useState(null);
  const [genreStats, setGenreStats] = useState({});
  const [totalUsers, setTotalUsers] = useState(0);
  const [totalBooks, setTotalBooks] = useState(0);
  const [carts, setCarts] = useState([]);
  const [wishlists, setWishlists] = useState([]);
  const [wallets, setWallets] = useState([]);
  const [notifications, setNotifications] = useState([]);
  const [loading, setLoading] = useState(true);
  const [sending, setSending] = useState(false);
  const [emailing, setEmailing] = useState(false);
  const [notifForm, setNotifForm] = useState({ userId:'', type:'ORDER_CONFIRMED', message:'' });
  const [emailForm, setEmailForm] = useState({ toEmail:'', subject:'', body:'' });

  const loadDashboard = () => {
    setLoading(true);
    Promise.all([
      orderAPI.getAnalytics(),
      bookAPI.getGenreAnalytics(),
      authAPI.getAllUsers(),
      bookAPI.getAllBooks(),
      cartAPI.getAllCarts(),
      wishlistAPI.getAllWishlists(),
      walletAPI.getAllWallets(),
      notificationAPI.getAll(),
    ]).then(([a, g, u, b, c, w, walletsRes, notifRes]) => {
      setAnalytics(a.data);
      setGenreStats(g.data);
      setTotalUsers(u.data.length);
      setTotalBooks(b.data.length);
      setCarts(c.data || []);
      setWishlists(w.data || []);
      setWallets(walletsRes.data || []);
      setNotifications(notifRes.data || []);
    }).catch(() => toast.error('Failed to load dashboard'))
      .finally(() => setLoading(false));
  };

  useEffect(() => {
    loadDashboard();
  }, []);

  const sendNotification = async (e) => {
    e.preventDefault();
    setSending(true);
    try {
      await notificationAPI.send({
        userId: Number(notifForm.userId),
        type: notifForm.type,
        message: notifForm.message,
      });
      toast.success('Notification sent');
      setNotifForm({ userId:'', type:'ORDER_CONFIRMED', message:'' });
      loadDashboard();
    } catch {
      toast.error('Failed to send notification');
    } finally {
      setSending(false);
    }
  };

  const sendEmail = async (e) => {
    e.preventDefault();
    setEmailing(true);
    try {
      await notificationAPI.sendEmail(emailForm);
      toast.success('Email sent');
      setEmailForm({ toEmail:'', subject:'', body:'' });
    } catch {
      toast.error('Failed to send email');
    } finally {
      setEmailing(false);
    }
  };

  if (loading) return <div className="loading-wrap"><div className="spinner"/></div>;

  const statCards = [
    { icon:'💰', label:'Total Revenue', value:`₹${analytics?.totalRevenue?.toFixed(2) || '0.00'}` },
    { icon:'📦', label:'Total Orders', value:analytics?.totalOrders || 0 },
    { icon:'📚', label:'Total Books', value:totalBooks },
    { icon:'👥', label:'Total Users', value:totalUsers },
    { icon:'🛒', label:'Active Carts', value:carts.length },
    { icon:'❤️', label:'Wishlists', value:wishlists.length },
    { icon:'👛', label:'Wallets', value:wallets.length },
    { icon:'🔔', label:'Notifications', value:notifications.length },
  ];

  const adminLinks = [
    { to:'/admin/books', icon:'📚', label:'Manage Books', desc:'Add, edit, delete book listings' },
    { to:'/admin/orders', icon:'📦', label:'Manage Orders', desc:'View, search, and update orders' },
    { to:'/admin/users', icon:'👥', label:'Manage Users', desc:'View, suspend, or delete accounts' },
    { to:'/admin/reviews', icon:'⭐', label:'Moderate Reviews', desc:'Review and remove customer feedback' },
    { to:'/admin/inventory', icon:'📉', label:'Inventory', desc:'Monitor and update stock levels' },
  ];

  return (
    <div className="admin-page container page-pad">
      <h1 className="page-title">📊 Admin Dashboard</h1>
      <p className="page-subtitle">Full service overview across orders, books, users, carts, wallets, wishlists, and notifications.</p>

      <div className="admin-stats-grid">
        {statCards.map(s => (
          <div key={s.label} className="stat-card card card-body">
            <div style={{fontSize:'2rem', marginBottom:10}}>{s.icon}</div>
            <div style={{fontSize:'1.8rem', fontWeight:900}}>{s.value}</div>
            <div style={{color:'#64748b', fontWeight:600, marginTop:4}}>{s.label}</div>
          </div>
        ))}
      </div>

      <div style={{display:'grid', gridTemplateColumns:'1fr 1fr', gap:24, marginBottom:32}}>
        <div className="card card-body">
          <h2 style={{marginBottom:16}}>Orders by Status</h2>
          {Object.entries(analytics?.ordersByStatus || {}).map(([status, count]) => (
            <div key={status} style={{display:'flex', justifyContent:'space-between', padding:'8px 0', borderBottom:'1px solid #e2e8f0'}}>
              <span className={`badge ${
                status === 'DELIVERED' ? 'badge-success' :
                status === 'CANCELLED' ? 'badge-danger' :
                status === 'DISPATCHED' ? 'badge-primary' :
                status === 'CONFIRMED' ? 'badge-info' : 'badge-warning'
              }`}>{status}</span>
              <strong>{count}</strong>
            </div>
          ))}
        </div>
        <div className="card card-body">
          <h2 style={{marginBottom:16}}>Top Selling Books</h2>
          {(analytics?.topSellingBooks || []).map((b, i) => (
            <div key={b.bookId || i} style={{display:'flex', justifyContent:'space-between', padding:'8px 0', borderBottom:'1px solid #e2e8f0'}}>
              <span style={{fontSize:'0.9rem'}}>#{i + 1} {b.title}</span>
              <strong>{b.totalSold} sold</strong>
            </div>
          ))}
        </div>
      </div>

      {Object.keys(genreStats).length > 0 && (
        <div className="card card-body" style={{marginBottom:32}}>
          <h2 style={{marginBottom:16}}>Books by Genre</h2>
          <div style={{display:'flex', flexWrap:'wrap', gap:10}}>
            {Object.entries(genreStats).sort(([,a],[,b]) => b - a).map(([genre, count]) => (
              <div key={genre} style={{background:'#f8fafc', borderRadius:12, padding:'8px 16px', display:'flex', gap:8, alignItems:'center'}}>
                <span style={{fontWeight:600}}>{genre}</span>
                <span className="badge badge-primary">{count}</span>
              </div>
            ))}
          </div>
        </div>
      )}

      <div style={{display:'grid',gridTemplateColumns:'1fr 1fr',gap:24,marginBottom:32}}>
        <div className="card card-body">
          <h2 style={{marginBottom:16}}>Send In-App Notification</h2>
          <form onSubmit={sendNotification}>
            <div className="form-group">
              <label>User ID</label>
              <input className="form-control" value={notifForm.userId} onChange={e => setNotifForm({ ...notifForm, userId:e.target.value })} required />
            </div>
            <div className="form-group">
              <label>Type</label>
              <select className="form-control" value={notifForm.type} onChange={e => setNotifForm({ ...notifForm, type:e.target.value })}>
                {['ORDER_PLACED','ORDER_CONFIRMED','ORDER_DISPATCHED','ORDER_DELIVERED','ORDER_CANCELLED','PAYMENT_SUCCESS','PAYMENT_FAILURE','LOW_STOCK'].map(type => (
                  <option key={type} value={type}>{type}</option>
                ))}
              </select>
            </div>
            <div className="form-group">
              <label>Message</label>
              <textarea className="form-control" rows={4} value={notifForm.message} onChange={e => setNotifForm({ ...notifForm, message:e.target.value })} required />
            </div>
            <button className="btn btn-primary" type="submit" disabled={sending}>{sending ? 'Sending...' : 'Send Notification'}</button>
          </form>
        </div>

        <div className="card card-body">
          <h2 style={{marginBottom:16}}>Send Email Alert</h2>
          <form onSubmit={sendEmail}>
            <div className="form-group">
              <label>Recipient Email</label>
              <input className="form-control" type="email" value={emailForm.toEmail} onChange={e => setEmailForm({ ...emailForm, toEmail:e.target.value })} required />
            </div>
            <div className="form-group">
              <label>Subject</label>
              <input className="form-control" value={emailForm.subject} onChange={e => setEmailForm({ ...emailForm, subject:e.target.value })} required />
            </div>
            <div className="form-group">
              <label>Body</label>
              <textarea className="form-control" rows={4} value={emailForm.body} onChange={e => setEmailForm({ ...emailForm, body:e.target.value })} required />
            </div>
            <button className="btn btn-primary" type="submit" disabled={emailing}>{emailing ? 'Sending...' : 'Send Email'}</button>
          </form>
        </div>
      </div>

      <div style={{display:'grid',gridTemplateColumns:'1fr 1fr',gap:24,marginBottom:32}}>
        <div className="card card-body">
          <h2 style={{marginBottom:16}}>Recent Notifications</h2>
          {(notifications || []).slice(0, 8).map(n => (
            <div key={n.notificationId} style={{padding:'10px 0',borderBottom:'1px solid #e2e8f0'}}>
              <div style={{display:'flex',justifyContent:'space-between',gap:12}}>
                <div>
                  <strong>{n.type}</strong>
                  <p style={{marginTop:6,fontSize:'0.88rem'}}>{n.message}</p>
                </div>
                <span className={`badge ${n.read ? 'badge-success' : 'badge-warning'}`}>{n.read ? 'Read' : 'Unread'}</span>
              </div>
            </div>
          ))}
        </div>

        <div className="card card-body">
          <h2 style={{marginBottom:16}}>Wallet Overview</h2>
          {(wallets || []).slice(0, 8).map(w => (
            <div key={w.walletId} style={{display:'flex',justifyContent:'space-between',padding:'10px 0',borderBottom:'1px solid #e2e8f0'}}>
              <span>User #{w.userId}</span>
              <strong>₹{w.currentBalance?.toFixed(2)}</strong>
            </div>
          ))}
        </div>
      </div>

      <div style={{display:'grid',gridTemplateColumns:'1fr 1fr',gap:24,marginBottom:32}}>
        <div className="card card-body">
          <h2 style={{marginBottom:16}}>Active Carts</h2>
          {(carts || []).slice(0, 8).map(c => (
            <div key={c.cartId} style={{display:'flex',justifyContent:'space-between',padding:'10px 0',borderBottom:'1px solid #e2e8f0'}}>
              <span>User #{c.userId} • {c.items?.length || 0} item(s)</span>
              <strong>₹{c.totalPrice?.toFixed(2)}</strong>
            </div>
          ))}
        </div>
        <div className="card card-body">
          <h2 style={{marginBottom:16}}>Wishlists</h2>
          {(wishlists || []).slice(0, 8).map(w => (
            <div key={w.wishlistId} style={{display:'flex',justifyContent:'space-between',padding:'10px 0',borderBottom:'1px solid #e2e8f0'}}>
              <span>User #{w.userId}</span>
              <strong>{w.items?.length || 0} item(s)</strong>
            </div>
          ))}
        </div>
      </div>

      <h2 style={{marginBottom:20}}>Quick Actions</h2>
      <div className="admin-links-grid">
        {adminLinks.map(l => (
          <Link key={l.to} to={l.to} className="admin-link-card card">
            <div className="card-body">
              <div style={{fontSize:'2rem', marginBottom:10}}>{l.icon}</div>
              <h3>{l.label}</h3>
              <p style={{color:'#64748b', fontSize:'0.88rem', marginTop:6}}>{l.desc}</p>
            </div>
          </Link>
        ))}
      </div>
    </div>
  );
};

export default AdminDashboard;

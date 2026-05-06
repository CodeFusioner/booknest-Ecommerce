// NotificationsPage.js
import React, { useState, useEffect } from 'react';
import toast from 'react-hot-toast';
import { notificationAPI } from '../../services/api';
import { useAuth } from '../../context/AuthContext';

const typeIcon = {
  ORDER_PLACED: '📦',
  ORDER_CONFIRMED: '✅',
  ORDER_DISPATCHED: '🚚',
  ORDER_DELIVERED: '🎉',
  ORDER_CANCELLED: '❌',
  PAYMENT_SUCCESS: '💳',
  PAYMENT_FAILURE: '⚠️',
  LOW_STOCK: '📉',
};

const NotificationsPage = () => {
  const { user } = useAuth();
  const [notifs, setNotifs] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    notificationAPI.getByUser(user.userId)
      .then(r => setNotifs(r.data))
      .finally(() => setLoading(false));
  }, []);

  const markOne = async (notificationId) => {
    try {
      await notificationAPI.markRead(notificationId);
      setNotifs(items => items.map(item => item.notificationId === notificationId ? { ...item, read: true } : item));
    } catch {
      toast.error('Failed to mark as read');
    }
  };

  const markAll = async () => {
    try {
      await notificationAPI.markAllRead(user.userId);
      setNotifs(items => items.map(item => ({ ...item, read: true })));
    } catch {
      toast.error('Failed to mark all as read');
    }
  };

  const del = async (notificationId) => {
    try {
      await notificationAPI.deleteNotif(notificationId);
      setNotifs(items => items.filter(item => item.notificationId !== notificationId));
    } catch {
      toast.error('Failed to delete notification');
    }
  };

  if (loading) return <div className="loading-wrap"><div className="spinner"/></div>;

  return (
    <div className="container page-pad">
      <div style={{display:'flex',justifyContent:'space-between',alignItems:'center',gap:12,marginBottom:24,flexWrap:'wrap'}}>
        <div>
          <h1 className="page-title">🔔 Notifications</h1>
          <p className="page-subtitle">Stay on top of order updates, payments, and account alerts.</p>
        </div>
        {notifs.some(n => !n.read) && (
          <button className="btn btn-sm btn-outline" onClick={markAll}>Mark all read</button>
        )}
      </div>

      {notifs.length === 0 ? (
        <div className="card card-body" style={{textAlign:'center',padding:'48px 24px'}}>
          <p className="text-muted">No notifications yet.</p>
        </div>
      ) : (
        notifs.map(n => (
          <div
            key={n.notificationId}
            className="card card-body"
            style={{marginBottom:12, background:n.read ? 'rgba(255,255,255,0.86)' : '#eff6ff', borderLeft:`4px solid ${n.read ? '#cbd5e1' : '#0ea5e9'}`}}
          >
            <div style={{display:'flex',justifyContent:'space-between',alignItems:'flex-start',gap:16}}>
              <div style={{display:'flex',gap:14,flex:1}}>
                <span style={{fontSize:'1.4rem'}}>{typeIcon[n.type] || '📢'}</span>
                <div style={{flex:1}}>
                  <div style={{display:'flex',justifyContent:'space-between',gap:12,alignItems:'flex-start',flexWrap:'wrap'}}>
                    <p style={{fontWeight:n.read ? 500 : 700, margin:0}}>{n.message}</p>
                    {!n.read && (
                      <button className="btn btn-sm btn-outline" onClick={() => markOne(n.notificationId)}>
                        Mark read
                      </button>
                    )}
                  </div>
                  <p style={{fontSize:'0.8rem',color:'#64748b',marginTop:8}}>
                    {new Date(n.createdAt).toLocaleString('en-IN')}
                  </p>
                </div>
              </div>
              <button
                onClick={() => del(n.notificationId)}
                style={{background:'none',border:'none',cursor:'pointer',color:'#64748b',fontSize:'1rem'}}
              >
                ✕
              </button>
            </div>
          </div>
        ))
      )}
    </div>
  );
};

export default NotificationsPage;

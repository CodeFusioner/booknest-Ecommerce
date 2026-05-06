// AdminUsers.js
import React, { useState, useEffect } from 'react';
import toast from 'react-hot-toast';
import { authAPI } from '../../services/api';
const AdminUsers = () => {
  const [users, setUsers] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch]   = useState('');
  useEffect(() => { authAPI.getAllUsers().then(r=>setUsers(r.data)).finally(()=>setLoading(false)); },[]);
  const toggle = async (userId, active) => {
    try { await authAPI.toggleUserStatus(userId, !active); setUsers(u=>u.map(x=>x.userId===userId?{...x,active:!active}:x)); toast.success(active?'User suspended':'User activated'); }
    catch { toast.error('Failed'); }
  };
  const del = async (userId) => {
    if (!window.confirm('Delete this user? This cannot be undone.')) return;
    try { await authAPI.deleteUser(userId); setUsers(u=>u.filter(x=>x.userId!==userId)); toast.success('User deleted'); }
    catch { toast.error('Failed'); }
  };
  const filtered = users.filter(u => u.fullName?.toLowerCase().includes(search.toLowerCase())||u.email?.toLowerCase().includes(search.toLowerCase()));
  if (loading) return <div className="loading-wrap"><div className="spinner"/></div>;
  return (
    <div className="admin-page container page-pad">
      <h1 className="page-title">👥 Manage Users</h1>
      <input className="form-control" style={{maxWidth:360, marginBottom:20}} placeholder="Search users..." value={search} onChange={e=>setSearch(e.target.value)}/>
      <div className="table-wrap">
        <table>
          <thead><tr><th>ID</th><th>Name</th><th>Email</th><th>Role</th><th>Provider</th><th>Status</th><th>Joined</th><th>Actions</th></tr></thead>
          <tbody>
            {filtered.map(u=>(
              <tr key={u.userId}>
                <td>#{u.userId}</td>
                <td><strong>{u.fullName}</strong></td>
                <td style={{fontSize:'0.88rem'}}>{u.email}</td>
                <td><span className={`badge ${u.role==='ADMIN'?'badge-warning':'badge-primary'}`}>{u.role}</span></td>
                <td style={{fontSize:'0.85rem'}}>{u.provider}</td>
                <td><span className={`badge ${u.active?'badge-success':'badge-danger'}`}>{u.active?'Active':'Suspended'}</span></td>
                <td style={{fontSize:'0.82rem'}}>{u.createdAt ? new Date(u.createdAt).toLocaleDateString('en-IN') : '-'}</td>
                <td>
                  <div style={{display:'flex',gap:6}}>
                    <button className={`btn btn-sm ${u.active?'btn-danger':'btn-success'}`} onClick={()=>toggle(u.userId, u.active)}>
                      {u.active?'Suspend':'Activate'}
                    </button>
                    <button className="btn btn-sm btn-outline" onClick={()=>del(u.userId)}>Delete</button>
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
export default AdminUsers;

// AdminReviews.js - Admin: view and delete customer reviews
import React, { useState, useEffect } from 'react';
import toast from 'react-hot-toast';
import { reviewAPI } from '../../services/api';

const AdminReviews = () => {
  const [reviews, setReviews] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch]   = useState('');

  useEffect(() => {
    reviewAPI.getAllReviews()
      .then(r => setReviews(r.data))
      .finally(() => setLoading(false));
  }, []);

  const deleteReview = async (reviewId) => {
    if (!window.confirm('Delete this review?')) return;
    try {
      await reviewAPI.deleteReview(reviewId);
      setReviews(r => r.filter(x => x.reviewId !== reviewId));
      toast.success('Review deleted');
    } catch { toast.error('Failed to delete'); }
  };

  const toggleApproval = async (reviewId, approved) => {
    try {
      const res = await reviewAPI.approveReview(reviewId, approved);
      setReviews((items) => items.map((item) => item.reviewId === reviewId ? res.data : item));
      toast.success(approved ? 'Review approved' : 'Review moved back to pending');
    } catch {
      toast.error('Failed to update review approval');
    }
  };

  const renderStars = (rating) => '★'.repeat(rating) + '☆'.repeat(5 - rating);

  const filtered = reviews.filter(r =>
    r.userName?.toLowerCase().includes(search.toLowerCase()) ||
    String(r.bookId).includes(search)
  );

  if (loading) return <div className="loading-wrap"><div className="spinner"/></div>;

  return (
    <div className="admin-page container page-pad">
      <h1 className="page-title">⭐ Moderate Reviews</h1>
      <p className="page-subtitle">{reviews.length} total reviews</p>

      <input
        className="form-control"
        style={{ maxWidth: 360, marginBottom: 20 }}
        placeholder="Search by user name or book ID..."
        value={search}
        onChange={e => setSearch(e.target.value)}
      />

      <div className="table-wrap">
        <table>
          <thead>
            <tr>
              <th>ID</th>
              <th>Book ID</th>
              <th>User</th>
              <th>Rating</th>
              <th>Comment</th>
              <th>Verified</th>
              <th>Approval</th>
              <th>Date</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {filtered.map(r => (
              <tr key={r.reviewId}>
                <td>#{r.reviewId}</td>
                <td>#{r.bookId}</td>
                <td><strong>{r.userName || 'Anonymous'}</strong></td>
                <td>
                  <span style={{ color: '#f39c12', fontSize: '0.9rem' }}>
                    {renderStars(r.rating)}
                  </span>
                  <span style={{ fontSize: '0.8rem', marginLeft: 4 }}>{r.rating}/5</span>
                </td>
                <td style={{ maxWidth: 300, fontSize: '0.88rem' }}>
                  {r.comment?.length > 80 ? r.comment.substring(0, 80) + '…' : r.comment}
                </td>
                <td>
                  <span className={`badge ${r.verified ? 'badge-success' : 'badge-warning'}`}>
                    {r.verified ? '✓ Verified' : 'Unverified'}
                  </span>
                </td>
                <td>
                  <span className={`badge ${r.approved ? 'badge-success' : 'badge-warning'}`}>
                    {r.approved ? 'Approved' : 'Pending'}
                  </span>
                </td>
                <td style={{ fontSize: '0.82rem' }}>
                  {new Date(r.reviewDate).toLocaleDateString('en-IN')}
                </td>
                <td>
                  <div style={{ display:'flex', gap:8, flexWrap:'wrap' }}>
                    <button
                      className="btn btn-sm btn-primary"
                      onClick={() => toggleApproval(r.reviewId, !r.approved)}
                    >
                      {r.approved ? 'Mark Pending' : 'Approve'}
                    </button>
                    <button
                      className="btn btn-sm btn-danger"
                      onClick={() => deleteReview(r.reviewId)}
                    >
                      Delete
                    </button>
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

export default AdminReviews;

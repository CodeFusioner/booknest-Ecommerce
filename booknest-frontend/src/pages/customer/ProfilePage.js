import React, { useEffect, useState } from 'react';
import toast from 'react-hot-toast';
import { authAPI, reviewAPI } from '../../services/api';
import { useAuth } from '../../context/AuthContext';

const emptyAddress = {
  label: '',
  recipientName: '',
  mobileNumber: '',
  flatNumber: '',
  streetAddress: '',
  city: '',
  state: '',
  pincode: '',
  country: 'India',
  defaultAddress: false,
};

const ProfilePage = () => {
  const { user, login } = useAuth();
  const [form, setForm] = useState({ fullName: user.fullName || '', mobile: user.mobile || '' });
  const [pwForm, setPwForm] = useState({ currentPassword: '', newPassword: '', confirmNew: '' });
  const [reviews, setReviews] = useState([]);
  const [editingReviewId, setEditingReviewId] = useState(null);
  const [reviewForm, setReviewForm] = useState({ rating: 5, comment: '' });
  const [addresses, setAddresses] = useState([]);
  const [addressForm, setAddressForm] = useState(emptyAddress);
  const [editingAddressId, setEditingAddressId] = useState(null);
  const [saving, setSaving] = useState(false);
  const [loadingReviews, setLoadingReviews] = useState(true);
  const [loadingAddresses, setLoadingAddresses] = useState(true);
  const [savingAddress, setSavingAddress] = useState(false);

  useEffect(() => {
    authAPI.getUserById(user.userId)
      .then((r) => {
        setForm({
          fullName: r.data.fullName || '',
          mobile: r.data.mobile || '',
        });
        setAddresses(r.data.addresses || []);
        login({ ...user, fullName: r.data.fullName, mobile: r.data.mobile });
      })
      .catch(() => {})
      .finally(() => setLoadingAddresses(false));

    reviewAPI.getByUser(user.userId)
      .then((r) => setReviews(r.data))
      .finally(() => setLoadingReviews(false));
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  const handleSave = async (e) => {
    e.preventDefault();
    setSaving(true);
    try {
      const r = await authAPI.updateProfile(user.userId, {
        ...form,
        mobile: form.mobile ? Number(form.mobile) : null,
      });
      login({ ...user, fullName: r.data.fullName, mobile: r.data.mobile });
      toast.success('Profile updated!');
    } catch {
      toast.error('Update failed');
    } finally {
      setSaving(false);
    }
  };

  const handlePw = async (e) => {
    e.preventDefault();
    if (pwForm.newPassword !== pwForm.confirmNew) {
      toast.error("Passwords don't match");
      return;
    }
    try {
      await authAPI.changePassword(user.userId, {
        currentPassword: pwForm.currentPassword,
        newPassword: pwForm.newPassword,
      });
      toast.success('Password changed!');
      setPwForm({ currentPassword: '', newPassword: '', confirmNew: '' });
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed');
    }
  };

  const handleAddressSubmit = async (e) => {
    e.preventDefault();
    setSavingAddress(true);
    try {
      if (editingAddressId) {
        const res = await authAPI.updateAddress(user.userId, editingAddressId, addressForm);
        setAddresses((items) => items.map((item) => item.addressId === editingAddressId ? res.data : item));
        toast.success('Address updated');
      } else {
        const res = await authAPI.addAddress(user.userId, addressForm);
        setAddresses((items) => [...items.filter((item) => !res.data.defaultAddress || !item.defaultAddress), res.data]);
        toast.success('Address saved');
      }
      if (addressForm.defaultAddress) {
        setAddresses((items) => items.map((item) => ({
          ...item,
          defaultAddress: item.addressId === editingAddressId ? true : false,
        })));
      }
      setAddressForm(emptyAddress);
      setEditingAddressId(null);
      const refreshed = await authAPI.getAddresses(user.userId);
      setAddresses(refreshed.data);
    } catch (err) {
      toast.error(err.response?.data?.message || 'Failed to save address');
    } finally {
      setSavingAddress(false);
    }
  };

  const editAddress = (address) => {
    setEditingAddressId(address.addressId);
    setAddressForm({
      label: address.label || '',
      recipientName: address.recipientName || '',
      mobileNumber: address.mobileNumber || '',
      flatNumber: address.flatNumber || '',
      streetAddress: address.streetAddress || '',
      city: address.city || '',
      state: address.state || '',
      pincode: address.pincode || '',
      country: address.country || 'India',
      defaultAddress: Boolean(address.defaultAddress),
    });
  };

  const deleteAddress = async (addressId) => {
    if (!window.confirm('Delete this saved address?')) return;
    try {
      await authAPI.deleteAddress(user.userId, addressId);
      setAddresses((items) => items.filter((item) => item.addressId !== addressId));
      toast.success('Address deleted');
    } catch {
      toast.error('Failed to delete address');
    }
  };

  const startReviewEdit = (review) => {
    setEditingReviewId(review.reviewId);
    setReviewForm({ rating: review.rating, comment: review.comment || '' });
  };

  const saveReviewEdit = async () => {
    try {
      const res = await reviewAPI.updateReview(editingReviewId, reviewForm);
      setReviews((items) => items.map((item) => item.reviewId === editingReviewId ? res.data : item));
      setEditingReviewId(null);
      toast.success('Review updated');
    } catch {
      toast.error('Failed to update review');
    }
  };

  const deleteReview = async (reviewId) => {
    if (!window.confirm('Delete this review?')) return;
    try {
      await reviewAPI.deleteReview(reviewId);
      setReviews((items) => items.filter((item) => item.reviewId !== reviewId));
      if (editingReviewId === reviewId) setEditingReviewId(null);
      toast.success('Review deleted');
    } catch {
      toast.error('Failed to delete review');
    }
  };

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
      <div className="mb-8">
        <p className="text-sm font-semibold uppercase tracking-[0.25em] text-teal-700">Account</p>
        <h1 className="font-display text-4xl font-bold tracking-tight text-slate-950">Manage your profile</h1>
      </div>

      <div className="grid gap-6 lg:grid-cols-2">
        <div className="rounded-[2rem] border border-white/70 bg-white/85 p-6 shadow-card backdrop-blur sm:p-8">
          <h2 className="font-display text-2xl font-bold text-slate-950">Profile Information</h2>
          <form onSubmit={handleSave} className="mt-6 space-y-4">
            <div>
              <label className="mb-2 block text-sm font-medium text-slate-700">Full Name</label>
              <input className="w-full rounded-2xl border border-slate-200 bg-slate-50 px-4 py-3.5 text-sm outline-none transition focus:border-teal-500 focus:bg-white focus:ring-4 focus:ring-teal-100" value={form.fullName} onChange={(e) => setForm({ ...form, fullName: e.target.value })} />
            </div>
            <div>
              <label className="mb-2 block text-sm font-medium text-slate-700">Email</label>
              <input className="w-full rounded-2xl border border-slate-200 bg-slate-100 px-4 py-3.5 text-sm text-slate-500" value={user.email} disabled />
            </div>
            <div>
              <label className="mb-2 block text-sm font-medium text-slate-700">Mobile</label>
              <input className="w-full rounded-2xl border border-slate-200 bg-slate-50 px-4 py-3.5 text-sm outline-none transition focus:border-teal-500 focus:bg-white focus:ring-4 focus:ring-teal-100" type="tel" value={form.mobile} onChange={(e) => setForm({ ...form, mobile: e.target.value })} />
            </div>
            <div>
              <label className="mb-2 block text-sm font-medium text-slate-700">Role</label>
              <input className="w-full rounded-2xl border border-slate-200 bg-slate-100 px-4 py-3.5 text-sm text-slate-500" value={user.role} disabled />
            </div>
            <button className="rounded-full bg-slate-900 px-6 py-3 text-sm font-semibold text-white transition hover:bg-teal-700 disabled:opacity-70" type="submit" disabled={saving}>
              {saving ? 'Saving...' : 'Save Changes'}
            </button>
          </form>
        </div>

        <div className="rounded-[2rem] border border-white/70 bg-white/85 p-6 shadow-card backdrop-blur sm:p-8">
          <h2 className="font-display text-2xl font-bold text-slate-950">Change Password</h2>
          <form onSubmit={handlePw} className="mt-6 space-y-4">
            {[{ n: 'currentPassword', l: 'Current Password' }, { n: 'newPassword', l: 'New Password' }, { n: 'confirmNew', l: 'Confirm New Password' }].map((field) => (
              <div key={field.n}>
                <label className="mb-2 block text-sm font-medium text-slate-700">{field.l}</label>
                <input className="w-full rounded-2xl border border-slate-200 bg-slate-50 px-4 py-3.5 text-sm outline-none transition focus:border-teal-500 focus:bg-white focus:ring-4 focus:ring-teal-100" type="password" value={pwForm[field.n]} onChange={(e) => setPwForm({ ...pwForm, [field.n]: e.target.value })} required />
              </div>
            ))}
            <button className="rounded-full bg-slate-900 px-6 py-3 text-sm font-semibold text-white transition hover:bg-teal-700" type="submit">
              Update Password
            </button>
          </form>
        </div>
      </div>

      <div className="mt-8 grid gap-6 xl:grid-cols-[1.08fr_0.92fr]">
        <div className="rounded-[2rem] border border-white/70 bg-white/85 p-6 shadow-card backdrop-blur sm:p-8">
          <div className="flex flex-wrap items-center justify-between gap-3">
            <div>
              <h2 className="font-display text-2xl font-bold text-slate-950">Saved Delivery Addresses</h2>
              <p className="mt-2 text-sm text-slate-500">Use these at checkout for faster ordering.</p>
            </div>
          </div>

          <form onSubmit={handleAddressSubmit} className="mt-6 grid gap-4 sm:grid-cols-2">
            {[
              ['label', 'Label', 'Home'],
              ['recipientName', 'Recipient Name', 'John Doe'],
              ['mobileNumber', 'Mobile Number', '9999999999'],
              ['flatNumber', 'Flat / House No.', 'Flat 101'],
              ['streetAddress', 'Street Address', 'MG Road'],
              ['city', 'City', 'Mumbai'],
              ['state', 'State', 'Maharashtra'],
              ['pincode', 'PIN Code', '400001'],
              ['country', 'Country', 'India'],
            ].map(([name, label, placeholder]) => (
              <div key={name} className={name === 'streetAddress' ? 'sm:col-span-2' : ''}>
                <label className="mb-2 block text-sm font-medium text-slate-700">{label}</label>
                <input
                  className="w-full rounded-2xl border border-slate-200 bg-slate-50 px-4 py-3.5 text-sm outline-none transition focus:border-teal-500 focus:bg-white focus:ring-4 focus:ring-teal-100"
                  value={addressForm[name]}
                  onChange={(e) => setAddressForm({ ...addressForm, [name]: e.target.value })}
                  placeholder={placeholder}
                />
              </div>
            ))}
            <label className="sm:col-span-2 flex items-center gap-3 rounded-2xl border border-slate-200 bg-slate-50 px-4 py-3 text-sm text-slate-700">
              <input
                type="checkbox"
                checked={addressForm.defaultAddress}
                onChange={(e) => setAddressForm({ ...addressForm, defaultAddress: e.target.checked })}
              />
              Make this my default delivery address
            </label>
            <div className="sm:col-span-2 flex flex-wrap gap-3">
              <button className="rounded-full bg-slate-900 px-6 py-3 text-sm font-semibold text-white transition hover:bg-teal-700 disabled:opacity-70" type="submit" disabled={savingAddress}>
                {savingAddress ? 'Saving...' : editingAddressId ? 'Update Address' : 'Save Address'}
              </button>
              {editingAddressId && (
                <button type="button" className="rounded-full border border-slate-200 bg-white px-6 py-3 text-sm font-semibold text-slate-700 transition hover:border-slate-300" onClick={() => { setEditingAddressId(null); setAddressForm(emptyAddress); }}>
                  Cancel
                </button>
              )}
            </div>
          </form>

          <div className="mt-8 grid gap-4">
            {loadingAddresses ? (
              <p className="text-sm text-slate-500">Loading saved addresses...</p>
            ) : addresses.length === 0 ? (
              <div className="rounded-[1.5rem] border border-dashed border-slate-300 px-5 py-8 text-sm text-slate-500">No saved addresses yet.</div>
            ) : (
              addresses.map((address) => (
                <div key={address.addressId} className={`rounded-[1.5rem] border p-5 ${address.defaultAddress ? 'border-teal-500 bg-teal-50/60' : 'border-slate-200 bg-slate-50/70'}`}>
                  <div className="flex flex-wrap items-start justify-between gap-3">
                    <div>
                      <div className="flex items-center gap-2">
                        <h3 className="font-semibold text-slate-950">{address.label || 'Saved Address'}</h3>
                        {address.defaultAddress && <span className="rounded-full bg-teal-600 px-3 py-1 text-xs font-semibold text-white">Default</span>}
                      </div>
                      <p className="mt-2 text-sm leading-7 text-slate-600">
                        {address.recipientName}<br />
                        {address.flatNumber ? `${address.flatNumber}, ` : ''}{address.streetAddress}<br />
                        {address.city}, {address.state} - {address.pincode}<br />
                        {address.country} · {address.mobileNumber}
                      </p>
                    </div>
                    <div className="flex gap-2">
                      <button className="rounded-full border border-slate-200 bg-white px-4 py-2 text-xs font-semibold text-slate-700 transition hover:border-slate-300" onClick={() => editAddress(address)}>Edit</button>
                      <button className="rounded-full bg-rose-50 px-4 py-2 text-xs font-semibold text-rose-700 transition hover:bg-rose-100" onClick={() => deleteAddress(address.addressId)}>Delete</button>
                    </div>
                  </div>
                </div>
              ))
            )}
          </div>
        </div>

        <div className="rounded-[2rem] border border-white/70 bg-white/85 p-6 shadow-card backdrop-blur sm:p-8">
          <div className="mb-5">
            <h2 className="font-display text-2xl font-bold text-slate-950">My Reviews</h2>
            <p className="mt-2 text-sm text-slate-500">{reviews.length} review{reviews.length !== 1 ? 's' : ''} written</p>
          </div>

          {loadingReviews ? (
            <p className="text-sm text-slate-500">Loading reviews...</p>
          ) : reviews.length === 0 ? (
            <p className="text-sm text-slate-500">You haven't reviewed any books yet.</p>
          ) : (
            <div className="space-y-5">
              {reviews.map((review) => (
                <div key={review.reviewId} className="rounded-[1.5rem] border border-slate-200 bg-slate-50/70 p-5">
                  <div className="flex flex-wrap items-start justify-between gap-3">
                    <div>
                      <div className="flex flex-wrap items-center gap-2">
                        <strong className="text-slate-950">Book #{review.bookId}</strong>
                        <span className={`rounded-full px-3 py-1 text-xs font-semibold ${review.approved ? 'bg-emerald-50 text-emerald-700' : 'bg-amber-50 text-amber-700'}`}>
                          {review.approved ? 'Approved' : 'Pending Approval'}
                        </span>
                      </div>
                      <p className="mt-2 text-xs text-slate-400">{new Date(review.reviewDate).toLocaleString('en-IN')}</p>
                    </div>
                    <div className="flex gap-2">
                      <button className="rounded-full border border-slate-200 bg-white px-4 py-2 text-xs font-semibold text-slate-700 transition hover:border-slate-300" onClick={() => startReviewEdit(review)}>Edit</button>
                      <button className="rounded-full bg-rose-50 px-4 py-2 text-xs font-semibold text-rose-700 transition hover:bg-rose-100" onClick={() => deleteReview(review.reviewId)}>Delete</button>
                    </div>
                  </div>

                  {editingReviewId === review.reviewId ? (
                    <div className="mt-4 space-y-4">
                      <select className="w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm" value={reviewForm.rating} onChange={(e) => setReviewForm({ ...reviewForm, rating: Number(e.target.value) })}>
                        {[1, 2, 3, 4, 5].map((n) => <option key={n} value={n}>{n} Star{n !== 1 ? 's' : ''}</option>)}
                      </select>
                      <textarea className="min-h-[120px] w-full rounded-2xl border border-slate-200 bg-white px-4 py-3 text-sm" rows={4} value={reviewForm.comment} onChange={(e) => setReviewForm({ ...reviewForm, comment: e.target.value })} />
                      <div className="flex gap-2">
                        <button className="rounded-full bg-slate-900 px-5 py-2.5 text-xs font-semibold text-white transition hover:bg-teal-700" onClick={saveReviewEdit}>Save Review</button>
                        <button className="rounded-full border border-slate-200 bg-white px-5 py-2.5 text-xs font-semibold text-slate-700" onClick={() => setEditingReviewId(null)}>Cancel</button>
                      </div>
                    </div>
                  ) : (
                    <>
                      <p className="mt-4 text-lg text-amber-500">{'★'.repeat(review.rating)}{'☆'.repeat(5 - review.rating)}</p>
                      <p className="mt-3 text-sm leading-7 text-slate-600">{review.comment || 'No comment provided.'}</p>
                    </>
                  )}
                </div>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default ProfilePage;

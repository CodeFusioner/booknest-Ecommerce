import React, { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { authAPI } from '../../services/api';
import { useAuth } from '../../context/AuthContext';
import './AuthPages.css';

const LoginPage = () => {
  const navigate = useNavigate();
  const { login } = useAuth();

  const [form, setForm] = useState({ email: '', password: '' });
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    const params = new URLSearchParams(window.location.search);
    const oauth = params.get('oauth');
    const token = params.get('token');

    if (oauth === 'success' && token) {
      const userData = {
        token,
        userId: Number(params.get('userId')),
        fullName: params.get('fullName') || 'BookNest User',
        email: params.get('email') || '',
        role: params.get('role') || 'CUSTOMER',
      };
      login(userData);
      toast.success(`Welcome, ${userData.fullName}!`);
      navigate(userData.role === 'ADMIN' ? '/admin' : '/', { replace: true });
      return;
    }

    if (oauth === 'suspended') {
      toast.error('Your GitHub-linked account is suspended.');
    } else if (oauth === 'error') {
      toast.error('GitHub sign-in failed. Please try again.');
    }
  }, [login, navigate]);

  const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

  const handleSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    try {
      const res = await authAPI.login(form);
      login(res.data);
      toast.success(`Welcome back, ${res.data.fullName}! 👋`);
      navigate(res.data.role === 'ADMIN' ? '/admin' : '/');
    } catch (err) {
      toast.error(err.response?.data?.message || 'Login failed. Check your credentials.');
    } finally {
      setLoading(false);
    }
  };

  const continueWithGithub = () => {
    window.location.href = authAPI.getGithubLoginUrl();
  };

  return (
    <div className="mx-auto max-w-7xl px-4 py-10 sm:px-6 lg:px-8">
      <div className="grid gap-8 overflow-hidden rounded-[2rem] border border-white/70 bg-white/85 shadow-soft backdrop-blur lg:grid-cols-[0.95fr_1.05fr]">
        <div className="bg-[linear-gradient(160deg,#0f172a_0%,#115e59_55%,#f97316_160%)] p-8 text-white sm:p-10">
          <div className="inline-flex rounded-full border border-white/20 bg-white/10 px-4 py-2 text-xs font-semibold uppercase tracking-[0.3em]">
            BookNest account
          </div>
          <h1 className="mt-6 font-display text-4xl font-bold leading-tight">Welcome back</h1>
          <p className="mt-4 max-w-md text-sm leading-7 text-slate-200">
            Sign in to keep track of orders, build your wishlist, and discover the next titles worth reading.
          </p>
          <div className="mt-10 space-y-4 text-sm text-slate-100">
            <div className="rounded-[1.5rem] border border-white/10 bg-white/10 p-4">Faster checkout with saved account details</div>
            <div className="rounded-[1.5rem] border border-white/10 bg-white/10 p-4">Wishlist, wallet, and notifications in one place</div>
            <div className="rounded-[1.5rem] border border-white/10 bg-white/10 p-4">Seamless access across your BookNest journey</div>
          </div>
        </div>

        <div className="p-8 sm:p-10">
          <div className="mb-8">
            <p className="text-sm font-semibold uppercase tracking-[0.25em] text-teal-700">Sign in</p>
            <h2 className="font-display text-3xl font-bold tracking-tight text-slate-950">Access your reader profile</h2>
          </div>
          <form onSubmit={handleSubmit} className="space-y-5">
            <div>
              <label className="mb-2 block text-sm font-medium text-slate-700">Email Address</label>
              <input
                className="w-full rounded-2xl border border-slate-200 bg-slate-50 px-4 py-3.5 text-sm text-slate-700 outline-none transition focus:border-teal-500 focus:bg-white focus:ring-4 focus:ring-teal-100"
                type="email"
                name="email"
                value={form.email}
                onChange={handleChange}
                placeholder="you@example.com"
                required
              />
            </div>
            <div>
              <label className="mb-2 block text-sm font-medium text-slate-700">Password</label>
              <input
                className="w-full rounded-2xl border border-slate-200 bg-slate-50 px-4 py-3.5 text-sm text-slate-700 outline-none transition focus:border-teal-500 focus:bg-white focus:ring-4 focus:ring-teal-100"
                type="password"
                name="password"
                value={form.password}
                onChange={handleChange}
                placeholder="Enter your password"
                required
              />
            </div>
            <button
              type="submit"
              className="w-full rounded-full bg-slate-900 px-6 py-3.5 text-sm font-semibold text-white transition hover:-translate-y-0.5 hover:bg-teal-700 disabled:cursor-not-allowed disabled:opacity-70"
              disabled={loading}
            >
              {loading ? 'Signing in...' : 'Sign In'}
            </button>
          </form>
          <div className="my-6 flex items-center gap-4 text-xs uppercase tracking-[0.25em] text-slate-400">
            <span className="h-px flex-1 bg-slate-200" />
            <span>or</span>
            <span className="h-px flex-1 bg-slate-200" />
          </div>
          <button
            type="button"
            onClick={continueWithGithub}
            className="w-full rounded-full border border-slate-200 bg-white px-6 py-3.5 text-sm font-semibold text-slate-700 transition hover:border-slate-300 hover:text-slate-950"
          >
            Continue with GitHub
          </button>
          <p className="mt-6 text-sm text-slate-500">
            Don't have an account? <Link to="/register" className="font-semibold text-teal-700 transition hover:text-teal-800">Sign up free</Link>
          </p>
        </div>
      </div>
    </div>
  );
};

export default LoginPage;

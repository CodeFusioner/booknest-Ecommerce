// WalletPage.js
import React, { useState, useEffect } from 'react';
import toast from 'react-hot-toast';
import { walletAPI, loadRazorpay } from '../../services/api';
import { useAuth } from '../../context/AuthContext';

const WalletPage = () => {
  const { user } = useAuth();
  const [wallet, setWallet] = useState(null);
  const [stmts, setStmts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [amount, setAmount] = useState('');
  const [adding, setAdding] = useState(false);

  useEffect(() => {
    fetchWallet();
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  const fetchWallet = async () => {
    setLoading(true);
    try {
      const walletResponse = await walletAPI.getWallet(user.userId).catch(async (err) => {
        if (err.response?.status === 400 || err.response?.status === 404) {
          await walletAPI.createWallet(user.userId);
          return walletAPI.getWallet(user.userId);
        }
        throw err;
      });

      const statementsResponse = await walletAPI.getStatements(user.userId);
      setWallet(walletResponse.data);
      setStmts(statementsResponse.data);
    } catch {
      toast.error('Failed to load wallet');
    } finally {
      setLoading(false);
    }
  };

  const handleTopUp = async () => {
    const amt = parseFloat(amount);
    if (!amt || amt <= 0) { toast.error('Enter a valid amount'); return; }
    const loaded = await loadRazorpay();
    if (!loaded) { toast.error('Razorpay failed to load'); return; }

    setAdding(true);
    const options = {
      key: process.env.REACT_APP_RAZORPAY_KEY_ID,
      amount: Math.round(amt * 100),
      currency: 'INR',
      name: 'BookNest Wallet Top-up',
      description: `Add ₹${amt} to wallet`,
      prefill: { name: user.fullName, email: user.email },
      theme: { color: '#0f172a' },
      handler: async () => {
        await walletAPI.deposit(user.userId, amt, 'Wallet recharge via Razorpay');
        toast.success(`₹${amt} added to wallet!`);
        setAmount('');
        fetchWallet();
      },
      modal: { ondismiss: () => setAdding(false) }
    };
    new window.Razorpay(options).open();
    setAdding(false);
  };

  if (loading) return <div className="loading-wrap"><div className="spinner"/></div>;

  return (
    <div className="container page-pad">
      <h1 className="page-title">👛 My Wallet</h1>
      <div style={{display:'grid', gridTemplateColumns:'340px 1fr', gap:28}}>
        <div>
          <div className="card card-body" style={{background:'linear-gradient(135deg,#0f172a,#0f766e)', color:'#fff', marginBottom:20}}>
            <p style={{opacity:0.8, marginBottom:8}}>Current Balance</p>
            <h2 style={{fontSize:'2.2rem', fontWeight:900}}>₹{wallet?.currentBalance?.toFixed(2)}</h2>
            <p style={{fontSize:'0.85rem', opacity:0.8, marginTop:8}}>Wallet ID: #{wallet?.walletId}</p>
          </div>
          <div className="card card-body">
            <h3 style={{marginBottom:16}}>Add Money</h3>
            <div className="form-group">
              <label>Amount (₹)</label>
              <input
                className="form-control"
                type="number"
                value={amount}
                onChange={e => setAmount(e.target.value)}
                placeholder="Enter amount"
                min="1"
              />
            </div>
            <div style={{display:'flex', flexWrap:'wrap', gap:8, marginBottom:16}}>
              {[100,250,500,1000].map(v => (
                <button key={v} className="btn btn-sm btn-outline" onClick={() => setAmount(v)}>₹{v}</button>
              ))}
            </div>
            <button className="btn btn-success btn-block" onClick={handleTopUp} disabled={adding}>
              {adding ? 'Processing...' : 'Add Money via Razorpay'}
            </button>
          </div>
        </div>

        <div>
          <div style={{display:'flex',justifyContent:'space-between',alignItems:'center',marginBottom:16,gap:12,flexWrap:'wrap'}}>
            <h2 style={{margin:0}}>Transaction History</h2>
            <button className="btn btn-sm btn-outline" onClick={fetchWallet}>Refresh</button>
          </div>
          {stmts.length === 0 ? (
            <div className="card card-body"><p className="text-muted">No transactions yet.</p></div>
          ) : (
            <div className="table-wrap">
              <table>
                <thead><tr><th>Date</th><th>Type</th><th>Amount</th><th>Remarks</th></tr></thead>
                <tbody>
                  {stmts.map(s => (
                    <tr key={s.statementId}>
                      <td style={{fontSize:'0.85rem'}}>{new Date(s.dateTime).toLocaleString('en-IN')}</td>
                      <td><span className={`badge ${s.transactionType === 'DEPOSIT' ? 'badge-success' : 'badge-danger'}`}>{s.transactionType}</span></td>
                      <td style={{fontWeight:700, color:s.transactionType === 'DEPOSIT' ? '#16a34a' : '#dc2626'}}>
                        {s.transactionType === 'DEPOSIT' ? '+' : '-'}₹{s.amount?.toFixed(2)}
                      </td>
                      <td style={{fontSize:'0.85rem', color:'#64748b'}}>{s.transactionRemarks}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};

export default WalletPage;

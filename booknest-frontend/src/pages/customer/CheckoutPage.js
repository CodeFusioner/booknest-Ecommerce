// CheckoutPage.js - Address + payment method selection + Razorpay
import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import toast from 'react-hot-toast';
import { cartAPI, orderAPI, walletAPI, loadRazorpay, notificationAPI, authAPI } from '../../services/api';
import { useAuth } from '../../context/AuthContext';
import LoadingSkeleton from '../../components/common/LoadingSkeleton';

const CheckoutPage = () => {
  const { user } = useAuth();
  const navigate = useNavigate();

  const [cart, setCart] = useState(null);
  const [wallet, setWallet] = useState(null);
  const [payMode, setPayMode] = useState('COD');
  const [loading, setLoading] = useState(true);
  const [placing, setPlacing] = useState(false);
  const [savedAddresses, setSavedAddresses] = useState([]);
  const [selectedAddressId, setSelectedAddressId] = useState(null);
  const [saveAddress, setSaveAddress] = useState(false);
  const [addressLabel, setAddressLabel] = useState('Home');
  const [address, setAddress] = useState({
    recipientName: user?.fullName || '',
    mobileNumber: '', flatNumber: '', streetAddress: '',
    city: '', state: '', pincode: '', country: 'India'
  });

  useEffect(() => {
    Promise.all([
      cartAPI.getCart(user.userId),
      walletAPI.getWallet(user.userId),
      authAPI.getAddresses(user.userId),
    ]).then(([cartRes, walletRes, addressRes]) => {
      setCart(cartRes.data);
      setWallet(walletRes.data);
      const addresses = addressRes.data || [];
      setSavedAddresses(addresses);
      const defaultAddress = addresses.find((item) => item.defaultAddress) || addresses[0];
      if (defaultAddress) {
        setSelectedAddressId(defaultAddress.addressId);
        setAddress({
          recipientName: defaultAddress.recipientName || '',
          mobileNumber: defaultAddress.mobileNumber || '',
          flatNumber: defaultAddress.flatNumber || '',
          streetAddress: defaultAddress.streetAddress || '',
          city: defaultAddress.city || '',
          state: defaultAddress.state || '',
          pincode: defaultAddress.pincode || '',
          country: defaultAddress.country || 'India',
        });
      }
    }).finally(() => setLoading(false));
  }, []);

  const handleAddr = (e) => setAddress({ ...address, [e.target.name]: e.target.value });

  const handleRazorpay = async (orderId, amount) => {
    const loaded = await loadRazorpay();
    if (!loaded) { toast.error('Payment gateway failed to load. Try again.'); return; }

    const options = {
      key: process.env.REACT_APP_RAZORPAY_KEY_ID,
      amount: Math.round(amount * 100),
      currency: 'INR',
      name: 'BookNest',
      description: `Order #${orderId}`,
      image: '📚',
      order_id: undefined,
      prefill: { name: user.fullName, email: user.email },
      theme: { color: '#0f172a' },
      handler: async (response) => {
        try {
          await orderAPI.confirmPayment({
            orderId,
            razorpayPaymentId: response.razorpay_payment_id,
            razorpayOrderId: response.razorpay_order_id || '',
            razorpaySignature: response.razorpay_signature || '',
          });
          await cartAPI.clearCart(user.userId);
          try {
            await notificationAPI.getByUser(user.userId);
          } catch (_) {}
          toast.success('Payment successful! Order confirmed 🎉');
          navigate('/orders');
        } catch (err) {
          toast.error('Payment confirmed but order update failed. Contact support.');
        }
      },
      modal: {
        ondismiss: () => toast('Payment cancelled.'),
      }
    };

    const rzp = new window.Razorpay(options);
    rzp.open();
  };

  const placeOrder = async () => {
    const required = ['recipientName','mobileNumber','streetAddress','city','state','pincode'];
    for (const f of required) {
      if (!address[f]?.trim()) { toast.error(`Please fill in: ${f}`); return; }
    }

    const items = cart.items.map(i => ({
      bookId: i.bookId, bookTitle: i.bookTitle,
      author: i.author, coverImageUrl: i.coverImageUrl,
      price: i.price, quantity: i.quantity
    }));
    const total = cart.totalPrice;

    setPlacing(true);
    try {
      if (saveAddress && !selectedAddressId) {
        await authAPI.addAddress(user.userId, {
          label: addressLabel,
          ...address,
          defaultAddress: savedAddresses.length === 0,
        });
      }

      if (payMode === 'COD') {
        await orderAPI.placeOrder({ userId: user.userId, modeOfPayment:'COD', items, address });
        await cartAPI.clearCart(user.userId);
        toast.success('Order placed! Pay on delivery 📦');
        navigate('/orders');
      } else if (payMode === 'WALLET') {
        if (wallet.currentBalance < total) {
          toast.error(`Insufficient wallet balance. Balance: ₹${wallet.currentBalance?.toFixed(2)}, Required: ₹${total?.toFixed(2)}`);
          setPlacing(false);
          return;
        }
        const orderRes = await orderAPI.placeOrder({ userId: user.userId, modeOfPayment:'WALLET', items, address });
        await cartAPI.clearCart(user.userId);
        toast.success('Order placed via wallet! ✅');
        navigate('/orders');
      } else if (payMode === 'RAZORPAY') {
        const orderRes = await orderAPI.placeOrder({ userId: user.userId, modeOfPayment:'RAZORPAY', items, address });
        await handleRazorpay(orderRes.data.orderId, total);
      }
    } catch (err) {
      toast.error(err.response?.data?.error || 'Failed to place order');
    } finally { setPlacing(false); }
  };

  if (loading) {
    return (
      <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
        <LoadingSkeleton type="list" count={3} />
      </div>
    );
  }

  const items = cart?.items || [];
  const total = cart?.totalPrice || 0;

  if (items.length === 0) {
    navigate('/cart');
    return null;
  }

  return (
    <div className="mx-auto max-w-7xl px-4 py-8 sm:px-6 lg:px-8">
      <div className="mb-8">
        <p className="text-sm font-semibold uppercase tracking-[0.25em] text-teal-700">Checkout</p>
        <h1 className="font-display text-4xl font-bold tracking-tight text-slate-950">Complete your order</h1>
        <p className="mt-2 text-sm text-slate-500">Add your delivery details and choose how you want to pay.</p>
      </div>

      <div className="grid gap-8 lg:grid-cols-[1.1fr_0.9fr] lg:items-start">
        <div className="space-y-6">
          <div className="rounded-[2rem] border border-white/70 bg-white/85 p-6 shadow-card backdrop-blur sm:p-8">
            <h2 className="font-display text-2xl font-bold text-slate-950">Delivery Address</h2>
            {savedAddresses.length > 0 && (
              <div className="mt-6 grid gap-3">
                {savedAddresses.map((item) => (
                  <button
                    key={item.addressId}
                    type="button"
                    onClick={() => {
                      setSelectedAddressId(item.addressId);
                      setAddress({
                        recipientName: item.recipientName || '',
                        mobileNumber: item.mobileNumber || '',
                        flatNumber: item.flatNumber || '',
                        streetAddress: item.streetAddress || '',
                        city: item.city || '',
                        state: item.state || '',
                        pincode: item.pincode || '',
                        country: item.country || 'India',
                      });
                    }}
                    className={`rounded-[1.5rem] border p-4 text-left transition ${selectedAddressId === item.addressId ? 'border-teal-500 bg-teal-50/70' : 'border-slate-200 bg-slate-50/70 hover:border-slate-300'}`}
                  >
                    <div className="flex items-center gap-2">
                      <span className="font-semibold text-slate-950">{item.label || 'Saved Address'}</span>
                      {item.defaultAddress && <span className="rounded-full bg-slate-900 px-3 py-1 text-[11px] font-semibold text-white">Default</span>}
                    </div>
                    <p className="mt-2 text-sm leading-6 text-slate-600">
                      {item.recipientName}, {item.mobileNumber}<br />
                      {item.flatNumber ? `${item.flatNumber}, ` : ''}{item.streetAddress}<br />
                      {item.city}, {item.state} - {item.pincode}
                    </p>
                  </button>
                ))}
              </div>
            )}
            <div className="mt-6 grid gap-5 sm:grid-cols-2">
              {[
                {n:'recipientName',l:'Recipient Name',ph:'Full name'},
                {n:'mobileNumber',l:'Mobile Number',ph:'10-digit mobile'},
                {n:'flatNumber',l:'Flat / House No.',ph:'Flat 101, Block B'},
                {n:'streetAddress',l:'Street Address',ph:'MG Road, Sector 4'},
                {n:'city',l:'City',ph:'Mumbai'},
                {n:'state',l:'State',ph:'Maharashtra'},
                {n:'pincode',l:'PIN Code',ph:'400001'},
                {n:'country',l:'Country',ph:'India'},
              ].map(f => (
                <div key={f.n} className={f.n === 'streetAddress' ? 'sm:col-span-2' : ''}>
                  <label className="mb-2 block text-sm font-medium text-slate-700">{f.l}</label>
                  <input
                    className="w-full rounded-2xl border border-slate-200 bg-slate-50 px-4 py-3.5 text-sm text-slate-700 outline-none transition focus:border-teal-500 focus:bg-white focus:ring-4 focus:ring-teal-100"
                    name={f.n}
                    value={address[f.n]}
                    onChange={handleAddr}
                    placeholder={f.ph}
                  />
                </div>
              ))}
            </div>
            <div className="mt-5 grid gap-4 sm:grid-cols-[1fr_auto] sm:items-center">
              <input
                className="w-full rounded-2xl border border-slate-200 bg-slate-50 px-4 py-3.5 text-sm text-slate-700 outline-none transition focus:border-teal-500 focus:bg-white focus:ring-4 focus:ring-teal-100"
                placeholder="Address label (Home, Office)"
                value={addressLabel}
                onChange={(e) => setAddressLabel(e.target.value)}
                disabled={selectedAddressId !== null}
              />
              <label className="flex items-center gap-3 text-sm text-slate-600">
                <input
                  type="checkbox"
                  checked={saveAddress}
                  onChange={(e) => setSaveAddress(e.target.checked)}
                  disabled={selectedAddressId !== null}
                />
                Save for future orders
              </label>
            </div>
            {selectedAddressId !== null && (
              <button
                type="button"
                className="mt-4 text-sm font-semibold text-teal-700 transition hover:text-teal-800"
                onClick={() => {
                  setSelectedAddressId(null);
                  setAddress({
                    recipientName: user?.fullName || '',
                    mobileNumber: '',
                    flatNumber: '',
                    streetAddress: '',
                    city: '',
                    state: '',
                    pincode: '',
                    country: 'India',
                  });
                }}
              >
                Use a new address instead
              </button>
            )}
          </div>

          <div className="rounded-[2rem] border border-white/70 bg-white/85 p-6 shadow-card backdrop-blur sm:p-8">
            <h2 className="font-display text-2xl font-bold text-slate-950">Payment Method</h2>
            <div className="mt-6 space-y-4">
              {[
                { value:'COD', label:'Cash on Delivery', desc:'Pay when your books arrive' },
                { value:'WALLET', label:'Pay via Wallet', desc:`Balance: ₹${wallet?.currentBalance?.toFixed(2) || '0.00'}` },
                { value:'RAZORPAY', label:'Credit/Debit Card / UPI', desc:'Secure online payment via Razorpay' },
              ].map(opt => (
                <label key={opt.value} className={`flex cursor-pointer items-start gap-4 rounded-[1.5rem] border p-4 transition ${payMode === opt.value ? 'border-teal-500 bg-teal-50/70' : 'border-slate-200 bg-slate-50/70 hover:border-slate-300'}`}>
                  <input
                    type="radio"
                    name="payMode"
                    value={opt.value}
                    checked={payMode === opt.value}
                    onChange={() => setPayMode(opt.value)}
                    className="mt-1"
                  />
                  <div>
                    <div className="font-semibold text-slate-950">{opt.label}</div>
                    <div className="mt-1 text-sm text-slate-500">{opt.desc}</div>
                  </div>
                </label>
              ))}
            </div>
          </div>
        </div>

        <div className="rounded-[2rem] border border-white/70 bg-slate-950 p-6 text-white shadow-soft lg:sticky lg:top-28">
          <h2 className="font-display text-2xl font-bold">Order Summary</h2>
          <div className="mt-6 space-y-4">
            {items.map(i => (
              <div key={i.itemId} className="flex items-start justify-between gap-4 text-sm text-slate-300">
                <span className="max-w-[18rem]">{i.bookTitle} ×{i.quantity}</span>
                <span className="shrink-0 text-white">₹{(i.price * i.quantity).toFixed(2)}</span>
              </div>
            ))}
          </div>
          <div className="my-6 h-px bg-white/10" />
          <div className="flex items-center justify-between">
            <span className="text-sm uppercase tracking-[0.2em] text-slate-400">Total</span>
            <span className="text-3xl font-bold tracking-tight">₹{total.toFixed(2)}</span>
          </div>
          <button
            className="mt-6 w-full rounded-full bg-white px-6 py-3.5 text-sm font-semibold text-slate-950 transition hover:-translate-y-0.5 hover:bg-slate-100 disabled:cursor-not-allowed disabled:opacity-70"
            onClick={placeOrder}
            disabled={placing}
          >
            {placing ? 'Placing Order...' : payMode === 'RAZORPAY' ? 'Pay Now' : 'Place Order'}
          </button>
          <p className="mt-4 text-center text-xs text-slate-400">Your payment information is handled securely.</p>
        </div>
      </div>
    </div>
  );
};

export default CheckoutPage;

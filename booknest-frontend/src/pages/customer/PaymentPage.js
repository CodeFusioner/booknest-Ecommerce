// PaymentPage.js - Simple redirect/confirmation page after payment
import React from 'react';
import { useNavigate } from 'react-router-dom';
const PaymentPage = () => {
  const navigate = useNavigate();
  return (
    <div className="container page-pad" style={{textAlign:'center', paddingTop:80}}>
      <div style={{fontSize:'4rem', marginBottom:24}}>✅</div>
      <h1 style={{fontSize:'2rem', marginBottom:12}}>Payment Successful!</h1>
      <p style={{color:'var(--text-muted)', marginBottom:32}}>Your order has been placed. You will receive a confirmation shortly.</p>
      <div style={{display:'flex', gap:16, justifyContent:'center'}}>
        <button className="btn btn-primary btn-lg" onClick={()=>navigate('/orders')}>View Orders</button>
        <button className="btn btn-outline btn-lg" onClick={()=>navigate('/')}>Continue Shopping</button>
      </div>
    </div>
  );
};
export default PaymentPage;

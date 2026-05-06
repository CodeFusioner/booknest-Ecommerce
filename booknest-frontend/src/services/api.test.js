import { loadRazorpay } from './api';

describe('loadRazorpay', () => {
  beforeEach(() => {
    document.body.innerHTML = '';
    delete window.Razorpay;
  });

  test('resolves true when Razorpay is already loaded', async () => {
    window.Razorpay = function Razorpay() {};

    await expect(loadRazorpay()).resolves.toBe(true);
    expect(document.querySelectorAll('script[src="https://checkout.razorpay.com/v1/checkout.js"]')).toHaveLength(0);
  });

  test('appends checkout script when Razorpay is not loaded', () => {
    const promise = loadRazorpay();
    const script = document.querySelector('script[src="https://checkout.razorpay.com/v1/checkout.js"]');

    expect(script).not.toBeNull();
    script.onload();

    return expect(promise).resolves.toBe(true);
  });
});

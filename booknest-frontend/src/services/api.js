// =============================================================
// api.js - Centralized API configuration and service functions
// =============================================================
//
// This file contains ALL the functions that talk to the backend.
// Instead of writing axios calls scattered throughout components,
// we keep them all here for easy maintenance.
//
// BASE_URL points to the API Gateway (port 8080).
// The gateway routes each request to the correct microservice.

import axios from 'axios';

// ── Base URL ──────────────────────────────────────────────────────────────────
// All requests go to the API Gateway first
const BASE_URL = process.env.REACT_APP_API_BASE_URL || 'http://localhost:8080';
const AUTH_SERVICE_URL = process.env.REACT_APP_AUTH_SERVICE_URL || 'http://localhost:8081';
// ── Axios instance with default config ───────────────────────────────────────
const api = axios.create({
  baseURL: BASE_URL,
  headers: { 'Content-Type': 'application/json' },
});

/**
 * Request Interceptor
 * Automatically attaches the JWT token to every request.
 *
 * Flow:
 * 1. User logs in → JWT token saved in localStorage
 * 2. Every subsequent request → this interceptor adds the token
 * 3. Backend validates the token and processes the request
 */
api.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('token');
    if (token) {
      // Add Authorization header: "Bearer eyJhbGci..."
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

/**
 * Response Interceptor
 * Handles 401 Unauthorized globally.
 * If the token expires, automatically redirect to login.
 */
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Token expired or invalid → clear storage and redirect
      localStorage.clear();
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// =============================================================
// AUTH SERVICE CALLS  (→ port 8081 via gateway)
// =============================================================
export const authAPI = {
  /** Register a new account */
  register: (data) => api.post('/api/auth/register', data),

  /** Login and get JWT token */
  login: (data) => api.post('/api/auth/login', data),

  /** Refresh an existing token */
  refreshToken: (token) => api.post(`/api/auth/refresh?token=${encodeURIComponent(token)}`),

  /** Logout current session */
  logout: () => api.post('/api/auth/logout'),

  /** Validate an existing token */
  validateToken: (token) => api.get(`/api/auth/validate?token=${encodeURIComponent(token)}`),

  /** Get user profile by ID */
  getUserById: (userId) => api.get(`/api/auth/user/${userId}`),

  /** Update profile (name, mobile) */
  updateProfile: (userId, data) => api.put(`/api/auth/user/${userId}`, data),

  /** Change password */
  changePassword: (userId, data) => api.put(`/api/auth/user/${userId}/password`, data),

  /** Saved address management */
  getAddresses: (userId) => api.get(`/api/auth/user/${userId}/addresses`),
  addAddress: (userId, data) => api.post(`/api/auth/user/${userId}/addresses`, data),
  updateAddress: (userId, addressId, data) => api.put(`/api/auth/user/${userId}/addresses/${addressId}`, data),
  deleteAddress: (userId, addressId) => api.delete(`/api/auth/user/${userId}/addresses/${addressId}`),

  /** Admin: get all users */
  getAllUsers: () => api.get('/api/auth/users'),
  getUsersPage: (params) => api.get('/api/auth/users/page', { params }),

  /** Admin: suspend/activate a user */
  toggleUserStatus: (userId, active) => api.put(`/api/auth/user/${userId}/status?active=${active}`),

  /** Admin: delete a user */
  deleteUser: (userId) => api.delete(`/api/auth/user/${userId}`),

  /** GitHub OAuth URL */
  getGithubLoginUrl: () => `${AUTH_SERVICE_URL}/oauth2/authorization/github`,
};

// =============================================================
// BOOK SERVICE CALLS  (→ port 8082 via gateway)
// =============================================================
export const bookAPI = {
  getAllBooks:    () => api.get('/api/books'),
  getBooksPage:   (params) => api.get('/api/books/paged', { params }),
  discover:       (params) => api.get('/api/books/discover', { params }),
  autocomplete:   (q) => api.get(`/api/books/autocomplete?q=${encodeURIComponent(q)}`),
  recommendations:(params) => api.get('/api/books/recommendations', { params }),
  getBookById:   (id) => api.get(`/api/books/${id}`),
  searchBooks:   (q) => api.get(`/api/books/search?q=${encodeURIComponent(q)}`),
  getByGenre:    (genre) => api.get(`/api/books/genre/${genre}`),
  getByAuthor:   (author) => api.get(`/api/books/author/${encodeURIComponent(author)}`),
  getFeatured:   () => api.get('/api/books/featured'),
  getNewArrivals:() => api.get('/api/books/new-arrivals'),
  getTopRated:   () => api.get('/api/books/top-rated'),
  getAllGenres:   () => api.get('/api/books/genres'),
  getGenreAnalytics: () => api.get('/api/books/analytics/genres'),
  getInventoryAnalytics: (lowStockThreshold = 5) =>
    api.get(`/api/books/analytics/inventory?lowStockThreshold=${lowStockThreshold}`),

  // Admin operations
  addBook:    (data) => api.post('/api/books', data),
  updateBook: (id, data) => api.put(`/api/books/${id}`, data),
  deleteBook: (id) => api.delete(`/api/books/${id}`),
  updateStock:(id, qty) => api.patch(`/api/books/${id}/stock`, { quantity: qty }),
  updateRating: (id, rating, reviewCount) =>
    api.patch(`/api/books/${id}/rating`, { rating, reviewCount }),
  uploadCover: (file) => {
    const formData = new FormData();
    formData.append('file', file);
    return api.post('/api/books/upload-cover', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },
};

// =============================================================
// CART SERVICE CALLS  (→ port 8083 via gateway)
// =============================================================
export const cartAPI = {
  getCart:        (userId) => api.get(`/api/cart/${userId}`),
  addItem:        (userId, data) => api.post(`/api/cart/${userId}/items`, data),
  removeItem:     (userId, itemId) => api.delete(`/api/cart/${userId}/items/${itemId}`),
  updateQuantity: (userId, itemId, quantity) =>
    api.patch(`/api/cart/${userId}/items/${itemId}`, { quantity }),
  clearCart:      (userId) => api.delete(`/api/cart/${userId}/clear`),
  getTotal:       (userId) => api.get(`/api/cart/${userId}/total`),
  getAllCarts:    () => api.get('/api/cart/all'),
};

// =============================================================
// ORDER SERVICE CALLS  (→ port 8084 via gateway)
// =============================================================
export const orderAPI = {
  placeOrder:       (data) => api.post('/api/orders/place', data),
  confirmPayment:   (data) => api.post('/api/orders/confirm-payment', data),
  getOrderById:     (id) => api.get(`/api/orders/${id}`),
  getOrdersByUser:  (userId) => api.get(`/api/orders/user/${userId}`),
  cancelOrder:      (orderId, userId) =>
    api.put(`/api/orders/${orderId}/cancel`, { userId }),

  // Admin
  getAllOrders:  () => api.get('/api/orders/all'),
  getOrdersPage: (params) => api.get('/api/orders/page', { params }),
  changeStatus: (orderId, status) =>
    api.put(`/api/orders/${orderId}/status`, { status }),
  deleteOrder:  (orderId) => api.delete(`/api/orders/${orderId}`),
  getAnalytics: () => api.get('/api/orders/analytics'),
  downloadInvoice: (orderId) => api.get(`/api/orders/${orderId}/invoice`, { responseType: 'blob' }),
};

// =============================================================
// WALLET SERVICE CALLS  (→ port 8085 via gateway)
// =============================================================
export const walletAPI = {
  createWallet:   (userId) => api.post(`/api/wallet/create/${userId}`),
  getWallet:     (userId) => api.get(`/api/wallet/${userId}`),
  deposit:       (userId, amount, remarks) =>
    api.post(`/api/wallet/${userId}/deposit`, { amount, remarks }),
  pay:           (userId, amount, orderId) =>
    api.post(`/api/wallet/${userId}/pay`, { amount, orderId }),
  getStatements: (userId) => api.get(`/api/wallet/${userId}/statements`),
  getAllWallets: () => api.get('/api/wallet/all'),
  deleteWallet:  (userId) => api.delete(`/api/wallet/${userId}`),
};

// =============================================================
// REVIEW SERVICE CALLS  (→ port 8086 via gateway)
// =============================================================
export const reviewAPI = {
  addReview:    (data) => api.post('/api/reviews', data),
  getByBook:    (bookId) => api.get(`/api/reviews/book/${bookId}`),
  getByUser:    (userId) => api.get(`/api/reviews/user/${userId}`),
  getAvgRating: (bookId) => api.get(`/api/reviews/book/${bookId}/avg`),
  updateReview: (reviewId, data) => api.put(`/api/reviews/${reviewId}`, data),
  deleteReview: (reviewId) => api.delete(`/api/reviews/${reviewId}`),
  getAllReviews: () => api.get('/api/reviews/all'),
  getReviewsPage: (params) => api.get('/api/reviews/all/page', { params }),
  approveReview: (reviewId, approved = true) => api.put(`/api/reviews/${reviewId}/approve?approved=${approved}`),
};

// =============================================================
// NOTIFICATION SERVICE CALLS  (→ port 8087 via gateway)
// =============================================================
export const notificationAPI = {
  send:           (data) => api.post('/api/notifications/send', data),
  sendEmail:      (data) => api.post('/api/notifications/email', data),
  getByUser:      (userId) => api.get(`/api/notifications/user/${userId}`),
  getByUserPage:  (userId, params) => api.get(`/api/notifications/user/${userId}/page`, { params }),
  getUnreadCount: (userId) => api.get(`/api/notifications/user/${userId}/unread-count`),
  markRead:       (notifId) => api.put(`/api/notifications/${notifId}/read`),
  markAllRead:    (userId) => api.put(`/api/notifications/user/${userId}/read-all`),
  deleteRead:     (userId) => api.delete(`/api/notifications/user/${userId}/read`),
  getPreferences: (userId) => api.get(`/api/notifications/user/${userId}/preferences`),
  updatePreferences: (userId, data) => api.put(`/api/notifications/user/${userId}/preferences`, data),
  deleteNotif:    (notifId) => api.delete(`/api/notifications/${notifId}`),
  getAll:         () => api.get('/api/notifications/all'),
  getAllPage:     (params) => api.get('/api/notifications/all/page', { params }),
};

// =============================================================
// WISHLIST SERVICE CALLS  (→ port 8088 via gateway)
// =============================================================
export const wishlistAPI = {
  getWishlist:  (userId) => api.get(`/api/wishlist/${userId}`),
  addBook:      (userId, data) => api.post(`/api/wishlist/${userId}/items`, data),
  removeBook:   (userId, itemId) => api.delete(`/api/wishlist/${userId}/items/${itemId}`),
  clearWishlist:(userId) => api.delete(`/api/wishlist/${userId}/clear`),
  moveToCart:   (userId, itemId) => api.post(`/api/wishlist/${userId}/items/${itemId}/move-to-cart`),
  getAllWishlists: () => api.get('/api/wishlist/all'),
};

// =============================================================
// RAZORPAY HELPER
// =============================================================
/**
 * loadRazorpay()
 *
 * Dynamically loads the Razorpay checkout script.
 * We load it on demand (not in index.html) so it doesn't
 * slow down initial page load.
 *
 * @returns {Promise<boolean>} - true if loaded, false if failed
 */
export const loadRazorpay = () => {
  return new Promise((resolve) => {
    // Check if script is already loaded
    if (window.Razorpay) {
      resolve(true);
      return;
    }
    const script = document.createElement('script');
    script.src = 'https://checkout.razorpay.com/v1/checkout.js';
    script.onload  = () => resolve(true);
    script.onerror = () => resolve(false);
    document.body.appendChild(script);
  });
};

export default api;

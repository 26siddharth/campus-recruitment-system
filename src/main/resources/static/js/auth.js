/**
 * Shared auth utilities for Campus Recruitment System.
 * Token stored in localStorage. Add to Authorization header for API calls.
 */

const API_BASE = window.location.origin + '/api';

function getToken() {
  return localStorage.getItem('token');
}

function getAuthHeaders(customHeaders = {}) {
  const token = getToken();
  const headers = { 'Content-Type': 'application/json', ...customHeaders };
  if (token) headers['Authorization'] = 'Bearer ' + token;
  return headers;
}

function getCurrentUser() {
  try {
    return JSON.parse(localStorage.getItem('user') || '{}');
  } catch {
    return {};
  }
}

function saveAuth(data) {
  localStorage.setItem('token', data.token);
  localStorage.setItem('user', JSON.stringify({
    email: data.email,
    name: data.name,
    role: data.role,
    userId: data.userId,
    approved: data.approved
  }));
}

function clearAuth() {
  localStorage.removeItem('token');
  localStorage.removeItem('user');
}

function redirectToDashboard(role) {
  const routes = {
    ADMIN: '/admin/dashboard.html',
    STUDENT: '/student/dashboard.html',
    COMPANY: '/company/dashboard.html'
  };
  const path = routes[role];
  if (path) window.location.href = path;
  else window.location.href = '/index.html';
}

/**
 * Call from protected pages. Ensures token exists and role matches.
 * @param {string} requiredRole - 'ADMIN' | 'STUDENT' | 'COMPANY'
 * @returns {boolean} - true if access allowed
 */
function requireAuth(requiredRole) {
  const token = getToken();
  const user = getCurrentUser();
  if (!token || !user.role) {
    window.location.href = '/index.html';
    return false;
  }
  if (user.role !== requiredRole) {
    document.body.innerHTML = `
      <div class="container mt-5 text-center">
        <h2 class="text-danger">Access Denied</h2>
        <p>You do not have permission to view this page.</p>
        <a href="/index.html" class="btn btn-primary">Go to Login</a>
      </div>
    `;
    return false;
  }
  return true;
}

/**
 * Fetch API with JWT in Authorization header.
 */
async function api(url, options = {}) {
  let headers = getAuthHeaders(options.headers);
  if (options.body && options.body instanceof FormData) delete headers['Content-Type'];
  const res = await fetch(API_BASE + url, {
    ...options,
    headers: { ...headers, ...options.headers }
  });
  const text = await res.text();
  let data = null;
  try {
    data = text ? JSON.parse(text) : null;
  } catch (_) {}
  if (!res.ok) {
    const msg = data?.message || (data?.validationErrors && data.validationErrors.join(', ')) || res.statusText;
    const error = new Error(msg);
    error.status = res.status;
    throw error;
  }
  return data;
}

/**
 * Registration helper for standalone register.html.
 * Expects inputs with IDs: regName, regEmail, regPassword, regRole
 * and a message div with ID: registerMessage.
 */
async function register() {
  const msgEl = document.getElementById('registerMessage');
  if (msgEl) {
    msgEl.className = 'alert d-none';
    msgEl.textContent = '';
  }

  const nameInput = document.getElementById('regName');
  const emailInput = document.getElementById('regEmail');
  const passwordInput = document.getElementById('regPassword');
  const roleSelect = document.getElementById('regRole');

  const name = nameInput ? nameInput.value.trim() : '';
  const email = emailInput ? emailInput.value.trim() : '';
  const password = passwordInput ? passwordInput.value : '';
  const role = roleSelect ? roleSelect.value : 'STUDENT';

  const payload = { name, email, password, role };

  try {
    await api('/auth/register', {
      method: 'POST',
      body: JSON.stringify(payload)
    });
    if (msgEl) {
      msgEl.className = 'alert alert-success';
      msgEl.textContent = 'Registration successful';
    } else {
      alert('Registration successful');
    }
  } catch (err) {
    const msg = err.message || 'Registration failed';
    if (msgEl) {
      msgEl.className = 'alert alert-danger';
      msgEl.textContent = msg;
    } else {
      alert(msg);
    }
  }
}

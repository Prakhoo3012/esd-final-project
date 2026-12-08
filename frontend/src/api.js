// All calls to the Spring Boot backend. Session cookie (Google login) is sent with credentials: 'include'.
export const API = import.meta.env.VITE_API_URL || 'http://localhost:8080';

export class ApiError extends Error {
  constructor(status, message, fieldErrors = {}) {
    super(message);
    this.status = status;
    this.fieldErrors = fieldErrors;
  }
}

async function request(path, options = {}) {
  let res;
  try {
    res = await fetch(API + path, { credentials: 'include', ...options });
  } catch {
    throw new ApiError(0, 'Cannot reach the server. Check that the backend is running.');
  }
  if (res.ok) {
    return res.status === 204 ? null : res.json();
  }
  let body = {};
  try { body = await res.json(); } catch { /* not json */ }
  throw new ApiError(res.status, body.message || `Request failed (${res.status})`, body.fieldErrors || {});
}

export const loginUrl = `${API}/oauth2/authorization/google`;
export const photoSrc = (url) => (url ? API + url : null);

export const getMe = () => request('/api/me');
export const logout = () => request('/api/logout', { method: 'POST' });
export const getDepartments = () => request('/api/departments');
export const getMyEmployee = () => request('/api/employees/me');

export const listEmployees = ({ q = '', departmentId = '', page = 0, size = 8 }) => {
  const p = new URLSearchParams({ q, page, size });
  if (departmentId) p.set('departmentId', departmentId);
  return request(`/api/employees?${p}`);
};

const toFormData = (v) => {
  const fd = new FormData();
  ['employeeCode', 'firstName', 'lastName', 'email', 'title', 'departmentId'].forEach((k) => {
    if (v[k] !== undefined && v[k] !== null) fd.append(k, v[k]);
  });
  if (v.photo) fd.append('photo', v.photo);
  return fd;
};

export const createEmployee = (v) => request('/api/employees', { method: 'POST', body: toFormData(v) });
export const updateEmployee = (id, v) => request(`/api/employees/${id}`, { method: 'PUT', body: toFormData(v) });
export const deleteEmployee = (id) => request(`/api/employees/${id}`, { method: 'DELETE' });

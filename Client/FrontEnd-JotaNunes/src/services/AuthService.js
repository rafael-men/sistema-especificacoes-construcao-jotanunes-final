import { API_URL } from '../main.jsx';

const cookieOptions = {
  credentials: 'include',
};

export const loginUser = async (email, password) => {
  const response = await fetch(`${API_URL}/user/auth/login`, {
    method: 'POST',
    ...cookieOptions,
    headers: {
      'Content-Type': 'application/json',
    },
    body: JSON.stringify({ email, password }),
  });

  if (!response.ok) {
    throw new Error('Falha no login');
  }
};

export const logoutUser = async () => {
  await fetch(`${API_URL}/user/auth/logout`, {
    method: 'POST',
    ...cookieOptions,
  });
};

export const authFetch = async (url, options = {}) => {
  const headers = {
    ...(options.headers || {}),
    'Content-Type': 'application/json',
  };

  const response = await fetch(url, {
    ...options,
    ...cookieOptions,
    headers,
  });

  let data;
  const contentType = response.headers.get('content-type');

  if (contentType && contentType.includes('application/json')) {
    data = await response.json();
  } else {
    data = await response.text();
  }

  if (!response.ok) {
    throw new Error(data?.error || 'Falha na requisição');
  }

  return data;
};

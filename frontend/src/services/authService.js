import axios from 'axios';

const authClient = axios.create({
  baseURL: '/auth',
  withCredentials: true,
  headers: {
    'Accept': 'application/json',
    'Content-Type': 'application/json'
  },
  timeout: 10000
});

export async function register(name, email, password) {
  try {
    const response = await authClient.post(
      '/register',
      { name, email, password },
      { withCredentials: true }
    );
    return response.data;
  } catch (error) {
    const message = error?.response?.data?.error
      || error?.response?.data
      || 'Registrierung fehlgeschlagen';
    throw new Error(message);
  }
}

export async function login(email, password) {
  try {
    const response = await authClient.post(
      '/login',
      { email, password },
      { withCredentials: true }
    );

    if (response.data?.name) {
      localStorage.setItem('is_logged_in', 'true');
      localStorage.setItem('user_email', email);
      localStorage.setItem('user_name', response.data.name);
    }

    return response.data;
  } catch (error) {
    const message = error?.response?.data?.error
      || error?.response?.data
      || 'E-Mail oder Passwort falsch';
    throw new Error(message);
  }
}

export function logout() {
  localStorage.removeItem('is_logged_in');
  localStorage.removeItem('user_email');
  localStorage.removeItem('user_name');
  window.location.href = '/login';
}

export function isAuthenticated() {
  return localStorage.getItem('is_logged_in') === 'true';
}

export function getUserEmail() {
  return localStorage.getItem('user_email');
}

export function getUserName() {
  return localStorage.getItem('user_name');
}

export function setUserEmail(email) {
  if (email) {
    localStorage.setItem('user_email', email);
  }
}

export function setUserName(name) {
  if (name) {
    localStorage.setItem('user_name', name);
  }
}

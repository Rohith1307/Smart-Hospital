import { createContext, useContext, useEffect, useReducer } from 'react';
import api from '../services/api';

const AuthContext = createContext(null);
const initial = { token: sessionStorage.getItem('medicore_token'), user: null, loading: !!sessionStorage.getItem('medicore_token') };
function reducer(state, action) {
  switch (action.type) {
    case 'ready': return { token: action.token, user: action.user, loading: false };
    case 'updateUser': return { ...state, user: { ...state.user, ...action.user } };
    case 'logout': return { token: null, user: null, loading: false };
    default: return state;
  }
}

export function AuthProvider({ children }) {
  const [state, dispatch] = useReducer(reducer, initial);

  useEffect(() => {
    if (!state.token) return;
    let active = true;
    api.get('/api/auth/me')
      .then((user) => { if (active) dispatch({ type: 'ready', token: state.token, user }); })
      .catch(() => { if (active) { sessionStorage.removeItem('medicore_token'); dispatch({ type: 'logout' }); } });
    return () => { active = false; };
  }, []);

  useEffect(() => {
    const handleUnauthorized = () => dispatch({ type: 'logout' });
    window.addEventListener('medicore:unauthorized', handleUnauthorized);
    return () => window.removeEventListener('medicore:unauthorized', handleUnauthorized);
  }, []);

  async function authenticate(path, payload) {
    const result = await api.post(path, payload);
    sessionStorage.setItem('medicore_token', result.token);
    dispatch({ type: 'ready', token: result.token, user: result });
    return result;
  }
  function logout() { sessionStorage.removeItem('medicore_token'); dispatch({ type: 'logout' }); }
  function updateUser(changes) { dispatch({ type: 'updateUser', user: changes }); }

  return <AuthContext.Provider value={{ ...state, login: (data) => authenticate('/api/auth/login', data), register: (data) => authenticate('/api/auth/register', data), logout, updateUser }}>
    {children}
  </AuthContext.Provider>;
}

export function useAuth() {
  const value = useContext(AuthContext);
  if (!value) throw new Error('useAuth must be used within AuthProvider');
  return value;
}

export function homeFor(roles = []) {
  if (roles.includes('ROLE_ADMIN')) return '/admin/staff';
  if (roles.includes('ROLE_DOCTOR')) return '/doctor';
  if (roles.includes('ROLE_NURSE')) return '/nurse';
  if (roles.includes('ROLE_PATIENT')) return '/patient';
  return '/';
}

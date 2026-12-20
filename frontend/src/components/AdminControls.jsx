import { useEffect, useState } from 'react';
import { NavLink } from 'react-router-dom';
import { ArrowRight, ClipboardCheck, Moon, Settings, Sun, UsersRound } from 'lucide-react';
import { setThemePreference, THEME_CHANGE_EVENT } from '../utils/theme';

const destinations = [
  { to: '/admin/staff', title: 'Staff requests', description: 'Review new doctor and nurse accounts', icon: ClipboardCheck },
  { to: '/admin/accounts', title: 'Manage accounts', description: 'Find accounts and control access', icon: UsersRound },
  { to: '/admin/settings', title: 'My settings', description: 'Edit profile and password', icon: Settings },
];

export function AdminNavigation() {
  return <nav className="admin-navigation mt-8 rounded-card border p-4 sm:p-5" aria-label="Admin workspace">
    <p className="mb-4 px-1 text-xs font-bold uppercase tracking-[.18em]">Admin workspace</p>
    <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
      {destinations.map(({ to, title, description, icon: Icon }) => <NavLink key={to} to={to} className={({ isActive }) => `admin-navigation-link group flex min-h-24 items-center gap-4 rounded-2xl border px-4 py-4 sm:px-5 ${isActive ? 'is-active' : ''}`}>
        <span className="admin-navigation-icon grid h-12 w-12 shrink-0 place-items-center rounded-xl"><Icon size={24} aria-hidden="true" /></span>
        <span className="min-w-0 flex-1"><span className="block text-base font-bold sm:text-lg">{title}</span><span className="admin-navigation-description mt-1 block text-xs leading-5 sm:text-sm">{description}</span></span>
        <ArrowRight size={20} className="admin-navigation-arrow shrink-0 transition-transform group-hover:translate-x-1" aria-hidden="true" />
      </NavLink>)}
    </div>
  </nav>;
}

export function AdminThemeToggle() {
  const [theme, setTheme] = useState(() => document.documentElement.dataset.medicoreTheme || 'light');
  useEffect(() => {
    const sync = () => setTheme(document.documentElement.dataset.medicoreTheme || 'light');
    window.addEventListener(THEME_CHANGE_EVENT, sync);
    return () => window.removeEventListener(THEME_CHANGE_EVENT, sync);
  }, []);
  const dark = theme === 'dark';
  return <button type="button" className="admin-theme-toggle grid h-12 w-12 place-items-center rounded-full border" onClick={() => setThemePreference(dark ? 'light' : 'dark')} aria-label={`Switch to ${dark ? 'light' : 'dark'} theme`} title={`Switch to ${dark ? 'light' : 'dark'} theme`}>
    {dark ? <Sun size={22} aria-hidden="true" /> : <Moon size={22} aria-hidden="true" />}
  </button>;
}

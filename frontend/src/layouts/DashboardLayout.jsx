import { useEffect, useRef, useState } from 'react';
import { NavLink, Outlet, useLocation, useNavigate } from 'react-router-dom';
import { motion, useReducedMotion } from 'framer-motion';
import { Activity, Bell, CalendarDays, ClipboardList, FileHeart, HeartPulse, LayoutDashboard, LogOut, Menu, Moon, Search, Settings, Stethoscope, Sun, Users, X } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import AssessmentAssistant from '../components/AssessmentAssistant';
import UserAvatar from '../components/UserAvatar';
import { NotificationProvider, useNotifications } from '../context/NotificationContext';
import { setThemePreference, THEME_CHANGE_EVENT } from '../utils/theme';

const links = {
  patient: [
    ['Overview', '', LayoutDashboard], ['Symptom assessment', 'assessment', HeartPulse],
    ['Appointments', 'appointments', CalendarDays], ['Medical records', 'records', FileHeart],
    ['Prescriptions', 'prescriptions', Stethoscope],
    ['Notifications', 'notifications', Bell], ['Settings', 'settings', Settings],
  ],
  doctor: [
    ['Overview', '', LayoutDashboard], ['Patient queue', 'queue', ClipboardList],
    ['My patients', 'patients', Users], ['Appointments', 'appointments', CalendarDays],
    ['Consultation notes', 'consultations', FileHeart], ['Prescriptions', 'prescriptions', Stethoscope],
    ['Notifications', 'notifications', Bell], ['Settings', 'settings', Settings],
  ],
  nurse: [
    ['Overview', '', LayoutDashboard], ['Patient intake', 'intake', ClipboardList],
    ['Assigned patients', 'assignments', Users], ['Appointments', 'appointments', CalendarDays],
    ['Vital signs', 'vitals', Activity], ['Patient records', 'records', FileHeart],
    ['Notifications', 'notifications', Bell], ['Settings', 'settings', Settings],
  ],
};

function DashboardShell({ role }) {
  const { user, logout } = useAuth();
  const { data: notifications } = useNotifications();
  const unreadCount = notifications?.filter((item) => !item.isRead).length || 0;
  const navigate = useNavigate();
  const location = useLocation();
  const reducedMotion = useReducedMotion();
  const [open, setOpen] = useState(false);
  const [mobile, setMobile] = useState(() => window.matchMedia('(max-width: 1023px)').matches);
  const [collapsed, setCollapsed] = useState(false);
  const [query, setQuery] = useState('');
  const [profileOpen, setProfileOpen] = useState(false);
  const [activeTheme, setActiveTheme] = useState(() => document.documentElement.dataset.medicoreTheme || 'light');
  const sidebarRef = useRef(null);
  const menuButtonRef = useRef(null);
  const mobileCloseRef = useRef(null);
  useEffect(() => {
    const query = window.matchMedia('(max-width: 1023px)');
    const sync = () => setMobile(query.matches);
    sync();
    query.addEventListener('change', sync);
    return () => query.removeEventListener('change', sync);
  }, []);
  useEffect(() => {
    if (sidebarRef.current) sidebarRef.current.inert = mobile && !open;
    if (mobile && open) mobileCloseRef.current?.focus();
  }, [mobile, open]);
  useEffect(() => {
    if (!mobile || !open) return;
    const onMenuKeyDown = (event) => {
      if (event.key === 'Escape') {
        setOpen(false);
        menuButtonRef.current?.focus();
        return;
      }
      if (event.key !== 'Tab') return;
      const focusable = [...(sidebarRef.current?.querySelectorAll('a[href], button:not([disabled])') || [])]
        .filter((element) => element.getClientRects().length > 0);
      if (!focusable.length) return;
      const first = focusable[0];
      const last = focusable[focusable.length - 1];
      if (event.shiftKey && document.activeElement === first) { event.preventDefault(); last.focus(); }
      else if (!event.shiftKey && document.activeElement === last) { event.preventDefault(); first.focus(); }
    };
    document.addEventListener('keydown', onMenuKeyDown);
    return () => document.removeEventListener('keydown', onMenuKeyDown);
  }, [mobile, open]);
  useEffect(() => {
    const sync = () => setActiveTheme(document.documentElement.dataset.medicoreTheme || 'light');
    window.addEventListener(THEME_CHANGE_EVENT, sync);
    return () => window.removeEventListener(THEME_CHANGE_EVENT, sync);
  }, []);
  const profileMenuRef = useRef(null);
  useEffect(() => {
    const closeOnOutside = (event) => {
      if (sidebarRef.current?.contains(event.target)) return;
      if (window.matchMedia('(min-width: 1024px)').matches) {
        if (!collapsed) setCollapsed(true);
      } else if (open) {
        setOpen(false);
      }
    };
    document.addEventListener('pointerdown', closeOnOutside);
    return () => document.removeEventListener('pointerdown', closeOnOutside);
  }, [open, collapsed]);
  useEffect(() => {
    if (!profileOpen) return;
    const closeOnOutside = (event) => { if (!profileMenuRef.current?.contains(event.target)) setProfileOpen(false); };
    const closeOnEscape = (event) => { if (event.key === 'Escape') setProfileOpen(false); };
    document.addEventListener('pointerdown', closeOnOutside);
    document.addEventListener('keydown', closeOnEscape);
    return () => { document.removeEventListener('pointerdown', closeOnOutside); document.removeEventListener('keydown', closeOnEscape); };
  }, [profileOpen]);
  const matches = query.trim() ? links[role].filter(([label]) => label.toLowerCase().includes(query.trim().toLowerCase())) : [];
  function signOut() { logout(); navigate('/', { replace: true }); }
  return <div className="dashboard-shell min-h-screen bg-canvas lg:flex">
    <a href="#main-content" className="sr-only fixed left-4 top-4 z-50 rounded-full bg-white px-5 py-3 font-semibold text-navy shadow-lg focus:not-sr-only">Skip to content</a>
    {open && <button aria-label="Close navigation" onClick={() => setOpen(false)} className="fixed inset-0 z-30 bg-navy/60 lg:hidden" />}
    <aside ref={sidebarRef} aria-hidden={mobile && !open} role={mobile && open ? 'dialog' : undefined} aria-modal={mobile && open ? 'true' : undefined} aria-label={mobile && open ? `${role} menu` : undefined} className={`dashboard-sidebar fixed inset-y-0 left-0 z-40 flex w-[min(18rem,calc(100vw-2rem))] flex-col bg-navy text-white transition-[transform,width] duration-300 motion-reduce:transition-none lg:sticky lg:top-0 lg:h-screen lg:translate-x-0 ${open ? 'translate-x-0' : '-translate-x-full'} ${collapsed ? 'lg:w-20' : 'lg:w-72'}`}>
      <div className={`flex h-24 items-center justify-between border-b border-white/10 ${collapsed ? 'lg:flex-col lg:justify-center lg:gap-1 lg:px-2' : 'px-5'}`}>
        <NavLink to={`/${role}`} onClick={() => setOpen(false)} aria-label="MediCore AI home" className="brand-wordmark rounded-lg px-2 py-2 font-display font-bold tracking-tight"><span aria-hidden="true" className={collapsed ? 'text-2xl' : 'text-xl'}>{collapsed ? 'M' : <>Medi<span className="brand-core">Core</span> <span className="brand-ai">AI</span></>}</span></NavLink>
        <button type="button" onClick={() => setCollapsed((value) => !value)} className="sidebar-toggle hidden h-10 w-10 shrink-0 items-center justify-center rounded-xl lg:flex" aria-label={collapsed ? 'Expand sidebar' : 'Collapse sidebar'} title={collapsed ? 'Expand sidebar' : 'Collapse sidebar'}><Menu size={20} aria-hidden="true" /></button>
        <button ref={mobileCloseRef} className="rounded-lg p-2 hover:bg-white/10 lg:hidden" onClick={() => { setOpen(false); menuButtonRef.current?.focus(); }} aria-label="Close menu"><X size={20} /></button>
      </div>
      <div className={`px-5 pt-8 text-xs font-bold uppercase tracking-[.2em] text-slate-400 ${collapsed ? 'sr-only' : ''}`}>{role} workspace</div>
      <nav className="mt-4 flex-1 space-y-1 px-3" aria-label={`${role} navigation`}>
        {links[role].map(([label, path, Icon]) => <NavLink key={label} to={path || '.'} end={!path} title={collapsed ? label : undefined} onClick={() => setOpen(false)} className={({ isActive }) => `dashboard-nav-link flex items-center gap-3 rounded-2xl px-4 py-3 text-sm ${isActive ? 'bg-teal text-navy font-bold shadow-[0_0_18px_#00b5d833]' : 'text-slate-300 hover:bg-white/10 hover:text-white'}`}><Icon size={20} className="shrink-0" /><span className={collapsed ? 'sr-only' : ''}>{label}</span></NavLink>)}
      </nav>
      <div className="border-t border-white/10 p-3">
        <button onClick={signOut} className="flex w-full items-center gap-3 rounded-2xl px-4 py-3 text-sm text-slate-300 hover:bg-white/10 hover:text-white"><LogOut size={20} /><span className={collapsed ? 'sr-only' : ''}>Sign out</span></button>
      </div>
    </aside>
    <div className="min-w-0 flex-1">
      <header className="dashboard-topbar sticky top-0 z-20 flex h-20 items-center justify-between gap-4 border-b border-white/10 bg-[#202c31] px-5 text-white md:px-8">
        <div className="flex min-w-0 items-center gap-1 sm:gap-3"><button ref={menuButtonRef} className="grid h-11 w-11 shrink-0 place-items-center rounded-xl hover:bg-white/10 lg:hidden" onClick={() => { setCollapsed(false); setOpen(true); }} aria-label="Open menu" aria-expanded={open}><Menu size={22} /></button><span className="truncate font-display text-base font-bold capitalize sm:text-lg">{role}<span className="hidden sm:inline"> portal</span></span></div>
        <div className="flex items-center gap-3"><div className="relative hidden md:block"><label className="dashboard-search-shell flex items-center gap-2 rounded-full bg-white/10 px-4 py-2 text-sm text-slate-200"><Search size={16} /><span className="sr-only">Find a page</span><input type="search" value={query} onChange={(event) => setQuery(event.target.value)} onKeyDown={(event) => { if (event.key === 'Escape') setQuery(''); if (event.key === 'Enter' && matches.length) { navigate(`/${role}/${matches[0][1]}`); setQuery(''); } }} placeholder="Find a page" className="dashboard-search-input w-36 bg-transparent text-white placeholder:text-slate-400" /></label>{query && <div className="dashboard-search-results absolute right-0 top-full z-30 mt-2 w-56 rounded-2xl border border-white/15 bg-[#202c31] p-2 text-white shadow-lg">{matches.length ? matches.map(([label, path]) => <NavLink key={label} to={path || '.'} onClick={() => setQuery('')} className="block rounded-xl px-3 py-2 text-sm text-white hover:bg-white/10">{label}</NavLink>) : <p className="px-3 py-2 text-sm text-muted">No matching page</p>}</div>}</div><NavLink to="notifications" aria-label={unreadCount ? `Notifications, ${unreadCount} unread` : 'Notifications'} className="notification-trigger relative rounded-full p-2 text-slate-200 hover:bg-white/10"><Bell size={20} />{unreadCount > 0 && <span className="absolute -right-1 -top-1 grid h-5 min-w-5 place-items-center rounded-full bg-teal px-1 text-[10px] font-bold text-navy">{unreadCount > 9 ? '9+' : unreadCount}</span>}</NavLink><button type="button" onClick={() => setThemePreference(activeTheme === 'dark' ? 'light' : 'dark')} aria-label={activeTheme === 'dark' ? 'Switch to light theme' : 'Switch to dark theme'} title={activeTheme === 'dark' ? 'Light theme' : 'Dark theme'} className="theme-toggle rounded-full p-2 text-slate-200 hover:bg-white/10">{activeTheme === 'dark' ? <Sun size={20} /> : <Moon size={20} />}</button><div ref={profileMenuRef} className="relative"><button type="button" onClick={() => setProfileOpen((value) => !value)} aria-label="Open profile menu" aria-expanded={profileOpen} aria-haspopup="menu" className="rounded-full focus-visible:outline"><UserAvatar user={user} className="h-10 w-10" /></button>{profileOpen && <div role="menu" className="dashboard-profile-menu absolute right-0 top-full z-50 mt-3 w-64 rounded-2xl border border-white/15 bg-[#202c31] p-2 text-white shadow-xl"><div className="flex items-center gap-3 border-b border-white/15 px-3 py-3"><UserAvatar user={user} className="h-12 w-12 bg-[#344f58] text-teal" /><div className="min-w-0"><p className="truncate font-semibold">{user?.fullName}</p><p className="truncate text-xs text-slate-300">{user?.email}</p></div></div><NavLink role="menuitem" to="settings" onClick={() => setProfileOpen(false)} className="mt-2 block rounded-xl px-3 py-2 text-sm hover:bg-white/10">Profile and settings</NavLink><button role="menuitem" type="button" onClick={signOut} className="block w-full rounded-xl px-3 py-2 text-left text-sm hover:bg-white/10">Sign out</button></div>}</div></div>
      </header>
      <main id="main-content" tabIndex="-1" className="mx-auto max-w-content px-5 pb-28 pt-8 md:px-8"><motion.div key={location.pathname} initial={reducedMotion ? false : { opacity: 0, y: 10 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: .24 }}><Outlet /></motion.div></main>
      <AssessmentAssistant role={role} />
    </div>
  </div>;
}

export default function DashboardLayout({ role }) {
  return <NotificationProvider role={role}><DashboardShell role={role} /></NotificationProvider>;
}

import { useNavigate } from 'react-router-dom';
import { Button } from '../../components/UI';
import { AdminNavigation, AdminThemeToggle } from '../../components/AdminControls';
import { useAuth } from '../../context/AuthContext';
import SettingsPage from '../shared/SettingsPage';

export default function AdminSettingsPage() {
  const { logout } = useAuth();
  const navigate = useNavigate();
  return <main className="dashboard-shell min-h-screen bg-canvas px-5 py-8 md:px-10"><div className="mx-auto max-w-5xl">
    <header className="flex flex-wrap items-center justify-end gap-3"><AdminThemeToggle /><Button variant="secondary" onClick={() => { logout(); navigate('/login'); }}>Sign out</Button></header>
    <AdminNavigation />
    <div className="mt-8"><SettingsPage role="admin" /></div>
  </div></main>;
}

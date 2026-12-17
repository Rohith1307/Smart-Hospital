import { useEffect, useState } from 'react';
import { Link, Navigate } from 'react-router-dom';
import { ArrowLeft, ArrowRight } from 'lucide-react';
import BrandLogo from '../../components/BrandLogo';
import PasswordField from '../../components/PasswordField';
import { Button, Field } from '../../components/UI';
import { useAuth } from '../../context/AuthContext';
import api from '../../services/api';
import { THEME_CHANGE_EVENT } from '../../utils/theme';

const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const passwordPattern = /^[A-Za-z](?=[A-Za-z0-9@]*@)[A-Za-z0-9@]{6,99}$/;

export default function StaffRegisterPage() {
  const { user } = useAuth();
  const [form, setForm] = useState({ role: 'DOCTOR', fullName: '', email: '', password: '', phone: '', professionalId: '', department: '', specialtyOrWard: '' });
  const [pending, setPending] = useState(false);
  const [error, setError] = useState('');
  const [submitted, setSubmitted] = useState(false);
  const [darkTheme, setDarkTheme] = useState(() => document.documentElement.dataset.medicoreTheme === 'dark');
  useEffect(() => {
    const sync = () => setDarkTheme(document.documentElement.dataset.medicoreTheme === 'dark');
    window.addEventListener(THEME_CHANGE_EVENT, sync);
    return () => window.removeEventListener(THEME_CHANGE_EVENT, sync);
  }, []);
  if (user) return <Navigate to="/" replace />;

  const change = (event) => setForm((previous) => ({ ...previous, [event.target.name]: event.target.value }));
  async function submit(event) {
    event.preventDefault(); setError('');
    if (form.fullName.trim().length < 2 || !emailPattern.test(form.email.trim()) || !passwordPattern.test(form.password)
      || !form.professionalId.trim() || !form.department.trim() || !form.specialtyOrWard.trim()) {
      setError('Complete all required fields with a valid email and password.'); return;
    }
    setPending(true);
    try {
      await api.post('/api/auth/staff/register', { ...form, fullName: form.fullName.trim(), email: form.email.trim().toLowerCase(), phone: form.phone || null,
        professionalId: form.professionalId.trim(), department: form.department.trim(), specialtyOrWard: form.specialtyOrWard.trim() });
      setSubmitted(true);
    } catch (requestError) { setError(requestError.message); }
    finally { setPending(false); }
  }

  return <main className="auth-stage auth-stage-patient staff-register-stage min-h-screen px-5 py-8 sm:px-10 lg:px-16">
    <div className="mx-auto flex max-w-5xl items-center justify-between gap-3"><Link to="/" className="min-w-0 shrink-0"><BrandLogo dark={darkTheme} alt="MediCore AI home" className="h-9 sm:h-12" /></Link><Link to="/login" className="inline-flex shrink-0 items-center gap-2 text-sm text-muted hover:text-teal"><ArrowLeft size={16} /> Sign in</Link></div>
    <div className="mx-auto max-w-2xl py-12">
      <p className="mb-3 text-xs font-bold uppercase tracking-[.2em] text-blue">Join the care team</p>
      <h1 className="text-4xl font-bold">Request a staff account</h1>
      <p className="mt-3 text-muted">New doctors and nurses can submit their details here. An administrator will review your credentials before clinical access begins.</p>
      {submitted ? <div className="dashboard-form-card mt-8 rounded-card p-8" role="status"><h2 className="text-2xl font-bold">Request received</h2><p className="mt-3">Your account is awaiting administrator approval. You can sign in after it is approved.</p><Link className="mt-6 inline-flex items-center gap-2 font-semibold text-blue" to="/login">Return to sign in <ArrowRight size={17} /></Link></div>
        : <form onSubmit={submit} className="dashboard-form-card mt-8 grid gap-5 rounded-card p-6 sm:grid-cols-2 sm:p-8">
          <label className="block text-sm font-semibold">Role<select name="role" value={form.role} onChange={change} className="mt-2 w-full rounded-field border border-slate-200 bg-white px-4 py-3 font-normal"><option value="DOCTOR">Doctor</option><option value="NURSE">Nurse</option></select></label>
          <Field label="Full name" name="fullName" value={form.fullName} onChange={change} minLength={2} maxLength={100} required />
          <Field label="Email address" name="email" type="email" autoComplete="email" value={form.email} onChange={change} required />
          <Field label="Phone number (optional)" name="phone" type="tel" value={form.phone} onChange={change} />
          <div className="sm:col-span-2"><PasswordField id="staff-password" name="password" autoComplete="new-password" value={form.password} onChange={change} required /><p className="mt-2 text-xs text-muted">At least 7 characters. Start with a letter, include @, and use only letters, numbers, or @.</p></div>
          <Field label={form.role === 'DOCTOR' ? 'Medical license number' : 'Nurse registration ID'} name="professionalId" value={form.professionalId} onChange={change} maxLength={50} required />
          <Field label="Department" name="department" value={form.department} onChange={change} maxLength={100} required />
          <div className="sm:col-span-2"><Field label={form.role === 'DOCTOR' ? 'Specialty' : 'Ward'} name="specialtyOrWard" value={form.specialtyOrWard} onChange={change} maxLength={100} required /></div>
          {error && <p className="sm:col-span-2 text-sm text-red-700" role="alert">{error}</p>}
          <Button type="submit" disabled={pending} className="sm:col-span-2">{pending ? 'Submitting…' : 'Submit for approval'} <ArrowRight size={17} /></Button>
        </form>}
    </div>
  </main>;
}

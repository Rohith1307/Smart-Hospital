import { useEffect, useState } from 'react';
import { Link, Navigate, useLocation, useNavigate } from 'react-router-dom';
import { ArrowLeft, ArrowRight } from 'lucide-react';
import { motion, useReducedMotion } from 'framer-motion';
import BrandLogo from '../../components/BrandLogo';
import PasswordField from '../../components/PasswordField';
import { Button, Field } from '../../components/UI';
import DateField from '../../components/DateField';
import { homeFor, useAuth } from '../../context/AuthContext';
import { THEME_CHANGE_EVENT } from '../../utils/theme';

const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const passwordPattern = /^[A-Za-z](?=[A-Za-z0-9@]*@)[A-Za-z0-9@]{6,99}$/;

export default function AuthPage({ mode }) {
  const registerMode = mode === 'register';
  const { user, login, register, logout } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [form, setForm] = useState({ fullName: '', email: '', password: '', phone: '', dateOfBirth: '' });
  const [error, setError] = useState('');
  const [pending, setPending] = useState(false);
  const [signInFor, setSignInFor] = useState('patient');
  const [signInAttempt, setSignInAttempt] = useState(0);
  const reducedMotion = useReducedMotion();
  const [darkTheme, setDarkTheme] = useState(() => document.documentElement.dataset.medicoreTheme === 'dark');
  useEffect(() => {
    const sync = () => setDarkTheme(document.documentElement.dataset.medicoreTheme === 'dark');
    window.addEventListener(THEME_CHANGE_EVENT, sync);
    return () => window.removeEventListener(THEME_CHANGE_EVENT, sync);
  }, []);
  const emailValid = emailPattern.test(form.email.trim());
  const passwordValid = passwordPattern.test(form.password);
  if (user) return <Navigate to={homeFor(user.roles)} replace />;

  const change = (event) => setForm((previous) => ({ ...previous, [event.target.name]: event.target.value }));
  async function submit(event) {
    event.preventDefault(); setError('');
    if (!registerMode) setSignInAttempt((count) => count + 1);
    if (registerMode) {
      if (form.fullName.trim().length < 2) { setError('Enter your full name.'); return; }
      if (!emailValid) { setError('Enter a valid email address.'); return; }
      if (!passwordValid) { setError('Password must start with a letter, include @, be at least 7 characters, and use only letters, numbers, or @.'); return; }
      if (!form.dateOfBirth || form.dateOfBirth >= new Date(Date.now() - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 10)) { setError('Enter a valid date of birth in the past.'); return; }
      if (form.phone && !/^[+]?[0-9]{7,15}$/.test(form.phone)) { setError('Enter a valid phone number or leave it blank.'); return; }
    }
    setPending(true);
    try {
      const payload = registerMode ? { ...form, fullName: form.fullName.trim(), email: form.email.trim().toLowerCase(), phone: form.phone || null } : { email: form.email.trim(), password: form.password };
      const result = await (registerMode ? register(payload) : login(payload));
      if (!registerMode && (signInFor === 'patient' ? !result.roles.includes('ROLE_PATIENT') : !result.roles.some((role) => ['ROLE_DOCTOR', 'ROLE_NURSE', 'ROLE_ADMIN'].includes(role)))) {
        logout();
        setError(signInFor === 'patient' ? 'This is a care team account. Select Doctor/Nurse sign in.' : 'This is a patient account. Select Patient sign in.');
        return;
      }
      navigate(homeFor(result.roles), { replace: true });
    } catch (requestError) { setError(requestError.message); }
    finally { setPending(false); }
  }

  return <main className="grid min-h-screen lg:grid-cols-2">
    <div className={`auth-stage flex flex-col px-5 py-8 sm:px-10 lg:px-16 ${darkTheme ? 'auth-stage-dark' : 'auth-stage-patient'}`}>
      <div className="relative z-10 flex items-center justify-between gap-3"><Link to="/" className="min-w-0 shrink-0"><BrandLogo dark={darkTheme} alt="MediCore AI home" className="h-9 sm:h-12" /></Link><Link to="/" className={`inline-flex shrink-0 items-center gap-2 text-sm transition hover:text-teal ${darkTheme ? 'text-slate-200' : 'text-muted'}`}><ArrowLeft size={16} /> Home</Link></div>
      <div className="mx-auto flex w-full max-w-md flex-1 flex-col justify-center py-12">
        <p className={`mb-3 text-xs font-bold uppercase tracking-[.2em] ${darkTheme ? 'text-teal' : 'text-blue'}`}>Welcome to MediCore AI</p>
        <h1 className="text-4xl font-bold">{registerMode ? 'Create your account' : 'Welcome back'}</h1>
        <p className={`mb-8 mt-3 ${darkTheme ? 'text-slate-300' : 'text-muted'}`}>{registerMode ? 'Start your patient care journey.' : signInFor === 'patient' ? 'Sign in to your patient workspace.' : 'Sign in to your doctor or nurse workspace.'}</p>
        {!registerMode && location.state?.accountDeleted && <p role="status" className="mb-6 rounded-field border border-teal/40 bg-teal/10 p-4 text-sm">Your account has been deleted. You can no longer sign in with its credentials.</p>}
        {!registerMode && location.state?.emailUpdated && <p role="status" className="mb-6 rounded-field border border-teal/40 bg-teal/10 p-4 text-sm">Your email address was updated. Sign in again with your new address.</p>}
        {!registerMode && <div className={`mb-6 grid grid-cols-2 rounded-full p-1 shadow-sm transition-colors duration-500 ${darkTheme ? 'border border-white/20 bg-white/10' : 'bg-slate-100'}`} role="group" aria-label="Choose sign in type">
          {[['patient', 'Patient'], ['care-team', 'Doctor/Nurse']].map(([value, label]) => <button key={value} type="button" aria-pressed={signInFor === value} onClick={() => { setSignInFor(value); setError(''); }} className={`relative isolate rounded-full px-3 py-3 text-sm font-semibold transition-colors duration-300 ${signInFor === value ? darkTheme ? 'text-navy' : 'text-white' : darkTheme ? 'text-slate-200 hover:text-white' : 'text-muted hover:text-navy'}`}>{signInFor === value && <motion.span layoutId="sign-in-choice" transition={reducedMotion ? { duration: 0 } : { type: 'spring', stiffness: 340, damping: 30 }} className={`absolute inset-0 -z-10 rounded-full ${darkTheme ? 'bg-teal shadow-[0_0_22px_#00b5d866]' : 'bg-navy shadow-[0_0_18px_#00b5d833]'}`} />}{label}</button>)}
        </div>}
        <form onSubmit={submit} noValidate={registerMode} className="space-y-5">
          {registerMode && <Field label="Full name" id="fullName" name="fullName" autoComplete="name" value={form.fullName} onChange={change} minLength={2} maxLength={100} required />}
          <div><Field label="Email address" id="email" name="email" type="email" autoComplete="email" value={form.email} onChange={change} aria-invalid={registerMode && !!form.email && !emailValid} aria-describedby={registerMode ? 'email-help' : undefined} required />{registerMode && <p id="email-help" className={`mt-2 text-xs ${form.email && !emailValid ? 'text-red-700' : 'text-muted'}`}>Use a valid email address for your patient account.</p>}</div>
          <div><PasswordField key={`${mode}-${signInFor}-${signInAttempt}`} id="password" name="password" autoComplete={registerMode ? 'new-password' : 'current-password'} value={form.password} onChange={change} aria-invalid={registerMode && !!form.password && !passwordValid} aria-describedby={registerMode ? 'password-help' : undefined} required />{registerMode && <p id="password-help" className={`mt-2 text-xs leading-5 ${form.password && !passwordValid ? 'text-red-700' : 'text-muted'}`}>At least 7 characters. Start with a letter, include @, and use only letters, numbers, or @.</p>}</div>
          {registerMode && <><DateField label="Date of birth" id="dateOfBirth" name="dateOfBirth" value={form.dateOfBirth} onChange={change} max={new Date(Date.now() - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 10)} required />
            <Field label="Phone number (optional)" id="phone" name="phone" type="tel" value={form.phone} onChange={change} pattern="[+]?[0-9]{7,15}" /></>}
          {error && <p role="alert" className="rounded-field bg-red-50 p-4 text-sm text-red-700">{error}</p>}
          <Button type="submit" disabled={pending} className="w-full">{pending ? 'Please wait…' : registerMode ? 'Create account' : 'Sign in'} <ArrowRight size={17} /></Button>
        </form>
        {(registerMode || signInFor === 'patient') && <p className="mt-7 text-center text-sm text-muted">{registerMode ? 'Already have an account?' : 'New to MediCore AI?'} <Link className="font-semibold text-blue hover:underline" to={registerMode ? '/login' : '/register'}>{registerMode ? 'Sign in' : 'Create an account'}</Link></p>}
        {!registerMode && signInFor === 'care-team' && <p className="mt-7 text-center text-sm text-muted">New doctor or nurse? <Link className="font-semibold text-blue hover:underline" to="/register/staff">Request a staff account</Link></p>}
      </div>
      <p className={`relative z-10 text-xs leading-5 ${darkTheme ? 'text-slate-300' : 'text-muted'}`}>Assessment results are reviewed by qualified clinical staff.</p>
    </div>
    <aside className={`hidden p-12 transition-colors duration-500 lg:flex lg:flex-col lg:justify-between ${darkTheme ? 'bg-[#10272f] text-white' : 'bg-[#f1f6f7] text-navy'}`}><div className={`text-sm font-bold uppercase tracking-[.2em] ${darkTheme ? 'text-teal' : 'text-blue'}`}>Smarter care. Healthier tomorrow.</div><div><h2 className="max-w-lg text-5xl font-bold leading-tight">Care feels better when everyone is connected.</h2><p className={`mt-5 max-w-md leading-7 ${darkTheme ? 'text-slate-300' : 'text-muted'}`}>A clearer view of symptoms, appointments, and care team updates in one secure workspace.</p></div><div className="h-1 w-24 rounded-full bg-teal" /></aside>
  </main>;
}

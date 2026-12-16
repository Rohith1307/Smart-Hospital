import { useState } from 'react';
import { Link, Navigate, useNavigate } from 'react-router-dom';
import { ArrowLeft, ArrowRight } from 'lucide-react';
import { LogoFull } from '../../assets';
import { Button, Field } from '../../components/UI';
import { homeFor, useAuth } from '../../context/AuthContext';

const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
const passwordPattern = /^[A-Za-z](?=[A-Za-z0-9@]*@)[A-Za-z0-9@]{6,99}$/;

export default function AuthPage({ mode }) {
  const registerMode = mode === 'register';
  const { user, login, register, logout } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState({ fullName: '', email: '', password: '', phone: '', dateOfBirth: '' });
  const [error, setError] = useState('');
  const [pending, setPending] = useState(false);
  const [signInFor, setSignInFor] = useState('patient');
  const emailValid = emailPattern.test(form.email.trim());
  const passwordValid = passwordPattern.test(form.password);
  if (user) return <Navigate to={homeFor(user.roles)} replace />;

  const change = (event) => setForm((previous) => ({ ...previous, [event.target.name]: event.target.value }));
  async function submit(event) {
    event.preventDefault(); setError('');
    if (registerMode) {
      if (form.fullName.trim().length < 2) { setError('Enter your full name.'); return; }
      if (!emailValid) { setError('Enter a valid email address.'); return; }
      if (!passwordValid) { setError('Password must start with a letter, include @, be at least 7 characters, and use only letters, numbers, or @.'); return; }
      if (!form.dateOfBirth || form.dateOfBirth >= new Date().toISOString().slice(0, 10)) { setError('Enter a valid date of birth in the past.'); return; }
      if (form.phone && !/^[+]?[0-9]{7,15}$/.test(form.phone)) { setError('Enter a valid phone number or leave it blank.'); return; }
    }
    setPending(true);
    try {
      const payload = registerMode ? { ...form, fullName: form.fullName.trim(), email: form.email.trim().toLowerCase(), phone: form.phone || null } : { email: form.email.trim(), password: form.password };
      const result = await (registerMode ? register(payload) : login(payload));
      if (!registerMode && (signInFor === 'patient' ? !result.roles.includes('ROLE_PATIENT') : !result.roles.some((role) => ['ROLE_DOCTOR', 'ROLE_NURSE'].includes(role)))) {
        logout();
        setError(signInFor === 'patient' ? 'This is a care team account. Select Care team sign in.' : 'This is a patient account. Select Patient sign in.');
        return;
      }
      navigate(homeFor(result.roles), { replace: true });
    } catch (requestError) { setError(requestError.message); }
    finally { setPending(false); }
  }

  return <main className="grid min-h-screen lg:grid-cols-2">
    <div className="flex flex-col bg-[#eef3f4] px-5 py-8 sm:px-10 lg:px-16">
      <div className="flex items-center justify-between"><Link to="/"><img src={LogoFull} alt="MediCore AI home" className="h-12" /></Link><Link to="/" className="inline-flex items-center gap-2 text-sm text-muted hover:text-blue"><ArrowLeft size={16} /> Home</Link></div>
      <div className="mx-auto flex w-full max-w-md flex-1 flex-col justify-center py-12">
        <p className="mb-3 text-xs font-bold uppercase tracking-[.2em] text-blue">Welcome to MediCore AI</p>
        <h1 className="text-4xl font-bold">{registerMode ? 'Create your account' : 'Welcome back'}</h1>
        <p className="mb-8 mt-3 text-muted">{registerMode ? 'Start your patient care journey.' : signInFor === 'patient' ? 'Sign in to your patient workspace.' : 'Sign in to your doctor or nurse workspace.'}</p>
        {!registerMode && <div className="mb-6 grid grid-cols-2 rounded-full bg-white p-1 shadow-sm" role="group" aria-label="Choose sign in type">
          {[['patient', 'Patient'], ['care-team', 'Doctor or nurse']].map(([value, label]) => <button key={value} type="button" aria-pressed={signInFor === value} onClick={() => { setSignInFor(value); setError(''); }} className={`rounded-full px-3 py-3 text-sm font-semibold transition ${signInFor === value ? 'bg-navy text-white' : 'text-muted hover:bg-light-blue hover:text-navy'}`}>{label}</button>)}
        </div>}
        <form onSubmit={submit} noValidate={registerMode} className="space-y-5">
          {registerMode && <Field label="Full name" id="fullName" name="fullName" autoComplete="name" value={form.fullName} onChange={change} minLength={2} maxLength={100} required />}
          <div><Field label="Email address" id="email" name="email" type="email" autoComplete="email" value={form.email} onChange={change} aria-invalid={registerMode && !!form.email && !emailValid} aria-describedby={registerMode ? 'email-help' : undefined} required />{registerMode && <p id="email-help" className={`mt-2 text-xs ${form.email && !emailValid ? 'text-red-700' : 'text-muted'}`}>Use a valid email address for your patient account.</p>}</div>
          <div><Field label="Password" id="password" name="password" type="password" autoComplete={registerMode ? 'new-password' : 'current-password'} value={form.password} onChange={change} aria-invalid={registerMode && !!form.password && !passwordValid} aria-describedby={registerMode ? 'password-help' : undefined} required />{registerMode && <p id="password-help" className={`mt-2 text-xs leading-5 ${form.password && !passwordValid ? 'text-red-700' : 'text-muted'}`}>At least 7 characters. Start with a letter, include @, and use only letters, numbers, or @.</p>}</div>
          {registerMode && <><Field label="Date of birth" id="dateOfBirth" name="dateOfBirth" type="date" value={form.dateOfBirth} onChange={change} max={new Date().toISOString().slice(0, 10)} required />
            <Field label="Phone number (optional)" id="phone" name="phone" type="tel" value={form.phone} onChange={change} pattern="[+]?[0-9]{7,15}" /></>}
          {error && <p role="alert" className="rounded-field bg-red-50 p-4 text-sm text-red-700">{error}</p>}
          <Button type="submit" disabled={pending} className="w-full">{pending ? 'Please wait…' : registerMode ? 'Create account' : 'Sign in'} <ArrowRight size={17} /></Button>
        </form>
        {(registerMode || signInFor === 'patient') && <p className="mt-7 text-center text-sm text-muted">{registerMode ? 'Already have an account?' : 'New to MediCore AI?'} <Link className="font-semibold text-blue hover:underline" to={registerMode ? '/login' : '/register'}>{registerMode ? 'Sign in' : 'Create an account'}</Link></p>}
      </div>
      <p className="text-xs leading-5 text-muted">Assessment results are reviewed by qualified clinical staff.</p>
    </div>
    <aside className="hidden bg-[#202c31] p-12 text-white lg:flex lg:flex-col lg:justify-between"><div className="text-sm font-bold uppercase tracking-[.2em] text-teal">Smarter care. Healthier tomorrow.</div><div><h2 className="max-w-lg text-5xl font-bold leading-tight">Care feels better when everyone is connected.</h2><p className="mt-5 max-w-md leading-7 text-slate-300">A clearer view of symptoms, appointments, and care team updates in one secure workspace.</p></div><div className="h-1 w-24 rounded-full bg-teal" /></aside>
  </main>;
}

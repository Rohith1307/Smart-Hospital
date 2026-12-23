import { useEffect, useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { motion, useReducedMotion } from 'framer-motion';
import { Button, Card, Field, PanelState } from '../../components/UI';
import DateField from '../../components/DateField';
import UserAvatar from '../../components/UserAvatar';
import AccountDeletionForm from '../../components/AccountDeletionForm';
import PasswordField from '../../components/PasswordField';
import { useAuth } from '../../context/AuthContext';
import useApiData from '../../hooks/useApiData';
import api from '../../services/api';
import { getThemePreference, setThemePreference, THEME_CHANGE_EVENT } from '../../utils/theme';

const patientFields = [['Full name', 'fullName'], ['Phone', 'phone'], ['Blood type', 'bloodType'], ['Address', 'address'], ['Emergency contact name', 'emergencyContactName'], ['Emergency contact phone', 'emergencyContactPhone'], ['Allergies', 'allergies'], ['Current medications', 'currentMedications'], ['Medical history', 'medicalHistory']];
const fieldMax = { fullName: 100, phone: 16, bloodType: 10, address: 500, emergencyContactName: 100, emergencyContactPhone: 16, allergies: 5000, currentMedications: 5000, medicalHistory: 5000 };

export default function SettingsPage({ role }) {
  const reducedMotion = useReducedMotion();
  const { user, updateUser, logout } = useAuth();
  const navigate = useNavigate();
  const profile = useApiData(role === 'patient' ? '/api/patients/me' : role === 'doctor' ? '/api/doctors/me' : '/api/auth/me');
  const data = profile.data || user;
  const [section, setSection] = useState('general');
  const [form, setForm] = useState({});
  const [basicForm, setBasicForm] = useState({ fullName: '', email: '', phone: '', dateOfBirth: '', currentPassword: '' });
  const [passwordForm, setPasswordForm] = useState({ currentPassword: '', newPassword: '', confirmPassword: '' });
  const [message, setMessage] = useState('');
  const [pending, setPending] = useState(false);
  const [largeText, setLargeText] = useState(() => localStorage.getItem('medicore_large_text') === 'true');
  const [themeChoice, setThemeChoice] = useState(getThemePreference);
  useEffect(() => {
    const sync = () => setThemeChoice(getThemePreference());
    window.addEventListener(THEME_CHANGE_EVENT, sync);
    return () => window.removeEventListener(THEME_CHANGE_EVENT, sync);
  }, []);
  const supportPhone = import.meta.env.VITE_SUPPORT_PHONE;
  useEffect(() => { if (role === 'patient' && profile.data) setForm(profile.data); }, [role, profile.data]);
  useEffect(() => {
    if (profile.data) setBasicForm({ fullName: profile.data.fullName || '', email: profile.data.email || '', phone: profile.data.phone || '', dateOfBirth: profile.data.dateOfBirth || '', currentPassword: '' });
  }, [role, profile.data]);
  const emailChanged = basicForm.email.trim().toLowerCase() !== (profile.data?.email || user?.email || '').toLowerCase();

  async function save(event) {
    event.preventDefault(); setMessage(''); if (!form.dateOfBirth) { setMessage('Choose a date of birth.'); return; } setPending(true);
    try {
      const updated = await api.put('/api/patients/me', { fullName: form.fullName, phone: form.phone, dateOfBirth: form.dateOfBirth, gender: form.gender || null, bloodType: form.bloodType, address: form.address, emergencyContactName: form.emergencyContactName, emergencyContactPhone: form.emergencyContactPhone, allergies: form.allergies, currentMedications: form.currentMedications, medicalHistory: form.medicalHistory });
      updateUser({ fullName: updated.fullName, phone: updated.phone });
      setMessage('Profile updated.'); profile.reload();
    } catch (requestError) { setMessage(requestError.message); }
    finally { setPending(false); }
  }

  async function saveBasicProfile(event) {
    event.preventDefault(); setMessage('');
    if (role === 'patient' && (!basicForm.dateOfBirth || basicForm.dateOfBirth >= new Date(Date.now() - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 10))) {
      setMessage('Choose a date of birth in the past.'); return;
    }
    setPending(true);
    try {
      const updated = await api.put('/api/auth/me', { fullName: basicForm.fullName.trim(), email: basicForm.email.trim(), phone: basicForm.phone.trim(), dateOfBirth: role === 'patient' ? basicForm.dateOfBirth : null, currentPassword: emailChanged ? basicForm.currentPassword : null });
      if (emailChanged) {
        logout();
        navigate('/login', { replace: true, state: { emailUpdated: true } });
        return;
      }
      updateUser({ fullName: updated.fullName, email: updated.email, phone: updated.phone });
      setMessage('Profile updated.'); profile.reload();
    } catch (requestError) { setMessage(requestError.message); }
    finally { setPending(false); }
  }

  async function changePassword(event) {
    event.preventDefault(); setMessage('');
    if (passwordForm.newPassword !== passwordForm.confirmPassword) { setMessage('New passwords do not match.'); return; }
    setPending(true);
    try {
      await api.put('/api/auth/me/password', { currentPassword: passwordForm.currentPassword, newPassword: passwordForm.newPassword });
      setPasswordForm({ currentPassword: '', newPassword: '', confirmPassword: '' });
      setMessage('Password updated.');
    } catch (requestError) { setMessage(requestError.message); }
    finally { setPending(false); }
  }

  async function changeAvatar(event) {
    const file = event.target.files?.[0];
    event.target.value = '';
    if (!file) return;
    if (!['image/jpeg', 'image/png'].includes(file.type) || file.size > 1024 * 1024) {
      setMessage('Choose a PNG or JPEG image under 1 MB.'); return;
    }
    setMessage(''); setPending(true);
    try {
      const imageDataUrl = await new Promise((resolve, reject) => {
        const reader = new FileReader();
        reader.onload = () => resolve(reader.result);
        reader.onerror = () => reject(new Error('Could not read this image.'));
        reader.readAsDataURL(file);
      });
      const updated = await api.put('/api/auth/me/avatar', { imageDataUrl });
      updateUser({ avatarDataUrl: updated.avatarDataUrl });
      setMessage('Profile image updated.');
    } catch (requestError) { setMessage(requestError.message); }
    finally { setPending(false); }
  }

  async function removeAvatar() {
    setMessage(''); setPending(true);
    try {
      await api.delete('/api/auth/me/avatar');
      updateUser({ avatarDataUrl: null });
      setMessage('Profile image removed.');
    } catch (requestError) { setMessage(requestError.message); }
    finally { setPending(false); }
  }

  function changeTextSize(value) {
    setLargeText(value);
    localStorage.setItem('medicore_large_text', String(value));
    document.documentElement.classList.toggle('medicore-large-text', value);
  }

  function changeTheme(value) {
    setThemeChoice(value);
    setThemePreference(value);
  }

  async function deleteAccount(payload) {
    await api.delete('/api/auth/me', { data: payload });
    logout();
    navigate('/login', { replace: true, state: { accountDeleted: true } });
  }

  const sections = [['general', 'General'], ['profile', 'Edit account'], ...(role === 'patient' ? [['patient', 'Patient details']] : []), ['password', 'Password'], ['accessibility', 'Accessibility'], ['help', 'Help'], ['contact', 'Contact'], ...(role === 'admin' ? [] : [['delete', 'Delete account']])];
  return <div className="max-w-5xl"><p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Account</p><h1 className="text-3xl font-bold">Settings</h1><p className="mt-2 text-muted">Manage your profile and find help.</p>
    <nav className="mt-7 flex flex-wrap gap-3" aria-label="Settings sections">{sections.map(([value, label]) => <button key={value} type="button" aria-pressed={section === value} onClick={() => { setSection(value); setMessage(''); }} className={`settings-section-button rounded-full px-4 py-2 text-sm font-semibold ${section === value ? 'text-white' : 'text-navy'}`}>{label}</button>)}</nav>
    {message && <p role="status" className="mt-5 rounded-field bg-light-blue p-4 text-sm text-navy">{message}</p>}
    <motion.div key={section} initial={reducedMotion ? false : { opacity: 0, y: 8 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: .24 }}>

    {section === 'general' && <div className="mt-6 space-y-5"><Card className="settings-dark-card"><h2 className="text-xl font-bold">Profile image</h2><div className="mt-5 flex flex-wrap items-center gap-5"><UserAvatar user={user} className="h-20 w-20 bg-light-blue text-3xl text-blue" /><div><p className="font-semibold">{user?.fullName}</p><p className="text-sm text-muted">{user?.email}</p><div className="mt-3 flex flex-wrap items-center gap-3"><label className="inline-flex cursor-pointer rounded-full bg-blue px-4 py-2 text-sm font-semibold text-white hover:bg-navy">Upload image<input type="file" accept="image/png,image/jpeg" onChange={changeAvatar} disabled={pending} className="sr-only" /></label>{user?.avatarDataUrl && <button type="button" onClick={removeAvatar} disabled={pending} className="text-sm font-semibold text-blue hover:underline">Remove image</button>}</div><p className="mt-2 text-xs text-muted">PNG or JPEG, up to 1 MB.</p></div></div></Card>
      <PanelState loading={profile.loading} error={profile.error}><Card className="settings-dark-card"><h2 className="mb-5 text-xl font-bold">Account information</h2><dl className="grid gap-5 sm:grid-cols-2">{[['Name', data?.fullName], ['Email', data?.email], ['Phone', data?.phone], ['Role', role], ['Date of birth', data?.dateOfBirth], ['Specialty', data?.specialty]].filter(([, value]) => value).map(([label, value]) => <div key={label}><dt className="text-xs uppercase tracking-wider text-muted">{label}</dt><dd className="mt-1 font-semibold">{value}</dd></div>)}</dl><button type="button" onClick={() => setSection('profile')} className="mt-6 text-sm font-semibold text-blue hover:underline">Edit account information →</button></Card></PanelState></div>}

    {section === 'profile' && <Card className="dashboard-form-card mt-6 max-w-2xl">
      <h2 className="text-xl font-bold">Edit account information</h2>
      <p className="mt-2 text-sm text-muted">Update your name, email address, phone number{role === 'patient' ? ', and date of birth' : ''}. Changing your email requires your current password and a fresh sign-in.</p>
      <form onSubmit={saveBasicProfile} className="mt-5 grid gap-5 sm:grid-cols-2">
        <Field id="accountFullName" label="Full name" value={basicForm.fullName} onChange={(event) => setBasicForm({ ...basicForm, fullName: event.target.value })} required minLength={2} maxLength={100} />
        <Field id="accountEmail" label="Email address" type="email" autoComplete="email" value={basicForm.email} onChange={(event) => setBasicForm({ ...basicForm, email: event.target.value })} required maxLength={150} />
        <Field id="accountPhone" label="Phone number" type="tel" value={basicForm.phone} onChange={(event) => setBasicForm({ ...basicForm, phone: event.target.value })} pattern="[+]?[0-9]{7,15}" maxLength={16} placeholder="Optional" />
        {role === 'patient' && <DateField label="Date of birth" id="accountDateOfBirth" className="sm:col-span-2" value={basicForm.dateOfBirth} onChange={(event) => setBasicForm({ ...basicForm, dateOfBirth: event.target.value })} max={new Date(Date.now() - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 10)} required />}
        {emailChanged && <PasswordField id="emailChangePassword" label="Current password to change email" autoComplete="current-password" value={basicForm.currentPassword} onChange={(event) => setBasicForm({ ...basicForm, currentPassword: event.target.value })} required />}
        <div className="sm:col-span-2"><Button type="submit" disabled={pending || profile.loading}>{pending ? 'Saving…' : 'Save changes'}</Button></div>
      </form>
    </Card>}

    {section === 'password' && <Card className="dashboard-form-card mt-6 max-w-2xl"><h2 className="text-xl font-bold">Change password</h2><p className="mt-2 text-sm text-muted">Enter your current password to confirm this change.</p><form onSubmit={changePassword} className="mt-5 space-y-5"><PasswordField id="currentPassword" label="Current password" autoComplete="current-password" value={passwordForm.currentPassword} onChange={(event) => setPasswordForm({ ...passwordForm, currentPassword: event.target.value })} required /><PasswordField id="newPassword" label="New password" autoComplete="new-password" value={passwordForm.newPassword} onChange={(event) => setPasswordForm({ ...passwordForm, newPassword: event.target.value })} required minLength={7} maxLength={100} pattern="[A-Za-z](?=[A-Za-z0-9@]*@)[A-Za-z0-9@]{6,99}" /><p className="text-sm text-muted">Start with a letter, include @, and use at least 7 letters or numbers.</p><PasswordField id="confirmPassword" label="Confirm new password" autoComplete="new-password" value={passwordForm.confirmPassword} onChange={(event) => setPasswordForm({ ...passwordForm, confirmPassword: event.target.value })} required /><Button type="submit" disabled={pending}>{pending ? 'Updating…' : 'Update password'}</Button></form></Card>}

    {section === 'patient' && role === 'patient' && <Card className="dashboard-form-card mt-6"><h2 className="mb-5 text-xl font-bold">Edit patient details</h2><form onSubmit={save} className="grid gap-5 sm:grid-cols-2">{patientFields.map(([label, key]) => <Field key={key} id={key} label={label} value={form[key] || ''} onChange={(event) => setForm({ ...form, [key]: event.target.value })} required={key === 'fullName'} minLength={key === 'fullName' ? 2 : undefined} maxLength={fieldMax[key]} pattern={['phone', 'emergencyContactPhone'].includes(key) ? '[+]?[0-9]{7,15}' : undefined} type={['phone', 'emergencyContactPhone'].includes(key) ? 'tel' : 'text'} />)}<label className="block text-sm font-semibold">Gender<select value={form.gender || ''} onChange={(event) => setForm({ ...form, gender: event.target.value })} className="mt-2 w-full rounded-field border border-slate-200 bg-white px-4 py-3 font-normal"><option value="">Not specified</option>{['MALE', 'FEMALE', 'OTHER', 'PREFER_NOT_TO_SAY'].map((value) => <option key={value} value={value}>{value.replaceAll('_', ' ')}</option>)}</select></label><DateField label="Date of birth" id="dateOfBirth" className="sm:col-span-2" value={form.dateOfBirth || ''} onChange={(event) => setForm({ ...form, dateOfBirth: event.target.value })} max={new Date(Date.now() - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 10)} required /><div className="sm:col-span-2"><Button type="submit" disabled={pending || profile.loading}>{pending ? 'Saving…' : 'Save changes'}</Button></div></form></Card>}

    {section === 'accessibility' && <Card className="settings-dark-card mt-6">
      <h2 className="text-xl font-bold">Accessibility</h2><p className="mt-2 text-sm text-muted">Display preferences are saved on this device.</p>
      <div className="mt-6 flex flex-wrap items-center justify-between gap-4"><div><p className="font-semibold">Larger text</p><p className="text-sm text-muted">Increase the size of text across the application.</p></div><button type="button" role="switch" aria-checked={largeText} onClick={() => changeTextSize(!largeText)} className={`rounded-full px-5 py-2 text-sm font-semibold ${largeText ? 'bg-blue text-white' : 'bg-slate-100 text-navy'}`}>{largeText ? 'On' : 'Off'}</button></div>
      <div className="mt-7 border-t border-white/15 pt-6"><p className="font-semibold">Color theme</p><p className="mt-1 text-sm text-muted">Choose a theme or follow your device setting.</p><div className="mt-4 flex flex-wrap gap-3" role="group" aria-label="Color theme">{[['light', 'Light'], ['dark', 'Dark'], ['system', 'System']].map(([value, label]) => <button key={value} type="button" aria-pressed={themeChoice === value} onClick={() => changeTheme(value)} className={`theme-choice rounded-full border px-5 py-2 text-sm font-semibold ${themeChoice === value ? 'theme-choice-selected' : ''}`}>{label}</button>)}</div></div>
    </Card>}

    {section === 'help' && <Card className="settings-dark-card mt-6"><h2 className="text-xl font-bold">Help</h2><div className="mt-5 space-y-5 text-sm leading-6">{role !== 'admin' && <div><h3 className="font-semibold">Where do I find my updates?</h3><p className="text-muted">Open <Link to={`/${role}/notifications`} className="font-semibold text-blue hover:underline">Notifications</Link> for recent account and care updates.</p></div>}<div><h3 className="font-semibold">How do I change my profile image?</h3><p className="text-muted">Open General, then choose Upload image. Your new image appears in the profile menu.</p></div><div><h3 className="font-semibold">How do I update my password?</h3><p className="text-muted">Open Password and confirm your current password before choosing a new one.</p></div>{role === 'patient' && <div><h3 className="font-semibold">How do I share symptoms?</h3><p className="text-muted">Use the Care Guide or open <Link to="/patient/assessment" className="font-semibold text-blue hover:underline">Symptom assessment</Link> to send details for clinician review.</p></div>}</div></Card>}

    {section === 'contact' && <Card className="settings-dark-card mt-6"><h2 className="text-xl font-bold">Contact and support</h2><p className="mt-3 text-sm leading-6 text-muted">For account access or technical help, contact your hospital’s registration or support desk.{supportPhone && <> Call <a className="font-semibold text-blue hover:underline" href={`tel:${supportPhone}`}>{supportPhone}</a>.</>}</p><p className="mt-4 text-sm leading-6 text-muted">For care questions, check your appointments or contact your care team through the hospital. For an emergency, contact local emergency services immediately.</p>{role !== 'admin' && <Link to={`/${role}/appointments`} className="mt-5 inline-block text-sm font-semibold text-blue hover:underline">View appointments →</Link>}</Card>}

    {section === 'delete' && <Card className="dashboard-form-card mt-6 max-w-2xl"><h2 className="text-xl font-bold">Delete your account</h2><p className="mt-3 text-sm text-muted">Your access will end immediately. Your profile image will be removed. Existing clinical records and appointments remain available to the care team.</p><AccountDeletionForm onDelete={deleteAccount} onCancel={() => setSection('general')} /></Card>}
    </motion.div>
  </div>;
}

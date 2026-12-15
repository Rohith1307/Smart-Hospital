import { useEffect, useState } from 'react';
import { Button, Card, Field, PanelState } from '../../components/UI';
import { useAuth } from '../../context/AuthContext';
import useApiData from '../../hooks/useApiData';
import api from '../../services/api';

export default function SettingsPage({ role }) {
  const { user, updateUser } = useAuth();
  const profile = useApiData(role === 'patient' ? '/api/patients/me' : role === 'doctor' ? '/api/doctors/me' : '/api/auth/me');
  const data = profile.data || user;
  const [form, setForm] = useState({});
  const [message, setMessage] = useState('');
  const [pending, setPending] = useState(false);
  useEffect(() => { if (role === 'patient' && profile.data) setForm(profile.data); }, [role, profile.data]);
  async function save(event) {
    event.preventDefault(); setMessage(''); setPending(true);
    try {
      const updated = await api.put('/api/patients/me', { fullName: form.fullName, phone: form.phone, dateOfBirth: form.dateOfBirth, gender: form.gender || null, bloodType: form.bloodType, address: form.address, emergencyContactName: form.emergencyContactName, emergencyContactPhone: form.emergencyContactPhone, allergies: form.allergies, currentMedications: form.currentMedications, medicalHistory: form.medicalHistory });
      updateUser({ fullName: updated.fullName, phone: updated.phone });
      setMessage('Profile updated.'); profile.reload();
    } catch (requestError) { setMessage(requestError.message); }
    finally { setPending(false); }
  }
  return <div><p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Account</p><h1 className="text-3xl font-bold">Settings</h1><p className="mt-2 text-muted">Your account information.</p>
    <div className="mt-8 max-w-2xl"><PanelState loading={profile.loading} error={profile.error}><Card><dl className="grid gap-5 sm:grid-cols-2">{[['Name', data?.fullName], ['Email', data?.email], ['Phone', data?.phone], ['Role', role], ['Date of birth', data?.dateOfBirth], ['Specialty', data?.specialty]].filter(([, value]) => value).map(([label, value]) => <div key={label}><dt className="text-xs uppercase tracking-wider text-muted">{label}</dt><dd className="mt-1 font-semibold">{value}</dd></div>)}</dl></Card></PanelState></div>
    {role === 'patient' && !profile.loading && !profile.error && <Card className="mt-6 max-w-2xl"><h2 className="mb-5 text-xl font-bold">Edit patient profile</h2><form onSubmit={save} className="grid gap-5 sm:grid-cols-2">{[['Full name', 'fullName'], ['Phone', 'phone'], ['Blood type', 'bloodType'], ['Address', 'address'], ['Emergency contact name', 'emergencyContactName'], ['Emergency contact phone', 'emergencyContactPhone'], ['Allergies', 'allergies'], ['Current medications', 'currentMedications'], ['Medical history', 'medicalHistory']].map(([label, key]) => <Field key={key} id={key} label={label} value={form[key] || ''} onChange={(event) => setForm({ ...form, [key]: event.target.value })} required={key === 'fullName'} minLength={key === 'fullName' ? 2 : undefined} maxLength={{ fullName: 100, phone: 16, bloodType: 10, address: 500, emergencyContactName: 100, emergencyContactPhone: 16, allergies: 5000, currentMedications: 5000, medicalHistory: 5000 }[key]} pattern={['phone', 'emergencyContactPhone'].includes(key) ? '[+]?[0-9]{7,15}' : undefined} type={['phone', 'emergencyContactPhone'].includes(key) ? 'tel' : 'text'} />)}<label className="block text-sm font-semibold">Gender<select value={form.gender || ''} onChange={(event) => setForm({ ...form, gender: event.target.value })} className="mt-2 w-full rounded-field border border-slate-200 bg-white px-4 py-3 font-normal"><option value="">Not specified</option>{['MALE', 'FEMALE', 'OTHER', 'PREFER_NOT_TO_SAY'].map((value) => <option key={value} value={value}>{value.replaceAll('_', ' ')}</option>)}</select></label><Field label="Date of birth" id="dateOfBirth" type="date" value={form.dateOfBirth || ''} onChange={(event) => setForm({ ...form, dateOfBirth: event.target.value })} max={new Date().toISOString().slice(0, 10)} required /><div className="sm:col-span-2">{message && <p role="status" className="mb-4 text-sm text-blue">{message}</p>}<Button type="submit" disabled={pending}>{pending ? 'Saving…' : 'Save changes'}</Button></div></form></Card>}
  </div>;
}

import { useState } from 'react';
import { Button, Card, Field, PanelState } from '../../components/UI';
import api from '../../services/api';

export default function PatientLookupPage() {
  const [id, setId] = useState('');
  const [patient, setPatient] = useState(null);
  const [vitals, setVitals] = useState([]);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  async function submit(event) {
    event.preventDefault(); setError(''); setLoading(true); setPatient(null);
    try { const [profile, history] = await Promise.all([api.get(`/api/nurses/patients/${id}`), api.get(`/api/nurses/patients/${id}/vitals`)]); setPatient(profile); setVitals(history); }
    catch (requestError) { setError(requestError.message); }
    finally { setLoading(false); }
  }
  return <div><p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Patient care</p><h1 className="text-3xl font-bold">Patient records</h1><p className="mt-2 text-muted">Look up a patient by ID to review their profile and vital sign history.</p><form onSubmit={submit} className="mt-8 flex max-w-lg items-end gap-3"><Field className="flex-1" label="Patient ID" id="lookupId" type="number" min="1" value={id} onChange={(event) => setId(event.target.value)} required /><Button type="submit">Look up</Button></form><div className="mt-6"><PanelState loading={loading} error={error}>{patient && <div className="grid gap-5 md:grid-cols-2"><Card><h2 className="text-xl font-bold">{patient.fullName}</h2><p className="mt-3 text-sm text-muted">{patient.email}</p><p className="mt-3 text-sm">Allergies: {patient.allergies || 'Not recorded'}</p><p className="mt-2 text-sm">Medical history: {patient.medicalHistory || 'Not recorded'}</p></Card><Card><h2 className="mb-4 text-xl font-bold">Vital signs</h2>{vitals.length ? vitals.map((item) => <p key={item.id} className="border-b border-slate-100 py-2 text-sm">HR {item.heartRate ?? '—'} · SpO₂ {item.oxygenSaturation ?? '—'}% · {item.createdAt && new Date(item.createdAt).toLocaleString()}</p>) : <p className="text-sm text-muted">No vital signs recorded yet.</p>}</Card></div>}</PanelState></div></div>;
}

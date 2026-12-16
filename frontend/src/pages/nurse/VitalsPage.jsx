import { useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Button, Card, Field } from '../../components/UI';
import api from '../../services/api';

const empty = { patientId: '', temperature: '', heartRate: '', bloodPressure: '', oxygenSaturation: '', respiratoryRate: '', weight: '', height: '', notes: '' };
const numeric = new Set(['patientId', 'temperature', 'heartRate', 'oxygenSaturation', 'respiratoryRate', 'weight', 'height']);

export default function VitalsPage() {
  const [params] = useSearchParams();
  const [form, setForm] = useState({ ...empty, patientId: params.get('patientId') || '' });
  const [message, setMessage] = useState('');
  const [pending, setPending] = useState(false);
  function change(event) { setForm((previous) => ({ ...previous, [event.target.name]: event.target.value })); }
  async function submit(event) {
    event.preventDefault(); setMessage(''); setPending(true);
    try { await api.post('/api/nurses/vitals', Object.fromEntries(Object.entries(form).map(([key, value]) => [key, numeric.has(key) ? (value === '' ? null : Number(value)) : value]))); setForm(empty); setMessage('Vital signs recorded.'); }
    catch (requestError) { setMessage(requestError.message); }
    finally { setPending(false); }
  }
  return <div className="max-w-3xl"><p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Patient care</p><h1 className="text-3xl font-bold">Record vital signs</h1><p className="mt-2 text-muted">Enter an assigned patient ID and the measurements available.</p>
    <Card className="dashboard-form-card mt-8"><form onSubmit={submit} className="space-y-5"><Field label="Patient ID" id="patientId" name="patientId" type="number" min="1" value={form.patientId} onChange={change} required /><div className="grid gap-5 sm:grid-cols-2"><Field label="Temperature (°C)" id="temperature" name="temperature" type="number" step="0.1" min="30" max="45" value={form.temperature} onChange={change} /><Field label="Heart rate (bpm)" id="heartRate" name="heartRate" type="number" min="20" max="300" value={form.heartRate} onChange={change} /><Field label="Blood pressure" id="bloodPressure" name="bloodPressure" pattern="[0-9]{2,3}/[0-9]{2,3}" value={form.bloodPressure} onChange={change} /><Field label="Oxygen saturation (%)" id="oxygenSaturation" name="oxygenSaturation" type="number" min="50" max="100" value={form.oxygenSaturation} onChange={change} /><Field label="Respiratory rate" id="respiratoryRate" name="respiratoryRate" type="number" min="1" max="100" value={form.respiratoryRate} onChange={change} /><Field label="Weight (kg)" id="weight" name="weight" type="number" step="0.1" value={form.weight} onChange={change} /><Field label="Height (cm)" id="height" name="height" type="number" step="0.1" value={form.height} onChange={change} /></div><label className="block text-sm font-semibold">Notes<textarea name="notes" value={form.notes} onChange={change} className="mt-2 min-h-24 w-full rounded-field border border-slate-200 p-4 font-normal" /></label>{message && <p role="status" className="text-sm text-blue">{message}</p>}<Button type="submit" disabled={pending}>{pending ? 'Saving…' : 'Save vital signs'}</Button></form></Card>
  </div>;
}

import { useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Button, Card, Field } from '../../components/UI';
import api from '../../services/api';

const empty = { patientId: '', temperature: '', heartRate: '', bloodPressure: '', oxygenSaturation: '', respiratoryRate: '', weight: '', height: '', notes: '' };
const numeric = new Set(['patientId', 'temperature', 'heartRate', 'oxygenSaturation', 'respiratoryRate', 'weight', 'height']);

function MeasurementField({ label, id, hint, ...props }) {
  return <div>
    <Field label={label} id={id} name={id} aria-describedby={`${id}-hint`} {...props} />
    <p id={`${id}-hint`} className="mt-2 text-xs text-muted">{hint}</p>
  </div>;
}

export default function VitalsPage() {
  const [params] = useSearchParams();
  const [form, setForm] = useState({ ...empty, patientId: params.get('patientId') || '' });
  const [message, setMessage] = useState('');
  const [pending, setPending] = useState(false);
  function change(event) { setForm((previous) => ({ ...previous, [event.target.name]: event.target.value })); }

  async function submit(event) {
    event.preventDefault(); setMessage(''); setPending(true);
    try {
      await api.post('/api/nurses/vitals', Object.fromEntries(Object.entries(form).map(([key, value]) => [key, numeric.has(key) ? (value === '' ? null : Number(value)) : value])));
      setForm(empty); setMessage('Vital signs recorded.');
    } catch (requestError) { setMessage(requestError.message); }
    finally { setPending(false); }
  }

  return <div className="max-w-3xl">
    <p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Patient care</p>
    <h1 className="text-3xl font-bold">Record vital signs</h1>
    <p className="mt-2 text-muted">Enter an assigned patient ID and the measurements available.</p>
    <Card className="dashboard-form-card mt-8"><form onSubmit={submit} className="space-y-5">
      <Field label="Patient ID" id="patientId" name="patientId" type="number" min="1" step="1"
        placeholder="Enter the assigned patient ID" value={form.patientId} onChange={change} required />
      <div className="grid gap-5 sm:grid-cols-2">
        <MeasurementField label="Temperature (°C)" id="temperature" type="number" step="0.1" min="30" max="45"
          placeholder="36.8" hint="Example: 36.8 °C. Accepted range: 30–45 °C." value={form.temperature} onChange={change} />
        <MeasurementField label="Heart rate (bpm)" id="heartRate" type="number" step="1" min="20" max="300"
          placeholder="72" hint="Whole number, 20–300 bpm." value={form.heartRate} onChange={change} />
        <MeasurementField label="Blood pressure (mmHg)" id="bloodPressure" type="text"
          pattern="[0-9]{2,3}/[0-9]{2,3}" placeholder="120/80" title="Enter two numbers separated by a slash, for example 120/80"
          hint="Format: systolic/diastolic, for example 120/80." maxLength={7} value={form.bloodPressure} onChange={change}
          onInvalid={(event) => event.currentTarget.setCustomValidity('Enter blood pressure as two numbers separated by a slash, for example 120/80.')}
          onInput={(event) => event.currentTarget.setCustomValidity('')} />
        <MeasurementField label="Oxygen saturation (%)" id="oxygenSaturation" type="number" step="1" min="50" max="100"
          placeholder="98" hint="Whole percentage, 50–100%." value={form.oxygenSaturation} onChange={change} />
        <MeasurementField label="Respiratory rate (breaths/min)" id="respiratoryRate" type="number" step="1" min="1" max="100"
          placeholder="16" hint="Whole number, 1–100 breaths per minute." value={form.respiratoryRate} onChange={change} />
        <MeasurementField label="Weight (kg)" id="weight" type="number" step="0.1" min="1" max="500"
          placeholder="70.5" hint="Example: 70.5 kg. Accepted range: 1–500 kg." value={form.weight} onChange={change} />
        <MeasurementField label="Height (cm)" id="height" type="number" step="0.1" min="30" max="300"
          placeholder="170" hint="Example: 170 cm. Accepted range: 30–300 cm." value={form.height} onChange={change} />
      </div>
      <label className="block text-sm font-semibold">Notes
        <textarea name="notes" value={form.notes} onChange={change} placeholder="Add relevant observations (optional)"
          className="mt-2 min-h-24 w-full rounded-field border border-slate-200 p-4 font-normal" />
      </label>
      {message && <p role="status" className="text-sm text-blue">{message}</p>}
      <Button type="submit" disabled={pending}>{pending ? 'Saving…' : 'Save vital signs'}</Button>
    </form></Card>
  </div>;
}

import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Button, Card, Field, PanelState } from '../../components/UI';
import api from '../../services/api';

function VitalReading({ item }) {
  const measurements = [
    ['Heart rate', item.heartRate, 'beats/min'],
    ['Oxygen saturation (SpO₂)', item.oxygenSaturation, '%'],
    ['Blood pressure', item.bloodPressure, 'mmHg'],
    ['Temperature', item.temperature, '°C'],
    ['Respiratory rate', item.respiratoryRate, 'breaths/min'],
    ['Weight', item.weight, 'kg'],
    ['Height', item.height, 'cm'],
    ['Body mass index (BMI)', item.bmi, ''],
  ];

  return <article className="border-b border-slate-100 py-4 last:border-b-0">
    <time dateTime={item.recordedAt} className="block text-sm font-semibold">
      {item.recordedAt ? new Date(item.recordedAt).toLocaleString() : 'Date not recorded'}
    </time>
    {item.recordedByName && <p className="mt-1 text-xs text-muted">Recorded by {item.recordedByName}</p>}
    <dl className="mt-4 grid gap-3 sm:grid-cols-2">
      {measurements.map(([label, value, unit]) => <div key={label} className="rounded-xl border border-white/15 bg-white/5 px-3 py-2">
        <dt className="text-xs text-muted">{label}</dt>
        <dd className="mt-1 text-sm font-semibold">{value == null || value === '' ? 'Not recorded' : `${value}${unit ? ` ${unit}` : ''}`}</dd>
      </div>)}
    </dl>
    {item.notes && <p className="mt-3 text-sm"><strong>Notes:</strong> {item.notes}</p>}
  </article>;
}

function PrescriptionReading({ item }) {
  const dateLabel = (value) => value ? new Date(`${value}T00:00:00`).toLocaleDateString() : null;
  const details = [
    ['Dosage', item.dosage],
    ['Frequency', item.frequency],
    ['Duration', item.duration],
    ['Prescribed', dateLabel(item.prescribedDate)],
    ['Expires', dateLabel(item.expiryDate)],
  ];

  return <article className="rounded-2xl border border-white/15 bg-white/5 p-4">
    <div className="flex flex-wrap items-start justify-between gap-3">
      <div><h3 className="text-lg font-bold">{item.medicationName}</h3>
        <p className="mt-1 text-sm text-muted">Prescribed by {item.doctorName || 'the care team'}</p></div>
      <span className={`rounded-full border px-3 py-1 text-xs font-bold ${item.status === 'CANCELLED' ? 'border-red-300/50 text-red-200' : 'border-teal/50 text-teal'}`}>
        {item.status?.replaceAll('_', ' ') || 'Status unavailable'}
      </span>
    </div>
    <dl className="mt-4 grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
      {details.map(([label, value]) => <div key={label}><dt className="text-xs text-muted">{label}</dt>
        <dd className="mt-1 text-sm font-semibold">{value || 'Not recorded'}</dd></div>)}
    </dl>
    {item.instructions && <p className="mt-4 border-t border-white/15 pt-4 text-sm"><strong>Instructions:</strong> {item.instructions}</p>}
    {item.notes && <p className="mt-3 text-sm"><strong>Clinical notes:</strong> {item.notes}</p>}
  </article>;
}

export default function PatientLookupPage() {
  const [params] = useSearchParams();
  const patientId = params.get('patientId');
  const [id, setId] = useState(patientId || '');
  const [record, setRecord] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  async function loadRecord(targetId) {
    setError(''); setLoading(true); setRecord(null);
    try {
      const [profile, vitals, assessments, prescriptions] = await Promise.all([
        api.get(`/api/nurses/patients/${targetId}`),
        api.get(`/api/nurses/patients/${targetId}/vitals`),
        api.get(`/api/doctors/patients/${targetId}/triage`),
        api.get(`/api/doctors/patients/${targetId}/prescriptions`),
      ]);
      setRecord({ profile, vitals, assessments, prescriptions });
    } catch (requestError) { setError(requestError.message); }
    finally { setLoading(false); }
  }
  useEffect(() => { if (patientId && /^\d+$/.test(patientId)) { setId(patientId); loadRecord(patientId); } }, [patientId]);
  function submit(event) { event.preventDefault(); loadRecord(id); }

  return <div>
    <p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Patient care</p>
    <h1 className="text-3xl font-bold">Patient records</h1>
    <p className="mt-2 text-muted">Look up an assigned patient by ID to review their profile, vital signs, assessments, and prescriptions.</p>
    <form onSubmit={submit} className="mt-8 flex max-w-lg flex-wrap items-end gap-3">
      <Field className="patient-lookup-field min-w-48 flex-1" label="Patient ID" id="lookupId" type="number" min="1" step="1" placeholder="Enter patient ID" value={id} onChange={(event) => setId(event.target.value)} required />
      <Button type="submit">Look up</Button>
    </form>
    <div className="mt-6"><PanelState loading={loading} error={error}>{record && <div className="grid items-start gap-5 lg:grid-cols-2">
      <div className="space-y-5">
      <Card><h2 className="text-xl font-bold">{record.profile.fullName}</h2><p className="mt-3 text-sm text-muted">{record.profile.email}</p><p className="mt-3 text-sm">Allergies: {record.profile.allergies || 'Not recorded'}</p><p className="mt-2 text-sm">Medical history: {record.profile.medicalHistory || 'Not recorded'}</p></Card>
      <Card><h2 className="mb-4 text-xl font-bold">Assessments</h2>{record.assessments.length ? record.assessments.map((item) => <p key={item.id} className="border-b border-slate-100 py-2 text-sm">{item.primarySymptom} · {item.urgencyLevel} · {item.status}</p>) : <p className="text-sm text-muted">No assessments submitted yet.</p>}<p className="mt-4 text-xs text-muted">Assessments require clinician review.</p></Card>
      </div>
      <Card><h2 className="text-xl font-bold">Vital signs</h2>{record.vitals.length ? <div className="mt-2">{record.vitals.map((item) => <VitalReading key={item.id} item={item} />)}</div> : <p className="mt-4 text-sm text-muted">No vital signs recorded yet.</p>}</Card>
      <Card className="lg:col-span-2"><h2 className="text-xl font-bold">Prescriptions</h2>
        {record.prescriptions.length ? <div className="mt-4 grid gap-4 lg:grid-cols-2">{record.prescriptions.map((item) => <PrescriptionReading key={item.id} item={item} />)}</div>
          : <p className="mt-4 text-sm text-muted">No prescriptions recorded yet.</p>}
      </Card>
    </div>}</PanelState></div>
  </div>;
}

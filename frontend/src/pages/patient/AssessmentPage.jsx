import { useEffect, useRef, useState } from 'react';
import { useLocation } from 'react-router-dom';
import { AlertCircle, ArrowRight } from 'lucide-react';
import { Button, Card, Field } from '../../components/UI';
import api from '../../services/api';
import useApiData from '../../hooks/useApiData';
import { assessmentDefaultsFromProfile } from '../../utils/assessmentProfile';

const initial = { primarySymptom: '', symptomDescription: '', symptomDuration: '', severityScore: 5, age: '', temperature: '', heartRate: '', bloodPressure: '', oxygenSaturation: '', respiratoryRate: '', relevantHistory: '', allergies: '', currentMedications: '' };
const numeric = new Set(['severityScore', 'age', 'temperature', 'heartRate', 'oxygenSaturation', 'respiratoryRate']);

export default function AssessmentPage() {
  const location = useLocation();
  const profile = useApiData('/api/patients/me');
  const editedFields = useRef(new Set());
  const [form, setForm] = useState(() => ({ ...initial, primarySymptom: location.state?.symptomDraft || '', symptomDescription: location.state?.symptomDescription || '', symptomDuration: location.state?.symptomDuration || '', severityScore: location.state?.severityScore || 5 }));
  const [result, setResult] = useState(null);
  const [error, setError] = useState('');
  const [pending, setPending] = useState(false);
  useEffect(() => {
    if (!profile.data) return;
    const { values } = assessmentDefaultsFromProfile(profile.data);
    setForm((previous) => {
      const next = { ...previous };
      for (const [field, value] of Object.entries(values)) {
        if (!editedFields.current.has(field) && next[field] === '') next[field] = value;
      }
      return next;
    });
  }, [profile.data]);
  const change = (event) => {
    editedFields.current.add(event.target.name);
    setForm((previous) => ({ ...previous, [event.target.name]: event.target.value }));
  };
  async function submit(event) {
    event.preventDefault(); setError(''); setPending(true); setResult(null);
    try {
      const payload = Object.fromEntries(Object.entries(form).map(([key, value]) => [key, numeric.has(key) ? (value === '' ? null : Number(value)) : value]));
      setResult(await api.post('/api/patients/me/triage', payload));
      editedFields.current.clear();
      setForm({ ...initial, ...assessmentDefaultsFromProfile(profile.data).values });
    } catch (requestError) { setError(requestError.message); }
    finally { setPending(false); }
  }
  return <div className="max-w-3xl"><p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Patient intake</p><h1 className="text-3xl font-bold">Symptom assessment</h1><p className="mt-2 text-muted">Tell your care team what you’re experiencing. A clinician will review the result.</p>
    <div className="mt-6 flex gap-3 rounded-card bg-light-blue p-5 text-sm leading-6 text-navy"><AlertCircle className="shrink-0 text-blue" size={20} />Assessment results support clinical review and are not a diagnosis. For an emergency, contact emergency services immediately.</div>
    {profile.data && <p className="mt-4 text-sm text-muted">Age and saved care details are filled from your profile. Check and update them before submitting.</p>}
    {assessmentDefaultsFromProfile(profile.data).skipped.length > 0 && <p role="status" className="mt-3 text-sm text-amber-800">Some saved care notes are too long to add automatically. Enter a concise summary in the fields below.</p>}
    {result && <Card className="mt-6 border-teal"><p className="text-xs font-bold uppercase tracking-widest text-blue">Assessment submitted</p><h2 className="mt-2 text-2xl font-bold">{result.urgencyLevel} priority</h2><p className="mt-2 text-muted">{result.recommendedAction}</p><p className="mt-3 text-sm">Suggested specialty: {result.recommendedSpecialty}</p><p className="mt-4 text-xs text-muted">{result.disclaimer}</p></Card>}
    <Card className="dashboard-form-card mt-6"><form onSubmit={submit} className="space-y-5">
      <div className="grid gap-5 sm:grid-cols-2"><Field label="Main symptom" id="primarySymptom" name="primarySymptom" value={form.primarySymptom} onChange={change} maxLength={200} required /><Field label="How long have you felt this?" id="symptomDuration" name="symptomDuration" value={form.symptomDuration} onChange={change} maxLength={100} /></div>
      <label className="block text-sm font-semibold">Describe your symptoms<textarea className="mt-2 min-h-28 w-full rounded-field border border-slate-200 p-4 font-normal focus:border-teal" name="symptomDescription" value={form.symptomDescription} onChange={change} maxLength={2000} /></label>
      <div className="grid gap-5 sm:grid-cols-2"><Field label="Severity (1–10)" id="severityScore" name="severityScore" type="number" min="1" max="10" value={form.severityScore} onChange={change} required /><Field label="Age" id="age" name="age" type="number" min="0" max="150" value={form.age} onChange={change} required /></div>
      <h2 className="border-t border-slate-100 pt-5 text-xl font-bold">Vital signs <span className="text-sm font-normal text-muted">(optional)</span></h2>
      <div className="grid gap-5 sm:grid-cols-2"><Field label="Temperature (°C)" id="temperature" name="temperature" type="number" step="0.1" min="30" max="45" value={form.temperature} onChange={change} /><Field label="Heart rate (bpm)" id="heartRate" name="heartRate" type="number" min="20" max="300" value={form.heartRate} onChange={change} /><Field label="Blood pressure (e.g. 120/80)" id="bloodPressure" name="bloodPressure" value={form.bloodPressure} onChange={change} pattern="[0-9]{2,3}/[0-9]{2,3}" /><Field label="Oxygen saturation (%)" id="oxygenSaturation" name="oxygenSaturation" type="number" min="50" max="100" value={form.oxygenSaturation} onChange={change} /><Field label="Respiratory rate" id="respiratoryRate" name="respiratoryRate" type="number" min="1" max="100" value={form.respiratoryRate} onChange={change} /></div>
      <h2 className="border-t border-slate-100 pt-5 text-xl font-bold">Additional context</h2><div className="grid gap-5 sm:grid-cols-2"><Field label="Relevant history" id="relevantHistory" name="relevantHistory" value={form.relevantHistory} onChange={change} maxLength={5000} /><Field label="Allergies" id="allergies" name="allergies" value={form.allergies} onChange={change} maxLength={5000} /><Field label="Current medications" id="currentMedications" name="currentMedications" value={form.currentMedications} onChange={change} maxLength={5000} /></div>
      {error && <p role="alert" className="rounded-field bg-red-50 p-4 text-sm text-red-700">{error}</p>}
      <Button type="submit" disabled={pending}>{pending ? 'Submitting…' : 'Submit for review'} <ArrowRight size={17} /></Button>
    </form></Card>
  </div>;
}

import { useState } from 'react';
import { Button, Card, Field } from '../../components/UI';
import api from '../../services/api';

const configs = {
  consultations: { title: 'Consultation notes', path: '/api/doctors/consultations', initial: { patientId: '', appointmentId: '', subjective: '', objective: '', assessment: '', plan: '', diagnosis: '', followUpInstructions: '' }, fields: [['Subjective', 'subjective'], ['Objective', 'objective'], ['Assessment', 'assessment'], ['Plan', 'plan'], ['Diagnosis', 'diagnosis'], ['Follow up instructions', 'followUpInstructions']] },
  prescriptions: { title: 'Prescriptions', path: '/api/doctors/prescriptions', initial: { patientId: '', medicationName: '', dosage: '', frequency: '', duration: '', instructions: '', prescribedDate: new Date().toISOString().slice(0, 10) }, fields: [['Medication name', 'medicationName'], ['Dosage', 'dosage'], ['Frequency', 'frequency'], ['Duration', 'duration'], ['Instructions', 'instructions']] },
};

export default function ClinicalFormPage({ type }) {
  const config = configs[type];
  const [form, setForm] = useState(config.initial);
  const [message, setMessage] = useState('');
  const [pending, setPending] = useState(false);
  const change = (event) => setForm((previous) => ({ ...previous, [event.target.name]: event.target.value }));
  async function submit(event) {
    event.preventDefault(); setMessage(''); setPending(true);
    try { await api.post(config.path, { ...form, patientId: Number(form.patientId), ...(type === 'consultations' ? { appointmentId: form.appointmentId ? Number(form.appointmentId) : null } : {}) }); setForm(config.initial); setMessage('Saved successfully.'); }
    catch (requestError) { setMessage(requestError.message); }
    finally { setPending(false); }
  }
  return <div className="max-w-3xl"><p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Clinical record</p><h1 className="text-3xl font-bold">{config.title}</h1><p className="mt-2 text-muted">Enter the patient’s ID and save the record.</p><Card className="mt-8"><form onSubmit={submit} className="space-y-5"><Field label="Patient ID" id="patientId" name="patientId" type="number" min="1" value={form.patientId} onChange={change} required />{type === 'consultations' && <Field label="Appointment ID (optional)" id="appointmentId" name="appointmentId" type="number" min="1" value={form.appointmentId} onChange={change} />}{config.fields.map(([label, name]) => <Field key={name} label={label} id={name} name={name} value={form[name]} onChange={change} required={name === 'subjective' || name === 'medicationName'} />)}{type === 'prescriptions' && <Field label="Prescribed date" id="prescribedDate" name="prescribedDate" type="date" value={form.prescribedDate} onChange={change} required />}{message && <p role="status" className="text-sm text-blue">{message}</p>}<Button type="submit" disabled={pending}>{pending ? 'Saving…' : 'Save record'}</Button></form></Card></div>;
}

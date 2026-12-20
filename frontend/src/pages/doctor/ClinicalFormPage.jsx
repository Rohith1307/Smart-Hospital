import { useEffect, useState } from 'react';
import { Link, useNavigate, useSearchParams } from 'react-router-dom';
import { Button, Card, Field } from '../../components/UI';
import ConfirmDialog from '../../components/ConfirmDialog';
import DateField from '../../components/DateField';
import api from '../../services/api';
import DoctorPrescriptionHistory from './DoctorPrescriptionHistory';
import DoctorConsultationHistory from './DoctorConsultationHistory';

function todayLocal() {
  const now = new Date();
  return new Date(now.getTime() - now.getTimezoneOffset() * 60000).toISOString().slice(0, 10);
}

const configs = {
  consultations: { title: 'Consultation notes', path: '/api/doctors/consultations', initial: { patientId: '', appointmentId: '', subjective: '', objective: '', assessment: '', plan: '', diagnosis: '', followUpInstructions: '', isPrivate: false }, fields: [['Subjective', 'subjective'], ['Objective', 'objective'], ['Assessment', 'assessment'], ['Plan', 'plan'], ['Diagnosis', 'diagnosis'], ['Follow up instructions', 'followUpInstructions']] },
  prescriptions: { title: 'Prescriptions', path: '/api/doctors/prescriptions', initial: { patientId: '', medicationName: '', dosage: '', frequency: '', duration: '', instructions: '', prescribedDate: todayLocal() }, fields: [['Medication name', 'medicationName'], ['Dosage', 'dosage'], ['Frequency', 'frequency'], ['Duration', 'duration'], ['Instructions', 'instructions']] },
};

export default function ClinicalFormPage({ type }) {
  const config = configs[type];
  const navigate = useNavigate();
  const [searchParams] = useSearchParams();
  const patientId = /^\d+$/.test(searchParams.get('patientId') || '') ? searchParams.get('patientId') : '';
  const queueId = /^\d+$/.test(searchParams.get('queueId') || '') ? searchParams.get('queueId') : '';
  const [form, setForm] = useState({ ...config.initial, patientId: patientId || config.initial.patientId });
  const [message, setMessage] = useState('');
  const [submitError, setSubmitError] = useState('');
  const [savedConsultation, setSavedConsultation] = useState(null);
  const [pending, setPending] = useState(false);
  const [refreshKey, setRefreshKey] = useState(0);
  useEffect(() => {
    setForm({ ...configs[type].initial, patientId: patientId || configs[type].initial.patientId });
    setMessage(''); setSubmitError(''); setSavedConsultation(null);
  }, [type, patientId, queueId]);
  const change = (event) => setForm((previous) => ({ ...previous, [event.target.name]: event.target.value }));
  async function submit(event) {
    event.preventDefault(); setMessage(''); setSubmitError(''); setPending(true);
    try {
      await api.post(config.path, { ...form, patientId: Number(form.patientId), ...(type === 'consultations' ? { appointmentId: form.appointmentId ? Number(form.appointmentId) : null } : {}) });
      setForm({ ...config.initial, patientId: patientId || config.initial.patientId });
      setRefreshKey((value) => value + 1);
      if (type === 'consultations' && queueId && patientId === form.patientId) {
        setSavedConsultation({ patientId, queueId });
      } else {
        setMessage(type === 'prescriptions' && queueId ? 'Prescription saved. Return to the patient queue to complete the consultation.' : 'Saved successfully.');
      }
    }
    catch (requestError) { setSubmitError(requestError.message); }
    finally { setPending(false); }
  }
  return <div className="max-w-5xl"><p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Clinical record</p><h1 className="text-3xl font-bold">{config.title}</h1><p className="mt-2 text-muted">Enter the patient’s ID and save the record.</p>{queueId && <Link to="/doctor/queue" state={{ focusQueueId: Number(queueId) }} className="mt-5 inline-flex text-sm font-semibold text-blue hover:underline">← Return to patient queue</Link>}<Card className="dashboard-form-card mt-8"><form onSubmit={submit} className="space-y-5"><Field label="Patient ID" id="patientId" name="patientId" type="number" min="1" value={form.patientId} onChange={change} readOnly={!!patientId && !!queueId} required />{type === 'consultations' && <Field label="Appointment ID (optional)" id="appointmentId" name="appointmentId" type="number" min="1" value={form.appointmentId} onChange={change} />}{config.fields.map(([label, name]) => <Field key={name} label={label} id={name} name={name} value={form[name]} onChange={change} required={name === 'subjective' || name === 'medicationName'} />)}{type === 'consultations' && <label className="flex items-start gap-3 text-sm"><input type="checkbox" checked={form.isPrivate} onChange={(event) => setForm((previous) => ({ ...previous, isPrivate: event.target.checked }))} className="mt-1 h-4 w-4 accent-blue" /><span><strong>Private clinical note</strong><span className="mt-1 block text-muted">Private notes are hidden from the patient portal.</span></span></label>}{type === 'prescriptions' && <DateField label="Prescribed date" id="prescribedDate" name="prescribedDate" value={form.prescribedDate} onChange={change} required />}{submitError && <p role="alert" className="text-sm text-red-300">{submitError}</p>}{message && <p role="status" className="text-sm text-blue">{message}</p>}<Button type="submit" disabled={pending}>{pending ? 'Saving…' : 'Save record'}</Button></form></Card>{type === 'prescriptions' && <DoctorPrescriptionHistory refreshKey={refreshKey} />}{type === 'consultations' && <DoctorConsultationHistory refreshKey={refreshKey} />}{savedConsultation && <ConfirmDialog title="Consultation note saved" cancelLabel="Return to patient queue" confirmLabel="Go to prescriptions" onCancel={() => navigate('/doctor/queue', { state: { focusQueueId: Number(savedConsultation.queueId) } })} onConfirm={() => navigate(`/doctor/prescriptions?patientId=${savedConsultation.patientId}&queueId=${savedConsultation.queueId}`)}>Would you like to add a prescription for this patient? You can also return to the queue to complete the consultation.</ConfirmDialog>}</div>;
}

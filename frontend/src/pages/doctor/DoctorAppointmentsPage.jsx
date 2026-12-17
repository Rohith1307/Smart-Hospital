import { useState } from 'react';
import { Link } from 'react-router-dom';
import { Button, Card, Field, PanelState } from '../../components/UI';
import DateField from '../../components/DateField';
import useApiData from '../../hooks/useApiData';
import useNotificationFocus from '../../hooks/useNotificationFocus';
import api from '../../services/api';

export default function DoctorAppointmentsPage() {
  const { data, loading, error, reload } = useApiData('/api/doctors/me/appointments');
  const selectedId = useNotificationFocus(data, 'doctor-appointment');
  const [form, setForm] = useState({ patientId: '', appointmentDateTime: '', specialty: '', reason: '' });
  const [actionError, setActionError] = useState('');
  const [message, setMessage] = useState('');
  const [pending, setPending] = useState(false);
  const [patientEmail, setPatientEmail] = useState('');
  const [patientMatch, setPatientMatch] = useState(null);
  const [lookupError, setLookupError] = useState('');
  async function findPatient() {
    setLookupError(''); setPatientMatch(null);
    try {
      const patient = await api.get('/api/doctors/patients/lookup', { params: { email: patientEmail.trim() } });
      setPatientMatch(patient);
      setForm((previous) => ({ ...previous, patientId: String(patient.id) }));
    } catch (requestError) { setLookupError(requestError.message); }
  }
  async function changeStatus(id, status) {
    try { setActionError(''); await api.put(`/api/doctors/appointments/${id}/status`, null, { params: { status } }); reload(); }
    catch (requestError) { setActionError(requestError.message); }
  }
  async function schedule(event) {
    event.preventDefault(); setActionError(''); setMessage('');
    if (!form.patientId || !form.appointmentDateTime) { setActionError('Enter a patient ID and appointment date.'); return; }
    setPending(true);
    try {
      await api.post('/api/doctors/me/appointments', { ...form, patientId: Number(form.patientId) });
      setForm({ patientId: '', appointmentDateTime: '', specialty: '', reason: '' });
      setMessage("Appointment scheduled. A notification was added to the patient's account.");
      reload();
    } catch (requestError) { setActionError(requestError.message); }
    finally { setPending(false); }
  }
  return <div><p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Schedule</p><h1 className="text-3xl font-bold">Appointments</h1><p className="mt-2 text-muted">Schedule a patient visit and manage your appointments.</p>
    <Card className="dashboard-form-card mt-8"><h2 className="text-xl font-bold">Schedule for a patient</h2><p className="mt-2 text-sm text-muted">Find a patient by their exact email, or use the ID shown in <Link className="font-semibold text-blue hover:underline" to="/doctor/patients">My patients</Link>.</p>
      <div className="mt-5 flex flex-wrap items-end gap-3"><div className="min-w-0 basis-full sm:min-w-64 sm:flex-1"><Field label="Patient email" id="patientEmail" type="email" value={patientEmail} onChange={(event) => setPatientEmail(event.target.value)} /></div><Button type="button" variant="secondary" onClick={findPatient} disabled={!patientEmail.trim()}>Find patient</Button></div>
      {lookupError && <p role="alert" className="mt-2 text-sm text-red-300">{lookupError}</p>}
      {patientMatch && <p role="status" className="mt-2 text-sm text-teal">Found {patientMatch.fullName} (ID {patientMatch.id})</p>}
      <form onSubmit={schedule} className="mt-5 grid gap-5 sm:grid-cols-2">
        <Field label="Patient ID" id="patientId" type="number" min="1" step="1" value={form.patientId} onChange={(event) => { setPatientMatch(null); setForm({ ...form, patientId: event.target.value }); }} required />
        <DateField label="Date and time" id="appointmentDateTime" value={form.appointmentDateTime} onChange={(event) => setForm({ ...form, appointmentDateTime: event.target.value })} min={new Date(Date.now() - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 10)} includeTime required />
        <Field label="Specialty (optional)" id="specialty" value={form.specialty} onChange={(event) => setForm({ ...form, specialty: event.target.value })} maxLength={100} />
        <Field label="Reason for visit (optional)" id="reason" value={form.reason} onChange={(event) => setForm({ ...form, reason: event.target.value })} maxLength={200} />
        {actionError && <p role="alert" className="text-sm text-red-700 sm:col-span-2">{actionError}</p>}
        {message && <p role="status" className="text-sm text-blue sm:col-span-2">{message}</p>}
        <Button type="submit" disabled={pending} className="sm:col-span-2 sm:justify-self-start">{pending ? 'Scheduling…' : 'Schedule appointment'}</Button>
      </form>
    </Card>
    <h2 className="mb-5 mt-8 text-xl font-bold">Your appointments</h2><PanelState loading={loading} error={error} empty={data?.length === 0}><div className="space-y-4">{data?.map((item) => <Card key={item.id} className={String(item.id) === selectedId ? 'notification-target' : ''}><span id={`doctor-appointment-${item.id}`} className="sr-only">Appointment details</span><div className="flex flex-wrap justify-between gap-3"><div><h3 className="font-bold">{item.patientName}</h3><p className="mt-1 text-sm text-muted">{new Date(item.appointmentDateTime).toLocaleString()}</p></div><span className="text-sm font-semibold text-blue">{item.status}</span></div><p className="mt-3 text-sm">{item.reason || 'No reason provided'}</p>{['SCHEDULED', 'CONFIRMED'].includes(item.status) && <div className="mt-5 flex flex-wrap gap-2">{item.status === 'SCHEDULED' && <Button variant="secondary" onClick={() => changeStatus(item.id, 'CONFIRMED')}>Confirm</Button>}<Button onClick={() => changeStatus(item.id, 'IN_PROGRESS')}>Start visit</Button></div>}{item.status === 'IN_PROGRESS' && <Button className="mt-5" onClick={() => changeStatus(item.id, 'COMPLETED')}>Complete visit</Button>}</Card>)}</div></PanelState>
  </div>;
}

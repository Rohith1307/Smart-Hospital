import { useEffect, useRef, useState } from 'react';
import { Link } from 'react-router-dom';
import { Button, Card, Field, PanelState } from '../../components/UI';
import DateField from '../../components/DateField';
import useApiData from '../../hooks/useApiData';
import useNotificationFocus from '../../hooks/useNotificationFocus';
import api from '../../services/api';
import HistoryRemoval from '../../components/HistoryRemoval';

const pastStatuses = new Set(['COMPLETED', 'CANCELLED', 'NO_SHOW']);
const historyExplanation = 'This removes a past appointment from your history. It does not cancel a visit or remove the patient’s care record.';

export default function DoctorAppointmentsPage() {
  const { data, loading, error, reload, setData } = useApiData('/api/doctors/me/appointments');
  const pastCount = data?.filter((item) => pastStatuses.has(item.status)).length || 0;
  const selectedId = useNotificationFocus(data, 'doctor-appointment');
  const [form, setForm] = useState({ patientId: '', appointmentDateTime: '', specialty: '', reason: '' });
  const [actionError, setActionError] = useState('');
  const [message, setMessage] = useState('');
  const [pending, setPending] = useState(false);
  const [patientEmail, setPatientEmail] = useState('');
  const [patientMatch, setPatientMatch] = useState(null);
  const [patientMatches, setPatientMatches] = useState([]);
  const [lookupError, setLookupError] = useState('');
  const [searching, setSearching] = useState(false);
  const lookupControllerRef = useRef(null);
  useEffect(() => () => lookupControllerRef.current?.abort(), []);
  function changePatientEmail(event) {
    lookupControllerRef.current?.abort();
    setSearching(false);
    setPatientEmail(event.target.value);
    setPatientMatches([]);
    setLookupError('');
    if (patientMatch) {
      setPatientMatch(null);
      setForm((previous) => ({ ...previous, patientId: '' }));
    }
  }
  async function findPatient() {
    const query = patientEmail.trim();
    if (query.length < 2) return;
    lookupControllerRef.current?.abort();
    const controller = new AbortController();
    lookupControllerRef.current = controller;
    setLookupError(''); setPatientMatches([]); setSearching(true);
    try {
      const matches = await api.get('/api/doctors/patients/search', { params: { query }, signal: controller.signal });
      if (controller.signal.aborted) return;
      setPatientMatches(matches);
      if (!matches.length) setLookupError('No active patients match that email search.');
    } catch (requestError) {
      if (!controller.signal.aborted) setLookupError(requestError.message);
    } finally { if (!controller.signal.aborted) setSearching(false); }
  }
  function choosePatient(patient) {
    setPatientMatch(patient);
    setPatientEmail(patient.email);
    setPatientMatches([]);
    setLookupError('');
    setForm((previous) => ({ ...previous, patientId: String(patient.id) }));
  }
  async function changeStatus(id, status) {
    try { setActionError(''); await api.put(`/api/doctors/appointments/${id}/status`, null, { params: { status } }); reload(); }
    catch (requestError) { setActionError(requestError.message); }
  }
  async function schedule(event) {
    event.preventDefault(); setActionError(''); setMessage('');
    if (!form.patientId || !form.appointmentDateTime) { setActionError('Enter a patient ID and appointment date.'); return; }
    if (new Date(form.appointmentDateTime).getTime() <= Date.now()) { setActionError('Choose a future appointment time.'); return; }
    setPending(true);
    try {
      await api.post('/api/doctors/me/appointments', { ...form, patientId: Number(form.patientId) });
      setForm({ patientId: '', appointmentDateTime: '', specialty: '', reason: '' });
      setPatientMatch(null); setPatientMatches([]); setPatientEmail('');
      setMessage("Appointment scheduled. A notification was added to the patient's account.");
      reload();
    } catch (requestError) { setActionError(requestError.message); }
    finally { setPending(false); }
  }
  return <div><p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Schedule</p><h1 className="text-3xl font-bold">Appointments</h1><p className="mt-2 text-muted">Schedule a patient visit and manage your appointments.</p>
    <Card className="dashboard-form-card mt-8"><h2 className="text-xl font-bold">Schedule for a patient</h2><p className="mt-2 text-sm text-muted">Search with at least two characters from a patient’s email, then choose the correct match. You can also use the ID shown in <Link className="font-semibold text-blue hover:underline" to="/doctor/patients">My patients</Link>.</p>
      <div className="mt-5 flex flex-wrap items-end gap-3"><div className="min-w-0 basis-full sm:min-w-64 sm:flex-1"><Field label="Patient email search" id="patientEmail" type="search" maxLength={150} value={patientEmail} onChange={changePatientEmail} onKeyDown={(event) => { if (event.key === 'Enter') { event.preventDefault(); findPatient(); } }} /></div><Button type="button" variant="secondary" onClick={findPatient} disabled={patientEmail.trim().length < 2 || searching}>{searching ? 'Searching…' : 'Find patient'}</Button></div>
      {searching && <p role="status" className="mt-2 text-sm text-muted">Searching patient emails…</p>}
      {lookupError && <p role="alert" className="mt-2 text-sm text-red-300">{lookupError}</p>}
      {patientMatches.length > 0 && <div className="mt-3 rounded-2xl border border-white/20 bg-[#29414c] p-3"><p className="px-2 pb-2 text-sm font-semibold">Select a patient{patientMatches.length === 10 ? ' · showing the first 10 matches' : ''}</p><ul className="space-y-1">{patientMatches.map((patient) => <li key={patient.id}><button type="button" onClick={() => choosePatient(patient)} className="w-full rounded-xl px-3 py-2 text-left transition hover:bg-[#365a68] focus-visible:outline focus-visible:outline-2 focus-visible:outline-teal"><span className="block font-semibold">{patient.fullName}</span><span className="block text-sm text-[#c7d5dd]">{patient.email}</span></button></li>)}</ul></div>}
      {patientMatch && <p role="status" className="mt-2 text-sm text-teal">Selected {patientMatch.fullName} · {patientMatch.email} (ID {patientMatch.id})</p>}
      <form onSubmit={schedule} className="mt-5 grid gap-5 sm:grid-cols-2">
        <Field label="Patient ID" id="patientId" type="number" min="1" step="1" value={form.patientId} onChange={(event) => { setPatientMatch(null); setForm({ ...form, patientId: event.target.value }); }} required />
        <DateField label="Date and time" id="appointmentDateTime" value={form.appointmentDateTime} onChange={(event) => setForm({ ...form, appointmentDateTime: event.target.value })} min={new Date(Date.now() - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 10)} includeTime futureOnly required />
        <Field label="Specialty (optional)" id="specialty" value={form.specialty} onChange={(event) => setForm({ ...form, specialty: event.target.value })} maxLength={100} />
        <Field label="Reason for visit (optional)" id="reason" value={form.reason} onChange={(event) => setForm({ ...form, reason: event.target.value })} maxLength={200} />
        {actionError && <p role="alert" className="text-sm text-red-700 sm:col-span-2">{actionError}</p>}
        {message && <p role="status" className="text-sm text-blue sm:col-span-2">{message}</p>}
        <Button type="submit" disabled={pending} className="sm:col-span-2 sm:justify-self-start">{pending ? 'Scheduling…' : 'Schedule appointment'}</Button>
      </form>
    </Card>
    <section className="mt-8" aria-labelledby="doctor-appointments-title">
      <div className="mb-5 flex flex-wrap items-center justify-between gap-3">
        <h2 id="doctor-appointments-title" className="text-xl font-bold">Your appointments</h2>
        <HistoryRemoval path="/api/doctors/me/appointments/history" label="past appointment" all count={pastCount}
          explanation={historyExplanation} onDone={reload} />
      </div>
      <PanelState loading={loading} error={error} empty={data?.length === 0}>
        <div className="space-y-4">{data?.map((item) => <Card key={item.id} className={String(item.id) === selectedId ? 'notification-target' : ''}>
          <span id={`doctor-appointment-${item.id}`} className="sr-only">Appointment details</span>
          <div className="flex flex-wrap justify-between gap-3"><div><h3 className="font-bold">{item.patientName}</h3>
            <p className="mt-1 text-sm text-muted">{new Date(item.appointmentDateTime).toLocaleString()}</p></div>
            <span className="text-sm font-semibold text-blue">{item.status}</span></div>
          <p className="mt-3 text-sm">{item.reason || 'No reason provided'}</p>
          {['SCHEDULED', 'CONFIRMED'].includes(item.status) && <div className="mt-5 flex flex-wrap gap-2">
            {item.status === 'SCHEDULED' && <Button variant="secondary" onClick={() => changeStatus(item.id, 'CONFIRMED')}>Confirm</Button>}
            <Button onClick={() => changeStatus(item.id, 'IN_PROGRESS')}>Start visit</Button>
          </div>}
          {item.status === 'IN_PROGRESS' && <Button className="mt-5" onClick={() => changeStatus(item.id, 'COMPLETED')}>Complete visit</Button>}
          {pastStatuses.has(item.status) && <div className="mt-5"><HistoryRemoval
            path={`/api/doctors/me/appointments/${item.id}/history`} label="appointment"
            explanation={historyExplanation} onDone={() => setData((current) => current.filter((row) => row.id !== item.id))} /></div>}
        </Card>)}</div>
      </PanelState>
    </section>
  </div>;
}

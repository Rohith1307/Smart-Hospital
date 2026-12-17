import { useState } from 'react';
import { Button, Card, Field, PanelState } from '../../components/UI';
import DateField from '../../components/DateField';
import useApiData from '../../hooks/useApiData';
import useNotificationFocus from '../../hooks/useNotificationFocus';
import api from '../../services/api';

export default function AppointmentsPage() {
  const { data, loading, error, reload } = useApiData('/api/patients/me/appointments');
  const selectedId = useNotificationFocus(data, 'appointment');
  const doctors = useApiData('/api/doctors');
  const [form, setForm] = useState({ doctorId: '', appointmentDateTime: '', specialty: '', reason: '' });
  const [message, setMessage] = useState('');
  const [pending, setPending] = useState(false);
  async function submit(event) {
    event.preventDefault(); setMessage(''); if (!form.appointmentDateTime) { setMessage('Choose a date and time.'); return; } setPending(true);
    try {
      await api.post('/api/patients/me/appointments', { ...form, doctorId: form.doctorId ? Number(form.doctorId) : null });
      setForm({ doctorId: '', appointmentDateTime: '', specialty: '', reason: '' });
      setMessage('Appointment scheduled. Your doctor will confirm it.'); reload();
    } catch (requestError) { setMessage(requestError.message); }
    finally { setPending(false); }
  }
  return <div><p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Your care</p><h1 className="text-3xl font-bold">Appointments</h1><p className="mt-2 text-muted">Schedule a visit and see your upcoming care.</p>
    <div className="mt-8 grid gap-6 xl:grid-cols-[.9fr_1.1fr]"><Card className="dashboard-form-card"><h2 className="mb-5 text-xl font-bold">Book an appointment</h2><form onSubmit={submit} className="space-y-5">
      <label className="block text-sm font-semibold">Doctor<select className="mt-2 w-full rounded-field border border-slate-200 bg-white px-4 py-3 font-normal" value={form.doctorId} onChange={(event) => setForm({ ...form, doctorId: event.target.value })} required><option value="">Select a doctor</option>{doctors.data?.map((doctor) => <option key={doctor.userId} value={doctor.userId}>{doctor.fullName} · {doctor.specialty}</option>)}</select></label>
      {doctors.error && <p role="alert" className="text-sm text-red-700">Could not load available doctors: {doctors.error}</p>}
      {!doctors.loading && !doctors.error && doctors.data?.length === 0 && <p role="status" className="text-sm text-muted">No doctors are available for appointments right now.</p>}
      <DateField label="Date and time" id="appointmentDateTime" value={form.appointmentDateTime} onChange={(event) => setForm({ ...form, appointmentDateTime: event.target.value })} min={new Date(Date.now() - new Date().getTimezoneOffset() * 60000).toISOString().slice(0, 10)} includeTime required />
      <Field label="Specialty" id="specialty" value={form.specialty} onChange={(event) => setForm({ ...form, specialty: event.target.value })} />
      <Field label="Reason for visit" id="reason" value={form.reason} onChange={(event) => setForm({ ...form, reason: event.target.value })} />
      {message && <p role="status" className="text-sm text-blue">{message}</p>}<Button type="submit" disabled={pending || doctors.loading || !!doctors.error || !doctors.data?.length}>{pending ? 'Booking…' : 'Book appointment'}</Button>
    </form></Card><div><h2 className="mb-5 text-xl font-bold">Your appointments</h2><PanelState loading={loading} error={error} empty={data?.length === 0}><div className="space-y-4">{data?.map((item) => <Card key={item.id} className={String(item.id) === selectedId ? 'notification-target' : ''}><span id={`appointment-${item.id}`} className="sr-only">Appointment details</span><div className="flex justify-between gap-3"><div><h3 className="font-bold">{item.doctorName || item.specialty || 'Appointment'}</h3><p className="mt-1 text-sm text-muted">{new Date(item.appointmentDateTime).toLocaleString()}</p></div><span className="text-xs font-bold text-blue">{item.status}</span></div>{item.reason && <p className="mt-3 text-sm">{item.reason}</p>}</Card>)}</div></PanelState></div></div>
  </div>;
}

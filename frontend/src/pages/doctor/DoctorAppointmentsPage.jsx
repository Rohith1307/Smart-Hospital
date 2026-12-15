import { useState } from 'react';
import { Button, Card, PanelState } from '../../components/UI';
import useApiData from '../../hooks/useApiData';
import api from '../../services/api';

export default function DoctorAppointmentsPage() {
  const { data, loading, error, reload } = useApiData('/api/doctors/me/appointments');
  const [actionError, setActionError] = useState('');
  async function changeStatus(id, status) { try { setActionError(''); await api.put(`/api/doctors/appointments/${id}/status`, null, { params: { status } }); reload(); } catch (requestError) { setActionError(requestError.message); } }
  return <div><p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Schedule</p><h1 className="text-3xl font-bold">Appointments</h1><p className="mt-2 text-muted">Your scheduled patient visits.</p>{actionError && <p role="alert" className="mt-5 text-red-700">{actionError}</p>}<div className="mt-8"><PanelState loading={loading} error={error} empty={data?.length === 0}><div className="space-y-4">{data?.map((item) => <Card key={item.id}><div className="flex flex-wrap justify-between gap-3"><div><h2 className="font-bold">{item.patientName}</h2><p className="mt-1 text-sm text-muted">{new Date(item.appointmentDateTime).toLocaleString()}</p></div><span className="text-sm font-semibold text-blue">{item.status}</span></div><p className="mt-3 text-sm">{item.reason || 'No reason provided'}</p>{['SCHEDULED', 'CONFIRMED'].includes(item.status) && <div className="mt-5 flex flex-wrap gap-2">{item.status === 'SCHEDULED' && <Button variant="secondary" onClick={() => changeStatus(item.id, 'CONFIRMED')}>Confirm</Button>}<Button onClick={() => changeStatus(item.id, 'IN_PROGRESS')}>Start visit</Button></div>}{item.status === 'IN_PROGRESS' && <Button className="mt-5" onClick={() => changeStatus(item.id, 'COMPLETED')}>Complete visit</Button>}</Card>)}</div></PanelState></div></div>;
}

import { Button, Card, PanelState } from '../../components/UI';
import useApiData from '../../hooks/useApiData';

export default function NurseAppointmentsPage() {
  const { data, loading, error, reload } = useApiData('/api/nurses/me/appointments');
  return <div><div className="flex flex-wrap items-center justify-between gap-4"><div><p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Care schedule</p><h1 className="text-3xl font-bold">Appointments</h1><p className="mt-2 text-muted">Upcoming visits for patients currently assigned to you.</p></div><Button variant="secondary" onClick={reload}>Refresh</Button></div>
    <div className="mt-8"><PanelState loading={loading} error={error} empty={data?.length === 0}><div className="space-y-4">{data?.map((item) => <Card key={item.id}><div className="flex flex-wrap items-start justify-between gap-3"><div><h2 className="text-xl font-bold">{item.patientName}</h2><p className="mt-2 text-sm text-muted">{new Date(item.appointmentDateTime).toLocaleString()} · {item.specialty || 'General care'}</p><p className="mt-2 text-sm text-muted">{item.doctorName ? `With ${item.doctorName}` : 'Doctor to be assigned'}{item.reason ? ` · ${item.reason}` : ''}</p></div><span className="rounded-full bg-light-blue px-3 py-1 text-xs font-bold text-blue">{item.status}</span></div></Card>)}</div></PanelState></div>
  </div>;
}

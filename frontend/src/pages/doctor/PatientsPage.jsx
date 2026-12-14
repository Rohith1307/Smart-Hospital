import { Link } from 'react-router-dom';
import { Card, PanelState } from '../../components/UI';
import useApiData from '../../hooks/useApiData';

export default function PatientsPage() {
  const appointments = useApiData('/api/doctors/me/appointments');
  const queue = useApiData('/api/doctors/queue');
  const patients = [...(appointments.data || []), ...(queue.data || [])].reduce((items, item) => {
    if (item.patientId && !items.some((patient) => patient.patientId === item.patientId)) items.push(item);
    return items;
  }, []);
  return <div><p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Care team</p><h1 className="text-3xl font-bold">My patients</h1><p className="mt-2 text-muted">Patients in your appointments or the current queue.</p><div className="mt-8"><PanelState loading={appointments.loading || queue.loading} error={appointments.error || queue.error} empty={patients.length === 0}><div className="grid gap-4 sm:grid-cols-2">{patients.map((item) => <Card key={item.patientId}><h2 className="text-lg font-bold">{item.patientName}</h2><p className="mt-1 text-sm text-muted">Patient ID: {item.patientId}</p><Link className="mt-4 inline-block text-sm font-semibold text-blue hover:underline" to={`/doctor/patients/${item.patientId}`}>View patient record →</Link></Card>)}</div></PanelState></div></div>;
}

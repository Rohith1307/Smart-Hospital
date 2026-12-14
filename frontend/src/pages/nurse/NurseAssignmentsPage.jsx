import { Link } from 'react-router-dom';
import { Button, Card, PanelState } from '../../components/UI';
import useApiData from '../../hooks/useApiData';

export default function NurseAssignmentsPage() {
  const { data, loading, error, reload } = useApiData('/api/nurses/me/assignments');
  return <div><div className="flex flex-wrap items-center justify-between gap-4"><div><p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">My care list</p><h1 className="text-3xl font-bold">Assigned patients</h1><p className="mt-2 text-muted">Patients you have claimed from active intake.</p></div><Button variant="secondary" onClick={reload}>Refresh</Button></div>
    <div className="mt-8"><PanelState loading={loading} error={error} empty={data?.length === 0}><div className="grid gap-4 lg:grid-cols-2">{data?.map((item) => <Card key={item.id}><div className="flex items-start justify-between gap-3"><div><p className="text-xs font-bold uppercase tracking-wider text-muted">Queue #{item.position} · {item.status}</p><h2 className="mt-2 text-xl font-bold">{item.patientName}</h2></div><span className="rounded-full bg-light-blue px-3 py-1 text-xs font-bold text-blue">{item.urgencyLevel}</span></div><p className="mt-3 text-sm text-muted">{item.primarySymptom} · {item.recommendedSpecialty}</p><div className="mt-5 flex flex-wrap gap-4 border-t border-slate-100 pt-5 text-sm font-semibold text-blue"><Link to={`/nurse/records?patientId=${item.patientId}`}>View record</Link><Link to={`/nurse/vitals?patientId=${item.patientId}`}>Record vitals</Link></div></Card>)}</div></PanelState></div>
    {!loading && !error && data?.length === 0 && <Link className="mt-5 inline-block font-semibold text-blue hover:underline" to="/nurse/intake">Open patient intake</Link>}
  </div>;
}

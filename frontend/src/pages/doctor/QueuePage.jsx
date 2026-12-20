import { useEffect, useRef, useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { Activity } from 'lucide-react';
import { Bar, BarChart, CartesianGrid, Cell, ResponsiveContainer, Tooltip, XAxis, YAxis } from 'recharts';
import { Button, Card, PanelState } from '../../components/UI';
import useQueue from '../../hooks/useQueue';
import api from '../../services/api';
import { formatQueueElapsed } from '../../utils/queueTime';
import EmergencyQueuePanel from '../../components/EmergencyQueuePanel';

const urgencyClass = { CRITICAL: 'bg-red-100 text-red-800', HIGH: 'bg-orange-100 text-orange-800', MODERATE: 'bg-amber-100 text-amber-800', LOW: 'bg-green-100 text-green-800' };
const priorityLevels = ['CRITICAL', 'HIGH', 'MODERATE', 'LOW'];
const priorityColors = { CRITICAL: '#f87171', HIGH: '#fb923c', MODERATE: '#fbbf24', LOW: '#2dd4bf' };

function PriorityTooltip({ active, payload, label }) {
  if (!active || !payload?.length) return null;
  const count = payload[0].value;
  return <div className="queue-priority-tooltip rounded-xl border px-4 py-3 shadow-xl"><p className="text-xs font-bold uppercase tracking-wider text-teal">{label} priority</p><p className="mt-1 text-lg font-bold">{count} {count === 1 ? 'patient' : 'patients'}</p></div>;
}

export default function QueuePage() {
  const { data, loading, error, reload, elapsedOffsetMinutes } = useQueue();
  const navigate = useNavigate();
  const location = useLocation();
  const focusedQueueRef = useRef(null);
  const [actionError, setActionError] = useState('');
  useEffect(() => {
    const queueId = location.state?.focusQueueId;
    if (!queueId || focusedQueueRef.current === queueId || !data?.some((item) => item.id === queueId)) return;
    const card = document.getElementById(`queue-entry-${queueId}`);
    card?.scrollIntoView({ block: 'center', behavior: 'smooth' });
    card?.focus({ preventScroll: true });
    focusedQueueRef.current = queueId;
  }, [data, location.state]);
  async function update(item, status) {
    try {
      setActionError('');
      await api.put(`/api/doctors/queue/${item.id}/status`, { status });
      if (status === 'IN_PROGRESS') {
        navigate(`/doctor/consultations?patientId=${item.patientId}&queueId=${item.id}`);
      } else {
        await reload();
      }
    }
    catch (requestError) { setActionError(requestError.message); }
  }
  return <div><div className="flex flex-wrap items-center justify-between gap-3"><div><p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Live care flow</p><h1 className="text-3xl font-bold">Patient queue</h1><p className="mt-2 text-muted">Patients appear in arrival order. Critical cases are highlighted for prompt review.</p></div><Button variant="secondary" onClick={reload}><Activity size={18} /> Refresh</Button></div>
    {!(import.meta.env.VITE_WS_URL || import.meta.env.VITE_API_BASE_URL) && <p role="status" className="mt-5 rounded-field bg-amber-50 p-4 text-sm text-amber-900">Live updates are unavailable. Refresh to load the latest queue.</p>}
    {actionError && <p role="alert" className="mt-5 text-red-700">{actionError}</p>}
    <div className="mt-8"><PanelState loading={loading} error={error} empty={data?.length === 0}><><Card className="mb-6"><h2 className="mb-5 text-lg font-bold">Current priority mix</h2><div className="h-52" role="img" aria-label="Bar chart showing patients by urgency level"><ResponsiveContainer width="100%" height="100%"><BarChart data={priorityLevels.map((level) => ({ level, count: data?.filter((item) => item.urgencyLevel === level).length || 0 }))}><CartesianGrid vertical={false} stroke="#e2e8f0" /><XAxis dataKey="level" tick={{ fontSize: 11 }} /><YAxis allowDecimals={false} tick={{ fontSize: 11 }} /><Tooltip cursor={{ fill: '#00b5d822' }} content={<PriorityTooltip />} /><Bar dataKey="count" radius={[8, 8, 0, 0]}>{priorityLevels.map((level) => <Cell key={level} fill={priorityColors[level]} />)}</Bar></BarChart></ResponsiveContainer></div></Card><div className="grid items-start gap-5 lg:grid-cols-[minmax(0,1fr)_minmax(17rem,22rem)]"><div className="space-y-4">{data?.map((item) => <Card key={item.id} id={`queue-entry-${item.id}`} tabIndex={-1} className="scroll-mt-28"><div className="flex flex-wrap items-start justify-between gap-4"><div><p className="mb-2 text-xs font-bold uppercase tracking-wider text-muted">#{item.position} · In care flow for {formatQueueElapsed((item.waitingMinutes ?? 0) + elapsedOffsetMinutes)}</p><h2 className="text-xl font-bold">{item.patientName}</h2><p className="mt-1 text-sm text-muted">{item.primarySymptom} · {item.recommendedSpecialty}</p></div><span className={`rounded-full px-4 py-2 text-xs font-bold ${urgencyClass[item.urgencyLevel] || 'bg-slate-100'}`}>{item.urgencyLevel}</span></div><div className="mt-5 flex flex-wrap items-center gap-2 border-t border-slate-100 pt-5"><span className="mr-auto text-sm text-muted">Status: {item.status} · Support score: {item.riskScore}</span>{item.status === 'WAITING' && <Button onClick={() => update(item, 'CALLED')}>Call patient</Button>}{item.status === 'CALLED' && <Button onClick={() => update(item, 'IN_PROGRESS')}>Start consultation</Button>}{item.status === 'IN_PROGRESS' && <Button onClick={() => update(item, 'COMPLETED')}>Complete</Button>}</div></Card>)}</div><EmergencyQueuePanel entries={data || []} /></div></></PanelState></div>
    <p className="mt-8 text-xs text-muted">Scores support prioritization and require clinical review.</p>
  </div>;
}

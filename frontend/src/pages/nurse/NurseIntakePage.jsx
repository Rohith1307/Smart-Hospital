import { useState } from 'react';
import { Link } from 'react-router-dom';
import { Activity } from 'lucide-react';
import { Button, Card, PanelState } from '../../components/UI';
import { useAuth } from '../../context/AuthContext';
import useQueue from '../../hooks/useQueue';
import api from '../../services/api';

const urgencyClass = { CRITICAL: 'bg-red-100 text-red-800', HIGH: 'bg-orange-100 text-orange-800', MODERATE: 'bg-amber-100 text-amber-800', LOW: 'bg-green-100 text-green-800' };

export default function NurseIntakePage() {
  const { user } = useAuth();
  const { data, loading, error, reload } = useQueue();
  const [busyId, setBusyId] = useState(null);
  const [actionError, setActionError] = useState('');
  async function update(item) {
    setBusyId(item.id); setActionError('');
    try {
      await api.put(`/api/nurses/queue/${item.id}/${item.assignedNurseId === user.id ? 'release' : 'claim'}`);
      await reload();
    } catch (requestError) { setActionError(requestError.message); await reload(); }
    finally { setBusyId(null); }
  }
  return <div>
    <div className="flex flex-wrap items-center justify-between gap-4"><div><p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Care flow</p><h1 className="text-3xl font-bold">Patient intake</h1><p className="mt-2 text-muted">Claim a patient to coordinate their care. Assignments are shared with the nursing team.</p></div><Button variant="secondary" onClick={reload}><Activity size={18} /> Refresh</Button></div>
    {!(import.meta.env.VITE_WS_URL || import.meta.env.VITE_API_BASE_URL) && <p role="status" className="mt-5 rounded-field bg-amber-50 p-4 text-sm text-amber-900">Live updates are unavailable. Refresh to see the latest assignments.</p>}
    {actionError && <p role="alert" className="mt-5 rounded-field bg-red-50 p-4 text-red-700">{actionError}</p>}
    <div className="mt-8"><PanelState loading={loading} error={error} empty={data?.length === 0}><div className="space-y-4">{data?.map((item) => <Card key={item.id}>
      <div className="flex flex-wrap items-start justify-between gap-4"><div><p className="mb-2 text-xs font-bold uppercase tracking-wider text-muted">Queue #{item.position} · {item.waitingMinutes ?? 0} min wait</p><h2 className="text-xl font-bold">{item.patientName}</h2><p className="mt-1 text-sm text-muted">{item.primarySymptom} · {item.recommendedSpecialty}</p></div><span className={`rounded-full px-4 py-2 text-xs font-bold ${urgencyClass[item.urgencyLevel] || 'bg-slate-100'}`}>{item.urgencyLevel}</span></div>
      <div className="mt-5 flex flex-wrap items-center gap-3 border-t border-slate-100 pt-5"><p className="mr-auto text-sm text-muted">{item.status} · {item.assignedNurseName ? `Assigned to ${item.assignedNurseName}` : 'Unassigned'}</p>{item.assignedNurseId === user?.id && <Link className="text-sm font-semibold text-blue hover:underline" to={`/nurse/records?patientId=${item.patientId}`}>View record</Link>}{!item.assignedNurseId && <Button disabled={busyId === item.id} onClick={() => update(item)}>Claim patient</Button>}{item.assignedNurseId === user?.id && <Button variant="secondary" disabled={busyId === item.id} onClick={() => update(item)}>Release</Button>}</div>
    </Card>)}</div></PanelState></div>
  </div>;
}

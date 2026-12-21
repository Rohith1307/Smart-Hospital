import { useEffect, useState } from 'react';
import { Link, useLocation } from 'react-router-dom';
import { Activity } from 'lucide-react';
import { Button, Card, PanelState } from '../../components/UI';
import { useAuth } from '../../context/AuthContext';
import useQueue from '../../hooks/useQueue';
import api from '../../services/api';
import { formatQueueElapsed } from '../../utils/queueTime';
import EmergencyQueuePanel from '../../components/EmergencyQueuePanel';

const urgencyClass = { CRITICAL: 'bg-red-100 text-red-800', HIGH: 'bg-orange-100 text-orange-800', MODERATE: 'bg-amber-100 text-amber-800', LOW: 'bg-green-100 text-green-800' };

export default function NurseIntakePage() {
  const location = useLocation();
  const { user } = useAuth();
  const { data, loading, error, reload, elapsedOffsetMinutes } = useQueue();
  useEffect(() => {
    if (loading || !data?.length) return;
    const itemId = new URLSearchParams(location.search).get('item');
    if (!itemId || !/^\d+$/.test(itemId)) return;
    document.getElementById(`queue-entry-${itemId}`)?.scrollIntoView({ behavior: 'smooth', block: 'center' });
  }, [data, loading, location.search]);
  const [busyId, setBusyId] = useState(null);
  const [actionError, setActionError] = useState('');
  const [actionNotice, setActionNotice] = useState('');
  async function update(item, action) {
    setBusyId(item.id); setActionError(''); setActionNotice('');
    try {
      await api.put(`/api/nurses/queue/${item.id}/${action}`);
      await reload();
      setActionNotice(action === 'complete-nursing'
        ? `Nursing care for ${item.patientName} is marked done. The doctor’s care status is unchanged.`
        : action === 'release'
          ? `${item.patientName} was released for another nurse to claim.`
          : `${item.patientName} is now assigned to you.`);
    } catch (requestError) { setActionError(requestError.message); await reload(); }
    finally { setBusyId(null); }
  }
  return <div>
    <div className="flex flex-wrap items-center justify-between gap-4"><div><p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Care flow</p><h1 className="text-3xl font-bold">Patient intake</h1><p className="mt-2 text-muted">Patients appear in arrival order. Claim a patient to coordinate their care, release for a handoff, or mark nursing care done when finished.</p></div><Button variant="secondary" onClick={reload}><Activity size={18} /> Refresh</Button></div>
    {!(import.meta.env.VITE_WS_URL || import.meta.env.VITE_API_BASE_URL) && <p role="status" className="mt-5 rounded-field bg-amber-50 p-4 text-sm text-amber-900">Live updates are unavailable. Refresh to see the latest assignments.</p>}
    {actionError && <p role="alert" className="mt-5 rounded-field bg-red-50 p-4 text-red-700">{actionError}</p>}
    {actionNotice && <p role="status" className="mt-5 rounded-field border border-teal/40 bg-teal/10 p-4 text-sm">{actionNotice}</p>}
    <div className="mt-8"><PanelState loading={loading} error={error} empty={data?.length === 0}><div className="grid items-start gap-5 lg:grid-cols-[minmax(0,1fr)_minmax(17rem,22rem)]"><div className="space-y-4">{data?.map((item) => <Card key={item.id} id={`queue-entry-${item.id}`} tabIndex={-1} className="scroll-mt-28">
      <div className="flex flex-wrap items-start justify-between gap-4"><div><p className="mb-2 text-xs font-bold uppercase tracking-wider text-muted">Queue #{item.position} · In care flow for {formatQueueElapsed((item.waitingMinutes ?? 0) + elapsedOffsetMinutes)}</p><h2 className="text-xl font-bold">{item.patientName}</h2><p className="mt-1 text-sm text-muted">{item.primarySymptom} · {item.recommendedSpecialty}</p></div><span className={`rounded-full px-4 py-2 text-xs font-bold ${urgencyClass[item.urgencyLevel] || 'bg-slate-100'}`}>{item.urgencyLevel}</span></div>
      <div className="mt-5 flex flex-wrap items-center gap-3 border-t border-slate-100 pt-5"><p className="mr-auto text-sm text-muted">{item.status} · {item.nursingCompletedAt ? `Nursing care done by ${item.assignedNurseName}` : item.assignedNurseName ? `Assigned to ${item.assignedNurseName}` : 'Unassigned'}</p>{item.nursingCompletedAt ? <span className="rounded-full border border-teal/50 bg-teal/10 px-4 py-2 text-sm font-semibold text-teal">Nursing care done</span> : <>{item.assignedNurseId === user?.id && <Link className="text-sm font-semibold text-blue hover:underline" to={`/nurse/records?patientId=${item.patientId}`}>View record</Link>}{!item.assignedNurseId && <Button disabled={busyId === item.id} onClick={() => update(item, 'claim')}>Claim patient</Button>}{item.assignedNurseId === user?.id && <><Button variant="secondary" disabled={busyId === item.id} onClick={() => update(item, 'release')}>Release for handoff</Button><Button disabled={busyId === item.id} onClick={() => update(item, 'complete-nursing')}>Finish nursing care</Button></>}</>}</div>
    </Card>)}</div><EmergencyQueuePanel entries={data || []} /></div></PanelState></div>
  </div>;
}

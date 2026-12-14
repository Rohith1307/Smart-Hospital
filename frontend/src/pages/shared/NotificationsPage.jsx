import { useState } from 'react';
import { Bell } from 'lucide-react';
import { Button, Card, PanelState } from '../../components/UI';
import useApiData from '../../hooks/useApiData';
import api from '../../services/api';

export default function NotificationsPage({ role }) {
  const base = `/api/${role === 'patient' ? 'patients' : `${role}s`}/me/notifications`;
  const { data, loading, error, reload } = useApiData(base);
  const [actionError, setActionError] = useState('');
  async function markRead(id) { try { setActionError(''); await api.put(`${base}/${id}/read`); reload(); } catch (requestError) { setActionError(requestError.message); } }
  return <div><p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Updates</p><h1 className="text-3xl font-bold">Notifications</h1><p className="mt-2 text-muted">Messages from your care workspace.</p>
    {actionError && <p role="alert" className="mt-5 text-red-700">{actionError}</p>}
    <div className="mt-8"><PanelState loading={loading} error={error} empty={data?.length === 0}><div className="space-y-4">{data?.map((item) => <Card key={item.id} className="flex items-start gap-4"><span className="rounded-2xl bg-light-blue p-3 text-blue"><Bell size={20} /></span><div className="min-w-0 flex-1"><div className="flex flex-wrap items-center justify-between gap-2"><h2 className="font-bold">{item.title}</h2><time className="text-xs text-muted">{item.createdAt && new Date(item.createdAt).toLocaleString()}</time></div><p className="mt-2 text-sm leading-6 text-muted">{item.message}</p>{!item.isRead && <Button variant="ghost" className="mt-2 px-0" onClick={() => markRead(item.id)}>Mark as read</Button>}</div></Card>)}</div></PanelState></div>
  </div>;
}

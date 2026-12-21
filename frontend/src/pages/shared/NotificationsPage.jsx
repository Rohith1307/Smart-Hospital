import { useEffect, useState } from 'react';
import { Bell, CheckCheck, ListChecks, Trash2 } from 'lucide-react';
import { Link, useLocation } from 'react-router-dom';
import { Card, PanelState } from '../../components/UI';
import { useNotifications } from '../../context/NotificationContext';

const legacyDateTime = /\b(\d{4})-(\d{2})-(\d{2})T(\d{2}):(\d{2})(?::(\d{2}))?\b/g;

function formatNotificationMessage(message) {
  return message?.replace(legacyDateTime, (match, year, month, day, hour, minute, second) => {
    const date = new Date(Number(year), Number(month) - 1, Number(day), Number(hour), Number(minute), Number(second || 0));
    if (Number.isNaN(date.getTime())) return match;
    return formatNotificationTimestamp(date);
  });
}

function formatNotificationTimestamp(value) {
  if (!value) return '';
  const date = value instanceof Date ? value : new Date(value);
  if (Number.isNaN(date.getTime())) return value;
  const day = new Intl.DateTimeFormat(undefined, { dateStyle: 'medium' }).format(date);
  const time = new Intl.DateTimeFormat(undefined, { timeStyle: 'short' }).format(date);
  return `${day} at ${time}`;
}

function notificationDestination(role, item) {
  const resource = item.resourceType || ({
    'New Prescription': 'prescription',
    'Consultation Note Shared': 'consultation',
    'Assessment Reviewed': 'triage',
    'Triage Assessment Complete': 'triage',
    'Care Status Updated': 'triage',
    'New Appointment': 'appointment',
    'Appointment Scheduled': 'appointment',
    'Appointment Updated': 'appointment',
  })[item.title];
  const pages = {
    patient: { prescription: 'prescriptions', consultation: 'records', triage: 'records', appointment: 'appointments' },
    doctor: { appointment: 'appointments', triage: 'queue' },
    nurse: { appointment: 'appointments', queue: 'intake' },
  };
  const page = pages[role]?.[resource];
  if (!page) return null;
  const params = new URLSearchParams();
  if (item.resourceId) params.set('item', item.resourceId);
  else if (resource === 'prescription' && item.createdAt) params.set('at', item.createdAt);
  if (resource === 'consultation' || resource === 'triage') params.set('section', resource);
  return `/${role}/${page}${params.size ? `?${params}` : ''}`;
}

export default function NotificationsPage() {
  const role = useLocation().pathname.split('/')[1];
  const { data, loading, error, markRead, markAllRead, deleteOne, deleteSelected, clearAll } = useNotifications();
  const [actionError, setActionError] = useState('');
  const [selecting, setSelecting] = useState(false);
  const [selected, setSelected] = useState(() => new Set());
  const [confirmClear, setConfirmClear] = useState(false);
  const [busy, setBusy] = useState('');
  useEffect(() => {
    if (!data) return;
    const visible = new Set(data.map((item) => item.id));
    setSelected((current) => new Set([...current].filter((id) => visible.has(id))));
  }, [data]);
  const count = data?.length || 0;
  const unreadCount = data?.filter((item) => !item.isRead).length || 0;
  const selectedCount = selected.size;
  const allSelected = count > 0 && data.every((item) => selected.has(item.id));

  async function act(key, action) {
    setBusy(key); setActionError('');
    try { await action(); }
    catch (requestError) { setActionError(requestError.message); }
    finally { setBusy(''); }
  }
  function toggleSelected(id) {
    setSelected((current) => {
      const next = new Set(current);
      if (next.has(id)) next.delete(id); else next.add(id);
      return next;
    });
  }
  function stopSelecting() { setSelecting(false); setSelected(new Set()); }
  function toggleAll() { setSelected(allSelected ? new Set() : new Set(data.map((item) => item.id))); }
  async function removeOne(id) {
    await act(`one-${id}`, async () => {
      await deleteOne(id);
      setSelected((current) => { const next = new Set(current); next.delete(id); return next; });
    });
  }
  async function removeSelected() {
    if (!selectedCount) return;
    await act('selected', async () => { await deleteSelected([...selected]); stopSelecting(); });
  }
  async function removeAll() {
    await act('all', async () => { await clearAll(); setConfirmClear(false); stopSelecting(); });
  }

  return <div>
    <div className="flex flex-wrap items-start justify-between gap-5">
      <div><p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Updates</p><h1 className="text-3xl font-bold">Notifications</h1><p className="mt-2 text-muted">Messages from your care workspace.</p></div>
      {count > 0 && <div className="flex flex-wrap gap-2">
        {unreadCount > 0 && <button type="button" className="notification-toolbar-button" onClick={() => act('read-all', markAllRead)} disabled={!!busy}><CheckCheck size={18} /> {busy === 'read-all' ? 'Marking…' : `Mark all as read (${unreadCount})`}</button>}
        <button type="button" className="notification-toolbar-button" onClick={() => { setConfirmClear(false); selecting ? stopSelecting() : setSelecting(true); }} disabled={!!busy}><ListChecks size={18} /> {selecting ? 'Cancel selection' : 'Select'}</button>
        <button type="button" className="notification-toolbar-button notification-toolbar-danger" onClick={() => { stopSelecting(); setConfirmClear(true); }} disabled={!!busy}><Trash2 size={17} /> Clear all</button>
      </div>}
    </div>
    {actionError && <p role="alert" className="mt-5 rounded-xl border border-red-400/40 bg-red-900/20 px-4 py-3 text-sm text-red-200">{actionError}</p>}
    {confirmClear && <div className="notification-confirm mt-6 flex flex-wrap items-center justify-between gap-4 rounded-card border p-5" role="group" aria-label="Confirm clearing notifications"><div><p className="font-bold">Clear all {count} notifications?</p><p className="mt-1 text-sm text-muted">This cannot be undone.</p></div><div className="flex gap-2"><button type="button" className="notification-toolbar-button" onClick={() => setConfirmClear(false)} disabled={!!busy}>Cancel</button><button type="button" className="notification-toolbar-button notification-toolbar-danger" onClick={removeAll} disabled={!!busy}>{busy === 'all' ? 'Clearing…' : 'Clear all'}</button></div></div>}
    {selecting && count > 0 && <div className="notification-selection-bar mt-6 flex flex-wrap items-center justify-between gap-4 rounded-card border p-4"><p className="text-sm font-semibold">{selectedCount} selected</p><div className="flex flex-wrap gap-2"><button type="button" className="notification-toolbar-button" onClick={toggleAll} disabled={!!busy}><CheckCheck size={17} /> {allSelected ? 'Deselect all' : 'Select all'}</button><button type="button" className="notification-toolbar-button notification-toolbar-danger" onClick={removeSelected} disabled={!selectedCount || !!busy}><Trash2 size={17} /> {busy === 'selected' ? 'Deleting…' : `Delete selected (${selectedCount})`}</button></div></div>}
    <div className="mt-8"><PanelState loading={loading} error={error} empty={count === 0}>
      <div className="space-y-4">{data?.map((item) => <Card key={item.id} className={`notification-card flex items-start gap-4 ${selected.has(item.id) ? 'notification-card-selected' : ''}`}>
        {selecting && <label className="notification-checkbox mt-3"><input type="checkbox" checked={selected.has(item.id)} onChange={() => toggleSelected(item.id)} aria-label={`Select notification: ${item.title}`} /></label>}
        <span className="rounded-2xl bg-light-blue p-3 text-blue"><Bell size={20} /></span>
        <div className="min-w-0 flex-1"><div className="flex items-start justify-between gap-2"><div className="min-w-0 flex-1">{!selecting && notificationDestination(role, item) ? <Link to={notificationDestination(role, item)} className="notification-open block rounded-lg focus-visible:outline focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-teal" onClick={() => { if (!item.isRead) markRead(item.id).catch(() => {}); }} aria-label={`Open ${item.title}`}><h2 className="font-bold">{item.title}</h2><time dateTime={item.createdAt} className="mt-1 block text-xs text-muted">{formatNotificationTimestamp(item.createdAt)}</time><p className="mt-2 text-sm leading-6 text-muted">{formatNotificationMessage(item.message)}</p><span className="mt-2 block text-xs font-semibold text-teal">Open details →</span></Link> : <><h2 className="font-bold">{item.title}</h2><time dateTime={item.createdAt} className="mt-1 block text-xs text-muted">{formatNotificationTimestamp(item.createdAt)}</time><p className="mt-2 text-sm leading-6 text-muted">{formatNotificationMessage(item.message)}</p></>}</div>{!selecting && <button type="button" className="notification-delete-button" onClick={() => removeOne(item.id)} disabled={!!busy} aria-label={`Delete notification: ${item.title}`} title="Delete notification"><Trash2 size={18} /></button>}</div>
          {!item.isRead && <button type="button" className="mt-3 text-sm font-semibold text-blue hover:underline" onClick={() => act(`read-${item.id}`, () => markRead(item.id))} disabled={!!busy}>Mark as read</button>}
        </div>
      </Card>)}</div>
    </PanelState></div>
  </div>;
}

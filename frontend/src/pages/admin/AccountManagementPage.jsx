import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Button, Card, PanelState } from '../../components/UI';
import AccountDeletionForm from '../../components/AccountDeletionForm';
import { useAuth } from '../../context/AuthContext';
import useApiData from '../../hooks/useApiData';
import api from '../../services/api';

export default function AccountManagementPage() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [input, setInput] = useState('');
  const [query, setQuery] = useState('');
  const [page, setPage] = useState(0);
  const [action, setAction] = useState(null);
  const [restrictionReason, setRestrictionReason] = useState('');
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const { data, loading, error: loadError, reload } = useApiData(`/api/admin/accounts?query=${encodeURIComponent(query)}&page=${page}`);

  function chooseAction(id, type) {
    setError(''); setRestrictionReason('');
    setAction(action?.id === id && action?.type === type ? null : { id, type });
  }

  async function changeRestriction(account, restricted) {
    setBusy(true); setError('');
    try {
      await api.put(`/api/admin/accounts/${account.id}/restriction`, { restricted, reason: restricted ? restrictionReason.trim() : null });
      setAction(null); setRestrictionReason(''); await reload({ silent: true });
    } catch (requestError) { setError(requestError.message); }
    finally { setBusy(false); }
  }

  async function deleteAccount(id, payload) {
    await api.delete(`/api/admin/accounts/${id}`, { data: payload });
    setAction(null); await reload({ silent: true });
  }

  return <main className="dashboard-shell min-h-screen bg-canvas px-5 py-8 md:px-10"><div className="mx-auto max-w-5xl">
    <header className="flex flex-wrap items-start justify-between gap-4"><div><p className="text-xs font-bold uppercase tracking-[.2em] text-blue">Administration</p><h1 className="mt-2 text-3xl font-bold">Manage accounts</h1><p className="mt-2 text-muted">Review patient and care team access.</p></div><Button variant="secondary" onClick={() => { logout(); navigate('/login'); }}>Sign out</Button></header>
    <nav className="mt-6 flex flex-wrap gap-4 text-sm font-semibold" aria-label="Admin pages"><Link to="/admin/staff" className="text-blue hover:underline">Staff requests</Link><span aria-current="page">Manage accounts</span></nav>
    <p className="mt-4 text-xs text-muted">Signed in as {user?.fullName}</p>
    <form onSubmit={(event) => { event.preventDefault(); setPage(0); setQuery(input.trim()); }} className="mt-8 flex flex-wrap gap-3"><label className="min-w-0 flex-1 text-sm font-semibold">Find an account<input type="search" value={input} onChange={(event) => setInput(event.target.value)} placeholder="Name or email" maxLength={100} className="mt-2 block w-full rounded-field border border-slate-300 bg-white px-4 py-3 text-navy" /></label><Button type="submit" className="self-end">Search</Button></form>
    {error && <p role="alert" className="mt-5 rounded-field bg-red-900/20 p-4 text-sm text-red-200">{error}</p>}
    <div className="mt-8"><PanelState loading={loading} error={loadError} empty={data?.content?.length === 0}><div className="space-y-4">{data?.content?.map((account) => <Card key={account.id}>
      <div className="flex flex-wrap items-start justify-between gap-4"><div className="min-w-0"><h2 className="text-lg font-bold">{account.fullName}</h2><p className="mt-1 break-all text-sm text-muted">{account.email}</p><p className="mt-2 text-xs font-semibold uppercase tracking-wider text-teal">{account.role} · {account.status}</p></div>
        {account.status !== 'DELETED' && <div className="flex flex-wrap gap-2">{account.status === 'ACTIVE' && <Button type="button" variant="secondary" onClick={() => chooseAction(account.id, 'restrict')}>Restrict</Button>}{account.status === 'RESTRICTED' && <Button type="button" variant="secondary" disabled={busy} onClick={() => changeRestriction(account, false)}>Restore access</Button>}<button type="button" onClick={() => chooseAction(account.id, 'delete')} className="rounded-full border border-red-400/60 px-5 py-3 text-sm font-semibold text-red-200 hover:bg-red-900/30">Delete</button></div>}
      </div>
      {action?.id === account.id && action.type === 'restrict' && <div className="mt-5 border-t border-white/15 pt-5"><label className="block text-sm font-semibold">Reason for restricting access<textarea value={restrictionReason} onChange={(event) => setRestrictionReason(event.target.value)} minLength={5} maxLength={500} rows={3} className="mt-2 w-full rounded-field border border-slate-300 bg-[#dcebf0] p-3 text-navy" /></label><div className="mt-4 flex flex-wrap gap-3"><Button type="button" disabled={busy || restrictionReason.trim().length < 5} onClick={() => changeRestriction(account, true)}>{busy ? 'Saving…' : 'Restrict account'}</Button><Button type="button" variant="secondary" onClick={() => setAction(null)}>Cancel</Button></div></div>}
      {action?.id === account.id && action.type === 'delete' && <div className="mt-5 border-t border-white/15 pt-5"><h3 className="font-bold">Delete {account.fullName}’s account</h3><p className="mt-2 text-sm text-muted">Their access will end immediately. Clinical records remain available to the care team. Enter your administrator password to confirm.</p><div className="dashboard-form-card rounded-card p-1"><AccountDeletionForm subject={`${account.fullName}’s account`} passwordLabel="Your administrator password" onDelete={(payload) => deleteAccount(account.id, payload)} onCancel={() => setAction(null)} /></div></div>}
    </Card>)}</div></PanelState></div>
    {data && data.totalPages > 1 && <div className="mt-6 flex items-center justify-between gap-4"><Button variant="secondary" disabled={page === 0} onClick={() => setPage((current) => current - 1)}>Previous</Button><span className="text-sm text-muted">Page {page + 1} of {data.totalPages}</span><Button variant="secondary" disabled={page + 1 >= data.totalPages} onClick={() => setPage((current) => current + 1)}>Next</Button></div>}
  </div></main>;
}

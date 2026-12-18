import { useState } from 'react';
import { Link, useNavigate } from 'react-router-dom';
import { Button, Card, PanelState } from '../../components/UI';
import { useAuth } from '../../context/AuthContext';
import useApiData from '../../hooks/useApiData';
import api from '../../services/api';

export default function StaffApprovalsPage() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const { data, loading, error, reload } = useApiData('/api/admin/staff/pending');
  const [actionError, setActionError] = useState('');
  const [busyId, setBusyId] = useState(null);
  async function decide(id, approve) {
    setBusyId(id); setActionError('');
    try { if (approve) await api.put(`/api/admin/staff/${id}/approve`); else await api.delete(`/api/admin/staff/${id}`); await reload(); }
    catch (requestError) { setActionError(requestError.message); }
    finally { setBusyId(null); }
  }
  return <main className="dashboard-shell min-h-screen bg-canvas px-5 py-8 md:px-10">
    <div className="mx-auto max-w-5xl"><header className="flex flex-wrap items-center justify-between gap-4"><div><p className="text-xs font-bold uppercase tracking-[.2em] text-blue">Administration</p><h1 className="mt-2 text-3xl font-bold">Staff account requests</h1><p className="mt-2 text-muted">Review professional credentials before granting clinical access.</p></div><Button variant="secondary" onClick={() => { logout(); navigate('/login'); }}>Sign out</Button></header>
      <p className="mt-5 text-sm text-muted">Signed in as {user?.fullName}</p>
      <nav className="mt-5 flex flex-wrap gap-4 text-sm font-semibold" aria-label="Admin pages"><span aria-current="page">Staff requests</span><Link to="/admin/accounts" className="text-blue hover:underline">Manage accounts</Link></nav>
      {actionError && <p role="alert" className="mt-6 text-red-700">{actionError}</p>}
      <div className="mt-8"><PanelState loading={loading} error={error} empty={data?.length === 0}><div className="space-y-4">{data?.map((item) => <Card key={item.id}><div className="flex flex-wrap justify-between gap-4"><div><h2 className="text-xl font-bold">{item.fullName}</h2><p className="mt-1 text-sm text-muted">{item.email} · {item.role === 'DOCTOR' ? 'Doctor' : 'Nurse'}</p><dl className="mt-4 grid gap-3 text-sm sm:grid-cols-3"><div><dt className="text-muted">Professional ID</dt><dd className="font-semibold">{item.professionalId}</dd></div><div><dt className="text-muted">Department</dt><dd className="font-semibold">{item.department}</dd></div><div><dt className="text-muted">{item.role === 'DOCTOR' ? 'Specialty' : 'Ward'}</dt><dd className="font-semibold">{item.specialtyOrWard}</dd></div></dl></div><div className="flex items-start gap-2"><Button disabled={busyId === item.id} onClick={() => decide(item.id, true)}>Approve</Button><Button variant="secondary" disabled={busyId === item.id} onClick={() => decide(item.id, false)}>Reject</Button></div></div></Card>)}</div></PanelState></div>
    </div>
  </main>;
}

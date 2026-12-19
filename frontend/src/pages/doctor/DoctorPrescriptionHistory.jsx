import { useCallback, useEffect, useState } from 'react';
import { Button, Card, PanelState } from '../../components/UI';
import api from '../../services/api';
import ConfirmDialog from '../../components/ConfirmDialog';
import HistoryRemoval from '../../components/HistoryRemoval';

export default function DoctorPrescriptionHistory({ refreshKey }) {
  const [records, setRecords] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selectedId, setSelectedId] = useState(null);
  const [changingId, setChangingId] = useState(null);
  const [confirmation, setConfirmation] = useState(null);

  const load = useCallback(async () => {
    setLoading(true);
    setError('');
    try { setRecords(await api.get('/api/doctors/me/prescriptions')); }
    catch (requestError) { setError(requestError.message); }
    finally { setLoading(false); }
  }, []);

  useEffect(() => { load(); }, [load, refreshKey]);

  async function changeStatus(record, status) {
    setConfirmation(null);
    setChangingId(record.id);
    setError('');
    try {
      const updated = await api.put(`/api/doctors/prescriptions/${record.id}/status`, null, { params: { status } });
      setRecords((current) => current.map((item) => item.id === updated.id ? updated : item));
    } catch (requestError) { setError(requestError.message); }
    finally { setChangingId(null); }
  }

  return <section className="mt-10" aria-labelledby="prescription-history-title">
    <div className="flex flex-wrap items-center justify-between gap-3">
      <div><h2 id="prescription-history-title" className="text-2xl font-bold">Past prescriptions</h2>
        <p className="mt-1 text-muted">Prescriptions you issued to patients. Open a record to review its details.</p></div>
      <div className="flex flex-wrap gap-2"><Button type="button" variant="secondary" onClick={load}>Refresh</Button>
        <HistoryRemoval path="/api/doctors/me/prescriptions/history" label="prescription" all count={records.length} onDone={load} /></div>
    </div>
    {error && <p role="alert" className="mt-4 text-sm text-red-500">{error}</p>}
    <div className="mt-6"><PanelState loading={loading} empty={!records.length && !error}>
      <div className="space-y-4">{records.map((record) => {
        const open = selectedId === record.id;
        return <Card key={record.id} className="records-section">
          <div className="flex flex-wrap items-start justify-between gap-3">
            <div><h3 className="text-lg font-bold">{record.medicationName}</h3>
              <p className="mt-1 text-sm text-muted">{record.patientName} · {record.prescribedDate}</p></div>
            <span className="rounded-full border border-current px-3 py-1 text-xs font-semibold">{record.status}</span>
          </div>
          <div className="mt-5 flex flex-wrap gap-3">
            <Button type="button" variant="secondary" aria-expanded={open} onClick={() => setSelectedId(open ? null : record.id)}>{open ? 'Hide details' : 'View prescription'}</Button>
            {record.status === 'ACTIVE' && <Button type="button" variant="secondary" disabled={changingId === record.id} onClick={() => setConfirmation({ record, status: 'CANCELLED' })}>Cancel prescription</Button>}
            {record.status === 'CANCELLED' && <Button type="button" disabled={changingId === record.id} onClick={() => setConfirmation({ record, status: 'ACTIVE' })}>Activate prescription</Button>}
            <HistoryRemoval path={`/api/doctors/me/prescriptions/${record.id}/history`} label="prescription"
              onDone={() => { setRecords((current) => current.filter((item) => item.id !== record.id)); setSelectedId(null); }} />
          </div>
          {open && <div className="mt-5 border-t border-current/20 pt-5 text-sm">
            <dl className="grid gap-4 sm:grid-cols-2">{[['Patient', record.patientName], ['Doctor', record.doctorName], ['Dosage', record.dosage], ['Frequency', record.frequency], ['Duration', record.duration], ['Prescribed', record.prescribedDate], ['Expires', record.expiryDate], ['Status', record.status]].filter(([, value]) => value).map(([label, value]) => <div key={label}><dt className="text-muted">{label}</dt><dd className="mt-1 font-semibold">{value}</dd></div>)}</dl>
            {record.instructions && <p className="mt-5"><strong>Instructions:</strong> {record.instructions}</p>}
            {record.notes && <p className="mt-3"><strong>Notes:</strong> {record.notes}</p>}
          </div>}
        </Card>;
      })}</div>
    </PanelState></div>
    {confirmation && <ConfirmDialog title={confirmation.status === 'ACTIVE' ? 'Activate prescription?' : 'Cancel prescription?'}
      confirmLabel={confirmation.status === 'ACTIVE' ? 'Activate prescription' : 'Cancel prescription'}
      onConfirm={() => changeStatus(confirmation.record, confirmation.status)} onCancel={() => setConfirmation(null)}>
      {confirmation.record.medicationName} for {confirmation.record.patientName} will be marked {confirmation.status.toLowerCase()} in the patient’s record.
    </ConfirmDialog>}
  </section>;
}

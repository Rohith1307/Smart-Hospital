import { useEffect, useState } from 'react';
import { Button, Card, PanelState } from '../../components/UI';
import api from '../../services/api';
import HistoryRemoval from '../../components/HistoryRemoval';

export default function DoctorConsultationHistory({ refreshKey }) {
  const [notes, setNotes] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [selectedId, setSelectedId] = useState(null);

  async function load() {
    setLoading(true);
    setError('');
    try { setNotes(await api.get('/api/doctors/me/consultations')); }
    catch (requestError) { setError(requestError.message); }
    finally { setLoading(false); }
  }

  useEffect(() => { load(); }, [refreshKey]);

  return <section className="mt-10" aria-labelledby="consultation-history-title">
    <div className="flex flex-wrap items-center justify-between gap-3">
      <div><h2 id="consultation-history-title" className="text-2xl font-bold">Consultation history</h2>
        <p className="mt-1 text-muted">Notes you recorded for patients, including private clinical notes.</p></div>
      <div className="flex flex-wrap gap-2"><Button type="button" variant="secondary" onClick={load}>Refresh</Button>
        <HistoryRemoval path="/api/doctors/me/consultations/history" label="consultation note" all count={notes.length} onDone={load} /></div>
    </div>
    {error && <p role="alert" className="mt-4 text-sm text-red-500">{error}</p>}
    <div className="mt-6"><PanelState loading={loading} empty={!notes.length && !error}>
      <div className="space-y-4">{notes.map((note) => {
        const open = selectedId === note.id;
        return <Card key={note.id} className="records-section">
          <div className="flex flex-wrap items-start justify-between gap-3">
            <div><h3 className="text-lg font-bold">{note.patientName}</h3>
              <p className="mt-1 text-sm text-muted">{note.createdAt && new Date(note.createdAt).toLocaleString()}</p></div>
            <span className="rounded-full border border-current px-3 py-1 text-xs font-semibold">{note.isPrivate ? 'Private' : 'Shared with patient'}</span>
          </div>
          <p className="mt-4 text-sm">{note.diagnosis || note.assessment || note.subjective}</p>
          <Button type="button" variant="secondary" className="mt-5" aria-expanded={open}
            onClick={() => setSelectedId(open ? null : note.id)}>{open ? 'Hide note' : 'View note'}</Button>
          <div className="mt-3"><HistoryRemoval path={`/api/doctors/me/consultations/${note.id}/history`}
            label="consultation note" onDone={() => { setNotes((current) => current.filter((item) => item.id !== note.id)); setSelectedId(null); }} /></div>
          {open && <dl className="mt-5 grid gap-4 border-t border-current/20 pt-5 text-sm sm:grid-cols-2">
            {[['Patient', note.patientName], ['Appointment ID', note.appointmentId], ['Subjective', note.subjective], ['Objective', note.objective], ['Assessment', note.assessment], ['Plan', note.plan], ['Diagnosis', note.diagnosis], ['Follow-up instructions', note.followUpInstructions]]
              .filter(([, value]) => value).map(([label, value]) => <div key={label}><dt className="text-muted">{label}</dt><dd className="mt-1 whitespace-pre-wrap font-semibold">{value}</dd></div>)}
          </dl>}
        </Card>;
      })}</div>
    </PanelState></div>
  </section>;
}

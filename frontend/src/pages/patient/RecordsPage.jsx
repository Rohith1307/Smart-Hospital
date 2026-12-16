import { Card, PanelState } from '../../components/UI';
import useApiData from '../../hooks/useApiData';

export default function RecordsPage() {
  const notes = useApiData('/api/patients/me/consultations');
  const assessments = useApiData('/api/patients/me/triage');
  return <div>
    <p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Your history</p>
    <h1 className="text-3xl font-bold">Medical records</h1>
    <p className="mt-2 text-muted">Consultation notes shared by your clinician and your assessment history.</p>
    <section className="records-section mt-8" aria-labelledby="consultations-title">
      <h2 id="consultations-title" className="mb-4 text-xl font-bold">Consultation notes</h2>
      <PanelState loading={notes.loading} error={notes.error} empty={notes.data?.length === 0}>
        <div className="space-y-4">{notes.data?.map((note) => <Card className="records-card" key={note.id}>
          <div className="flex flex-wrap justify-between gap-2"><h3 className="font-bold">{note.doctorName}</h3><time className="text-xs text-muted">{note.createdAt && new Date(note.createdAt).toLocaleString()}</time></div>
          {note.diagnosis && <p className="mt-3 text-sm"><strong>Diagnosis:</strong> {note.diagnosis}</p>}
          {note.assessment && <p className="mt-2 text-sm"><strong>Assessment:</strong> {note.assessment}</p>}
          {note.plan && <p className="mt-2 text-sm"><strong>Plan:</strong> {note.plan}</p>}
          {note.followUpInstructions && <p className="mt-2 text-sm"><strong>Follow up:</strong> {note.followUpInstructions}</p>}
        </Card>)}</div>
      </PanelState>
    </section>
    <section className="records-section mt-6" aria-labelledby="assessments-title">
      <h2 id="assessments-title" className="mb-4 text-xl font-bold">Symptom assessments</h2>
      <PanelState loading={assessments.loading} error={assessments.error} empty={assessments.data?.length === 0}>
        <div className="space-y-4">{assessments.data?.map((item) => <Card className="records-card" key={item.id}>
          <div className="flex flex-wrap items-start justify-between gap-3"><div><h3 className="text-lg font-bold">{item.primarySymptom}</h3><time className="mt-1 block text-sm text-muted">{item.createdAt && new Date(item.createdAt).toLocaleString()}</time></div><span className="rounded-full bg-light-blue px-4 py-2 text-xs font-bold text-blue">{item.urgencyLevel}</span></div>
          <p className="mt-3 text-sm">{item.recommendedAction}</p>
          <p className="mt-2 text-xs text-muted">{item.status?.replaceAll('_', ' ')} · Clinician review required</p>
        </Card>)}</div>
      </PanelState>
    </section>
  </div>;
}

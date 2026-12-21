import { useState } from 'react';
import { useParams } from 'react-router-dom';
import { Button, Card, PanelState } from '../../components/UI';
import { PrescriptionReading, VitalReading } from '../../components/PatientRecordReadings';
import useApiData from '../../hooks/useApiData';
import api from '../../services/api';

function AssessmentCard({ item, reload }) {
  const reviewed = item.status !== 'PENDING_REVIEW';
  const [note, setNote] = useState('');
  const [level, setLevel] = useState(item.urgencyLevel || 'MODERATE');
  const [error, setError] = useState('');
  const [pending, setPending] = useState(false);

  async function review(event) {
    event.preventDefault();
    setError(''); setPending(true);
    try {
      await api.put(`/api/doctors/triage/${item.id}/override`, null, {
        params: { clinicianNote: note.trim(), newLevel: level },
      });
      setNote('');
      await reload();
    } catch (requestError) { setError(requestError.message); }
    finally { setPending(false); }
  }

  return <Card>
    <div className="flex flex-wrap items-start justify-between gap-3">
      <div><h3 className="font-bold">{item.primarySymptom}</h3><p className="mt-1 text-xs text-muted">{item.createdAt && new Date(item.createdAt).toLocaleString()}</p></div>
      <span className="rounded-full bg-light-blue px-3 py-2 text-xs font-bold text-blue">{item.urgencyLevel}</span>
    </div>
    <p className="mt-3 text-sm">{item.recommendedAction}</p>
    <p className="mt-2 text-xs text-muted">Support score {item.riskScore} · {reviewed ? item.status === 'OVERRIDDEN' ? 'Urgency changed after review' : 'Reviewed' : 'Awaiting clinical review'}</p>
    {reviewed && <p className="mt-4 rounded-field border border-teal/40 bg-teal/10 p-3 text-sm font-semibold text-teal">Review complete{item.reviewedByName ? ` by ${item.reviewedByName}` : ''}{item.reviewedAt ? ` · ${new Date(item.reviewedAt).toLocaleString()}` : ''}</p>}
    {item.clinicianOverrideNote && <p className="mt-3 rounded-field border border-white/15 bg-white/5 p-3 text-sm"><strong>Clinical rationale:</strong> {item.clinicianOverrideNote}</p>}
    {!reviewed && <form onSubmit={review} className="mt-5 space-y-3 border-t border-slate-100 pt-5">
      <h4 className="font-bold">Record clinical review</h4>
      <label className="block text-sm font-semibold">Urgency level
        <select value={level} onChange={(event) => setLevel(event.target.value)} className="mt-2 w-full rounded-field border border-slate-200 bg-white px-4 py-3 font-normal">
          {['CRITICAL', 'HIGH', 'MODERATE', 'LOW'].map((value) => <option key={value}>{value}</option>)}
        </select>
      </label>
      <label className="block text-sm font-semibold">Clinical rationale
        <textarea value={note} onChange={(event) => setNote(event.target.value)} required minLength={3} className="mt-2 min-h-24 w-full rounded-field border border-slate-200 p-4 font-normal" />
      </label>
      {error && <p role="alert" className="text-sm text-red-700">{error}</p>}
      <Button type="submit" disabled={pending || !note.trim()}>{pending ? 'Saving…' : 'Save review'}</Button>
    </form>}
  </Card>;
}

export default function PatientDetailPage() {
  const { id } = useParams();
  const profile = useApiData(`/api/doctors/patients/${id}`);
  const triage = useApiData(`/api/doctors/patients/${id}/triage`);
  const vitals = useApiData(`/api/nurses/patients/${id}/vitals`);
  const notes = useApiData(`/api/doctors/patients/${id}/consultations`);
  const prescriptions = useApiData(`/api/doctors/patients/${id}/prescriptions`);
  const pendingAssessments = triage.data?.filter((item) => item.status === 'PENDING_REVIEW') || [];
  const reviewedAssessments = triage.data?.filter((item) => item.status !== 'PENDING_REVIEW') || [];

  return <div>
    <p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Patient record</p>
    <h1 className="text-3xl font-bold">{profile.data?.fullName || 'Patient'}</h1>
    <div className="mt-8"><PanelState loading={profile.loading} error={profile.error}><Card><h2 className="mb-4 text-xl font-bold">Profile</h2><dl className="grid gap-4 sm:grid-cols-2">{[['Email', profile.data?.email], ['Date of birth', profile.data?.dateOfBirth], ['Blood type', profile.data?.bloodType], ['Allergies', profile.data?.allergies], ['Medical history', profile.data?.medicalHistory]].map(([key, value]) => <div key={key}><dt className="text-xs uppercase text-muted">{key}</dt><dd className="mt-1">{value || 'Not recorded'}</dd></div>)}</dl></Card></PanelState></div>

    <section className="mt-8" aria-labelledby="triage-title"><h2 id="triage-title" className="mb-4 text-xl font-bold">Assessments</h2><PanelState loading={triage.loading} error={triage.error} empty={triage.data?.length === 0}><div className="space-y-7">{pendingAssessments.length > 0 && <div><h3 className="mb-3 text-sm font-bold uppercase tracking-wider text-muted">Needs review · {pendingAssessments.length}</h3><div className="grid items-start gap-4 lg:grid-cols-2">{pendingAssessments.map((item) => <AssessmentCard key={item.id} item={item} reload={triage.reload} />)}</div></div>}{reviewedAssessments.length > 0 && <div><h3 className="mb-3 text-sm font-bold uppercase tracking-wider text-muted">Reviewed history · {reviewedAssessments.length}</h3><div className="grid items-start gap-4 lg:grid-cols-2">{reviewedAssessments.map((item) => <AssessmentCard key={item.id} item={item} reload={triage.reload} />)}</div></div>}</div></PanelState></section>
    <div className="mt-8 space-y-6">
      <section aria-labelledby="vitals-title"><Card><h2 id="vitals-title" className="text-xl font-bold">Vital signs</h2><PanelState loading={vitals.loading} error={vitals.error}>{vitals.data?.length ? <div className="mt-2">{vitals.data.map((item) => <VitalReading key={item.id} item={item} />)}</div> : <p className="mt-4 text-sm text-muted">No vital signs recorded yet.</p>}</PanelState></Card></section>
      <section aria-labelledby="prescriptions-title"><Card><h2 id="prescriptions-title" className="text-xl font-bold">Prescriptions</h2><PanelState loading={prescriptions.loading} error={prescriptions.error}>{prescriptions.data?.length ? <div className="mt-4 grid gap-4 lg:grid-cols-2">{prescriptions.data.map((item) => <PrescriptionReading key={item.id} item={item} />)}</div> : <p className="mt-4 text-sm text-muted">No prescriptions recorded yet.</p>}</PanelState></Card></section>
      <section aria-labelledby="notes-title"><Card><h2 id="notes-title" className="text-xl font-bold">Consultation notes</h2><PanelState loading={notes.loading} error={notes.error}>{notes.data?.length ? <div className="mt-4 space-y-3">{notes.data.map((note) => <p key={note.id} className="border-b border-slate-100 pb-3 text-sm">{note.diagnosis || note.assessment || note.subjective} · {note.doctorName}</p>)}</div> : <p className="mt-4 text-sm text-muted">No consultation notes recorded yet.</p>}</PanelState></Card></section>
    </div>
  </div>;
}

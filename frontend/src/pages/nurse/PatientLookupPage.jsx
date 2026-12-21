import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Button, Card, Field, PanelState } from '../../components/UI';
import { PrescriptionReading, VitalReading } from '../../components/PatientRecordReadings';
import api from '../../services/api';

function AssessmentReading({ item }) {
  const details = [
    ['Duration', item.symptomDuration],
    ['Patient-rated severity', item.severityScore != null ? `${item.severityScore} of 10` : null],
    ['Suggested specialty', item.recommendedSpecialty],
  ];

  return <article className="rounded-2xl border border-white/15 bg-white/5 p-4">
    <div className="flex flex-wrap items-start justify-between gap-3">
      <div>
        <h3 className="font-bold">{item.primarySymptom}</h3>
        {item.createdAt && <time dateTime={item.createdAt} className="mt-1 block text-xs text-muted">Submitted {new Date(item.createdAt).toLocaleString()}</time>}
      </div>
      <span className="rounded-full border border-teal/40 bg-teal/10 px-3 py-1 text-xs font-bold text-teal">{item.urgencyLevel || 'Priority pending'}</span>
    </div>
    {item.symptomDescription && <p className="mt-3 text-sm">{item.symptomDescription}</p>}
    <dl className="mt-4 grid gap-3 sm:grid-cols-2">
      {details.filter(([, value]) => value).map(([label, value]) => <div key={label}><dt className="text-xs text-muted">{label}</dt><dd className="mt-1 text-sm font-semibold">{value}</dd></div>)}
      <div><dt className="text-xs text-muted">Review status</dt><dd className="mt-1 text-sm font-semibold">{item.status?.replaceAll('_', ' ') || 'Pending review'}</dd></div>
    </dl>
    {item.recommendedAction && <p className="mt-4 border-t border-white/15 pt-3 text-sm"><strong>Recommended next step:</strong> {item.recommendedAction}</p>}
    {item.clinicianOverrideNote && <p className="mt-3 text-sm"><strong>Clinician review:</strong> {item.clinicianOverrideNote}</p>}
  </article>;
}

export default function PatientLookupPage() {
  const [params] = useSearchParams();
  const patientId = params.get('patientId');
  const [id, setId] = useState(patientId || '');
  const [record, setRecord] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);
  const [completedPatients, setCompletedPatients] = useState([]);
  const [historyError, setHistoryError] = useState('');
  const [historyLoading, setHistoryLoading] = useState(true);

  useEffect(() => {
    let active = true;
    api.get('/api/nurses/me/completed-patients')
      .then((patients) => { if (active) setCompletedPatients(patients); })
      .catch((requestError) => { if (active) setHistoryError(requestError.message); })
      .finally(() => { if (active) setHistoryLoading(false); });
    return () => { active = false; };
  }, []);

  async function loadRecord(targetId) {
    setError(''); setLoading(true); setRecord(null);
    try {
      const [profile, vitals, assessments, prescriptions] = await Promise.all([
        api.get(`/api/nurses/patients/${targetId}`),
        api.get(`/api/nurses/patients/${targetId}/vitals`),
        api.get(`/api/doctors/patients/${targetId}/triage`),
        api.get(`/api/doctors/patients/${targetId}/prescriptions`),
      ]);
      setRecord({ profile, vitals, assessments, prescriptions });
    } catch (requestError) { setError(requestError.message); }
    finally { setLoading(false); }
  }
  useEffect(() => { if (patientId && /^\d+$/.test(patientId)) { setId(patientId); loadRecord(patientId); } }, [patientId]);
  function submit(event) { event.preventDefault(); loadRecord(id); }

  return <div>
    <p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Patient care</p>
    <h1 className="text-3xl font-bold">Patient records</h1>
    <p className="mt-2 text-muted">Review records for patients assigned to you, including those whose nursing care you completed.</p>
    <Card className="mt-7">
      <h2 className="text-xl font-bold">Patients I cared for</h2>
      <p className="mt-2 text-sm text-muted">Patients remain here after you finish nursing care.</p>
      {historyLoading && <p className="mt-4 text-sm text-muted">Loading your patients…</p>}
      {historyError && <p className="mt-4 text-sm text-red-500" role="alert">{historyError}</p>}
      {!historyLoading && !historyError && !completedPatients.length && <p className="mt-4 text-sm text-muted">No completed nursing care yet.</p>}
      {completedPatients.length > 0 && <div className="mt-4 grid gap-3 sm:grid-cols-2">
        {completedPatients.map((patient) => <button key={patient.patientId} type="button"
          onClick={() => { setId(String(patient.patientId)); loadRecord(patient.patientId); }}
          className="rounded-2xl border border-cyan-600/25 bg-cyan-500/10 p-4 text-left transition hover:border-cyan-400 hover:bg-cyan-500/20 focus-visible:outline focus-visible:outline-2 focus-visible:outline-cyan-400">
          <span className="block font-semibold">{patient.patientName}</span>
          <span className="mt-1 block text-sm text-muted">Patient ID {patient.patientId} · Last cared for {new Date(patient.lastCaredAt).toLocaleDateString()}</span>
          <span className="mt-3 block text-sm font-semibold text-cyan-500">View record →</span>
        </button>)}
      </div>}
    </Card>
    <form onSubmit={submit} className="mt-8 flex max-w-lg flex-wrap items-end gap-3">
      <Field className="patient-lookup-field min-w-48 flex-1" label="Patient ID" id="lookupId" type="number" min="1" step="1" placeholder="Enter patient ID" value={id} onChange={(event) => setId(event.target.value)} required />
      <Button type="submit">Look up</Button>
    </form>
    <div className="mt-6"><PanelState loading={loading} error={error}>{record && <div className="space-y-5">
      <Card><h2 className="text-xl font-bold">{record.profile.fullName}</h2><p className="mt-3 text-sm text-muted">{record.profile.email}</p><p className="mt-3 text-sm">Allergies: {record.profile.allergies || 'Not recorded'}</p><p className="mt-2 text-sm">Medical history: {record.profile.medicalHistory || 'Not recorded'}</p></Card>
      <Card><h2 className="text-xl font-bold">Assessments</h2>{record.assessments.length ? <div className="mt-4 grid gap-4 lg:grid-cols-2">{record.assessments.map((item) => <AssessmentReading key={item.id} item={item} />)}</div> : <p className="mt-4 text-sm text-muted">No assessments submitted yet.</p>}<p className="mt-4 text-xs text-muted">Assessment results support care decisions and require clinician review.</p></Card>
      <Card><h2 className="text-xl font-bold">Vital signs</h2>{record.vitals.length ? <div className="mt-2">{record.vitals.map((item) => <VitalReading key={item.id} item={item} />)}</div> : <p className="mt-4 text-sm text-muted">No vital signs recorded yet.</p>}</Card>
      <Card><h2 className="text-xl font-bold">Prescriptions</h2>
        {record.prescriptions.length ? <div className="mt-4 grid gap-4 lg:grid-cols-2">{record.prescriptions.map((item) => <PrescriptionReading key={item.id} item={item} />)}</div>
          : <p className="mt-4 text-sm text-muted">No prescriptions recorded yet.</p>}
      </Card>
    </div>}</PanelState></div>
  </div>;
}

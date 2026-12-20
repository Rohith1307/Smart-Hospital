import { useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { Button, Card, Field, PanelState } from '../../components/UI';
import { PrescriptionReading, VitalReading } from '../../components/PatientRecordReadings';
import api from '../../services/api';

export default function PatientLookupPage() {
  const [params] = useSearchParams();
  const patientId = params.get('patientId');
  const [id, setId] = useState(patientId || '');
  const [record, setRecord] = useState(null);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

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
    <p className="mt-2 text-muted">Look up an assigned patient by ID to review their profile, vital signs, assessments, and prescriptions.</p>
    <form onSubmit={submit} className="mt-8 flex max-w-lg flex-wrap items-end gap-3">
      <Field className="patient-lookup-field min-w-48 flex-1" label="Patient ID" id="lookupId" type="number" min="1" step="1" placeholder="Enter patient ID" value={id} onChange={(event) => setId(event.target.value)} required />
      <Button type="submit">Look up</Button>
    </form>
    <div className="mt-6"><PanelState loading={loading} error={error}>{record && <div className="grid items-start gap-5 lg:grid-cols-2">
      <div className="space-y-5">
      <Card><h2 className="text-xl font-bold">{record.profile.fullName}</h2><p className="mt-3 text-sm text-muted">{record.profile.email}</p><p className="mt-3 text-sm">Allergies: {record.profile.allergies || 'Not recorded'}</p><p className="mt-2 text-sm">Medical history: {record.profile.medicalHistory || 'Not recorded'}</p></Card>
      <Card><h2 className="mb-4 text-xl font-bold">Assessments</h2>{record.assessments.length ? record.assessments.map((item) => <p key={item.id} className="border-b border-slate-100 py-2 text-sm">{item.primarySymptom} · {item.urgencyLevel} · {item.status}</p>) : <p className="text-sm text-muted">No assessments submitted yet.</p>}<p className="mt-4 text-xs text-muted">Assessments require clinician review.</p></Card>
      </div>
      <Card><h2 className="text-xl font-bold">Vital signs</h2>{record.vitals.length ? <div className="mt-2">{record.vitals.map((item) => <VitalReading key={item.id} item={item} />)}</div> : <p className="mt-4 text-sm text-muted">No vital signs recorded yet.</p>}</Card>
      <Card className="lg:col-span-2"><h2 className="text-xl font-bold">Prescriptions</h2>
        {record.prescriptions.length ? <div className="mt-4 grid gap-4 lg:grid-cols-2">{record.prescriptions.map((item) => <PrescriptionReading key={item.id} item={item} />)}</div>
          : <p className="mt-4 text-sm text-muted">No prescriptions recorded yet.</p>}
      </Card>
    </div>}</PanelState></div>
  </div>;
}

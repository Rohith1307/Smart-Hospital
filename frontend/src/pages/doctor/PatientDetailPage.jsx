import { useParams } from 'react-router-dom';
import { Card, PanelState } from '../../components/UI';
import useApiData from '../../hooks/useApiData';

export default function PatientDetailPage() {
  const { id } = useParams();
  const profile = useApiData(`/api/doctors/patients/${id}`);
  const triage = useApiData(`/api/doctors/patients/${id}/triage`);
  const vitals = useApiData(`/api/nurses/patients/${id}/vitals`);
  return <div><p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Patient record</p><h1 className="text-3xl font-bold">{profile.data?.fullName || 'Patient'}</h1><div className="mt-8"><PanelState loading={profile.loading} error={profile.error}><Card><h2 className="mb-4 text-xl font-bold">Profile</h2><dl className="grid gap-4 sm:grid-cols-2">{[['Email', profile.data?.email], ['Date of birth', profile.data?.dateOfBirth], ['Blood type', profile.data?.bloodType], ['Allergies', profile.data?.allergies], ['Medical history', profile.data?.medicalHistory]].map(([key, value]) => <div key={key}><dt className="text-xs uppercase text-muted">{key}</dt><dd className="mt-1">{value || 'Not recorded'}</dd></div>)}</dl></Card></PanelState></div>
    <div className="mt-6 grid gap-6 md:grid-cols-2"><Card><h2 className="mb-4 text-xl font-bold">Assessments</h2><PanelState loading={triage.loading} error={triage.error} empty={triage.data?.length === 0}><div className="space-y-3">{triage.data?.map((item) => <p key={item.id} className="border-b border-slate-100 pb-3 text-sm">{item.primarySymptom} · {item.urgencyLevel} · {item.status}</p>)}</div></PanelState></Card><Card><h2 className="mb-4 text-xl font-bold">Vital signs</h2><PanelState loading={vitals.loading} error={vitals.error} empty={vitals.data?.length === 0}><div className="space-y-3">{vitals.data?.map((item) => <p key={item.id} className="border-b border-slate-100 pb-3 text-sm">{item.createdAt && new Date(item.createdAt).toLocaleString()} · HR {item.heartRate ?? '—'} · SpO₂ {item.oxygenSaturation ?? '—'}%</p>)}</div></PanelState></Card></div>
  </div>;
}

import { Card, PanelState } from '../../components/UI';
import useApiData from '../../hooks/useApiData';
import useNotificationFocus from '../../hooks/useNotificationFocus';
import HistoryRemoval from '../../components/HistoryRemoval';

export default function PrescriptionsPage() {
  const { data, loading, error, reload, setData } = useApiData('/api/patients/me/prescriptions');
  const selectedId = useNotificationFocus(data, 'prescription', { nearest: true });
  return <div>
    <p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Your care</p>
    <div className="flex flex-wrap items-center justify-between gap-3"><h1 className="text-3xl font-bold">Prescriptions</h1>
      <HistoryRemoval path="/api/patients/me/prescriptions/history" label="prescription" all count={data?.length || 0} onDone={reload} /></div>
    <p className="mt-2 text-muted">Medications prescribed by your care team.</p>
    <div className="mt-8"><PanelState loading={loading} error={error} empty={data?.length === 0}>
      <div className="grid gap-4 md:grid-cols-2">{data?.map((rx) => <Card key={rx.id} className={String(rx.id) === selectedId ? 'notification-target' : ''}>
        <span id={`prescription-${rx.id}`} className="sr-only">Prescription details</span>
        <div className="flex flex-wrap items-start justify-between gap-3"><div><h2 className="text-xl font-bold">{rx.medicationName}</h2><p className="mt-1 text-sm text-muted">Prescribed by {rx.doctorName}</p></div><span className="rounded-full bg-light-blue px-3 py-2 text-xs font-bold text-blue">{rx.status}</span></div>
        <dl className="mt-5 grid grid-cols-2 gap-4 text-sm">{[['Dosage', rx.dosage], ['Frequency', rx.frequency], ['Duration', rx.duration], ['Prescribed', rx.prescribedDate]].filter(([, value]) => value).map(([label, value]) => <div key={label}><dt className="text-muted">{label}</dt><dd className="mt-1 font-semibold">{value}</dd></div>)}</dl>
        {rx.instructions && <p className="mt-5 border-t border-slate-100 pt-4 text-sm">{rx.instructions}</p>}
        <div className="mt-5"><HistoryRemoval path={`/api/patients/me/prescriptions/${rx.id}/history`}
          label="prescription" onDone={() => setData((current) => current.filter((item) => item.id !== rx.id))} /></div>
      </Card>)}</div>
    </PanelState></div>
  </div>;
}

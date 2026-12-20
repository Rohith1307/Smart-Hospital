import { AlertTriangle } from 'lucide-react';
import { Card } from './UI';

export default function EmergencyQueuePanel({ entries }) {
  const critical = entries.filter((item) => item.urgencyLevel === 'CRITICAL');

  return <aside aria-labelledby="emergency-review-title" className="self-start lg:sticky lg:top-28">
    <Card className="border-red-300/40">
      <div className="flex items-center gap-3">
        <span className="grid h-10 w-10 place-items-center rounded-full bg-red-100 text-red-800"><AlertTriangle size={19} aria-hidden="true" /></span>
        <div><p className="text-xs font-bold uppercase tracking-wider text-red-300">Critical priority</p><h2 id="emergency-review-title" className="text-lg font-bold">Emergency review</h2></div>
      </div>
      <p className="mt-4 text-sm text-muted">Critical assessments needing prompt clinician review.</p>
      {critical.length ? <ul className="mt-5 space-y-3">{critical.map((item) => <li key={item.id}>
        <a href={`#queue-entry-${item.id}`} className="block rounded-2xl border border-red-300/25 bg-red-100/10 p-4 transition hover:border-red-300/70 hover:bg-red-100/20 focus-visible:border-red-300">
          <p className="text-xs font-bold uppercase tracking-wide text-red-300">Queue #{item.position}</p>
          <p className="mt-1 font-semibold">{item.patientName}</p>
          <p className="mt-1 text-sm text-muted">{item.primarySymptom}</p>
          <p className="mt-2 text-xs text-muted">{item.status.replaceAll('_', ' ')}</p>
          <span className="mt-3 block text-sm font-semibold text-teal">View in care flow →</span>
        </a>
      </li>)}</ul> : <p className="mt-5 rounded-2xl border border-white/10 p-4 text-sm text-muted">No critical patients in the active queue.</p>}
    </Card>
  </aside>;
}

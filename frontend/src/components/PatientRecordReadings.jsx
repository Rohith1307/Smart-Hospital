export function VitalReading({ item }) {
  const measurements = [
    ['Heart rate', item.heartRate, 'beats/min'],
    ['Oxygen saturation (SpO₂)', item.oxygenSaturation, '%'],
    ['Blood pressure', item.bloodPressure, 'mmHg'],
    ['Temperature', item.temperature, '°C'],
    ['Respiratory rate', item.respiratoryRate, 'breaths/min'],
    ['Weight', item.weight, 'kg'],
    ['Height', item.height, 'cm'],
    ['Body mass index (BMI)', item.bmi, ''],
  ];

  return <article className="border-b border-slate-100 py-4 last:border-b-0">
    <time dateTime={item.recordedAt} className="block text-sm font-semibold">
      {item.recordedAt ? new Date(item.recordedAt).toLocaleString() : 'Date not recorded'}
    </time>
    {item.recordedByName && <p className="mt-1 text-xs text-muted">Recorded by {item.recordedByName}</p>}
    <dl className="mt-4 grid gap-3 sm:grid-cols-2">
      {measurements.map(([label, value, unit]) => <div key={label} className="rounded-xl border border-white/15 bg-white/5 px-3 py-2">
        <dt className="text-xs text-muted">{label}</dt>
        <dd className="mt-1 text-sm font-semibold">{value == null || value === '' ? 'Not recorded' : `${value}${unit ? ` ${unit}` : ''}`}</dd>
      </div>)}
    </dl>
    {item.notes && <p className="mt-3 text-sm"><strong>Notes:</strong> {item.notes}</p>}
  </article>;
}

export function PrescriptionReading({ item }) {
  const dateLabel = (value) => value ? new Date(`${value}T00:00:00`).toLocaleDateString() : null;
  const details = [
    ['Dosage', item.dosage],
    ['Frequency', item.frequency],
    ['Duration', item.duration],
    ['Prescribed', dateLabel(item.prescribedDate)],
    ['Expires', dateLabel(item.expiryDate)],
  ];

  return <article className="rounded-2xl border border-white/15 bg-white/5 p-4">
    <div className="flex flex-wrap items-start justify-between gap-3">
      <div><h3 className="text-lg font-bold">{item.medicationName}</h3>
        <p className="mt-1 text-sm text-muted">Prescribed by {item.doctorName || 'the care team'}</p></div>
      <span className={`rounded-full border px-3 py-1 text-xs font-bold ${item.status === 'CANCELLED' ? 'border-red-300/50 text-red-200' : 'border-teal/50 text-teal'}`}>
        {item.status?.replaceAll('_', ' ') || 'Status unavailable'}
      </span>
    </div>
    <dl className="mt-4 grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
      {details.map(([label, value]) => <div key={label}><dt className="text-xs text-muted">{label}</dt>
        <dd className="mt-1 text-sm font-semibold">{value || 'Not recorded'}</dd></div>)}
    </dl>
    {item.instructions && <p className="mt-4 border-t border-white/15 pt-4 text-sm"><strong>Instructions:</strong> {item.instructions}</p>}
    {item.notes && <p className="mt-3 text-sm"><strong>Clinical notes:</strong> {item.notes}</p>}
  </article>;
}


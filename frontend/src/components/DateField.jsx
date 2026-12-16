import { useEffect, useRef, useState } from 'react';
import { CalendarDays, ChevronLeft, ChevronRight } from 'lucide-react';

const months = Array.from({ length: 12 }, (_, month) => new Intl.DateTimeFormat('en', { month: 'long' }).format(new Date(2020, month, 1)));
const weekdays = ['Su', 'Mo', 'Tu', 'We', 'Th', 'Fr', 'Sa'];
const pad = (value) => String(value).padStart(2, '0');
const today = () => { const now = new Date(); return new Date(now.getTime() - now.getTimezoneOffset() * 60000).toISOString().slice(0, 10); };

export default function DateField({ label, id, name, value = '', onChange, min, max, includeTime = false, required = false }) {
  const root = useRef(null);
  const selected = value.slice(0, 10);
  const initial = selected || today();
  const [visible, setVisible] = useState(false);
  const [view, setView] = useState(() => ({ year: Number(initial.slice(0, 4)), month: Number(initial.slice(5, 7)) - 1 }));
  const minDate = min?.slice(0, 10) || '1900-01-01';
  const maxDate = max?.slice(0, 10) || `${new Date().getFullYear() + 10}-12-31`;
  const minYear = Number(minDate.slice(0, 4));
  const maxYear = Number(maxDate.slice(0, 4));
  const firstWeekday = new Date(view.year, view.month, 1).getDay();
  const daysInMonth = new Date(view.year, view.month + 1, 0).getDate();
  const time = value.slice(11, 16) || '09:00';

  useEffect(() => {
    if (!visible) return;
    const close = (event) => { if (!root.current?.contains(event.target)) setVisible(false); };
    const escape = (event) => { if (event.key === 'Escape') setVisible(false); };
    document.addEventListener('pointerdown', close);
    document.addEventListener('keydown', escape);
    return () => { document.removeEventListener('pointerdown', close); document.removeEventListener('keydown', escape); };
  }, [visible]);

  function changeMonth(amount) {
    const next = new Date(view.year, view.month + amount, 1);
    if (next.getFullYear() >= minYear && next.getFullYear() <= maxYear) setView({ year: next.getFullYear(), month: next.getMonth() });
  }
  function choose(date) {
    onChange({ target: { name, value: includeTime ? `${date}T${time}` : date } });
    if (!includeTime) setVisible(false);
  }
  const display = selected ? new Intl.DateTimeFormat('en', { day: 'numeric', month: 'long', year: 'numeric' }).format(new Date(`${selected}T12:00:00`)) : 'Choose a date';

  return <div ref={root} className="date-field relative">
    <label id={`${id}-label`} className="mb-2 block text-sm font-semibold" htmlFor={id}>{label}{required && <span className="sr-only"> (required)</span>}</label>
    <button id={id} type="button" aria-labelledby={`${id}-label`} aria-expanded={visible} aria-haspopup="dialog" onClick={() => { const next = selected || today(); setView({ year: Number(next.slice(0, 4)), month: Number(next.slice(5, 7)) - 1 }); setVisible((current) => !current); }} className="date-field-trigger flex w-full items-center justify-between gap-3 rounded-field border px-4 py-3 text-left font-normal transition-colors">
      <span className={selected ? '' : 'opacity-65'}>{display}{includeTime && selected && ` · ${time}`}</span><CalendarDays size={19} className="shrink-0 text-blue" />
    </button>
    {visible && <div role="dialog" aria-label={`${label} calendar`} className="date-field-popover absolute left-0 top-full z-40 mt-2 w-[min(21rem,calc(100vw-3rem))] rounded-2xl border p-4 shadow-2xl">
      <div className="mb-4 flex items-center gap-2">
        <button type="button" aria-label="Previous month" onClick={() => changeMonth(-1)} className="date-field-arrow rounded-lg p-2"><ChevronLeft size={17} /></button>
        <select aria-label="Month" value={view.month} onChange={(event) => setView({ ...view, month: Number(event.target.value) })} className="date-field-select min-w-0 flex-1 rounded-lg border px-2 py-2 text-sm font-semibold">{months.map((month, index) => <option key={month} value={index}>{month}</option>)}</select>
        <select aria-label="Year" value={view.year} onChange={(event) => setView({ ...view, year: Number(event.target.value) })} className="date-field-select w-24 rounded-lg border px-2 py-2 text-sm font-semibold">{Array.from({ length: maxYear - minYear + 1 }, (_, index) => maxYear - index).map((year) => <option key={year} value={year}>{year}</option>)}</select>
        <button type="button" aria-label="Next month" onClick={() => changeMonth(1)} className="date-field-arrow rounded-lg p-2"><ChevronRight size={17} /></button>
      </div>
      <div className="grid grid-cols-7 gap-1 text-center text-xs text-slate-500">{weekdays.map((day) => <span key={day} className="py-2">{day}</span>)}</div>
      <div className="grid grid-cols-7 gap-1">{Array.from({ length: firstWeekday }, (_, index) => <span key={`blank-${index}`} />)}{Array.from({ length: daysInMonth }, (_, index) => { const date = `${view.year}-${pad(view.month + 1)}-${pad(index + 1)}`; return <button key={date} type="button" aria-label={date} aria-pressed={date === selected} disabled={date < minDate || date > maxDate} onClick={() => choose(date)} className="date-field-day grid aspect-square place-items-center rounded-lg text-sm disabled:cursor-not-allowed disabled:opacity-30">{index + 1}</button>; })}</div>
      {includeTime && <div className="mt-4 flex items-center justify-between gap-3 border-t border-white/15 pt-4"><label htmlFor={`${id}-time`} className="text-sm font-semibold">Time</label><input id={`${id}-time`} type="time" value={time} onChange={(event) => { if (selected) onChange({ target: { name, value: `${selected}T${event.target.value}` } }); }} className="date-field-select rounded-lg border px-3 py-2 text-sm" /></div>}
      {includeTime && <button type="button" onClick={() => setVisible(false)} className="mt-3 w-full rounded-lg bg-blue px-3 py-2 text-sm font-semibold text-white">Done</button>}
    </div>}
  </div>;
}

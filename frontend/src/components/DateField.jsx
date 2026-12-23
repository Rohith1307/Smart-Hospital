import { useEffect, useRef, useState } from 'react';
import { CalendarDays, ChevronLeft, ChevronRight } from 'lucide-react';

const months = Array.from({ length: 12 }, (_, month) => new Intl.DateTimeFormat('en', { month: 'long' }).format(new Date(2020, month, 1)));
const weekdays = ['Su', 'Mo', 'Tu', 'We', 'Th', 'Fr', 'Sa'];
const pad = (value) => String(value).padStart(2, '0');
const today = () => { const now = new Date(); return new Date(now.getTime() - now.getTimezoneOffset() * 60000).toISOString().slice(0, 10); };
const localMinute = (date) => `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(date.getHours())}:${pad(date.getMinutes())}`;
const nextMinute = (now) => localMinute(new Date(Math.floor(now / 60000) * 60000 + 60000));
const hours = Array.from({ length: 12 }, (_, index) => index + 1);
const minutes = Array.from({ length: 60 }, (_, index) => index);

function TimeColumn({ label, options, selectedValue, onSelect, disabled }) {
  return <div className="min-w-0">
    <p className="mb-1 text-center text-xs font-semibold text-slate-300">{label}</p>
    <div role="group" aria-label={label} className="date-field-time-wheel max-h-32 space-y-1 overflow-y-auto overscroll-contain rounded-lg border p-1">
      {options.map((option) => <button key={option} type="button" disabled={disabled} aria-pressed={option === selectedValue}
        onClick={() => onSelect(option)} className="date-field-time-option block w-full rounded-md px-1 py-1.5 text-center text-sm disabled:cursor-not-allowed disabled:opacity-40">
        {typeof option === 'number' && label === 'Minute' ? pad(option) : option}
      </button>)}
    </div>
  </div>;
}

export default function DateField({ label, id, name, value = '', onChange, min, max, includeTime = false, futureOnly = false, required = false, className = '' }) {
  const root = useRef(null);
  const selected = value.slice(0, 10);
  const initial = selected || today();
  const [visible, setVisible] = useState(false);
  const [clock, setClock] = useState(Date.now);
  const [view, setView] = useState(() => ({ year: Number(initial.slice(0, 4)), month: Number(initial.slice(5, 7)) - 1 }));
  const liveMinimum = futureOnly && includeTime ? nextMinute(clock) : '';
  const minimum = liveMinimum && (!min || liveMinimum > min) ? liveMinimum : min;
  const minDate = minimum?.slice(0, 10) || '1900-01-01';
  const maxDate = max?.slice(0, 10) || `${new Date().getFullYear() + 10}-12-31`;
  const minYear = Number(minDate.slice(0, 4));
  const maxYear = Number(maxDate.slice(0, 4));
  const firstWeekday = new Date(view.year, view.month, 1).getDay();
  const daysInMonth = new Date(view.year, view.month + 1, 0).getDate();
  const time = value.slice(11, 16) || '09:00';
  const hour24 = Number(time.slice(0, 2));
  const minute = Number(time.slice(3, 5));
  const hour12 = hour24 % 12 || 12;
  const period = hour24 >= 12 ? 'PM' : 'AM';

  useEffect(() => {
    if (!visible) return;
    const close = (event) => { if (!root.current?.contains(event.target)) setVisible(false); };
    const escape = (event) => { if (event.key === 'Escape') setVisible(false); };
    document.addEventListener('pointerdown', close);
    document.addEventListener('keydown', escape);
    return () => { document.removeEventListener('pointerdown', close); document.removeEventListener('keydown', escape); };
  }, [visible]);
  useEffect(() => {
    if (!visible || !futureOnly) return;
    const timer = window.setInterval(() => setClock(Date.now()), 15000);
    return () => window.clearInterval(timer);
  }, [visible, futureOnly]);

  function changeMonth(amount) {
    const next = new Date(view.year, view.month + amount, 1);
    if (next.getFullYear() >= minYear && next.getFullYear() <= maxYear) setView({ year: next.getFullYear(), month: next.getMonth() });
  }
  function choose(date) {
    const candidate = `${date}T${time}`;
    onChange({ target: { name, value: includeTime ? (futureOnly && candidate < nextMinute(Date.now()) ? nextMinute(Date.now()) : candidate) : date } });
    if (!includeTime) setVisible(false);
  }
  function chooseTime(nextTime) {
    if (!selected || !nextTime) return;
    const candidate = `${selected}T${nextTime}`;
    onChange({ target: { name, value: futureOnly && candidate < nextMinute(Date.now()) ? nextMinute(Date.now()) : candidate } });
  }
  function chooseTimePart(nextHour = hour12, nextMinuteValue = minute, nextPeriod = period) {
    const nextHour24 = nextHour % 12 + (nextPeriod === 'PM' ? 12 : 0);
    chooseTime(`${pad(nextHour24)}:${pad(nextMinuteValue)}`);
  }
  const display = selected ? new Intl.DateTimeFormat('en', { day: 'numeric', month: 'long', year: 'numeric' }).format(new Date(`${selected}T12:00:00`)) : 'Choose a date';

  return <div ref={root} className={`date-field min-w-0 max-w-full ${className}`}>
    <label id={`${id}-label`} className="mb-2 block text-sm font-semibold" htmlFor={id}>{label}{required && <span className="sr-only"> (required)</span>}</label>
    <button id={id} type="button" aria-labelledby={`${id}-label ${id}-value`} aria-expanded={visible} aria-haspopup="dialog" onClick={() => { setClock(Date.now()); const next = selected || today(); setView({ year: Number(next.slice(0, 4)), month: Number(next.slice(5, 7)) - 1 }); setVisible((current) => !current); }} className="date-field-trigger flex w-full items-center justify-between gap-3 rounded-field border px-4 py-3 text-left font-normal transition-colors">
      <span id={`${id}-value`} className={selected ? '' : 'opacity-65'}>{display}{includeTime && selected && ` · ${time}`}</span><CalendarDays size={19} className="shrink-0 text-blue" />
    </button>
    {visible && <div role="dialog" aria-label={`${label} calendar`} className="date-field-popover mt-2 box-border w-full max-w-[21rem] min-w-0 rounded-2xl border p-4 shadow-lg">
      <div className="mb-4 flex items-center gap-2">
        <button type="button" aria-label="Previous month" onClick={() => changeMonth(-1)} className="date-field-arrow rounded-lg p-2"><ChevronLeft size={17} /></button>
        <select aria-label="Month" value={view.month} onChange={(event) => setView({ ...view, month: Number(event.target.value) })} className="date-field-select min-w-0 flex-1 rounded-lg border px-2 py-2 text-sm font-semibold">{months.map((month, index) => <option key={month} value={index}>{month}</option>)}</select>
        <select aria-label="Year" value={view.year} onChange={(event) => setView({ ...view, year: Number(event.target.value) })} className="date-field-select w-24 rounded-lg border px-2 py-2 text-sm font-semibold">{Array.from({ length: maxYear - minYear + 1 }, (_, index) => maxYear - index).map((year) => <option key={year} value={year}>{year}</option>)}</select>
        <button type="button" aria-label="Next month" onClick={() => changeMonth(1)} className="date-field-arrow rounded-lg p-2"><ChevronRight size={17} /></button>
      </div>
      <div className="grid grid-cols-7 gap-1 text-center text-xs text-slate-500">{weekdays.map((day) => <span key={day} className="py-2">{day}</span>)}</div>
      <div className="grid grid-cols-7 gap-1">{Array.from({ length: firstWeekday }, (_, index) => <span key={`blank-${index}`} />)}{Array.from({ length: daysInMonth }, (_, index) => { const date = `${view.year}-${pad(view.month + 1)}-${pad(index + 1)}`; return <button key={date} type="button" aria-label={date} aria-pressed={date === selected} disabled={date < minDate || date > maxDate} onClick={() => choose(date)} className="date-field-day grid aspect-square place-items-center rounded-lg text-sm disabled:cursor-not-allowed disabled:opacity-30">{index + 1}</button>; })}</div>
      {includeTime && <div className="mt-4 border-t border-white/15 pt-4"><p className="mb-2 text-sm font-semibold">Time</p>
        <div className="grid grid-cols-3 gap-2">
          <TimeColumn label="Hour" options={hours} selectedValue={hour12} onSelect={(nextHour) => chooseTimePart(nextHour)} disabled={!selected} />
          <TimeColumn label="Minute" options={minutes} selectedValue={minute} onSelect={(nextMinuteValue) => chooseTimePart(hour12, nextMinuteValue)} disabled={!selected} />
          <TimeColumn label="AM/PM" options={['AM', 'PM']} selectedValue={period} onSelect={(nextPeriod) => chooseTimePart(hour12, minute, nextPeriod)} disabled={!selected} />
        </div>
        {!selected && <p className="mt-2 text-xs text-muted">Choose a date to set the time.</p>}
      </div>}
      {futureOnly && includeTime && selected === minDate && <p className="mt-2 text-xs text-muted">Earliest available today: {new Date(`${minDate}T${minimum.slice(11, 16)}`).toLocaleTimeString([], { hour: 'numeric', minute: '2-digit' })}</p>}
      {includeTime && <button type="button" onClick={() => { if (futureOnly && selected && value < nextMinute(Date.now())) onChange({ target: { name, value: nextMinute(Date.now()) } }); setVisible(false); }} className="mt-3 w-full rounded-lg bg-blue px-3 py-2 text-sm font-semibold text-white">Done</button>}
    </div>}
  </div>;
}

import { useEffect, useRef, useState } from 'react';
import { ArrowRight, Mic, Sparkles, X } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { Button } from './UI';
import api from '../services/api';

const shortcuts = {
  doctor: [['Review patient queue', '/doctor/queue'], ['Open patient records', '/doctor/patients']],
  nurse: [['Open patient intake', '/nurse/intake'], ['Record vital signs', '/nurse/vitals']],
};
const symptomSuggestions = ['Headache', 'Cough', 'Stomach pain', 'Feeling unwell'];
const fallbackQuestion = 'What else would you like your care team to know about this symptom?';

export default function AssessmentAssistant({ role }) {
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);
  const [draft, setDraft] = useState('');
  const [details, setDetails] = useState('');
  const [duration, setDuration] = useState('');
  const [severity, setSeverity] = useState(5);
  const [guideQuestion, setGuideQuestion] = useState(fallbackQuestion);
  const [guideLoading, setGuideLoading] = useState(false);
  const [guideUnavailable, setGuideUnavailable] = useState(false);
  const [listening, setListening] = useState(false);
  const [error, setError] = useState('');
  const recognitionRef = useRef(null);
  const textareaRef = useRef(null);
  const dialogRef = useRef(null);
  const closeButtonRef = useRef(null);
  const triggerRef = useRef(null);
  const draftRef = useRef('');
  const detailsRef = useRef('');
  const SpeechRecognition = typeof window !== 'undefined' && (window.SpeechRecognition || window.webkitSpeechRecognition);

  useEffect(() => {
    if (open) (role === 'patient' ? textareaRef.current : closeButtonRef.current)?.focus();
  }, [open, role]);
  useEffect(() => () => recognitionRef.current?.abort(), []);
  useEffect(() => {
    if (!open) return;
    function handleKeyDown(event) {
      if (event.key === 'Escape') {
        event.preventDefault();
        close();
      }
      if (event.key !== 'Tab') return;
      const focusable = dialogRef.current?.querySelectorAll('button:not([disabled]), textarea, input');
      if (!focusable?.length) return;
      const first = focusable[0];
      const last = focusable[focusable.length - 1];
      if (event.shiftKey && document.activeElement === first) {
        event.preventDefault(); last.focus();
      } else if (!event.shiftKey && document.activeElement === last) {
        event.preventDefault(); first.focus();
      }
    }
    document.addEventListener('keydown', handleKeyDown);
    return () => document.removeEventListener('keydown', handleKeyDown);
  }, [open]);
  useEffect(() => {
    if (!open || role !== 'patient' || draft.trim().length < 3) {
      setGuideQuestion(fallbackQuestion);
      setGuideUnavailable(false);
      setGuideLoading(false);
      return;
    }
    const controller = new AbortController();
    setGuideQuestion(fallbackQuestion);
    setGuideUnavailable(false);
    setGuideLoading(true);
    const timer = window.setTimeout(async () => {
      try {
        const response = await api.post('/api/patients/me/triage/guide',
          { primarySymptom: draft.trim() }, { signal: controller.signal });
        if (!controller.signal.aborted) {
          setGuideQuestion(response.followUpQuestion);
          setGuideUnavailable(false);
        }
      } catch (requestError) {
        if (!controller.signal.aborted && requestError.name !== 'CanceledError') {
          setGuideQuestion(fallbackQuestion);
          setGuideUnavailable(true);
        }
      } finally {
        if (!controller.signal.aborted) setGuideLoading(false);
      }
    }, 450);
    return () => { window.clearTimeout(timer); controller.abort(); };
  }, [draft, open, role]);

  function updateDraft(value) { draftRef.current = value; setDraft(value); }
  function updateDetails(value) { detailsRef.current = value; setDetails(value); }

  function startListening() {
    if (!SpeechRecognition) return;
    setError('');
    try {
      const recognition = new SpeechRecognition();
      recognition.lang = 'en-US';
      recognition.interimResults = false;
      recognition.maxAlternatives = 1;
      recognition.onresult = (event) => {
        const transcript = event.results[0][0].transcript;
        const combined = [draftRef.current, transcript].filter(Boolean).join(' ');
        if (combined.length <= 200) {
          updateDraft(combined);
        } else {
          const longerDetail = [detailsRef.current, transcript].filter(Boolean).join(' ');
          if (longerDetail.length <= 2000) {
            updateDetails(longerDetail);
            setError('Your longer voice note was added to the details field. Add a short main symptom above.');
          } else {
            setError('Voice note is too long. Please type a shorter description.');
          }
        }
      };
      recognition.onerror = (event) => setError(`Voice input stopped: ${event.error}. You can type your symptoms instead.`);
      recognition.onend = () => setListening(false);
      recognitionRef.current = recognition;
      recognition.start();
      setListening(true);
    } catch { setListening(false); setError('Voice input could not start. You can type your symptoms instead.'); }
  }
  function close() { recognitionRef.current?.abort(); setListening(false); setOpen(false); triggerRef.current?.focus(); }
  function continueToAssessment() {
    if (!draft.trim()) return;
    navigate('/patient/assessment', { state: { symptomDraft: draft.trim(), symptomDescription: details.trim(), symptomDuration: duration.trim(), severityScore: severity } });
    close();
  }

  return <div className="fixed bottom-5 right-5 z-30 sm:bottom-7 sm:right-7">
    {open && <section id="assessment-guide-dialog" ref={dialogRef} role="dialog" aria-modal="true" aria-label="AI health assistant" className="mb-3 max-h-[calc(100dvh-7rem)] w-[min(22rem,calc(100vw-2.5rem))] overflow-y-auto rounded-card border border-slate-200 bg-white p-5 shadow-2xl">
      <div className="flex items-start justify-between gap-3"><div><p className="text-xs font-bold uppercase tracking-wider text-blue">MediCore AI</p><h2 className="mt-1 text-lg font-bold">Assessment guide</h2></div><button ref={closeButtonRef} aria-label="Close assistant" onClick={close} className="rounded-full p-2 hover:bg-slate-100"><X size={18} /></button></div>
      {role === 'patient' ? <>
        <p className="mt-3 text-sm leading-6 text-muted">Let’s prepare your assessment together. Your answers will fill the form for clinician review.</p>
        <p className="mt-4 text-xs font-bold uppercase tracking-wider text-blue">1 · What are you feeling?</p>
        <div className="mt-2 flex flex-wrap gap-2">{symptomSuggestions.map((item) => <button key={item} type="button" onClick={() => updateDraft(item)} className={`rounded-full border px-3 py-2 text-xs font-semibold transition hover:border-teal hover:bg-light-blue ${draft === item ? 'border-teal bg-light-blue text-blue' : 'border-slate-200 text-navy'}`}>{item}</button>)}</div>
        <label className="mt-4 block text-sm font-semibold">Your main symptom
          <textarea ref={textareaRef} value={draft} onChange={(event) => updateDraft(event.target.value)} maxLength={200} className="mt-2 min-h-20 w-full rounded-field border border-slate-200 p-3 font-normal" placeholder="For example: headache" />
        </label>
        <p className="mt-4 text-xs font-bold uppercase tracking-wider text-blue">2 · Add a little context</p>
        <label className="mt-2 block text-sm font-semibold"><span aria-live="polite">{guideQuestion}</span>
          <textarea value={details} onChange={(event) => updateDetails(event.target.value)} maxLength={2000} className="mt-2 min-h-20 w-full rounded-field border border-slate-200 p-3 font-normal" placeholder="Describe anything else you have noticed" />
        </label>
        {guideLoading && <p role="status" className="mt-2 text-xs text-muted">Preparing a follow-up question…</p>}
        {guideUnavailable && <p className="mt-2 text-xs text-muted">You can continue with your own details.</p>}
        <label className="mt-2 block text-sm font-semibold">How long has this been happening?<input type="text" value={duration} onChange={(event) => setDuration(event.target.value)} maxLength={100} placeholder="For example: since this morning" className="mt-2 w-full rounded-field border border-slate-200 p-3 font-normal" /></label>
        <label className="mt-3 block text-sm font-semibold">How intense does it feel? <span className="font-normal text-muted">{severity}/10</span><input type="range" min="1" max="10" value={severity} onChange={(event) => setSeverity(Number(event.target.value))} className="mt-3 w-full accent-blue" /></label>
        <div className="mt-3 flex flex-wrap items-center gap-2">
          {SpeechRecognition && <Button variant="secondary" onClick={startListening} disabled={listening}><Mic size={16} />{listening ? 'Listening…' : 'Use voice'}</Button>}
          <Button onClick={continueToAssessment} disabled={!draft.trim()}>Continue <ArrowRight size={16} /></Button>
        </div>
        {error && <p role="alert" className="mt-3 text-xs text-red-700">{error}</p>}
        <p className="mt-4 text-xs leading-5 text-muted">Voice input depends on browser support and may use your browser’s speech service. This guide gives no medical advice; every assessment needs a clinician.</p>
      </> : <><p className="mt-3 text-sm leading-6 text-muted">Open the clinical tools you need. Assessment results support your review and clinical judgment.</p><div className="mt-4 grid gap-2">{shortcuts[role]?.map(([label, path]) => <Button key={path} variant="secondary" onClick={() => { navigate(path); close(); }}>{label} <ArrowRight size={16} /></Button>)}</div></>}
    </section>}
    <button ref={triggerRef} onClick={() => open ? close() : setOpen(true)} aria-controls="assessment-guide-dialog" aria-expanded={open} aria-label={open ? 'Close AI health assistant' : 'Open AI health assistant'} className="ml-auto flex items-center gap-2 rounded-full bg-blue px-5 py-4 font-semibold text-white shadow-xl transition hover:bg-navy"><Sparkles size={19} /><span>Care guide</span></button>
  </div>;
}

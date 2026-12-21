import { useEffect, useRef, useState } from 'react';
import { ArrowRight, Mic, Send, Sparkles, X } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import api from '../services/api';

const suggestions = {
  patient: ['How do I book an appointment?', 'Where are my records?', 'How do I share symptoms?', 'How do I update my profile?'],
  doctor: ['Where is the patient queue?', 'How do I find patient records?', 'Where are my appointments?', 'How do I change my profile?'],
  nurse: ['Where is patient intake?', 'How do I view assigned patients?', 'Where are my appointments?', 'How do I change my profile?'],
};
const welcomeText = {
  patient: 'Hello, I’m the MediCore AI Care Guide. How can I help you today? I can guide you to appointments, medical records, symptom assessments, and account settings. Choose a suggested question below or type your own.',
  doctor: 'Hello, I’m the MediCore AI Care Guide. How can I help you today? I can guide you to the patient queue, appointments, patient records, and account settings. Choose a suggested question below or type your own.',
  nurse: 'Hello, I’m the MediCore AI Care Guide. How can I help you today? I can guide you to patient intake, assigned patients, appointments, and account settings. Choose a suggested question below or type your own.',
};
const voiceErrors = {
  'not-allowed': 'Microphone access is blocked. Allow this site to use your microphone in your browser settings, then try again.',
  'service-not-allowed': 'Speech recognition is unavailable in this browser. Try a browser that supports voice input, or type your question.',
  'audio-capture': 'No working microphone was found. Check your microphone and system permissions, then try again.',
  network: 'Your browser’s speech recognition service is unavailable. You can type your question or try voice input in another browser.',
  'no-speech': 'I didn’t hear any speech. Try again, or type your question.',
  'language-not-supported': 'This browser does not support English speech recognition. You can type your question instead.',
};

export default function AssessmentAssistant({ role }) {
  const navigate = useNavigate();
  const [open, setOpen] = useState(false);
  const [draft, setDraft] = useState('');
  const [messages, setMessages] = useState(() => [{ role: 'assistant', text: welcomeText[role], showOptions: true }]);
  const [pending, setPending] = useState(false);
  const [listening, setListening] = useState(false);
  const [offerLocalVoice, setOfferLocalVoice] = useState(false);
  const [settingUpVoice, setSettingUpVoice] = useState(false);
  const [voiceStatus, setVoiceStatus] = useState('');
  const [error, setError] = useState('');
  const [onlineAvailable, setOnlineAvailable] = useState(false);
  const [allowOnline, setAllowOnline] = useState(false);
  const dialogRef = useRef(null);
  const inputRef = useRef(null);
  const triggerRef = useRef(null);
  const endRef = useRef(null);
  const recognitionRef = useRef(null);
  const localVoiceReadyRef = useRef(false);
  const SpeechRecognition = typeof window !== 'undefined' && (window.SpeechRecognition || window.webkitSpeechRecognition);

  useEffect(() => { if (open) inputRef.current?.focus(); }, [open]);
  useEffect(() => {
    if (!open || typeof SpeechRecognition?.available !== 'function') return;
    let active = true;
    SpeechRecognition.available({ langs: ['en-US'], processLocally: true })
      .then((availability) => { if (active) localVoiceReadyRef.current = availability === 'available'; })
      .catch(() => {});
    return () => { active = false; };
  }, [open, SpeechRecognition]);
  useEffect(() => {
    if (!open) return;
    let active = true;
    const refreshCapabilities = () => api.get('/api/care-guide/capabilities')
      .then((result) => { if (active) setOnlineAvailable(!!result.onlineAvailable); })
      .catch(() => { if (active) setOnlineAvailable(false); });
    refreshCapabilities();
    const interval = window.setInterval(refreshCapabilities, 20000);
    return () => { active = false; window.clearInterval(interval); };
  }, [open]);
  useEffect(() => { if (open) endRef.current?.scrollIntoView({ block: 'end' }); }, [messages, open, pending]);
  useEffect(() => () => recognitionRef.current?.abort(), []);
  useEffect(() => {
    if (!open) return;
    function onKeyDown(event) {
      if (event.key === 'Escape') { event.preventDefault(); close(); return; }
      if (event.key !== 'Tab') return;
      const focusable = dialogRef.current?.querySelectorAll('button:not([disabled]), textarea:not([disabled])');
      if (!focusable?.length) return;
      if (event.shiftKey && document.activeElement === focusable[0]) { event.preventDefault(); focusable[focusable.length - 1].focus(); }
      else if (!event.shiftKey && document.activeElement === focusable[focusable.length - 1]) { event.preventDefault(); focusable[0].focus(); }
    }
    document.addEventListener('keydown', onKeyDown);
    return () => document.removeEventListener('keydown', onKeyDown);
  }, [open]);

  function close() { recognitionRef.current?.abort(); setListening(false); setOpen(false); triggerRef.current?.focus(); }
  async function send(text = draft) {
    const message = text.trim();
    if (!message || pending) return;
    setMessages((previous) => [...previous, { role: 'user', text: message }]);
    setDraft(''); setError(''); setPending(true);
    try {
      const useOnline = onlineAvailable && allowOnline;
      const history = useOnline ? messages.slice(1).filter((item) => item.role === 'user' || item.role === 'assistant')
        .slice(-6).map((item) => ({ role: item.role, content: item.text.slice(0, 500) })) : [];
      const answer = await api.post('/api/care-guide/chat', { message, allowOnline: useOnline, history });
      setMessages((previous) => [...previous, { role: 'assistant', text: answer.reply, source: answer.source, actionLabel: answer.actionLabel, actionPath: answer.actionPath, showOptions: answer.showOptions }]);
    } catch {
      setMessages((previous) => previous.slice(0, -1));
      setDraft((current) => current || message);
      setError('The Care Guide is temporarily unavailable. Your question is still in the box, so you can try again.');
    } finally { setPending(false); inputRef.current?.focus(); }
  }
  function startListening() {
    if (!SpeechRecognition || listening || settingUpVoice) return;
    try {
      const recognition = new SpeechRecognition();
      recognition.lang = 'en-US'; recognition.interimResults = false;
      if (localVoiceReadyRef.current) recognition.processLocally = true;
      recognition.onresult = (event) => {
        setDraft((current) => [current, event.results[0][0].transcript].filter(Boolean).join(' ').slice(0, 1000));
        setError('');
      };
      recognition.onerror = (event) => {
        if (event.error === 'aborted') return;
        setVoiceStatus('');
        if (event.error === 'network' && typeof SpeechRecognition.available === 'function' && typeof SpeechRecognition.install === 'function' && !localVoiceReadyRef.current) {
          setOfferLocalVoice(true);
          setError('Your browser’s online speech service is unavailable. You can set up on-device voice input below, or type your question.');
        } else {
          setError(voiceErrors[event.error] || 'Voice input could not start. Try again, or type your question.');
        }
      };
      recognition.onend = () => { recognitionRef.current = null; setListening(false); };
      recognitionRef.current = recognition;
      setError('');
      setVoiceStatus('');
      recognition.start(); setListening(true);
    } catch {
      recognitionRef.current = null;
      setListening(false);
      setError('Voice input could not start in this browser. You can type your question instead.');
    }
  }

  async function setupLocalVoice() {
    if (!SpeechRecognition?.available || !SpeechRecognition?.install || settingUpVoice) return;
    setSettingUpVoice(true);
    setError('');
    setVoiceStatus('Preparing on-device voice input…');
    try {
      const options = { langs: ['en-US'], processLocally: true };
      const availability = await SpeechRecognition.available(options);
      if (availability === 'available') {
        localVoiceReadyRef.current = true;
        setOfferLocalVoice(false);
        setVoiceStatus('On-device voice input is ready. Tap the microphone to speak.');
      } else if (availability === 'downloadable' || availability === 'downloading') {
        const installed = await SpeechRecognition.install(options);
        if (!installed) throw new Error('Language pack installation failed');
        localVoiceReadyRef.current = true;
        setOfferLocalVoice(false);
        setVoiceStatus('On-device voice input is ready. Tap the microphone to speak.');
      } else {
        setOfferLocalVoice(false);
        setVoiceStatus('');
        setError('On-device voice input is not available in this browser. You can type your question or use your device’s dictation feature.');
      }
    } catch {
      setVoiceStatus('');
      setError('On-device voice setup could not finish. You can type your question or use your device’s dictation feature.');
    } finally { setSettingUpVoice(false); }
  }

  return <div className="fixed bottom-5 right-5 z-30 sm:bottom-7 sm:right-7">
    {open && <section id="care-guide-dialog" ref={dialogRef} role="dialog" aria-modal="true" aria-label="MediCore AI Care Guide" className="mb-3 flex h-[min(36rem,calc(100dvh-7rem))] w-[min(25rem,calc(100vw-2.5rem))] flex-col overflow-hidden rounded-card border border-slate-200 bg-white shadow-2xl">
      <header className="flex items-start justify-between gap-3 border-b border-slate-100 p-5"><div><p className="text-xs font-bold uppercase tracking-wider text-blue">MediCore AI</p><h2 className="mt-1 text-lg font-bold">Care Guide</h2></div><button type="button" aria-label="Close Care Guide" title="Close Care Guide" onClick={close} className="care-guide-close grid h-10 w-10 shrink-0 place-items-center rounded-full border"><X size={19} aria-hidden="true" /></button></header>
      <div className="min-h-0 flex-1 space-y-4 overflow-y-auto p-5" aria-live="polite" aria-label="Care Guide conversation">
        {messages.map((item, index) => <div key={index} className={`flex ${item.role === 'user' ? 'justify-end' : 'justify-start'}`}><div className={`max-w-[90%] rounded-2xl px-4 py-3 text-sm leading-6 ${item.role === 'user' ? 'bg-blue text-white' : 'bg-light-blue text-navy'}`}>{item.source === 'hosted' && <span className="mb-1 block text-[10px] font-bold uppercase tracking-widest text-blue">AI reply</span>}<p className="whitespace-pre-wrap">{item.text}</p>{item.actionPath && <button type="button" onClick={() => { navigate(item.actionPath); close(); }} className="mt-3 inline-flex items-center gap-1 font-semibold text-blue hover:underline">{item.actionLabel} <ArrowRight size={15} /></button>}{item.showOptions && <div className="mt-3 flex flex-wrap gap-2">{suggestions[role]?.map((option) => <button key={option} type="button" disabled={pending} onClick={() => send(option)} className="care-guide-suggestion rounded-full border px-3 py-1.5 text-left text-xs font-semibold leading-5">{option}</button>)}</div>}</div></div>)}
        {pending && <p role="status" className="text-xs text-muted">Care Guide is replying…</p>}
        <div ref={endRef} />
      </div>
      <form onSubmit={(event) => { event.preventDefault(); send(); }} className="border-t border-slate-100 bg-[#eaf2f4] p-4">
        <label htmlFor="care-guide-message" className="sr-only">Ask the Care Guide</label>
        <div className="flex items-end gap-2">
          <textarea id="care-guide-message" ref={inputRef} value={draft} onChange={(event) => setDraft(event.target.value)} onKeyDown={(event) => { if (event.key === 'Enter' && !event.shiftKey) { event.preventDefault(); send(); } }} maxLength={1000} rows={2} placeholder={onlineAvailable && allowOnline ? 'Ask about MediCore AI, writing, learning, or everyday topics…' : 'Ask a question about your care workspace…'} className="min-h-14 max-h-28 flex-1 resize-y rounded-field border border-slate-200 bg-[#dcebf0] p-3 text-sm" />
          {SpeechRecognition && <button type="button" onClick={() => listening ? recognitionRef.current?.stop() : startListening()} disabled={settingUpVoice} aria-label={listening ? 'Stop voice input' : 'Use voice input'} aria-pressed={listening} title={listening ? 'Stop listening' : 'Use voice input'} className="care-guide-mic grid h-11 w-11 shrink-0 place-items-center rounded-full border disabled:opacity-50"><Mic size={19} aria-hidden="true" /></button>}
          <button type="submit" disabled={pending || !draft.trim()} aria-label="Send question" className="rounded-full bg-blue p-3 text-white disabled:opacity-50"><Send size={18} /></button>
        </div>
        {listening && <p role="status" className="mt-2 text-xs text-muted">Listening… speak now, or tap the microphone to stop.</p>}
        {voiceStatus && <p role="status" className="mt-2 text-xs text-muted">{voiceStatus}</p>}
        {onlineAvailable && <label className="mt-3 flex items-start gap-2 text-xs text-muted"><input type="checkbox" checked={allowOnline} onChange={(event) => setAllowOnline(event.target.checked)} className="mt-0.5" />Use online AI for app help and general questions. Your question and recent chat are sent to the AI provider. Do not include personal or health details.</label>}
        {error && <p role="alert" className="mt-2 text-xs text-red-700">{error}</p>}
        {offerLocalVoice && <button type="button" onClick={setupLocalVoice} disabled={settingUpVoice} className="mt-2 text-left text-xs font-semibold text-blue hover:underline disabled:opacity-50">{settingUpVoice ? 'Setting up on-device voice input…' : 'Set up on-device voice input (may download a language pack)'}</button>}
        <p className="mt-3 text-xs leading-5 text-muted">The Care Guide can help with app features and, when online AI is enabled, general questions. It does not diagnose or recommend treatment. For an emergency, contact local emergency services.</p>
      </form>
    </section>}
    <button ref={triggerRef} type="button" onClick={() => open ? close() : setOpen(true)} aria-controls="care-guide-dialog" aria-expanded={open} aria-label={open ? 'Close Care Guide' : 'Open Care Guide'} className="care-guide-trigger ml-auto flex items-center gap-2 rounded-full px-5 py-4 font-semibold text-white"><Sparkles size={19} /><span>Care Guide</span></button>
  </div>;
}

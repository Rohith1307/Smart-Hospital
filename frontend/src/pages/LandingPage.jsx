import { ArrowRight, CalendarDays, HeartPulse, ShieldCheck, Stethoscope } from 'lucide-react';
import { Link } from 'react-router-dom';
import { motion, useReducedMotion } from 'framer-motion';
import { HeroBanner, LogoFull } from '../assets';
import { Card } from '../components/UI';

const features = [
  { icon: HeartPulse, title: 'Symptom assessment', text: 'Share symptoms and vital signs to help your care team prioritize review.' },
  { icon: Stethoscope, title: 'Connected care teams', text: 'Doctors and nurses see a shared, current patient queue.' },
  { icon: CalendarDays, title: 'Care in one place', text: 'Manage appointments and stay informed about your care journey.' },
];

export default function LandingPage() {
  const reduced = useReducedMotion();
  return <div className="min-h-screen bg-white">
    <a href="#landing-content" className="sr-only fixed left-4 top-4 z-50 rounded-full bg-white px-5 py-3 font-semibold text-navy shadow-lg focus:not-sr-only">Skip to content</a>
    <header className="mx-auto flex max-w-content items-center justify-between gap-4 px-5 py-6 md:px-8">
      <Link to="/" aria-label="MediCore AI home"><img src={LogoFull} alt="MediCore AI" className="h-12 w-auto" /></Link>
      <nav className="flex items-center gap-3" aria-label="Main navigation">
        <Link className="hidden text-sm font-semibold text-muted hover:text-blue sm:inline" to="/login">Sign in</Link>
        <Link className="rounded-full bg-navy px-5 py-3 text-sm font-semibold text-white hover:bg-blue" to="/register">Get started</Link>
      </nav>
    </header>
    <main id="landing-content" tabIndex="-1">
      <section className="mx-auto max-w-[1440px] px-4 pt-5 md:px-8">
        <motion.div initial={reduced ? false : { opacity: 0, y: 16 }} animate={{ opacity: 1, y: 0 }} transition={{ duration: .2 }} className="overflow-hidden rounded-card bg-light-blue">
          <img src={HeroBanner} alt="MediCore AI healthcare banner with a clinician and care team" className="block w-full" />
        </motion.div>
        <div className="mx-auto flex max-w-content flex-col items-start justify-between gap-5 py-9 md:flex-row md:items-center">
          <div>
            <p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-blue">Smarter care. Healthier tomorrow.</p>
            <h1 className="max-w-2xl text-3xl font-bold leading-tight md:text-4xl">One connected place for patients and care teams.</h1>
          </div>
          <Link to="/register" className="inline-flex items-center gap-2 rounded-full bg-blue px-7 py-4 font-semibold text-white hover:bg-blue/90">Create patient account <ArrowRight size={18} /></Link>
        </div>
      </section>
      <section className="mx-auto max-w-content px-5 py-12 md:px-8" aria-labelledby="features-title">
        <div className="mb-8 flex items-center gap-3"><ShieldCheck className="text-teal" /><h2 id="features-title" className="text-2xl font-bold">Care with a human at the center</h2></div>
        <div className="grid gap-5 md:grid-cols-3">{features.map(({ icon: Icon, title, text }) => <Card key={title} className="bg-canvas">
          <div className="mb-5 grid h-12 w-12 place-items-center rounded-2xl bg-light-blue text-blue"><Icon size={24} /></div>
          <h3 className="mb-2 text-xl font-bold">{title}</h3><p className="text-sm leading-7 text-muted">{text}</p>
        </Card>)}</div>
      </section>
      <section className="bg-navy px-5 py-14 text-white md:px-8">
        <div className="mx-auto max-w-content"><p className="mb-2 text-xs font-bold uppercase tracking-[.2em] text-teal">How it works</p><h2 className="mb-7 text-2xl font-bold">From intake to informed review</h2>
          <div className="grid gap-6 md:grid-cols-3">{['Tell us what you are experiencing', 'Receive a demo urgency assessment', 'A clinician reviews and decides next steps'].map((step, index) => <div key={step} className="border-t border-white/20 pt-5"><span className="mb-3 block text-3xl font-bold text-teal">0{index + 1}</span><p>{step}</p></div>)}</div>
          <p className="mt-9 max-w-3xl text-sm leading-6 text-slate-300">MediCore AI triage is a demonstration decision support tool. It does not diagnose or replace clinical judgment. If you believe you are experiencing a medical emergency, contact emergency services immediately.</p>
        </div>
      </section>
    </main>
    <footer className="px-5 py-8 text-center text-sm text-muted">© {new Date().getFullYear()} MediCore AI · For demonstration purposes</footer>
  </div>;
}

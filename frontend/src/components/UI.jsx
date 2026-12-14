import { motion, useReducedMotion } from 'framer-motion';

export function Button({ children, variant = 'primary', className = '', ...props }) {
  const base = 'inline-flex items-center justify-center gap-2 rounded-full px-6 py-3 text-sm font-semibold transition disabled:opacity-50';
  const variants = {
    primary: 'bg-blue text-white hover:bg-blue/90',
    teal: 'bg-teal text-navy hover:bg-teal/85',
    secondary: 'border border-slate-200 bg-white text-navy hover:bg-slate-50',
    ghost: 'text-blue hover:bg-light-blue',
  };
  return <button className={`${base} ${variants[variant]} ${className}`} {...props}>{children}</button>;
}

export function Card({ children, className = '' }) {
  const reduced = useReducedMotion();
  return <motion.div whileHover={reduced ? undefined : { y: -2 }} className={`rounded-card border border-slate-100 bg-white p-6 shadow-sm ${className}`}>{children}</motion.div>;
}

export function Field({ label, id, className = '', ...props }) {
  return <label className={`block text-sm font-semibold text-navy ${className}`} htmlFor={id}>
    <span className="mb-2 block">{label}</span>
    <input id={id} className="w-full rounded-field border border-slate-200 bg-white px-4 py-3 font-normal outline-none focus:border-teal" {...props} />
  </label>;
}

export function PanelState({ loading, error, empty, children }) {
  if (loading) return <div className="animate-pulse rounded-card bg-slate-100 p-8 text-muted" role="status">Loading…</div>;
  if (error) return <div className="rounded-card border border-red-200 bg-red-50 p-6 text-red-700" role="alert">{error}</div>;
  if (empty) return <div className="rounded-card border border-dashed border-slate-300 bg-white p-8 text-center text-muted">Nothing here yet.</div>;
  return children;
}

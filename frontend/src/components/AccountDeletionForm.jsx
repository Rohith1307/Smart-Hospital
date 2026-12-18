import { useState } from 'react';
import PasswordField from './PasswordField';

const reasons = [
  ['NO_LONGER_NEEDED', 'I no longer need this account'],
  ['PRIVACY', 'Privacy concerns'],
  ['DIFFICULT_TO_USE', 'Difficulty using the application'],
  ['SWITCHING_PROVIDER', 'Switching care providers'],
  ['OTHER', 'Other'],
];

export default function AccountDeletionForm({ onDelete, onCancel, subject = 'your account', passwordLabel = 'Your password' }) {
  const [reason, setReason] = useState('');
  const [otherReason, setOtherReason] = useState('');
  const [password, setPassword] = useState('');
  const [confirmed, setConfirmed] = useState(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  async function submit(event) {
    event.preventDefault();
    setError(''); setBusy(true);
    try { await onDelete({ reason, otherReason: reason === 'OTHER' ? otherReason.trim() : null, password }); }
    catch (requestError) { setError(requestError.message); }
    finally { setBusy(false); }
  }

  return <form onSubmit={submit} className="mt-5 space-y-5">
    <label className="block text-sm font-semibold">Why are you deleting {subject}?
      <select value={reason} onChange={(event) => setReason(event.target.value)} required className="mt-2 w-full rounded-field border border-slate-200 bg-[#dcebf0] px-4 py-3 font-normal text-navy">
        <option value="">Choose a reason</option>{reasons.map(([value, label]) => <option key={value} value={value}>{label}</option>)}
      </select>
    </label>
    {reason === 'OTHER' && <label className="block text-sm font-semibold">Tell us more
      <textarea value={otherReason} onChange={(event) => setOtherReason(event.target.value)} required minLength={10} maxLength={500} rows={3} placeholder="Share your reason (at least 10 characters)" className="mt-2 w-full rounded-field border border-slate-200 bg-[#dcebf0] px-4 py-3 font-normal text-navy" />
    </label>}
    <PasswordField id="confirm-account-deletion-password" label={passwordLabel} autoComplete="current-password" value={password} onChange={(event) => setPassword(event.target.value)} required />
    <label className="flex items-start gap-3 text-sm"><input type="checkbox" checked={confirmed} onChange={(event) => setConfirmed(event.target.checked)} required className="mt-1 h-4 w-4 shrink-0 accent-red-500" /><span>I understand that {subject} will no longer be able to sign in.</span></label>
    {error && <p role="alert" className="rounded-xl bg-red-900/30 p-3 text-sm text-red-100">{error}</p>}
    <div className="flex flex-wrap gap-3"><button type="submit" disabled={busy || !reason || !password || !confirmed || (reason === 'OTHER' && otherReason.trim().length < 10)} className="rounded-full bg-red-700 px-6 py-3 text-sm font-bold text-white hover:bg-red-600 disabled:opacity-50">{busy ? 'Deleting…' : 'Delete account'}</button>{onCancel && <button type="button" onClick={onCancel} disabled={busy} className="rounded-full border border-white/30 px-6 py-3 text-sm font-semibold">Cancel</button>}</div>
  </form>;
}

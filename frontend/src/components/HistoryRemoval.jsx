import { useState } from 'react';
import { Trash2 } from 'lucide-react';
import ConfirmDialog from './ConfirmDialog';
import api from '../services/api';

export default function HistoryRemoval({ path, label, all = false, count, onDone, explanation }) {
  const [confirming, setConfirming] = useState(false);
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');

  async function remove() {
    setBusy(true);
    setError('');
    try {
      await api.delete(path);
      setConfirming(false);
      onDone();
    } catch (requestError) { setError(requestError.message); }
    finally { setBusy(false); }
  }

  return <>
    <div>
      <button type="button" className="history-remove-button inline-flex items-center gap-2 rounded-full border px-4 py-3 text-sm font-semibold transition"
        disabled={busy || (all && !count)} onClick={() => setConfirming(true)}>
        <Trash2 size={16} /> {all ? 'Clear history' : 'Remove from history'}
      </button>
      {error && <p role="alert" className="mt-2 text-sm text-red-400">{error}</p>}
    </div>
    {confirming && <ConfirmDialog title={all ? `Clear ${label} history?` : `Remove ${label} from history?`}
      confirmLabel={busy ? 'Removing…' : all ? 'Clear history' : 'Remove'} onConfirm={busy ? undefined : remove}
      onCancel={() => { if (!busy) setConfirming(false); }}>
      {all ? `This will remove ${count} ${label} ${count === 1 ? 'record' : 'records'} from your history.` : 'This will remove the selected record from your history.'}
      {' '}{explanation || 'The underlying clinical record remains available to the care team. Removing it from history does not cancel treatment.'}
    </ConfirmDialog>}
  </>;
}

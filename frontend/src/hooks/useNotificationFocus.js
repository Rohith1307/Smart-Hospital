import { useEffect } from 'react';
import { useSearchParams } from 'react-router-dom';

export default function useNotificationFocus(data, prefix, { nearest = false, section } = {}) {
  const [params] = useSearchParams();
  const matchesSection = !section || params.get('section') === section;
  const at = Date.parse(params.get('at') || '');
  const closest = nearest && Number.isFinite(at) ? data
    ?.filter((record) => {
      const difference = at - Date.parse(record.createdAt);
      return difference >= 0 && difference < 5 * 60 * 1000;
    })
    .sort((a, b) => Date.parse(b.createdAt) - Date.parse(a.createdAt))[0] : null;
  const selectedId = matchesSection
    ? params.get('item') || String(closest?.id || '')
    : '';

  useEffect(() => {
    if (selectedId && data?.some((record) => String(record.id) === selectedId)) {
      document.getElementById(`${prefix}-${selectedId}`)?.scrollIntoView({ behavior: 'smooth', block: 'center' });
    }
  }, [data, prefix, selectedId]);

  return selectedId;
}

export function formatQueueElapsed(minutes) {
  const elapsed = Math.max(0, Math.floor(Number(minutes) || 0));
  const unit = (value, singular) => `${value} ${singular}${value === 1 ? '' : 's'}`;
  if (elapsed === 0) return 'less than 1 minute';
  if (elapsed < 60) return unit(elapsed, 'minute');

  const hours = Math.floor(elapsed / 60);
  const remainingMinutes = elapsed % 60;
  if (hours < 24) return `${unit(hours, 'hour')}${remainingMinutes ? `, ${unit(remainingMinutes, 'minute')}` : ''}`;

  const days = Math.floor(hours / 24);
  const remainingHours = hours % 24;
  return `${unit(days, 'day')}${remainingHours ? `, ${unit(remainingHours, 'hour')}` : ''}`;
}

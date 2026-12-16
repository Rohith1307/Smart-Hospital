const key = 'medicore_theme';
const choices = new Set(['light', 'dark', 'system']);
export const THEME_CHANGE_EVENT = 'medicore-theme-change';

export function getThemePreference() {
  const saved = localStorage.getItem(key);
  return choices.has(saved) ? saved : 'system';
}

export function applyThemePreference(preference) {
  const systemDark = window.matchMedia('(prefers-color-scheme: dark)').matches;
  document.documentElement.dataset.medicoreTheme = preference === 'system' ? (systemDark ? 'dark' : 'light') : preference;
  window.dispatchEvent(new Event(THEME_CHANGE_EVENT));
}

export function setThemePreference(preference) {
  if (!choices.has(preference)) return;
  localStorage.setItem(key, preference);
  applyThemePreference(preference);
}

export function initializeTheme() {
  applyThemePreference(getThemePreference());
  window.matchMedia('(prefers-color-scheme: dark)').addEventListener('change', () => {
    if (getThemePreference() === 'system') applyThemePreference('system');
  });
}

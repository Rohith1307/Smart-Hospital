/**
 * MediCore AI — Asset Index
 * Central import file for all static assets.
 * Update paths here if files are renamed/moved.
 *
 * PROVIDED BY PROJECT OWNER:
 *   hero-banner.png   — Landing page hero composite image
 *   medicore-logo.svg — Full logo with wordmark
 *   medicore-icon.svg — App icon / favicon
 */

// ── Brand ──────────────────────────────────────────────────────────────────
export { default as LogoFull } from './images/brand/medicore-logo.svg';
export { default as LogoIcon } from './images/brand/medicore-icon.svg';

// ── Hero ───────────────────────────────────────────────────────────────────
// The original owner-provided banner remains in the asset directory as a reference.

// ── Staff portraits (extracted/cropped from hero banner in Phase 4) ────────
// export { default as DoctorMale }    from './images/staff/staff-doctor-male.png';
// export { default as NurseFemale }   from './images/staff/staff-nurse-female.png';
// export { default as DoctorYoung }   from './images/staff/staff-doctor-young.png';

// ── Font CDN links (referenced in index.html <link> tags) ─────────────────
export const FONTS = {
  samsungSans: 'https://fonts.cdnfonts.com/css/samsung-sans-4',
  openSans:    'https://fonts.cdnfonts.com/css/open-sans',
};

// ── Brand colors (matches provided logo/icon palette) ─────────────────────
export const BRAND_COLORS = {
  navy:          '#0a1628',
  teal:          '#00b5d8',
  blue:          '#1a56db',
  gradientStart: '#0ea5e9',
  gradientEnd:   '#06b6d4',
  white:         '#ffffff',
  lightBlueBg:   '#e8f4fd',
};

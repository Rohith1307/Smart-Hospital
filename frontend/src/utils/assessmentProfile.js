const contextFields = [
  ['relevantHistory', 'medicalHistory'],
  ['allergies', 'allergies'],
  ['currentMedications', 'currentMedications'],
];

export function ageFromBirthDate(dateOfBirth, today = new Date()) {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(dateOfBirth || '')) return '';
  const [year, month, day] = dateOfBirth.split('-').map(Number);
  let age = today.getFullYear() - year;
  if (today.getMonth() + 1 < month || (today.getMonth() + 1 === month && today.getDate() < day)) age -= 1;
  return age >= 0 && age <= 150 ? String(age) : '';
}

export function assessmentDefaultsFromProfile(profile, today = new Date()) {
  if (!profile) return { values: {}, skipped: [] };
  const values = { age: ageFromBirthDate(profile.dateOfBirth, today) };
  const skipped = [];
  for (const [field, profileField] of contextFields) {
    const value = profile[profileField];
    if (typeof value !== 'string' || !value) continue;
    if (value.length <= 5000) values[field] = value;
    else skipped.push(field);
  }
  return { values, skipped };
}

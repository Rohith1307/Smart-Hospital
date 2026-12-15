import { test } from 'node:test';
import assert from 'node:assert/strict';
import { ageFromBirthDate, assessmentDefaultsFromProfile } from './assessmentProfile.js';

test('age changes on the birthday, not at the start of the year', () => {
  assert.equal(ageFromBirthDate('2000-12-16', new Date(2026, 11, 15)), '25');
  assert.equal(ageFromBirthDate('2000-12-16', new Date(2026, 11, 16)), '26');
});

test('saved care context is copied without truncation', () => {
  const profile = {
    dateOfBirth: '2000-12-16',
    medicalHistory: 'Long history',
    allergies: 'Pollen',
    currentMedications: 'None',
  };
  assert.deepEqual(assessmentDefaultsFromProfile(profile, new Date(2026, 11, 15)), {
    values: { age: '25', relevantHistory: 'Long history', allergies: 'Pollen', currentMedications: 'None' },
    skipped: [],
  });
});

test('oversized saved notes are flagged instead of silently cut off', () => {
  const result = assessmentDefaultsFromProfile({ medicalHistory: 'a'.repeat(5001) });
  assert.equal(result.values.relevantHistory, undefined);
  assert.deepEqual(result.skipped, ['relevantHistory']);
});

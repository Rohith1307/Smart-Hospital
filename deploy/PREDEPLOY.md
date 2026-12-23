# Predeployment review

The Railway demo is live. The completed review was pushed to `main` and checked against the public site using synthetic accounts.

## Completed locally

- React production build succeeds with Vite 8 and React Router 7.
- Frontend utility checks: 3 passed. Python AI service checks: 17 passed. Java backend checks: 77 passed, 7 skipped when run on the installed Java 25 with `-DargLine=-Dnet.bytebuddy.experimental=true`. The production image uses Java 21.
- Browser route checks at 320, 375, 768, and 1440 pixels covered the landing, registration, and patient, doctor, and nurse pages with mocked API responses. No horizontal overflow or missing page headings remained.
- Accessibility scan with axe-core on sampled public, patient, doctor, nurse, and admin pages at phone and desktop widths in light and dark themes returned no WCAG 2 A/AA or 2.1 A/AA violations after contrast and label fixes. This does not replace manual screen reader testing.
- The phone navigation header no longer clips sign-in controls. A closed mobile sidebar is removed from keyboard navigation; Escape closes it and restores focus to the menu button.
- Notification and theme buttons now have visible borders and a motion-aware hover/focus treatment in both themes.
- `npm audit` reports zero vulnerabilities for the frontend dependency tree after updating React Router and Vite.
- An isolated local end-to-end smoke check passed using synthetic patient, doctor, and nurse accounts plus a temporary admin account. It covered registration, approval, four role sign-ins, doctor scheduling with patient visibility and notification, patient assessment with nurse notification, consultation and prescription visibility, a Care Guide built-in reply, and a phone-sized browser sign-in and appointment notification link. The Java API used an in-memory H2 database, so these checks did not add test records to the live demo.
- The deployed Railway site passed its health check, browser checks at 390, 768, and 1440 pixels, patient registration and sign-in, admin approval of synthetic doctor and nurse accounts, doctor-created appointment visibility and patient notification, consultation and prescription visibility, nurse assessment notification, and a built-in Care Guide reply. The synthetic accounts were deleted after testing.

## Before the next public rollout

1. Test a real phone and tablet, including the calendar, touch menu, text zoom, and screen reader focus order. Browser emulation is helpful but cannot cover every device.
2. To provide hosted online Care Guide replies, deploy the optional private Python service and configure a **new** Groq key in Railway. The current Railway demo provides built-in replies through Java when Python AI is absent. Hosted AI availability also depends on the provider and Railway allowance.
3. To publish the frontend separately, follow [NETLIFY.md](NETLIFY.md), then add its HTTPS origin to Railway's CORS setting and retest sign-in and notifications.

Do not use real patient information in this demonstration deployment.

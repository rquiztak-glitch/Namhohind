# Namhohind Android Account & Security Integration Audit
Date: 30 December 2026
Repository: rquiztak-glitch/Namhohind
Branch: improvement/android-integration-audit
Scope: Static source review of Android wrapper and web account flow. No APK built, no device test, no production change.

## Executive summary
The Android application is a WebView wrapper around the live Namhohind website, not a separate native account implementation. Google OAuth and account/profile completion are handled by the website JavaScript. The native app receives the OAuth callback through the `namhohind://auth/callback` deep link and passes it into the web page's `handleNativeGoogleCallback()` function.

This means a safe guardian-consent and optional-profile update must be implemented consistently in the website and verified inside the Android WebView. A website-only visual change is not sufficient.

## Verified implementation facts
- MainActivity loads `https://namhohind.in/` in a WebView.
- The Android WebView enables JavaScript and DOM storage, disables file access and cleartext traffic, and adds the `NamhohindAndroid` user-agent marker.
- Google OAuth is opened externally through the Supabase authorize endpoint; callback is returned using the custom `namhohind://auth/callback` scheme.
- Native callback delivery calls the website's `handleNativeGoogleCallback()` JavaScript function.
- The website callback currently stores access/refresh tokens and calls `loadAccount()` immediately.
- `loadAccount()` currently routes a user to mandatory profile completion if name, DOB or phone is missing.
- Android's post-login device-security setup is currently disabled in `AppLockBridge` and the splash flow. This is separate from parental consent and must not be treated as a consent control.
- The Android manifest declares the custom callback as an exported browsable deep link and disables cleartext traffic.
- The WebView's trusted-host allowlist includes Namhohind, GitHub Pages, Google, and Supabase hosts. Supabase OAuth authorization is opened externally.

## Required Android parity for the future guardian-consent workflow
1. Keep public educational content available without login.
2. The website must return an authoritative account/consent state after OAuth callback; Android must not infer consent from local preferences, user-agent, or client-submitted fields.
3. If guardian verification is pending, expired, rejected or withdrawn, show the same pending/blocked state in WebView and web browsers; do not unlock account-only personal-data features.
4. Guardian verification must be completed through the server-side flow. A local Android dialog, checkbox, or stored preference is not proof of consent.
5. Support the same parent/guardian review, withdrawal, and deletion requests on Android as on web.
6. Preserve existing OAuth refresh, logout, account deletion and deep-link behavior.
7. Add Android regression tests for cold-start callback, warm-start callback, invalid/missing tokens, repeated callback delivery, expired sessions and switching accounts.
8. Revisit the WebView JavaScript bridge trust boundary. `addJavascriptInterface` exposes native methods to loaded web content; restrict navigation to the intended first-party app origin before enabling native bridges, and ensure third-party pages cannot inherit those bridges. Test redirects and nested frames.
9. Validate deep-link callback state/nonce and one-time use in the auth flow. Do not rely only on the custom URI scheme to establish that a callback belongs to the login attempt.

## Release test matrix
| Scenario | Expected result |
|---|---|
| Public visitor opens Android app | Public learning pages load without account |
| Adult Google login | Account loads and optional fields can remain blank once the approved flow ships |
| Minor without verified guardian consent | Public learning works; account personal-data features remain unavailable |
| Minor with valid verified consent | Account access follows server-authoritative consent state |
| Guardian withdraws consent | Child account personal-data processing is blocked according to approved policy |
| Expired/replayed callback | Rejected safely; no account state is activated |
| Untrusted web page attempts bridge access | Native bridge is unavailable |
| Account deletion | Website and Android session clear and server-side deletion is confirmed |

## Important limitations
- This was a static source review only. No emulator/physical-device tests or APK build were run.
- The Android project currently has no separate native account or consent module.
- No guardian-consent verification provider/method has been selected or validated against current Indian legal requirements.
- Do not implement or deploy a placeholder consent checkbox as a substitute for verification.
- Do not alter the current signup age gate until the approved server-side consent flow and test coverage are ready.

## Recommended next engineering action
After the guardian verification method and notice wording are approved, implement the server-side consent state machine first, then wire the website account lifecycle to it, and finally validate Android callback parity. Keep all changes in development branches and test against a non-production Supabase environment before release.

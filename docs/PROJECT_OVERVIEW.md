# Project overview

## Purpose

Namo Hind is an open-source educational project focused on India-related general knowledge and competitive-exam preparation. Its stated scope includes state-wise GK, Hindi and English learning material, exam-preparation resources, current-affairs resources, a web experience, and an Android project.

The project is intended to make structured learning resources easier to access. This overview describes repository intent; it does not claim that every planned feature is live or that a particular number of learners use the project.

## Main areas

- **Web experience:** the main entry point is `index.html`.
- **State-wise GK:** question data is maintained in `state-gk.js`.
- **Current affairs:** the repository includes an archive file named `current-affairs-2022.js`.
- **Supporting content:** additional material is kept under `content/`.
- **Android:** Android application source is kept under `android/`.
- **Database configuration:** database migrations and related configuration are kept under `supabase/`.
- **Automation:** GitHub Actions workflows are stored under `.github/workflows/`.

Refer to the current source tree when locating a particular feature; paths and implementation details can evolve.

## Development principles

1. **Accuracy:** prefer official and primary sources for factual educational material.
2. **Transparency:** distinguish verified facts from estimates, opinions, and content awaiting verification.
3. **Accessibility:** support readable layouts, keyboard navigation where applicable, and mobile use.
4. **Privacy and security:** do not expose secrets or collect unnecessary personal information.
5. **Maintainability:** favor focused changes, clear naming, and reviewable pull requests.
6. **Bilingual quality:** keep Hindi and English content clear and semantically consistent.

## Local web preview

From the repository root:

```bash
python -m http.server 8000
```

Then visit http://localhost:8000. Some functionality may require external services or configuration and may not work in a local static preview.

## Change lifecycle

1. A bug, content correction, or feature proposal is raised as an issue.
2. The proposed change is discussed and scoped.
3. A contributor submits a focused pull request against `main`.
4. Automated checks run where configured.
5. A maintainer reviews correctness, security, accessibility, and project fit.
6. Changes are revised if needed and merged by a maintainer.

A merged pull request indicates that a change was accepted into the repository; it does not by itself establish user adoption or independent validation.

## Evidence and project status

Use the repository's public issue tracker, pull requests, commit history, workflow results, and releases as verifiable development records. Do not describe visitors, active users, downloads, learning outcomes, or external adoption without reliable measurements or evidence.

## Further reading

- [README](../README.md)
- [Contributing](../CONTRIBUTING.md)
- [Content guidelines](CONTENT_GUIDELINES.md)
- [Security policy](../SECURITY.md)

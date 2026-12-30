# Contributing to Namo Hind

Thank you for considering a contribution to Namo Hind. Contributions from developers, educators, students, translators, and reviewers are welcome.

Please keep contributions respectful, evidence-based, accessible, and focused on improving the learning experience.

## Ways to contribute

- Report reproducible bugs, broken links, and accessibility problems.
- Suggest improvements to learning resources and the learning experience.
- Submit verified corrections to state-wise GK, exam, and current-affairs content.
- Improve Hindi-English clarity, consistency, and translation quality.
- Improve mobile usability, performance, security, and documentation.
- Propose code changes, tests, and improvements to the Android app.

For content-specific requirements, read [docs/CONTENT_GUIDELINES.md](docs/CONTENT_GUIDELINES.md).

## Before you start

1. Read the [README](README.md), [Code of Conduct](CODE_OF_CONDUCT.md), and relevant project documentation.
2. Search existing issues and pull requests to avoid duplicate work.
3. For a substantial change, open an issue first to discuss the problem and proposed approach.
4. Do not start work that depends on private credentials or data you do not have permission to use.

## Reporting a bug

Include as much of the following as possible:

- A clear, descriptive title.
- The page, feature, or Android screen affected.
- Device, operating system, and browser/app version.
- Steps to reproduce the problem.
- Expected result and actual result.
- Screenshots or a short recording, when safe and useful.
- Relevant console output or error messages, with secrets and personal data removed.

Check whether the issue is reproducible on the current deployed version and, where possible, on the latest `main` branch.

## Suggesting a feature

Explain:

- The user problem or learning need.
- Who would benefit and how.
- The proposed behavior.
- Any accessibility, privacy, content-maintenance, or compatibility implications.

A feature suggestion is not a commitment to implement it. Maintainers may ask for clarification or propose a smaller scope.

## Educational corrections

For a question or fact correction, provide:

1. The exact page, section, or question.
2. The current wording and answer.
3. The proposed corrected wording and answer.
4. A reliable source URL, preferably an official or primary source.
5. The publication or access date when the information is time-sensitive.

Do not submit unsupported guesses, copied question banks, or copyrighted material without permission. If a fact is disputed or uncertain, explain that rather than presenting it as settled.

## Pull request workflow

1. Fork the repository (for external contributors) or create a focused branch from the latest `main`.
2. Use a descriptive branch name, such as `fix/mobile-navigation`, `docs/content-guidelines`, or `content/verify-state-gk`.
3. Keep each pull request limited to one logical change.
4. Make changes in small, reviewable commits with clear messages.
5. Update documentation when behavior, setup, or project structure changes.
6. Test the affected pages or Android components.
7. Review your own diff for accidental changes, secrets, personal data, and generated build output.
8. Open a pull request against `main` and complete the pull request template or include the same information in the description.

A pull request should explain:

- **Why:** the problem or opportunity.
- **What:** the changes made.
- **Testing:** exact checks performed and their results.
- **Screenshots:** before/after images for material UI changes, where useful.
- **Limitations:** anything not tested or intentionally left out.

A maintainer may request revisions. Passing automated checks does not guarantee that a pull request will be merged.

## Testing expectations

### Website changes

- Preview the affected page locally using a static HTTP server.
- Check the affected flow on desktop and a mobile-sized viewport.
- Check browser-console errors and relevant navigation links.
- Verify that bilingual content remains readable and equivalent.

### Educational data changes

- Check question wording, answer, explanation, and source.
- Confirm that data formatting and JavaScript syntax remain valid.
- Check that the change does not create duplicate or inconsistent entries.

### Android changes

- Run the available Android unit tests and lint checks.
- Build the debug APK using the repository's Android workflow or documented local setup.
- Test the affected behavior on an emulator or physical device when possible.
- State clearly if device testing was not performed.

## Security and privacy

Never commit credentials, API keys, access tokens, service-role keys, passwords, private user data, or production database exports. Do not include personal information in screenshots or logs. Report suspected vulnerabilities privately using the instructions in [SECURITY.md](SECURITY.md), not in a public issue.

## Licensing and originality

The repository's original project code and documentation are licensed under the MIT License; see [LICENSE](LICENSE). By submitting a contribution, you confirm that you have the right to submit it and agree that, if accepted, it may be distributed under the repository's applicable license.

Third-party images, fonts, datasets, trademarks, and other assets may have separate terms. Clearly identify the source and license or permission for any third-party material. Do not assume that the MIT License covers materials owned by others.

## Review and communication

Maintainers review contributions for correctness, maintainability, accessibility, security, educational value, and project fit. Be constructive and patient during review. Please follow the [Code of Conduct](CODE_OF_CONDUCT.md).

Thank you for helping make Namo Hind more useful and reliable.

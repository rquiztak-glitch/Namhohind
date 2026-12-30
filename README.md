# Namo Hind

**Namo Hind** is an India-focused, open-source educational project for general knowledge and competitive-exam preparation. It brings together state-wise learning resources, Hindi and English question content, and an Android application.

- **Website:** https://namhohind.in
- **Source code:** https://github.com/rquiztak-glitch/Namhohind
- **Issues and feature requests:** https://github.com/rquiztak-glitch/Namhohind/issues

> The project is actively evolving. Check the live website and the current source before assuming that a planned, illustrated, or partially implemented feature is available to users.

## What the project aims to provide

- State-wise general knowledge resources for India.
- Bilingual (Hindi and English) learning material and question banks.
- Exam-preparation and current-affairs resources.
- A mobile-friendly web learning experience and an Android application.
- Public source code and a contribution process that welcomes educators, learners, and developers.

## Repository map

| Path | Purpose |
| --- | --- |
| `index.html` | Main website entry point |
| `state-gk.js` | State-wise GK question data |
| `current-affairs-2022.js` | Current-affairs archive data |
| `content/` | Supporting educational content |
| `android/` | Android application project |
| `supabase/` | Database migrations and related configuration |
| `.github/workflows/` | Automated website checks, deployment, and Android build workflows |
| `docs/` | Project and content documentation |

The repository may contain additional assets and supporting files. This table describes key areas, not an exhaustive file inventory.

## Run the website locally

The web project is primarily static HTML, CSS, and JavaScript. From the repository root, start a local static server:

```bash
python -m http.server 8000
```

Open http://localhost:8000 in a browser. If Python is unavailable, use another static HTTP server.

Some features may rely on external services or environment-specific configuration. A local preview may therefore differ from the deployed website.

## Development and quality checks

Before submitting a change:

1. Read [CONTRIBUTING.md](CONTRIBUTING.md).
2. Keep the change focused and avoid unrelated formatting or generated files.
3. Test the affected page or Android component on the relevant device or emulator.
4. Check browser-console output and affected links for web changes.
5. Run the repository's available automated checks. Pull requests and pushes to `main` run the **Site quality checks** workflow; Android changes also use the Android build workflow.
6. Describe what you tested and what remains untested in the pull request.

Automated checks do not replace manual browser, accessibility, content-accuracy, and device testing.

## Educational content standards

Accuracy matters more than volume. Prefer official or primary sources for government, examination, policy, and current-affairs facts. Include dates for time-sensitive claims, and provide a source when proposing a correction. See [docs/CONTENT_GUIDELINES.md](docs/CONTENT_GUIDELINES.md).

## Contributing

Bug reports, verified educational corrections, accessibility improvements, documentation, and code contributions are welcome. Read [CONTRIBUTING.md](CONTRIBUTING.md) before opening an issue or pull request. Please search existing issues first and provide enough detail for another person to reproduce or review your proposal.

## Security and community

- For responsible vulnerability reporting, follow [SECURITY.md](SECURITY.md). Do not publish exploitable details in public issues.
- Please follow the community expectations in [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md).
- For general help, see [SUPPORT.md](SUPPORT.md).

Never commit private keys, access tokens, service-role credentials, passwords, personal data, or other secrets.

## License and third-party materials

The project code is licensed under the MIT License; see [LICENSE](LICENSE). Third-party images, fonts, datasets, trademarks, and other materials may have separate licenses or restrictions. The MIT License does not automatically grant permission to reuse third-party material. Check and document the applicable terms before contributing or reusing assets.

## Project documentation

- [Project overview and development workflow](docs/PROJECT_OVERVIEW.md)
- [Educational content and sourcing guidelines](docs/CONTENT_GUIDELINES.md)
- [Contribution guide](CONTRIBUTING.md)
- [Security policy](SECURITY.md)
- [Support](SUPPORT.md)

# Namo Hind

Namo Hind is an India-focused educational and exam-preparation project. It brings together state-wise general knowledge, bilingual learning material, and resources intended to help learners explore topics relevant to competitive examinations.

**Website:** https://namhohind.in  
**Repository:** https://github.com/rquiztak-glitch/Namhohind

## Project scope

The repository currently includes:

- A web-based learning interface.
- State-wise GK content for Indian states.
- Hindi and English learning material in the question bank.
- Exam-preparation and current-affairs resources.
- An Android project and an APK build workflow.
- GitHub Pages deployment automation.

Features and content are being actively developed. Please verify current availability on the live website; repository assets or mock-ups do not necessarily mean a feature is live.

## Repository structure

| Path | Purpose |
|---|---|
| `index.html` | Main website entry point |
| `state-gk.js` | State-wise GK question data |
| `current-affairs-2022.js` | Current-affairs archive data |
| `content/` | Supporting educational content |
| `android/` | Android application project |
| `supabase/` | Database migrations and related configuration |
| `.github/workflows/` | Website deployment and Android build workflows |

## Run locally

The web project is primarily static HTML, CSS, and JavaScript. You can preview it with any local static web server.

For example, with Python installed:

```bash
python -m http.server 8000
```

Then open http://localhost:8000 in your browser.

Some functionality may depend on external services or configuration. Never commit private keys, access tokens, service-role credentials, or other secrets.

## Contributing

Bug reports, corrections to educational content, accessibility improvements, documentation, and code contributions are welcome. Please read [CONTRIBUTING.md](CONTRIBUTING.md) before opening an issue or pull request.

## Security

Please do not publish exploitable security details in public issues. Follow the private reporting guidance in [SECURITY.md](SECURITY.md).

## Content accuracy

Educational content can change and may contain errors. Please cross-check exam dates, eligibility, official notifications, and other time-sensitive facts with the relevant official authority. If you find an error, open an issue with the question, proposed correction, and a reliable reference.

## Project status

Namo Hind is maintained as an evolving project. The repository's issue tracker and pull requests are the source of truth for planned work and current development.

## License

The project code is licensed under the MIT License. See [LICENSE](LICENSE) for the full text. Third-party assets, images, fonts, datasets, and other materials may be subject to separate licenses or permissions; check their individual terms before reuse.

## Automated quality checks

Pull requests and pushes to `main` run the **Site quality checks** GitHub Actions workflow. It checks local file references used by HTML pages, validates sitemap URLs against repository files, confirms that robots.txt advertises the sitemap, and validates JavaScript syntax with Node.js. These checks are intentionally dependency-free and do not replace browser, accessibility, or manual content review.

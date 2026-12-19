# Changelog

All notable changes to this project are documented here.
Format: [Keep a Changelog](https://keepachangelog.com/en/1.1.0/). Versioning: [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [0.1.0] - 2026-12-19

### Added
- Initial Triplay project, based on NextPlayer (GPL-3.0): Videos browsing and playback.
- GitHub Actions workflow for `master` that builds, tests and lints, and signs release APKs from repository secrets.
- Release signing configuration driven by environment variables (no secrets in the repo).
- README, testing checklist, attribution notice and privacy note.

### Changed
- App renamed to Triplay with application ID `app.triplay` (Kotlin package names are unchanged for now).
- Version reset to 0.1.0 (versionCode 1).

### Removed
- Upstream publishing, version-bump and emulator-test workflows, Play Store metadata, funding and issue templates, and AI-agent notes.

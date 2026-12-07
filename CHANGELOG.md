# Changelog

All notable changes to DevLogAnalyzer will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project intends to adhere to [Semantic Versioning](https://semver.org/)
for published software releases.

## [Unreleased]

The project is establishing its V1 Java foundation and local automated
verification. No release has been published.

### Added

- Initialized the local Git repository with `main` as the primary branch.
- Established repository exclusion rules through `.gitignore`.
- Defined cross-platform Git file normalization through `.gitattributes`.
- Defined editor and formatting conventions through `.editorconfig`.
- Added the initial project README, including:
    - Project overview and objectives.
    - Planned capabilities.
    - Technology direction.
    - Conceptual architecture.
    - Seven-version development roadmap.
    - Testing and security principles.
- Added repository-level AI agent instructions through `AGENTS.md`.
- Established professional contribution guidelines through `CONTRIBUTING.md`.
- Added the initial repository security policy through `SECURITY.md`.
- Introduced this changelog to track notable project changes.
- Adopted the Apache License, Version 2.0 (`Apache-2.0`).
- Added the official `LICENSE` file and initial `NOTICE` file.

- Added the Java 21 Maven foundation, core models and application contracts.
- Added eight JUnit test suites with 193 passing tests in the validated build.
- Integrated JaCoCo reporting and blocking coverage checks (DEVLOG-QG-001).
- Added local coverage evidence and report validation through Maven Enforcer.
- Added a SpotBugs exclusion configuration as part of the test contribution.

### Changed

- Updated the README to reflect the adopted project license.
- Updated contribution terms to align with Apache License 2.0.
- Updated documentation references for contribution and security policies.

- Consolidated the development documentation around functional deliveries.
- Protected approved coverage thresholds against tested command-line overrides.
- Removed the unintended 10,000-byte coverage evidence/report size ceiling.

### Security

- Defined initial repository exclusion rules for sensitive and
  machine-specific files.
- Configured the local Git author identity to use a GitHub-provided
  private email address.
- Enabled GitHub account settings intended to protect private email
  addresses during command-line pushes.
- Documented requirements for secure file processing, input validation
  and resource limitations.
- Documented secret-management and log-privacy requirements.
- Established planned procedures for private vulnerability reporting
  and coordinated disclosure.
- Defined security requirements for future AI-assisted functionality.
- Documented expectations for security testing and responsible
  dependency management.

- Remediated the audited JaCoCo plugin dependency finding SCA-FIND-018
  with a plugin-scoped Plexus Utils override. This is not a global security certification.

---

No software release has been published yet.

Local automated testing is operational. Functional implementation,
CI enforcement and production deployment remain incremental work.

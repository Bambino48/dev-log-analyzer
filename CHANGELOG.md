# Changelog

All notable changes to DevLogAnalyzer will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project intends to adhere to [Semantic Versioning](https://semver.org/)
for published software releases.

## [Unreleased]

The project is establishing its V1 Java foundation and local automated
verification and continuous integration. No release has been published.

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
- Added a GitHub Actions CI workflow in PR #26, validated on Ubuntu 24.04
  with Java 21, Maven Wrapper, 193 tests and verification artifacts.
- Implemented the M02 filesystem adapter and application resource-limit
  exception, preserving the existing application ports.
- Added 128 automated tests covering bounded reading, resource limits,
  filesystem failures and native Linux security scenarios. The local
  Linux suite passed all 321 tests with no skips.

- Added explicit severity ordering and comparison operations to LogLevel.
- Added case-insensitive classification of canonical ASCII severity tokens.
- Added 73 additional automated test cases for the log-level contract.
- Added structured plain-text format recognition with strict timestamps,
  canonical severity tokens and preserved message content.
- Added 113 automated format recognition tests.
- Implemented PlainTextLogParser (ADP-003) using the existing LogParser port
  and explicit valid or malformed outcomes with physical line numbers.
- Added 52 automated parser contract and regression tests.
- Implemented AnalyzeLogsService with incremental valid, malformed and
  severity accounting, and LogAnalysisException for fatal I/O failures.
- Added 39 automated application and adapter-interaction tests.

### Changed

- Updated the README to reflect the adopted project license.
- Updated contribution terms to align with Apache License 2.0.
- Updated documentation references for contribution and security policies.

- Consolidated the development documentation around functional deliveries.
- Protected approved coverage thresholds against tested command-line overrides.
- Configured the active main ruleset to require the GitHub Actions quality
  check with strict branch freshness and no bypass actors.
- Removed the unintended 10,000-byte coverage evidence/report size ceiling.

### Security

- Reject partial analysis results after fatal failures, close owned readers
  deterministically and keep raw input out of aggregate results and primary
  I/O failure messages. Internal exception causes must not be rendered.

- Preserve fatal parser precondition failures and avoid raw message logging;
  successful parsing does not replace downstream output protection.

- Bound format recognition to 16384 UTF-16 code units, reject malformed
  physical lines and redact message content in diagnostic representations.

- Reject null, unsupported, oversized and non-ASCII severity tokens
  without exposing their contents or assigning a fallback severity.

- Added read-only regular-file validation, detectable symbolic-link and
  special-object rejection, strict UTF-8 decoding and bounded physical lines.
- Enforced the 100 MiB input budget during reading, including detection
  of growth after opening, and terminal failure after limit violations.
- Documented residual filesystem race risks; no atomic snapshot or
  comprehensive filesystem isolation is claimed.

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

Local automated testing and CI are operational. M02 was integrated
through PR #29 and its post-integration verification succeeded.
The original roadmap was restored through PR #30.

Step 24 was integrated through PR #31; post-integration CI succeeded.
Step 25 format recognition was integrated through PR #32; post-integration
CI succeeded. Step 27 parsing was integrated through PR #33; main CI
succeeded. Step 28 error handling is locally verified; contribution CI
and integration remain pending.
No production deployment is available.

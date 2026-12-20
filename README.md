# DevLogAnalyzer

> An engineering-driven log analysis platform, evolving from a Java
> command-line application into a secure, intelligent and production-ready
> observability solution.

![Project Status](https://img.shields.io/badge/status-in%20development-blue)
![Target Java](https://img.shields.io/badge/target%20Java-21-orange)
![Development Approach](https://img.shields.io/badge/approach-incremental-555555)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](LICENSE)

---

## Overview

DevLogAnalyzer is a software engineering project designed to explore,
build and progressively improve a platform for analyzing application
and system logs.

The project starts with a Java command-line application and evolves
through multiple development stages toward a web-based, real-time,
AI-assisted log analysis platform.

Its development emphasizes software architecture, maintainability,
performance, security, automated testing and operational reliability.

## Project Status

**Current status:** V1 — Step 28, error handling, locally verified; integration pending.

The Maven foundation, core models, application contracts, bounded UTF-8
filesystem adapter and steps 24, 25 and 27 are integrated in main.
The current contribution implements aggregate analysis orchestration and
recoverable malformed-line accounting.

Windows verification on 2026-12-19 discovered 598 tests: 589 passed,
nine were skipped, and none failed or produced errors. All 39 new tests
passed. Global instruction, line and branch coverage reached 99.35%,
99.45% and 98.46% respectively. Both new components achieved 100% on
applicable metrics. All mandatory quality gates passed.

Contribution CI and integration remain pending. Report generation,
output protection, multiline handling and CLI wiring remain future work.
No public release or production deployment exists.

Step 22 was completed on 2026-12-08: PR #26 merged and main push run
48061769828 succeeded. These results do not certify application security,
complete dependency compliance or protection against every build bypass.
See [development progress](docs/learning/PROGRESS.md) for the evidence and
remaining limitations.

## Problem Statement

Modern software systems generate significant amounts of logs.

These logs contain valuable information about application behavior,
system failures, security events and operational performance.

However, manual log analysis can become:

- Time-consuming.
- Difficult to reproduce.
- Inefficient for large files.
- Error-prone.
- Difficult to automate.
- Challenging when multiple log formats are involved.

DevLogAnalyzer aims to address these challenges through a progressively
developed set of log processing, analysis and visualization capabilities.

## Project Objectives

The primary objectives of DevLogAnalyzer are to:

- Build a reliable Java-based log analysis engine.
- Support structured and unstructured log processing.
- Extract useful information from application logs.
- Identify errors, warnings and recurring events.
- Generate meaningful analytical reports.
- Process larger datasets efficiently.
- Expose analysis capabilities through secure APIs.
- Provide an interactive web interface.
- Introduce real-time log analysis.
- Explore AI-assisted log interpretation.
- Establish production-oriented engineering practices.

## Planned Capabilities

| Capability                       | Target version | Status                                      |
| -------------------------------- | -------------- | ------------------------------------------- |
| Command-line application         | V1             | Foundation implemented                      |
| Log file ingestion               | V1             | Adapter integrated and verified             |
| Log parsing                      | V1             | Format and concrete parser integrated |
| Log level classification         | V1             | Domain classification integrated |
| Filtering and searching          | V1             | Planned                                     |
| Statistical analysis             | V1             | Basic aggregate accounting locally verified |
| Report generation                | V1             | Planned                                     |
| Performance optimization         | V2             | Planned                                     |
| Concurrent processing            | V2             | Planned                                     |
| REST API                         | V3             | Planned                                     |
| Authentication and authorization | V3             | Planned                                     |
| Persistent analysis data         | V3             | Planned                                     |
| Angular web interface            | V4             | Planned                                     |
| Interactive dashboards           | V4             | Planned                                     |
| Real-time log processing         | V5             | Planned                                     |
| AI-assisted analysis             | V6             | Planned                                     |
| Production deployment            | V7             | Planned                                     |

## Technology Stack

The following technologies represent the planned technical direction
of the project.

Technology choices may be refined through documented architectural
decisions as requirements evolve.

### Core Analysis Engine

| Technology    | Purpose                              |
| ------------- | ------------------------------------ |
| Java 21 LTS   | Core application development         |
| Maven         | Build and dependency management      |
| JUnit Jupiter | Automated testing                    |
| Maven Wrapper | Reproducible Maven invocation        |
| JaCoCo        | Coverage measurement and enforcement |
| Picocli       | CLI dependency                       |
| Git           | Source control                       |

### Backend Platform

| Technology      | Purpose                            |
| --------------- | ---------------------------------- |
| Spring Boot     | Backend application development    |
| Spring Security | Authentication and authorization   |
| PostgreSQL      | Persistent data storage            |
| REST            | Application programming interfaces |

### Web Application

| Technology   | Purpose                          |
| ------------ | -------------------------------- |
| Angular      | Frontend application development |
| TypeScript   | Type-safe frontend programming   |
| HTML and CSS | Web interface presentation       |

### Infrastructure and Operations

| Technology     | Purpose                             |
| -------------- | ----------------------------------- |
| GitHub Actions | Continuous integration and delivery |
| Docker         | Application containerization        |
| Linux          | Deployment environment              |

### Artificial Intelligence

AI-assisted analysis will be introduced in a later development stage.

The selection of AI providers, models and integration mechanisms will
be based on functional requirements, security, privacy, reliability
and operational constraints.

## Architecture

### Architectural Approach

DevLogAnalyzer follows an incremental architecture strategy.

The initial implementation will prioritize simplicity, modularity and
clear separation of responsibilities.

Additional architectural components will be introduced when justified
by functional or operational requirements.

The architecture will be guided by:

- Separation of concerns.
- SOLID principles where appropriate.
- Domain-oriented responsibilities.
- Explicit dependency boundaries.
- Testability.
- Security by design.
- Maintainability.
- Incremental scalability.
- Avoidance of unnecessary complexity.

### Planned V1 Logical Architecture

The following diagram represents a conceptual target for the first
version. It does not represent an implemented system.

```mermaid
flowchart TD
    USER["CLI User"] --> CLI["Command-Line Interface"]
    CLI --> APP["Analysis Application"]
    APP --> INPUT["File Input and Validation"]
    INPUT --> PARSER["Log Parsing"]
    PARSER --> ANALYSIS["Analysis Engine"]
    ANALYSIS --> REPORT["Report Generation"]
    REPORT --> OUTPUT["Console or Report Output"]
```

### Long-Term Architectural Vision

```mermaid
flowchart TD
    CLI["Command-Line Interface"]
    WEB["Angular Web Application"]
    API["Spring Boot REST API"]
    ENGINE["Core Analysis Engine"]
    DB[("PostgreSQL")]
    REALTIME["Real-Time Processing"]
    AI["AI-Assisted Analysis"]

    CLI --> ENGINE
    WEB --> API
    API --> ENGINE
    API --> DB
    REALTIME --> ENGINE
    AI --> ENGINE
```

The long-term architecture is a planning model rather than a finalized
implementation design.

Detailed architectural specifications will be introduced during the
appropriate development stages.

## Development Roadmap

DevLogAnalyzer is organized into seven progressive development versions.

| Version | Focus                             | Roadmap steps | Status      |
| ------- | --------------------------------- | ------------: | ----------- |
| V1      | Java CLI and core analysis engine |         01-50 | In progress |
| V2      | Performance and concurrency       |         51-72 | Planned     |
| V3      | Spring Boot backend               |        73-106 | Planned     |
| V4      | Angular web application           |       107-141 | Planned     |
| V5      | Real-time log processing          |       142-165 | Planned     |
| V6      | Artificial intelligence           |       166-190 | Planned     |
| V7      | DevOps and production readiness   |       191-225 | Planned     |

### V1 — Java CLI

The first version focuses on establishing a reliable foundation for
local log analysis.

- Repository and documentation foundations.
- Functional and technical requirements.
- Software architecture.
- Security analysis.
- Maven project configuration.
- Log ingestion and validation.
- Log parsing.
- Filtering and statistical analysis.
- Report generation.
- Command-line interface.
- Automated testing.
- Release preparation.

### V2 — Performance and Concurrency

Focuses on efficient processing, resource management, performance
measurement and concurrent execution.

### V3 — Spring Boot Backend

Introduces a secure backend platform, REST APIs, persistence and
application-level access controls.

### V4 — Angular Web Application

Introduces an interactive web interface for log analysis, reporting
and visualization.

### V5 — Real-Time Log Processing

Explores continuous log ingestion and real-time analytical capabilities.

### V6 — Artificial Intelligence

Explores supervised AI-assisted log interpretation, anomaly detection
and analytical assistance.

### V7 — DevOps and Production Readiness

Focuses on deployment, automation, observability, operational security
and production reliability.

## Repository Structure

Selected current paths (not an exhaustive inventory):

```text
dev-log-analyzer/
├── .github/
├── .mvn/
├── config/quality/
├── docs/
│   ├── architecture/overview.md
│   └── learning/PROGRESS.md
├── src/main/java/
├── src/test/java/
├── mvnw
├── mvnw.cmd
├── pom.xml
├── AGENTS.md
├── CHANGELOG.md
├── CONTRIBUTING.md
├── LICENSE
├── NOTICE
├── README.md
└── SECURITY.md
```

## Getting Started

### Development Prerequisites

Use Java 21 LTS, Git and the repository Maven Wrapper. Configure Java
at project level. Maven 3.10.2 was observed in the local validation.

On Linux, install `unzip` before invoking the Maven Wrapper. Its current
ZIP checksum must remain enabled; the shell wrapper can otherwise fall
back to a TAR archive with a different checksum. Run POSIX permission
tests as a non-root user on a native Linux filesystem.

### Build and Verify

Windows PowerShell:

```powershell
.\mvnw.cmd --batch-mode --no-transfer-progress --strict-checksums clean verify
```

Linux and macOS (Linux locally verified; macOS not yet verified):

```bash
./mvnw --batch-mode --no-transfer-progress --strict-checksums clean verify
```

Use `--offline` only when dependencies are cached. The local development
JAR is `target/dev-log-analyzer-0.1.0-SNAPSHOT.jar`. It is not a released
standalone distribution; no complete CLI workflow is claimed.

## Testing Strategy

Testing is an integral part of the development process.

The planned testing strategy includes:

| Test category     | Purpose                                       |
| ----------------- | --------------------------------------------- |
| Unit tests        | Validate isolated application components      |
| Integration tests | Validate component interactions               |
| Regression tests  | Detect unintended behavior changes            |
| Security tests    | Validate security requirements                |
| Performance tests | Measure resource usage and execution behavior |
| End-to-end tests  | Validate complete application workflows       |

The initial build quality toolchain is operational.

Maven Enforcer, Spotless, Checkstyle, PMD, and SpotBugs are integrated
into the Maven lifecycle.

The complete quality verification is performed through the `verify`
phase.

The approved local build policy DEVLOG-QG-001 requires bundle-level
instruction and line coverage of at least 95% and branch coverage of
at least 90%. The target is 100% where measurable. Maven Enforcer
protects these thresholds, rejects residual coverage evidence, requires
non-empty execution data and requires non-empty HTML and XML reports.
JaCoCo checks the thresholds during `verify`. Do not weaken the gates
or introduce unjustified exclusions. Use `clean verify` for full builds.

Reports: `target/coverage/jacoco/index.html` and `target/coverage/jacoco/jacoco.xml`.

See [Code Quality and Build Governance](docs/quality/code-quality.md)
for the configured tools, developer commands, validation evidence,
and known limitations.

The current test suite is locally validated; no performance benchmark
or complete application workflow is claimed.

### Log-Level Domain Contract

The domain supports six canonical severity levels:

| Level | Severity |
| --- | ---: |
| TRACE | 10 |
| DEBUG | 20 |
| INFO | 30 |
| WARN | 40 |
| ERROR | 50 |
| FATAL | 60 |

LogLevel exposes explicit ordering, inclusive and strict comparisons,
and case-insensitive recognition of canonical ASCII tokens.

Unknown or invalid tokens produce an empty Optional. Null comparison
arguments are rejected. Severity numbers are internal ordering values,
not external logging-protocol identifiers.

### Structured Plain-Text Format

The initial format is `<DATE> <TIME> <LEVEL> <MESSAGE>`. The
package-private `PlainTextLogFormat` validates strict local timestamps
(`uuuu-MM-dd HH:mm:ss`), canonical ASCII severity tokens and non-blank
messages. One ASCII space separates date and time; one or more separate
timestamp, severity and message. Separator spaces are consumed and the
remaining message is preserved. No timezone is inferred.

Recognition rejects malformed lines and unsupported formats without a
fallback severity. Input is bounded to 16384 UTF-16 code units. Null
and oversized input are precondition failures. Extracted fields are
not sanitized output; their diagnostic representation redacts messages.
`PlainTextLogParser` implements `LogParser`, returning `ParseResult.Valid`
with a `LogEntry` or `ParseResult.Malformed` with the original physical
line number. Null input and oversized content propagate precondition
failures. The adapter is stateless and performs no file I/O or logging.
Messages remain untrusted; output protection and CLI wiring remain
separate responsibilities.

### Analysis Orchestration and Failure Handling

`AnalyzeLogsService` implements `AnalyzeLogsUseCase` through injected
`LogSource` and `LogParser` ports. It reads incrementally, validates physical
line-number consistency, counts valid and malformed outcomes separately,
and aggregates severity counts only for valid entries. It returns an
`AnalysisResult` only after successful reading and resource closure.
Fatal I/O failures become `LogAnalysisException`; unexpected contract
failures propagate. The primary exception message is fixed, but internal
causes and suppressed exceptions must not be exposed to users. No raw
messages are emitted by this aggregate-only service.

## Security

DevLogAnalyzer adopts a security-by-design approach.

Log files must be treated as potentially sensitive and untrusted input.

The M02 adapter enforces a 100 MiB input limit, a 16384 UTF-16 code-unit
physical line limit and strict UTF-8 decoding. It rejects detectable
unsupported filesystem objects and opens files read-only. Filesystem
races remain possible; see SECURITY.md for restrictions.

Current and planned security considerations include:

- Input validation.
- File size restrictions.
- Safe file path handling.
- Protection against resource exhaustion.
- Safe processing of malformed input.
- Sensitive information protection.
- Secure configuration and secret management.
- Dependency vulnerability management.
- Authentication and authorization.
- Tenant and data isolation where applicable.
- Secure API design.
- Privacy-aware AI integration.

Real production logs, credentials, access tokens and confidential
datasets must not be committed to the repository.

Only reviewed synthetic or appropriately sanitized demonstration data
may be used in version-controlled examples.

See [SECURITY.md](SECURITY.md) for the project's security policy,
vulnerability reporting guidelines and security requirements.

GitHub private vulnerability reporting is enabled for the repository.
Use the reporting process defined in SECURITY.md for confidential
vulnerability disclosures.

## Engineering Practices

Use accelerated professional development: group related work into
functional deliveries with design, implementation, validation and delivery.
Consolidate related checks and avoid repeating validated audits unless
new evidence or affected dependencies justify them. Preserve security,
quality, authorization and required acceptance checkpoints. Historical
roadmap identifiers remain authoritative for traceability.

The project emphasizes:

- Small and traceable changes.
- Explicit architectural decisions.
- Meaningful automated tests.
- Secure development practices.
- Consistent coding conventions.
- Reproducible builds.
- Technical documentation.
- Dependency management.
- Continuous integration.
- Incremental delivery.

### Version Control

The project adopts GitHub Flow as its branching strategy.

The main branch is protected by an active GitHub Repository Ruleset.
Contributions follow a pull request-based workflow with squash merging
and no permanent bypass actors.

```text
main
  |
  +-- temporary development branch
         |
         +-- implementation
         +-- validation
         +-- signed commits
         +-- branch publication
         +-- pull request
         +-- review
         +-- squash merge into main
```

The initial branch protection configuration has been verified.
The step 22 contribution and post-merge CI workflow have been verified
within the recorded scope.

### Commit Conventions

The project adopts Conventional Commits.

Examples:

```text
feat: introduce log file ingestion
fix: handle malformed log entries
test: add parser unit tests
docs: update architecture documentation
refactor: simplify analysis pipeline
chore: configure development tooling
```

These examples illustrate the commit convention.

New contributor commits must be cryptographically signed.
The initial maintainer configuration uses SSH Ed25519 signing.

Local signature verification has been validated. Remote verification
and mandatory server-side signature enforcement remain subject
to operational validation.

Historical initialization commits are preserved without rewriting.

See CONTRIBUTING.md for the contribution and signing requirements.

### Versioning

Public releases will follow Semantic Versioning.

```text
MAJOR.MINOR.PATCH
```

The roadmap versions describe planned development stages. Release tags
will be assigned when corresponding software releases are available.

## Documentation

Available documentation:

- [Code Quality and Build Governance](docs/quality/code-quality.md)

Project documentation will be expanded progressively to include:

- Functional requirements.
- Technical specifications.
- Architectural diagrams.
- Architecture Decision Records.
- Security requirements.
- Testing strategies.
- API documentation.
- Deployment instructions.
- Operational procedures.

## Contributing

Contributions should follow the project's engineering, testing,
documentation and security requirements.

See [CONTRIBUTING.md](CONTRIBUTING.md) for contribution guidelines.

AI-assisted contributions must also respect the repository-level
instructions defined in [AGENTS.md](AGENTS.md).

The remote repository and its initial branch protection rules are
configured.

Contributors must use temporary branches, follow the pull request
template when available and comply with CONTRIBUTING.md.

The initial automated build quality gates are operational.

Contributors must satisfy the applicable Maven verification controls
and follow the requirements defined in
[Code Quality and Build Governance](docs/quality/code-quality.md).

Application testing and local coverage enforcement are operational.

### Continuous Integration

GitHub Actions runs `.github/workflows/ci.yml` on Ubuntu 24.04 with
Temurin Java 21 and Maven Wrapper 3.10.2. The required check is
`Java 21 - Build and Quality Gates`. The workflow executes
`./mvnw --batch-mode --no-transfer-progress clean verify` and retains
available verification reports for 14 days.

PR #26 run 48009357644 passed 193 tests and measured 100% for all six
JaCoCo metrics. Negative runs demonstrated test failure and an observed
merge block without the draft restriction. The active main ruleset
requires the check from GitHub Actions, strict freshness and no bypass
actors. PR #26 was integrated on 2026-12-08; main push run 48061769828
succeeded. M02 was integrated through PR #29 and main push run
49191727779 succeeded.

PR #30 restored the original roadmap and hardened Maven bootstrap.
Main push run 49946732362 succeeded on attempt 2 after an initial
HTTP 429 distribution-download failure.

PR #31 contribution run 49968938269 passed all 394 tests on Linux
with 100% instruction, line and branch coverage. Main push run
49971779494 succeeded on attempt 1. PR #32 contribution run 49990207405
passed all 507 tests with 100% instruction, line and branch coverage.
Main push run 49993164589 succeeded on attempt 1. PR #33 contribution
run 50185396442 passed all 559 tests with 100% instruction, line and
branch coverage. Main run 50306974578 succeeded on attempt 1. Step 28
contribution CI remains pending.
Additional test categories remain planned.

## License

DevLogAnalyzer is licensed under the Apache License, Version 2.0.

SPDX License Identifier: `Apache-2.0`

Copyright 2026 Ibrahim Bamba.

See the [LICENSE](LICENSE) file for the full license text.

See the [NOTICE](NOTICE) file for applicable attribution notices.

## Author

**Ibrahim Bamba**

GitHub: [Bambino48](https://github.com/Bambino48)

---

DevLogAnalyzer is being developed as a long-term software engineering
project with an emphasis on learning, practical implementation and
professional engineering standards.

### M02 Cross-Platform Validation Checkpoint

The final Windows verification on 2026-12-12 completed successfully
with 321 discovered tests, 312 passed, nine skipped, and no failures
or errors.

Global coverage was 99.0366% for instructions, 97.3214% for branches,
and 99.1870% for lines. All DEVLOG-QG-001 thresholds were met.

The earlier Linux verification completed with all 321 tests passing
and 100% coverage across all six JaCoCo counter types.

The hardened symbolic-link test revision was subsequently verified
on Windows and Linux on 2026-12-12. Both builds succeeded.

Windows recorded 312 passing tests and nine expected skips.
Linux recorded 321 passing tests, zero skips and 100% coverage
across all six JaCoCo counter types.

All 66 inventoried source and build configuration files matched
between both platforms and remained unchanged during verification.

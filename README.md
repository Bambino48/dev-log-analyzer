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

**Current status:** V1 — Java foundation and continuous integration validation.

The Maven project, core models, application contracts and startup
entry point are implemented. The local build produces a development JAR;
complete log ingestion, parsing and analysis workflows remain planned.
No public release, production deployment or public API is claimed.

The 11 original negative scenarios and three threshold override tests
passed during the local validation campaign. The final nominal build
passed on 2026-12-07 at 19:44:57 UTC (39.308 s), with 193 tests,
zero failures, errors or skips, and nine measurable JaCoCo classes.
The earlier measured baseline was 100% for all six JaCoCo metrics;
the final build log confirms thresholds, not exact final percentages.
Remaining limitations: negative testing of missing/empty final reports,
exhaustive execution-data/bytecode consistency, complete distribution
license compliance and PMD auxiliary-classpath warning. CI has been
validated on the contribution branch; integration into main and its push
trigger remain pending.
These results do not certify application security or all Maven bypasses.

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
| Log file ingestion               | V1             | Planned                                     |
| Log parsing                      | V1             | Planned                                     |
| Log level classification         | V1             | Severity model implemented; parsing planned |
| Filtering and searching          | V1             | Planned                                     |
| Statistical analysis             | V1             | Planned                                     |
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

### Build and Verify

Windows PowerShell:

```powershell
.\mvnw.cmd --batch-mode --no-transfer-progress --strict-checksums clean verify
```

Linux and macOS (Linux CI verified; macOS not yet verified):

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

## Security

DevLogAnalyzer adopts a security-by-design approach.

Log files must be treated as potentially sensitive and untrusted input.

The planned security considerations include:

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
Operational verification of the complete contribution workflow
is in progress.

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
actors. Workflow integration and the post-merge main run remain pending.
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

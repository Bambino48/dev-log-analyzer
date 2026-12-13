# Contributing to DevLogAnalyzer

Thank you for your interest in contributing to DevLogAnalyzer.

This document defines the engineering standards, contribution workflow
and quality requirements for the project.

All contributions should support the project's goals of reliability,
security, maintainability, testability and incremental development.

## 1. Project Status

DevLogAnalyzer is currently under active development.

The project follows a structured roadmap consisting of seven
progressive development versions.

Contributions must respect the current development stage and
previously approved architectural decisions.

Do not introduce functionality belonging to future roadmap stages
without maintainer approval.

The GitHub repository and its initial branch protection rules are
configured. Contributions must follow the protected GitHub workflow
described in this document.

Step 22 contribution and post-merge CI validation are complete.
Additional quality and security gates will be introduced progressively.

## 2. Contribution Principles

Contributions should follow these principles:

- Correctness before complexity.
- Security by design.
- Clear separation of responsibilities.
- Maintainable and readable code.
- Explicit technical decisions.
- Meaningful automated testing.
- Incremental implementation.
- Respect for existing architecture.
- Accurate technical documentation.
- Minimal unnecessary dependencies.

Prefer small and focused contributions over large changes that
combine unrelated responsibilities.

## 3. Before Contributing

Before starting a contribution:

1. Read the project README.
2. Review the current development roadmap.
3. Read the applicable contribution guidelines.
4. Review the repository security requirements.
5. Inspect the relevant existing implementation.
6. Check whether a related issue already exists.
7. Discuss significant changes with the maintainer.

When applicable, consult:

- `README.md`
- `AGENTS.md`
- `SECURITY.md`
- `CHANGELOG.md`
- `docs/learning/PROGRESS.md`
- Architecture documentation.
- Architecture Decision Records.

Some of these documents may not yet exist during repository
initialization.

## 4. Development Environment

### 4.1. Initial Requirements

The initial development environment targets:

- Java 21 LTS.
- Maven.
- Git.
- A compatible Java development environment.

The Maven Wrapper is configured. Use it for project verification.

### 4.2. Environment Configuration

Use project-specific configuration whenever possible.

Do not modify system-wide development settings as part of a
contribution without a documented reason.

Do not commit machine-specific configuration files.

Follow the repository conventions defined in:

- `.gitignore`
- `.gitattributes`
- `.editorconfig`

### 4.3. Build Instructions

The standard verification commands are:

Windows:

```powershell
.\mvnw.cmd clean verify
```

Linux and macOS:

```bash
./mvnw clean verify
```

Windows local verification and Linux CI verification have succeeded.
M02 also passed a native Linux WSL 2/ext4 build with all 321 tests and no
skips. Its final Windows build and contribution CI remain pending.
macOS execution remains unverified.

For Linux validation, install a native Java 21 JDK and `unzip`. Use the
repository Maven Wrapper, not a Windows Maven executable inherited in
WSL. Preserve the ZIP distribution SHA-256; do not disable verification
if the wrapper selects a different archive. Run as a non-root user on
a native filesystem for POSIX tests; `mkfifo` must be available. Keep
Windows and Linux build outputs separate. Do not silently accept skipped
security scenarios on the reference Linux environment.

Use a session-specific Java environment. An inherited JAVA_TOOL_OPTIONS
variable (even an empty one) can emit JVM diagnostics and invalidate the
isolated startup test. Remove it from the test session when appropriate;
do not change persistent system settings or weaken the startup contract.

Do not claim a successful build without executing the applicable
verification command.

## 5. Reporting Bugs

Use the project's GitHub issue tracker for non-sensitive bug reports.

A useful bug report should contain:

- A clear and descriptive title.
- A description of the observed behavior.
- The expected behavior.
- Steps to reproduce the problem.
- Relevant environment information.
- The affected application version, when available.
- Sanitized error messages.
- Relevant supporting information.

### Bug Report Example

```text
Title:
Unexpected failure when processing an empty log file

Environment:
Java 21
Windows or Linux
Application version, if available

Steps to reproduce:
1. Create an empty synthetic log file.
2. Execute the analysis command.
3. Observe the application behavior.

Expected behavior:
The application handles the empty file gracefully.

Actual behavior:
The application terminates unexpectedly.
```

Do not include credentials, production logs or confidential data
in public bug reports.

Security vulnerabilities should follow the private reporting
process described in the security policy.

## 6. Requesting Features

A feature request should explain:

- The problem to solve.
- The proposed behavior.
- The expected benefit.
- Relevant use cases.
- Possible alternatives.
- Security implications.
- Compatibility considerations.
- The appropriate roadmap stage.

A feature request does not automatically authorize implementation.

Significant architectural or functional changes require maintainer
approval before development begins.

## 7. Branching Strategy

DevLogAnalyzer adopts GitHub Flow as its collaborative branching
strategy.

The primary and only permanent development branch is:

```text
main
```

The standard contribution workflow is:

1. Start from a synchronized and clean main branch.
2. Create a focused temporary working branch.
3. Implement the approved change.
4. Execute relevant validation checks.
5. Create signed commits.
6. Publish the working branch.
7. Submit a pull request targeting main.
8. Review the complete diff and address review feedback.
9. Resolve required review conversations.
10. Merge after applicable approvals and required checks.
11. Delete the merged working branch and synchronize local main.

The main branch is protected by an active GitHub Repository Ruleset.

The initial protection policy requires:

- Pull requests before merging.
- Resolution of review conversations.
- Linear commit history.
- Squash merging.
- Protection against branch deletion.
- Protection against force pushes.

Direct pushes to main are prohibited by the standard contribution
workflow.

No permanent ruleset bypass actors are configured.

During individual development, independent approval is not required
by the initial review-count setting. Documented self-review remains
necessary and must not be represented as independent approval.

The active ruleset requires `Java 21 - Build and Quality Gates` from
GitHub Actions and an up-to-date contribution branch. No bypass actors
are configured. Mandatory server-side commit signature enforcement
remains pending; signed contributions are still required by project policy.

The initial repository setup was completed through a separate
approved initialization workflow. Historical initialization commits
must not be rewritten solely to introduce signatures.

Emergency corrections should follow the standard pull request
workflow whenever possible. Exceptional administrative changes
require documented justification, limited scope, restoration of
protections and verification of the restored configuration.

## 8. Branch Naming

Use descriptive branch names with an appropriate prefix.

| Prefix      | Purpose                          |
| ----------- | -------------------------------- |
| `feat/`     | New functionality                |
| `fix/`      | Bug fixes                        |
| `hotfix/`   | Urgent corrections               |
| `docs/`     | Documentation                    |
| `test/`     | Automated tests                  |
| `refactor/` | Internal restructuring           |
| `perf/`     | Performance improvements         |
| `chore/`    | General maintenance              |
| `ci/`       | Continuous integration           |
| `build/`    | Build configuration              |
| `security/` | Security improvements            |
| `spike/`    | Time-boxed technical exploration |

Examples:

```text
feat/log-file-ingestion
fix/malformed-log-handling
docs/analysis-architecture
test/parser-edge-cases
refactor/report-generation
perf/streaming-file-processing
chore/configure-development-tools
ci/java-verification
security/file-path-validation
```

Use lowercase English names and hyphens between words.

The standard branch naming format is:

```text
<type>/<description>
<type>/<issue-number>-<description>
```

Use a positive issue number when a relevant issue exists.
Keep branch descriptions focused and meaningful.

Avoid vague names such as `update`, `changes`, `new-feature`
or `final-version`.

Never include secrets or confidential information in branch names.

Exploratory spike branches are not automatically eligible for merging.
Their results must be reviewed before implementation is approved.

## 9. Commit Conventions

The project adopts Conventional Commits.

### 9.1. Commit Format

```text
<type>(<optional-scope>): <description>
```

Examples:

```text
feat(parser): support structured log entries
fix(cli): reject invalid command arguments
docs(readme): document project capabilities
test(parser): cover malformed timestamps
refactor(engine): simplify analysis workflow
perf(reader): reduce memory consumption
chore(build): configure Maven tooling
ci(build): introduce automated verification
```

### 9.2. Commit Types

| Type       | Purpose                         |
| ---------- | ------------------------------- |
| `feat`     | New functionality               |
| `fix`      | Bug correction                  |
| `docs`     | Documentation changes           |
| `style`    | Formatting-only changes         |
| `refactor` | Internal code restructuring     |
| `perf`     | Performance improvements        |
| `test`     | Test additions or modifications |
| `build`    | Build system changes            |
| `ci`       | Continuous integration changes  |
| `chore`    | General maintenance             |
| `revert`   | Revert a previous change        |

Security-related changes should use the appropriate commit type,
such as `fix` or `feat`, with a relevant scope.

### 9.3. Commit Guidelines

Commit messages should:

- Use a clear and concise description.
- Describe the purpose of the change.
- Use English.
- Avoid unrelated modifications.
- Represent a coherent unit of work.

Never include secrets or confidential information in commit messages.

Breaking changes must be clearly documented using the Conventional
Commits breaking-change notation when applicable.

### 9.4. Commit Signing

New contributor commits must be cryptographically signed.

The initial maintainer signing configuration uses a dedicated
SSH Ed25519 signing key and repository-local Git settings.

Contributors must:

- Protect private signing keys with appropriate access controls.
- Never commit private keys or passphrases.
- Verify signatures before publishing contributions.
- Register the appropriate public signing key with GitHub.
- Report suspected signing-key compromise promptly.

SSH signing is independent of GitHub transport authentication.
The initial repository uses HTTPS for GitHub communication.

Historical initialization commits are preserved without rewriting.

Local signature verification has been validated. GitHub verification
of ordinary contributor commits and mandatory server-side signature
enforcement remain subject to operational validation.

## 10. Pull Requests

Each pull request must describe a focused and reviewable contribution.

Use the repository pull request template located at:

```text
.github/pull_request_template.md
```

When the template is not automatically populated, use its contents
manually to prepare the pull request description.

### 10.1. Pull Request Content

A pull request should include:

- A summary of the change.
- The problem being addressed.
- Relevant issue references.
- Important implementation decisions.
- Security considerations.
- Executed validation checks.
- Actual test results.
- Known limitations.
- Relevant documentation changes.

### 10.2. Pull Request Example

```markdown
## Summary

Describe the implemented change.

## Motivation

Explain why the change is necessary.

## Changes

- Describe the first change.
- Describe the second change.

## Validation

Describe the commands that were executed and their actual results.

## Security Considerations

Describe applicable security requirements and risks.

## Documentation

Identify documentation updates.

## Known Limitations

Describe remaining limitations.

## Related Issues

Reference applicable issues.
```

### 10.3. Pull Request Requirements

Before submitting a pull request:

- Review the complete diff.
- Remove unrelated changes.
- Execute the applicable tests.
- Verify that sensitive files are not included.
- Update relevant documentation.
- Explain significant technical decisions.
- Identify unresolved problems.

Do not mark a pull request as ready when required validation
remains incomplete.

## 11. Code Review

Code review is intended to improve correctness, maintainability,
security and shared understanding.

Reviewers should evaluate:

- Functional correctness.
- Architectural consistency.
- Code readability.
- Separation of responsibilities.
- Error handling.
- Input validation.
- Security implications.
- Resource management.
- Test adequacy.
- Dependency impact.
- Documentation consistency.
- Backward compatibility where applicable.

Review feedback should be specific, constructive and technically
justified.

Distinguish blocking problems from optional improvements.

A successful automated build does not replace code review.

During individual development, the maintainer performs a documented
self-review before merging.

Self-review must not be represented as independent approval.

All required review conversations must be resolved before merging.

Use squash merging for accepted contributions.
Do not bypass branch protections to avoid review requirements.

## 12. Coding Standards

### 12.1. General Standards

Follow the applicable repository conventions and architecture.

Prefer:

- Meaningful identifiers.
- Small and focused methods.
- Explicit responsibilities.
- Appropriate encapsulation.
- Clear dependency boundaries.
- Predictable behavior.
- Appropriate immutability.
- Explicit exception handling.

Avoid unnecessary abstractions and speculative complexity.

### 12.2. Java Standards

The initial implementation targets Java 21.

Use Java language features when they provide clear engineering
benefits.

Prefer the standard library when it satisfies the requirements
without unnecessary complexity.

Use try-with-resources when managing applicable closeable
resources.

Do not introduce preview language features without approval.

### 12.3. Documentation Language

Use English for:

- Source code identifiers.
- Code comments.
- Commit messages.
- Primary repository documentation.
- Public technical documentation.

## 13. Testing Requirements

Every contribution should include appropriate validation.

New behavior should introduce relevant tests.

Bug fixes should include regression tests when practical.

The initial testing strategy prioritizes:

- Unit tests.
- Integration tests.
- Regression tests.
- Security-related negative tests.

Additional test categories will be introduced according to the
development roadmap.

Tests should be deterministic, repeatable and focused on
meaningful behavior.

Never remove or weaken tests merely to obtain a passing build.

Clearly distinguish tests that were executed from tests that
were only proposed or implemented.

## 14. Test Data and Fixtures

Use synthetic and reviewed test data.

Never commit:

- Real production logs.
- Personal or confidential datasets.
- Credentials.
- Authentication tokens.
- Private infrastructure information.

Byte-sensitive fixtures must preserve their intended content.

The reserved location for raw test fixtures is:

```text
src/test/resources/fixtures/raw/
```

Do not apply automatic formatting to byte-sensitive fixtures.

Follow the repository's exclusion rules when adding test files.

## 15. Security Requirements

Treat security as an integral part of every contribution.

### 15.1. Input and File Security

Treat all external input as untrusted.

Consider:

- Path traversal.
- Unauthorized file access.
- Malformed data.
- Excessive file sizes.
- Resource exhaustion.
- Unsafe temporary files.
- Invalid character encodings.
- Excessive line lengths.

Do not execute commands extracted from analyzed logs.

### 15.2. Secret Management

Never commit or expose:

- Passwords.
- API keys.
- Access tokens.
- Database credentials.
- Private keys.
- Confidential configuration values.

Example configuration files must contain synthetic values or
placeholders.

### 15.3. Vulnerability Reporting

Security vulnerabilities should not be disclosed through public
issues before an appropriate coordinated disclosure process.

Follow the project's `SECURITY.md` policy once it is available.

During repository initialization, contact the maintainer through
an appropriate private channel without disclosing sensitive
details publicly.

### 15.4. Security Controls

Do not disable security controls to make a contribution easier
to implement or to make tests pass.

Security-sensitive changes require appropriate validation.

## 16. Dependency Management

New dependencies must provide a justified benefit.

Before introducing a dependency, evaluate:

- Functional necessity.
- Runtime compatibility.
- Maintenance status.
- Known security vulnerabilities.
- License compatibility.
- Transitive dependencies.
- Performance impact.
- Operational complexity.
- Standard-library alternatives.

Document significant dependency decisions.

Do not introduce dependencies intended for future roadmap stages
without approval.

## 17. AI-Assisted Contributions

AI-assisted contributions are permitted when they respect the
repository's engineering and security requirements.

All applicable agent instructions are defined in `AGENTS.md`.

Contributors remain responsible for:

- Understanding generated code.
- Reviewing proposed changes.
- Validating security implications.
- Executing relevant tests.
- Correcting inaccurate generated content.
- Respecting repository authorization boundaries.

Do not submit AI-generated changes without appropriate review
and validation.

Do not provide confidential repository data, secrets or production
logs to unauthorized external AI services.

## 18. Quality Gates

The initial automated build quality gates are operational.

The detailed quality policy is defined in
[Code Quality and Build Governance](docs/quality/code-quality.md).

### 18.1. Operational Quality Controls

| Quality gate         | Tool             | Maven phase                           |
| -------------------- | ---------------- | ------------------------------------- |
| Build governance     | Maven Enforcer   | validate                              |
| Source formatting    | Spotless         | validate                              |
| Coding conventions   | Checkstyle       | validate                              |
| Java compilation     | Maven Compiler   | compile                               |
| Automated tests      | JUnit / Surefire | test                                  |
| Coverage evidence    | Maven Enforcer   | initialize / prepare-package / verify |
| Coverage thresholds  | JaCoCo           | verify                                |
| Source code analysis | PMD CLI          | verify                                |
| Bytecode analysis    | SpotBugs         | verify                                |

The configured quality controls must not be bypassed.

The approved local build policy DEVLOG-QG-001 requires bundle-level
instruction and line coverage of at least 95% and branch coverage of
at least 90%. The target is 100% where measurable. Maven Enforcer
protects these thresholds, rejects residual coverage evidence, requires
non-empty execution data and requires non-empty HTML and XML reports.
JaCoCo checks the thresholds during `verify`. Do not weaken the gates
or introduce unjustified exclusions. Use `clean verify` for full builds.

### 18.2. Mandatory Local Verification

Before submitting a pull request affecting Java sources, Maven
configuration, or quality tooling, run the complete verification.

Windows PowerShell:

    .\mvnw.cmd --batch-mode --no-transfer-progress --strict-checksums clean verify

Linux:

    ./mvnw --batch-mode --no-transfer-progress --strict-checksums clean verify

Use the offline option only when the required dependencies are
already available in the local cache.

Resolve applicable violations before requesting a pull request
review.

A successful package phase alone does not establish successful
quality verification.

### 18.3. Additional Quality Controls

The following controls will be introduced or strengthened according
to the project roadmap:

- Architecture verification.
- Additional security analysis.
- Additional cross-platform verification beyond the validated Windows
  and Linux environments.

The CI contribution workflow is operational: it runs the Maven Wrapper
`clean verify` on Ubuntu 24.04 with Java 21 and retains available reports
for 14 days. A successful required check is mandatory before merging.
Review CI failures rather than disabling controls. PR #26 was integrated
on 2026-12-08 and main push run 48061769828 succeeded. M02 CI is pending.

Do not claim that a planned control is operational before its
configuration and behavior have been verified.

Dependency security review and secret scanning requirements remain
applicable according to the project security policy.

Automated enforcement of these controls must not be claimed beyond
the verified capabilities of the repository and build environment.

Human review remains required according to the documented
contribution workflow.

### 18.4. Security and Exceptions

Do not disable configured quality gates or introduce broad
analysis exclusions merely to obtain a successful build.

Any proposed exception requires documented technical justification
and maintainer approval.

Security-related dependency overrides must be preserved until their
removal or replacement has been justified and validated.

Do not execute the Maven Site lifecycle or enable it in project
workflows while its documented security restriction remains active.

Generated reports, raw diagnostic logs, and local audit evidence
must not be committed.

A failed verification build must not be treated as a validated
release artifact.

## 19. Documentation Requirements

Update relevant documentation when a contribution changes:

- Functional behavior.
- Public interfaces.
- Configuration requirements.
- Architecture.
- Security requirements.
- Build instructions.
- Operational behavior.

Clearly distinguish implemented functionality from planned
functionality.

Do not publish unverified performance metrics, security claims
or test coverage results.

Significant architectural decisions should be recorded through
the project's approved decision-recording process.

## 20. Definition of Done

A contribution is complete when the applicable requirements below
have been satisfied.

### Implementation

- [ ] The approved requirements have been implemented.
- [ ] The architecture has been respected.
- [ ] The contribution is limited to its intended scope.
- [ ] Unrelated changes have been avoided.

### Testing

- [ ] Relevant tests have been implemented.
- [ ] Required tests have been executed.
- [ ] Test results have been reported accurately.
- [ ] Relevant regressions have been considered.

### Security

- [ ] Applicable security requirements have been considered.
- [ ] Sensitive information has not been exposed.
- [ ] Untrusted input is handled appropriately.
- [ ] Authorization boundaries have been respected.

### Documentation

- [ ] Relevant documentation has been updated.
- [ ] Significant technical decisions have been documented.
- [ ] Known limitations have been disclosed.

### Version Control

- [ ] The changes have been reviewed.
- [ ] Commit messages follow repository conventions.
- [ ] New contributor commits have valid signatures.
- [ ] Unrelated developer changes have been preserved.
- [ ] Required approvals have been obtained.
- [ ] Required review conversations have been resolved.
- [ ] The contribution is ready for squash merging.

Items that are not applicable or not yet verified must be
identified explicitly.

## 21. Release and Versioning

Public releases will follow Semantic Versioning.

Release identifiers use the following format:

```text
MAJOR.MINOR.PATCH
```

Release preparation should include:

- Verification of implemented functionality.
- Required automated tests.
- Security review.
- Documentation updates.
- Changelog updates.
- Maintainer approval.

Contributions do not automatically authorize release publication.

## 22. License and Contribution Terms

DevLogAnalyzer is licensed under the Apache License, Version 2.0.

SPDX License Identifier: `Apache-2.0`

See [LICENSE](LICENSE) for the complete license terms and
[NOTICE](NOTICE) for applicable attribution notices.

Unless explicitly stated otherwise, contributions intentionally
submitted for inclusion in the project are subject to the terms
of the Apache License, Version 2.0, in accordance with Section 5
of the license.

Contributors must ensure that they have the necessary rights
to submit their contributions.

Do not submit:

- Code that infringes third-party intellectual property rights.
- Confidential or proprietary code without authorization.
- Materials with incompatible licensing conditions.
- Third-party code without required attribution notices.
- Content for which the contributor lacks the necessary rights.

Third-party components must be evaluated for license compatibility
before integration.

Existing third-party copyright notices, license terms and required
attribution notices must be preserved.

Significant licensing decisions must be reviewed by the maintainer.

The project does not currently require a separate Contributor
License Agreement.

## 23. Final Principles

Contribute with care.

Keep changes focused.

Respect the architecture.

Protect sensitive information.

Verify actual behavior.

Document important decisions.

Prioritize maintainability, reliability and security over
artificial development speed.

### M02 Platform-Specific Security Tests

Review skipped test inventories rather than relying exclusively on
the Maven build exit code.

The hardened M02 revision achieved 321 passing tests on Linux
on 2026-12-12, with no failures, errors, or skips.

For this contribution, preserve that acceptance baseline.
Future contributions must satisfy their applicable test inventory
and security acceptance requirements.

Symbolic-link fixture creation failures must fail the affected tests
on Linux. Windows filesystem exceptions may conditionally skip
symbolic-link fixtures.

The four POSIX-specific scenarios are restricted to Linux.

Do not disable tests or weaken DEVLOG-QG-001 to obtain a successful
build.

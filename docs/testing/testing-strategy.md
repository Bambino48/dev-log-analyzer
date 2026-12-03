# DevLogAnalyzer - Testing Strategy

## 1. Document Information

| Property | Value |
| --- | --- |
| Project | DevLogAnalyzer |
| Development version | V1 |
| Document version | 1.0 |
| Roadmap step | 16 |
| Related issue | #8 |
| Status | Approved |
| Last updated | 2026-12-03 |

## 2. Purpose

This document defines the verification and testing strategy
for DevLogAnalyzer V1.

It establishes testing objectives, test categories, tools,
test organization, coverage targets, security verification,
performance verification and release quality gates.

The strategy supports requirements traceability and
evidence-based software acceptance.

Documented test obligations do not constitute executed
tests or demonstrated application quality.

## 3. Testing Objectives

| ID | Objective |
| --- | --- |
| TO-001 | Verify functional requirements |
| TO-002 | Verify non-functional requirements |
| TO-003 | Verify domain invariants |
| TO-004 | Verify technical processing constraints |
| TO-005 | Verify security controls |
| TO-006 | Detect software regressions |
| TO-007 | Verify architectural boundaries |
| TO-008 | Verify resource consumption limits |
| TO-009 | Verify Windows and Linux compatibility |
| TO-010 | Establish evidence-based release readiness |

Testing must prioritize meaningful behavioral verification
over the number of implemented test methods.

## 4. Testing Principles

| ID | Principle |
| --- | --- |
| TP-001 | Tests must be repeatable. |
| TP-002 | Tests must be independent where practical. |
| TP-003 | Tests must use deterministic input data. |
| TP-004 | Tests must contain meaningful assertions. |
| TP-005 | Security tests must use synthetic data. |
| TP-006 | Test resources must be released deterministically. |
| TP-007 | Failed tests must not be silently ignored. |
| TP-008 | Tests must not depend on unnecessary external services. |
| TP-009 | Test coverage must complement behavioral verification. |
| TP-010 | Regression tests must accompany relevant defect corrections. |

Tests must not claim guarantees that exceed the
verification actually performed.

## 5. Testing Scope

### 5.1. In Scope

V1 verification covers:

- Domain models and invariants.
- Statistical calculations.
- Incremental aggregation.
- Log parsing.
- Input file validation.
- UTF-8 decoding.
- Bounded reading.
- Keyword searching.
- Event filtering.
- Terminal rendering.
- Sensitive data redaction.
- Terminal control neutralization.
- Error handling.
- Process exit codes.
- Resource ownership.
- Architectural dependencies.
- Optional JSON report generation.
- Optional recurring error analysis.
- Optional time-range filtering.
- Build and dependency integrity.

### 5.2. Out of Scope

The following verification areas are reserved for
subsequent development versions:

- REST API integration.
- Browser-based user interface testing.
- Database integration.
- Distributed system testing.
- Authentication and authorization services.
- WebSocket integration.
- AI model evaluation.
- Production cloud infrastructure testing.

## 6. Testing Model

The project follows a risk-oriented test pyramid.

```mermaid
flowchart TD
    E2E["End-to-End Tests"]
    Integration["Integration Tests"]
    Unit["Unit Tests"]

    Unit --> Integration
    Integration --> E2E
```

Unit tests provide the main foundation.

Integration tests verify technical boundaries.

End-to-end tests verify representative complete user
operations.

Security, architecture and performance tests complement
these categories.

### 6.1. Indicative Distribution

| Category | Indicative proportion |
| --- | ---: |
| Unit tests | 70% |
| Integration tests | 20% |
| End-to-end tests | 10% |

These proportions are guidelines rather than mandatory
test-count requirements.

The actual distribution must reflect implementation
complexity and identified risks.

## 7. Test Categories

| ID | Category | Primary responsibility |
| --- | --- | --- |
| TCT-001 | Unit testing | Isolated component behavior |
| TCT-002 | Integration testing | Interactions between components |
| TCT-003 | End-to-end testing | Complete application operations |
| TCT-004 | Security testing | Threat mitigation verification |
| TCT-005 | Architecture testing | Dependency boundary verification |
| TCT-006 | Performance testing | Resource and processing behavior |
| TCT-007 | Regression testing | Prevention of recurring defects |
| TCT-008 | Acceptance testing | Requirements verification |
| TCT-009 | Portability testing | Supported operating systems |
| TCT-010 | Build verification | Compilation and dependency configuration |

A test may contribute to more than one verification
category.

## 8. Testing Tools

### 8.1. Core Toolchain

| Tool | Responsibility |
| --- | --- |
| JUnit Jupiter | Automated Java tests |
| JUnit parameterized tests | Data-driven test cases |
| Maven Surefire | Unit test execution |
| Maven Failsafe | Integration test execution when configured |
| JaCoCo | Code coverage measurement |
| GitHub Actions | Continuous integration |

The exact dependency and plugin versions will be
selected during Maven configuration.

### 8.2. Conditional Tools

| Tool | Potential responsibility |
| --- | --- |
| ArchUnit | Automated architecture rules |
| Mockito | Complex dependency simulation |
| JMH | Java performance benchmarking |

Additional tools must be justified by concrete
verification requirements.

Simple handwritten test doubles are preferred when
they provide sufficient behavior.

JMH is primarily associated with the V2 performance
development phase.

No additional dependency installation is authorized
by this document alone.

## 9. Test Organization

The planned test structure follows the architectural
package organization.

```text
src/
└── test/
    ├── java/
    │   └── io/github/bambino48/devloganalyzer/
    │       ├── domain/
    │       │   ├── model/
    │       │   └── analysis/
    │       ├── application/
    │       │   └── usecase/
    │       ├── adapter/
    │       │   ├── in/
    │       │   │   └── cli/
    │       │   └── out/
    │       │       ├── filesystem/
    │       │       ├── parsing/
    │       │       ├── reporting/
    │       │       └── security/
    │       ├── architecture/
    │       └── e2e/
    └── resources/
        └── fixtures/
            ├── valid/
            ├── malformed/
            ├── encoding/
            ├── security/
            └── reports/
```

Directories and test classes must be introduced
progressively.

Empty test packages are not required before the
associated implementation exists.

## 10. Test Naming Conventions

### 10.1. Test Classes

Unit test classes should use the following convention:

```text
<ComponentName>Test
```

Examples:

```text
LogEntryTest
LogLevelTest
AnalysisAccumulatorTest
PlainTextLogParserTest
```

Integration test classes should use:

```text
<ComponentName>IT
```

Examples:

```text
FileLogSourceIT
JsonReportWriterIT
DevLogApplicationIT
```

The Maven test execution configuration must explicitly
include the appropriate naming conventions.

### 10.2. Test Methods

Test method names must describe expected behavior.

Examples:

```text
shouldRejectNegativeLineNumber

shouldCountMalformedLinesSeparately

shouldPreserveExistingReport

shouldRedactRecognizedPassword
```

Names must remain understandable without inspecting
implementation details.

## 11. Test Design Techniques

| ID | Technique | Application |
| --- | --- | --- |
| TDT-001 | Equivalence partitioning | Supported and unsupported inputs |
| TDT-002 | Boundary value analysis | File, line and keyword limits |
| TDT-003 | Positive testing | Expected successful behavior |
| TDT-004 | Negative testing | Invalid or unsupported input |
| TDT-005 | Parameterized testing | Multiple equivalent input cases |
| TDT-006 | Invariant testing | Domain consistency |
| TDT-007 | Fault injection | Controlled technical failures |
| TDT-008 | Regression testing | Previously corrected defects |

### 11.1. Arrange, Act, Assert

Tests should use a clear structure:

```text
Arrange: Prepare inputs and dependencies.

Act: Execute the behavior under test.

Assert: Verify the expected outcome.
```

The structure may be expressed through readable method
organization rather than mandatory comments.

### 11.2. Boundary Value Analysis

For a configured maximum line length of 16384 UTF-16
code units, representative test boundaries include:

```text
16383
16384
16385
```

Equivalent boundary verification must be applied to
other security-sensitive resource limits.

## 12. Test Data Management

| ID | Rule |
| --- | --- |
| DATA-001 | Prefer synthetic test fixtures. |
| DATA-002 | Never commit real credentials. |
| DATA-003 | Avoid personal and production log data. |
| DATA-004 | Use controlled temporary directories. |
| DATA-005 | Preserve original fixture files. |
| DATA-006 | Generate large performance fixtures when required. |
| DATA-007 | Avoid committing unnecessarily large files. |
| DATA-008 | Clean up resources created by the current test. |
| DATA-009 | Use explicit character encoding. |
| DATA-010 | Document unusual fixture requirements. |

JUnit temporary-directory support should be used where
appropriate.

Security tests must not modify unrelated files or
operating system security configuration.

Filesystem race-condition tests must run within
isolated test locations.

## 13. Domain Testing Strategy

Domain tests must verify:

- Log entry construction constraints.
- Supported severity values.
- Immutable result representations.
- Non-negative counters.
- Correct severity aggregation.
- Correct malformed-line accounting.
- Percentage calculations.
- Empty-result behavior.
- Deterministic statistical ordering.
- Match summary invariants.

Domain tests must not require filesystem access,
network access or external frameworks.

Mutable collections must not expose internal state
through public result representations.

## 14. Application Testing Strategy

Application tests must verify:

- Use-case request validation.
- Incremental operation orchestration.
- Correct parser outcome handling.
- Search and filtering behavior.
- Output limit enforcement.
- Protected-message search behavior.
- Safe output boundary enforcement.
- Controlled error propagation.
- Deterministic resource closure.
- Incomplete-result reporting.

Application ports may be implemented by controlled
test doubles.

Tests must establish that the core application does
not require process termination or CLI-specific types.

## 15. Adapter Testing Strategy

### 15.1. Filesystem Adapter

Verify:

- Supported regular file handling.
- Missing and inaccessible input behavior.
- Unsupported filesystem object rejection.
- Actual byte-counting limits.
- Bounded line accumulation.
- LF and CRLF compatibility.
- Final unterminated lines.
- Strict UTF-8 decoding.
- Source file preservation.
- Resource closure.

Platform-specific cases must be reported accurately.

Unsupported test capabilities must not be silently
reported as successful verification.

### 15.2. Parsing Adapter

Verify:

- Supported timestamp syntax.
- Strict calendar validation.
- Supported severity levels.
- Case normalization.
- Required message content.
- Malformed input classification.
- Whitespace handling.
- Bounded processing behavior.

Parameterized tests should be used for representative
valid and invalid formats.

### 15.3. Reporting Adapter

Verify:

- Correct statistical rendering.
- Deterministic output ordering.
- UTF-8 report serialization.
- Existing destination protection.
- Failure handling.
- Safe incomplete-output behavior.

JSON export tests apply when the optional export
capability is implemented.

### 15.4. Security Adapter

Verify:

- Supported sensitive data recognition.
- Complete replacement of recognized secret values.
- Terminal control neutralization.
- Safe output representation construction.
- Failure without raw-content fallback.
- Bounded redaction processing.

### 15.5. CLI Adapter

Verify:

- Supported commands and options.
- Required arguments.
- Unknown command rejection.
- Invalid option combinations.
- Help behavior.
- Standard output and standard error separation.
- Process exit-code mapping.
- Paths containing spaces.

## 16. End-to-End Testing Strategy

End-to-end tests must exercise the application
through representative command-line operations.

| ID | Scenario |
| --- | --- |
| E2E-001 | Analyze a valid log file |
| E2E-002 | Analyze an empty file |
| E2E-003 | Analyze partially malformed input |
| E2E-004 | Filter events by severity |
| E2E-005 | Search for a literal keyword |
| E2E-006 | Search without matching events |
| E2E-007 | Reject an invalid command |
| E2E-008 | Reject a missing input file |
| E2E-009 | Display application help |
| E2E-010 | Protect sensitive terminal output |
| E2E-011 | Export an optional JSON report |
| E2E-012 | Handle an exceeded resource limit |

End-to-end verification must capture relevant output
streams and process exit codes.

External-process tests must use bounded execution
timeouts and controlled temporary resources.

## 17. Security Testing Strategy

The security testing strategy derives from:

- The V1 threat model.
- The security control registry.
- Abuse-case scenarios.
- Technical security constraints.

All applicable security verification obligations
SV-001 through SV-020 must be addressed.

### 17.1. Confidentiality Verification

Verify that recognized sensitive values are not
released through:

- Terminal output.
- Error diagnostics.
- Optional JSON reports.
- Raw-value keyword matching.
- Recurring aggregation keys.

Keyword matching must operate on protected messages
according to MIT-020.

### 17.2. Integrity Verification

Verify:

- Source file contents remain unchanged.
- Existing report destinations remain unchanged.
- Statistical accounting invariants hold.
- Incomplete reports are not presented as successful.
- Generated results remain consistent with input.

### 17.3. Availability Verification

Verify:

- Input byte limits.
- Physical line limits.
- Bounded matching output.
- Bounded aggregation.
- Controlled regex processing.
- Deterministic resource closure.

### 17.4. Security Failure Verification

Tests must establish that failed security operations
do not cause unsafe fallback behavior.

Raw sensitive messages must not be displayed after
protection failures.

Security verification results must distinguish
successful tests from skipped, unsupported and
unexecuted tests.

## 18. Architecture Verification

The dependency rules DEP-001 through DEP-012 and
the mandatory rules from ADR-002 must be verified.

Architecture verification must establish that:

- Domain code does not depend on adapters.
- Domain code does not depend on application code.
- Core code does not depend on CLI frameworks.
- Application code does not instantiate concrete adapters.
- Framework-specific types do not cross core boundaries.
- Bootstrap owns dependency assembly.
- Architectural cycles are prevented.
- Process termination remains at the entry point.

Initial checks may use controlled source inspection.

Automated architecture verification must be introduced
before final V1 acceptance.

ArchUnit may be selected if justified.

## 19. Performance and Resource Verification

### 19.1. Reference Environment

The reference verification environment uses:

- Java 21.
- A supported Windows or Linux environment.
- Synthetic local input files.
- A reference maximum Java heap of 256 MiB.

The Java heap setting does not limit total process
memory.

### 19.2. Planned Performance Checks

| ID | Verification | Expected outcome |
| --- | --- | --- |
| PERF-001 | Analyze a supported 100 MiB fixture | Complete within reference heap constraints |
| PERF-002 | Analyze increasing input sizes | No retention proportional to total event count |
| PERF-003 | Process an oversized physical line | Controlled resource-limit failure |
| PERF-004 | Exceed displayed match capacity | Bounded output with complete match count |
| PERF-005 | Exceed recurring aggregation capacity | Bounded state and incomplete-result indication |
| PERF-006 | Process adversarial synthetic text | No uncontrolled processing behavior |

Optional-feature checks apply when the corresponding
capabilities are implemented.

### 19.3. Measurement Policy

Performance evidence must identify:

- Operating system.
- Java runtime version.
- JVM arguments.
- Input characteristics.
- Test execution environment.
- Measured execution time.
- Relevant memory measurements.
- Observed failures or limitations.

Performance claims must not be based solely on
theoretical complexity.

### 19.4. Initial Engineering Targets

The initial proposed targets are:

- Successful analysis of a supported 100 MiB fixture
  with a reference maximum Java heap of 256 MiB.
- No unbounded retention of parsed events.
- No unbounded retention of matching events.
- Controlled rejection of resource-limit violations.
- Completion of reference performance verification
  within a documented test timeout.

An initial 120-second timeout is proposed for the
100 MiB reference performance test.

This timeout is a provisional test safety boundary,
not a guaranteed application throughput target.

It must be reviewed against practical measurements
before becoming a mandatory release threshold.

## 20. Code Coverage Strategy

JaCoCo will be used to measure code coverage when
introduced into the Maven build.

### 20.1. V1 Release Targets

| ID | Scope | Line coverage | Branch coverage |
| --- | --- | ---: | ---: |
| COV-001 | Overall application | 80% | 70% |
| COV-002 | Domain | 90% | 85% |
| COV-003 | Application | 85% | 80% |
| COV-004 | Security components | 90% | 85% |

These are approved minimum V1 release targets.

Coverage enforcement must be introduced progressively.

### 20.2. Coverage Interpretation

Coverage indicates which code was executed by tests.

It does not establish:

- Correct assertions.
- Complete requirement verification.
- Absence of vulnerabilities.
- Correct behavior under all possible inputs.
- Production readiness.

### 20.3. Coverage Governance

Coverage exclusions must be justified and documented.

Security-critical code must not be excluded merely to
improve reported coverage.

Artificial tests without meaningful assertions must
not be introduced solely to reach numerical targets.

A scope with no executable code must not be reported
as having achieved its coverage target.

## 21. Test Execution Strategy

### 21.1. Local Build Verification

The future Maven Wrapper commands are:

Windows:

```powershell
.\mvnw.cmd clean test
```

```powershell
.\mvnw.cmd clean verify
```

Linux:

```bash
./mvnw clean test
```

```bash
./mvnw clean verify
```

These commands become available after Maven Wrapper
configuration.

The verify lifecycle must include configured integration
tests and applicable quality checks.

Long-running performance checks may use a dedicated
verification profile.

### 21.2. Continuous Integration

GitHub Actions will automate appropriate verification
during step 22.

The planned workflow must support:

- Java 21 configuration.
- Controlled dependency resolution.
- Compilation.
- Unit tests.
- Integration tests where configured.
- Coverage generation.
- Appropriate quality checks.
- Verification result publication.

Windows and Linux verification must be supported before
final V1 release acceptance.

Existing repository security policies remain applicable.

## 22. Quality Gates

| ID | Gate |
| --- | --- |
| QG-001 | Compilation succeeds. |
| QG-002 | All mandatory applicable tests succeed. |
| QG-003 | Applicable release coverage targets are achieved. |
| QG-004 | Mandatory architecture rules are respected. |
| QG-005 | All Must requirements have verification evidence. |
| QG-006 | Applicable security controls have verification evidence. |
| QG-007 | No known unresolved release-blocking vulnerability remains. |
| QG-008 | Resource constraints are verified. |
| QG-009 | Windows and Linux compatibility is verified. |
| QG-010 | Documentation reflects implemented behavior. |
| QG-011 | Build reproducibility criteria are satisfied. |
| QG-012 | Residual risks have been documented and reviewed. |

Quality gates must be automated where practical.

A failed mandatory quality gate prevents release
acceptance.

Any proposed modification to a quality gate must be
documented and justified.

Reproducible build verification must distinguish
repeatable successful builds from byte-identical
artifact reproducibility.

The precise artifact reproducibility procedure will
be finalized during build configuration and packaging.

## 23. Test Result Lifecycle

| Status | Meaning |
| --- | --- |
| Planned | Verification obligation documented |
| Implemented | Test or procedure introduced |
| Passed | Expected behavior demonstrated |
| Failed | Expected behavior not demonstrated |
| Blocked | Verification cannot currently execute |
| Deferred | Explicitly postponed with justification |
| Not Applicable | Capability or condition does not apply |

A planned test must not be counted as passed.

A skipped test must not be counted as successful
verification.

Evidence must correspond to the relevant implementation
version.

## 24. Defect Management

When verification identifies a defect:

1. Record the observed behavior.
2. Identify the affected requirement or control.
3. Establish a reproducible scenario.
4. Determine the defect severity.
5. Correct the underlying cause.
6. Add a regression test where appropriate.
7. Re-execute affected verification.
8. Record the final result.

Security-sensitive defect details must follow the
repository security reporting policy.

Public test fixtures must not disclose real secrets.

## 25. Traceability and Evidence

The traceability matrix connects:

```text
Requirement
    -> Specification
    -> Architecture
    -> Planned verification
    -> Implemented test
    -> Execution result
    -> Evidence
```

Stable identifiers must be maintained.

Verification evidence may include:

- Automated test reports.
- Coverage reports.
- Architecture verification reports.
- Performance measurement reports.
- Continuous integration results.
- Documented manual verification.

A single verification may satisfy multiple obligations
when its assertions provide sufficient evidence.

## 26. Testing Strategy Acceptance

This document is accepted when:

- Testing objectives are defined.
- Test categories are established.
- Testing tools are justified.
- Test organization is documented.
- Security verification is traceable.
- Performance verification is defined.
- Coverage targets are proposed and reviewed.
- Quality gates are established.
- Defect handling is documented.
- The maintainer reviews and approves the strategy.

Approval establishes a testing plan.

It does not establish that the application has passed
its tests or satisfied its release quality gates.

## 27. References

- [Software requirements](../requirements/requirements.md)
- [Functional specifications](../requirements/functional-specifications.md)
- [Technical specifications](../requirements/technical-specifications.md)
- [Software architecture](../architecture/overview.md)
- [Threat model](../security/threat-model.md)
- [Security controls](../security/security-controls.md)
- [Traceability matrix](traceability-matrix.md)
- [Development progress](../learning/PROGRESS.md)

## 28. Revision History

| Version | Date | Description |
| --- | --- | --- |
| 1.0 | 2026-12-03 | Initial approved V1 testing strategy |

# DevLogAnalyzer - Verification Traceability Matrix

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

This document establishes traceability between software
requirements, planned verification scenarios, security
controls, architecture rules and release quality gates.

The matrix records verification obligations that must
be implemented and evaluated during V1 development.

All verification entries initially remain Planned.

No successful execution result is claimed.

## 3. Traceability Conventions

| Prefix | Meaning |
| --- | --- |
| FR | Functional requirement |
| NFR | Non-functional requirement |
| UC | Functional use case |
| SC | Functional acceptance scenario |
| TAS | Technical acceptance scenario |
| SV | Security verification obligation |
| MIT | Security mitigation |
| INV | Domain invariant |
| DEP | Architecture dependency rule |
| VFR | Functional requirement verification |
| VNFR | Non-functional requirement verification |
| VINV | Domain invariant verification |
| VDEP | Architecture dependency verification |
| E2E | End-to-end verification scenario |
| PERF | Performance verification |
| QG | Quality gate |
| COV | Coverage target |

Verification identifiers describe obligations rather
than mandatory one-to-one Java test methods.

Multiple assertions or test methods may be necessary
to satisfy one verification obligation.

## 4. Functional Requirements Traceability

| Requirement | Use case | Verification | Priority | Status |
| --- | --- | --- | --- | --- |
| FR-001 | UC-001 | VFR-001 | Must | Planned |
| FR-002 | UC-001 | VFR-002 | Must | Planned |
| FR-003 | UC-001 | VFR-003 | Must | Planned |
| FR-004 | UC-001 | VFR-004 | Must | Planned |
| FR-005 | UC-001 | VFR-005 | Must | Planned |
| FR-006 | UC-001 | VFR-006 | Must | Planned |
| FR-007 | UC-001 | VFR-007 | Must | Planned |
| FR-008 | UC-001 | VFR-008 | Must | Planned |
| FR-009 | UC-002 | VFR-009 | Must | Planned |
| FR-010 | UC-003 | VFR-010 | Must | Planned |
| FR-011 | UC-004 | VFR-011 | Should | Planned |
| FR-012 | UC-005 | VFR-012 | Should | Planned |
| FR-013 | UC-001 | VFR-013 | Must | Planned |
| FR-014 | UC-006 | VFR-014 | Should | Planned |
| FR-015 | UC-007 | VFR-015 | Must | Planned |
| FR-016 | UC-008 | VFR-016 | Must | Planned |
| FR-017 | UC-009 | VFR-017 | Must | Planned |
| FR-018 | UC-010 | VFR-018 | Must | Planned |

All Must requirements require successful verification
before V1 release.

Should requirements require verification when their
associated capabilities are included in the release.

The authoritative requirement priorities are maintained
in the software requirements document.

## 5. Functional Verification Registry

| ID | Verification obligation | Expected result |
| --- | --- | --- |
| VFR-001 | Supply a supported local log file | File is accepted and processed |
| VFR-002 | Supply valid and invalid input paths | Invalid inputs are rejected safely |
| VFR-003 | Process input incrementally | Complete input is not retained in memory |
| VFR-004 | Parse supported and malformed lines | Correct parse outcomes |
| VFR-005 | Process supported severity values | Correct severity classification |
| VFR-006 | Process valid and invalid timestamps | Strict timestamp validation |
| VFR-007 | Process representative synthetic events | Accurate event counts |
| VFR-008 | Calculate analysis statistics | Correct counters and percentages |
| VFR-009 | Filter selected severity values | Only matching events selected |
| VFR-010 | Search protected event messages | Correct literal matching without raw-secret matching |
| VFR-011 | Filter events by time range | Correct inclusive temporal filtering |
| VFR-012 | Analyze recurring protected errors | Correct bounded group counts |
| VFR-013 | Render terminal analysis results | Understandable and accurate output |
| VFR-014 | Export an analysis report | Valid UTF-8 JSON without unsafe overwrite |
| VFR-015 | Process malformed physical lines | Recoverable anomalies handled safely |
| VFR-016 | Request application help | Usage information without input processing |
| VFR-017 | Trigger supported execution outcomes | Correct process exit codes |
| VFR-018 | Process recognized sensitive patterns | Protected output without recognized raw values |

## 6. Non-Functional Requirements Traceability

| Requirement | Verification | Primary method | Status |
| --- | --- | --- | --- |
| NFR-001 | VNFR-001 | Performance and integration tests | Planned |
| NFR-002 | VNFR-002 | Security and negative tests | Planned |
| NFR-003 | VNFR-003 | Architecture review and runtime verification | Planned |
| NFR-004 | VNFR-004 | Architecture verification | Planned |
| NFR-005 | VNFR-005 | Independent component tests | Planned |
| NFR-006 | VNFR-006 | Windows and Linux verification | Planned |
| NFR-007 | VNFR-007 | Negative and integration tests | Planned |
| NFR-008 | VNFR-008 | CLI acceptance tests and review | Planned |
| NFR-009 | VNFR-009 | Domain and acceptance tests | Planned |
| NFR-010 | VNFR-010 | Build verification | Planned |
| NFR-011 | VNFR-011 | Architecture and contract verification | Planned |
| NFR-012 | VNFR-012 | Filesystem integrity tests | Planned |

## 7. Non-Functional Verification Registry

| ID | Verification obligation | Expected result |
| --- | --- | --- |
| VNFR-001 | Analyze increasing input sizes | Bounded processing state |
| VNFR-002 | Process hostile synthetic input | Controlled secure behavior |
| VNFR-003 | Inspect and execute local analysis | No intentional external data transmission |
| VNFR-004 | Inspect architectural responsibilities | Separation of concerns maintained |
| VNFR-005 | Execute independent component tests | Core components independently testable |
| VNFR-006 | Verify supported operating systems | Consistent supported behavior |
| VNFR-007 | Trigger invalid input and technical failures | Controlled failure without unsafe fallback |
| VNFR-008 | Review commands and diagnostics | Understandable user-facing behavior |
| VNFR-009 | Verify known statistical results | Accurate and deterministic calculations |
| VNFR-010 | Verify controlled Maven builds | Documented reproducible build process |
| VNFR-011 | Verify framework-independent contracts | Core reusable without CLI frameworks |
| VNFR-012 | Compare source contents before and after execution | Original source file preserved |

## 8. Functional Acceptance Scenario Mapping

| Scenario | Verification | Status |
| --- | --- | --- |
| SC-001 | VFR-001, VFR-004, VFR-008 | Planned |
| SC-002 | VFR-002, VFR-017 | Planned |
| SC-003 | VFR-007, VFR-008 | Planned |
| SC-004 | VFR-004, VFR-015 | Planned |
| SC-005 | VFR-002, VFR-017 | Planned |
| SC-006 | VFR-009, VFR-017 | Planned |
| SC-007 | VFR-010 | Planned |
| SC-008 | VFR-018 | Planned |
| SC-009 | VFR-014, SV-008 | Planned |
| SC-010 | VFR-016, VFR-017 | Planned |

## 9. Technical Acceptance Scenario Mapping

| Scenario | Verification | Status |
| --- | --- | --- |
| TAS-001 | VFR-001, VFR-004, VFR-008 | Planned |
| TAS-002 | VFR-004, VNFR-006 | Planned |
| TAS-003 | VFR-003, VFR-004 | Planned |
| TAS-004 | VFR-007, VFR-008, VFR-017 | Planned |
| TAS-005 | VFR-006, VFR-015 | Planned |
| TAS-006 | VFR-005, VFR-015 | Planned |
| TAS-007 | SV-004 | Planned |
| TAS-008 | SV-002 | Planned |
| TAS-009 | SV-003 | Planned |
| TAS-010 | SV-011 | Planned |
| TAS-011 | SV-009 | Planned |
| TAS-012 | VFR-017 | Planned |
| TAS-013 | SV-008 | Planned |
| TAS-014 | SV-007 | Planned |
| TAS-015 | SV-006 | Planned |
| TAS-016 | SV-011, PERF-005 | Planned |
| TAS-017 | VFR-017 | Planned |
| TAS-018 | PERF-001 | Planned |
| TAS-019 | SV-001, VNFR-012 | Planned |
| TAS-020 | VFR-014 | Planned |

## 10. Security Verification Mapping

| Verification | Control | Primary method | Status |
| --- | --- | --- | --- |
| SV-001 | MIT-001 | Filesystem integrity comparison | Planned |
| SV-002 | MIT-002 | Input byte boundary tests | Planned |
| SV-003 | MIT-003 | Physical line boundary tests | Planned |
| SV-004 | MIT-004 | Invalid encoding tests | Planned |
| SV-005 | MIT-005 | Adversarial synthetic parsing tests | Planned |
| SV-006 | MIT-006 | Sensitive data redaction tests | Planned |
| SV-007 | MIT-007 | Terminal control neutralization tests | Planned |
| SV-008 | MIT-008 | Exclusive creation integration tests | Planned |
| SV-009 | MIT-009 | Filesystem object validation tests | Planned |
| SV-010 | MIT-010 | Platform-specific filesystem tests and review | Planned |
| SV-011 | MIT-011 | Resource and aggregation boundary tests | Planned |
| SV-012 | MIT-012 | Domain invariant tests | Planned |
| SV-013 | MIT-013 | Dependency and build review | Planned |
| SV-014 | MIT-014 | Sensitive diagnostic tests | Planned |
| SV-015 | MIT-015 | Resource closure and failure tests | Planned |
| SV-016 | MIT-016 | Partial-processing failure tests | Planned |
| SV-017 | MIT-017 | Runtime privilege verification | Planned |
| SV-018 | MIT-018 | Network dependency review and runtime checks | Planned |
| SV-019 | MIT-019 | Output and documentation review | Planned |
| SV-020 | MIT-020 | Protected-message search and grouping tests | Planned |

The planned verification methods must be refined
when concrete security implementations are introduced.

## 11. Threat Coverage Mapping

| Threat | Planned verification |
| --- | --- |
| THR-001 | SV-001 |
| THR-002 | SV-002 |
| THR-003 | SV-003 |
| THR-004 | SV-004 |
| THR-005 | SV-003, SV-005 |
| THR-006 | SV-006, SV-014 |
| THR-007 | SV-006, SV-014 |
| THR-008 | SV-007 |
| THR-009 | SV-008 |
| THR-010 | SV-009, SV-010 |
| THR-011 | SV-010 |
| THR-012 | SV-011 |
| THR-013 | SV-012 |
| THR-014 | SV-013 |
| THR-015 | SV-014 |
| THR-016 | SV-015 |
| THR-017 | SV-016 |
| THR-018 | SV-017 |
| THR-019 | SV-019 |
| THR-020 | SV-019 |
| THR-021 | SV-018 |
| THR-022 | SV-020 |

Threat coverage indicates that a verification obligation
has been identified.

It does not establish that the corresponding threat
has been eliminated or sufficiently mitigated.

## 12. Abuse-Case Verification Mapping

| Abuse case | Verification | Status |
| --- | --- | --- |
| ABU-001 | SV-002 | Planned |
| ABU-002 | SV-003 | Planned |
| ABU-003 | SV-004 | Planned |
| ABU-004 | VFR-004, VFR-015, SV-012 | Planned |
| ABU-005 | SV-007 | Planned |
| ABU-006 | SV-006 | Planned |
| ABU-007 | SV-008 | Planned |
| ABU-008 | SV-009 | Planned |
| ABU-009 | SV-011 | Planned |
| ABU-010 | SV-016 | Planned |
| ABU-011 | SV-014 | Planned |
| ABU-012 | SV-005 | Planned |
| ABU-013 | SV-020 | Planned |

## 13. Domain Invariant Verification

| Invariant | Verification | Expected result |
| --- | --- | --- |
| INV-001 | VINV-001 | Non-positive line numbers rejected |
| INV-002 | VINV-002 | Null timestamps rejected |
| INV-003 | VINV-003 | Unsupported or null severity rejected |
| INV-004 | VINV-004 | Null and blank messages rejected |
| INV-005 | VINV-005 | Negative statistical counters rejected |
| INV-006 | VINV-006 | Line accounting remains consistent |
| INV-007 | VINV-007 | Severity totals match valid entries |
| INV-008 | VINV-008 | Percentages remain within valid bounds |
| INV-009 | VINV-009 | Displayed matches do not exceed total matches |
| INV-010 | VINV-010 | Internal mutable state is not exposed |

All domain invariant verifications initially remain
Planned.

## 14. Architecture Dependency Verification

| Dependency rule | Verification | Expected result |
| --- | --- | --- |
| DEP-001 | VDEP-001 | Domain independent of application and adapters |
| DEP-002 | VDEP-002 | Domain independent of bootstrap |
| DEP-003 | VDEP-003 | Domain independent of external frameworks |
| DEP-004 | VDEP-004 | Application uses domain through permitted dependencies |
| DEP-005 | VDEP-005 | Application owns its ports |
| DEP-006 | VDEP-006 | Application does not depend on concrete adapters |
| DEP-007 | VDEP-007 | Driving adapters respect application contracts |
| DEP-008 | VDEP-008 | Driven adapters implement owned contracts |
| DEP-009 | VDEP-009 | Adapters independent of bootstrap |
| DEP-010 | VDEP-010 | Bootstrap owns dependency assembly |
| DEP-011 | VDEP-011 | No prohibited architectural cycles |
| DEP-012 | VDEP-012 | Framework-specific types remain outside core contracts |

Architecture checks must also verify the mandatory
rules ADR2-R001 through ADR2-R010.

All architecture verifications initially remain
Planned.

## 15. End-to-End Verification Mapping

| Scenario | Related verification | Status |
| --- | --- | --- |
| E2E-001 | VFR-001, VFR-008 | Planned |
| E2E-002 | VFR-007, VFR-008 | Planned |
| E2E-003 | VFR-004, VFR-015 | Planned |
| E2E-004 | VFR-009 | Planned |
| E2E-005 | VFR-010 | Planned |
| E2E-006 | VFR-010 | Planned |
| E2E-007 | VFR-017 | Planned |
| E2E-008 | VFR-002, VFR-017 | Planned |
| E2E-009 | VFR-016 | Planned |
| E2E-010 | VFR-018, SV-006, SV-007 | Planned |
| E2E-011 | VFR-014, SV-008 | Planned |
| E2E-012 | SV-002, SV-003 | Planned |

## 16. Performance Verification Mapping

| Verification | Related obligations | Status |
| --- | --- | --- |
| PERF-001 | NFR-001, TAS-018 | Planned |
| PERF-002 | NFR-001, FR-003 | Planned |
| PERF-003 | MIT-003, TAS-009 | Planned |
| PERF-004 | MIT-011, TAS-010 | Planned |
| PERF-005 | MIT-011, TAS-016 | Planned |
| PERF-006 | MIT-005, SV-005 | Planned |

Performance measurements must identify the reference
execution environment and applicable limits.

No performance benchmark has been executed at the
time of initial document creation.

## 17. Quality Gate Traceability

| Gate | Required evidence | Status |
| --- | --- | --- |
| QG-001 | Successful compilation report | Planned |
| QG-002 | Successful applicable test reports | Planned |
| QG-003 | Coverage reports satisfying approved thresholds | Planned |
| QG-004 | Architecture verification evidence | Planned |
| QG-005 | Successful mandatory requirement verification | Planned |
| QG-006 | Applicable security verification evidence | Planned |
| QG-007 | Dependency and vulnerability review evidence | Planned |
| QG-008 | Resource verification results | Planned |
| QG-009 | Windows and Linux verification results | Planned |
| QG-010 | Documentation and implementation review | Planned |
| QG-011 | Build reproducibility evidence | Planned |
| QG-012 | Documented residual risk review | Planned |

## 18. Verification Evidence Registry

Verification records should contain:

| Field | Description |
| --- | --- |
| Verification ID | Stable verification identifier |
| Requirement or control | Related obligation |
| Implementation reference | Relevant source or component |
| Test reference | Automated test or manual procedure |
| Commit | Verified implementation version |
| Environment | Relevant execution environment |
| Result | Actual verification status |
| Evidence | Report or recorded observation |
| Date | Verification execution date |
| Notes | Limitations or follow-up actions |

Evidence records must be populated progressively.

An evidence reference must not be invented when
verification has not been executed.

## 19. Initial Coverage Summary

| Category | Documented obligations |
| --- | ---: |
| Functional requirements | 18 |
| Non-functional requirements | 12 |
| Functional acceptance scenarios | 10 |
| Technical acceptance scenarios | 20 |
| Security verification obligations | 20 |
| Threat mappings | 22 |
| Abuse-case mappings | 13 |
| Domain invariant verifications | 10 |
| Architecture dependency verifications | 12 |
| End-to-end scenarios | 12 |
| Performance verifications | 6 |
| Quality gates | 12 |

These counts describe traceability coverage.

They must not be interpreted as the number of Java
test methods or successful tests.

### 19.1. Execution Status

| Indicator | Initial value |
| --- | ---: |
| Implemented Java tests | 0 |
| Executed application tests | 0 |
| Successful application tests | 0 |
| Verified application security controls | 0 |
| Completed performance benchmarks | 0 |

Code coverage is not yet applicable because the
application implementation has not started.

## 20. Traceability Maintenance

The matrix must be updated when:

- Requirements change.
- New technical decisions affect verification.
- Security controls are introduced or modified.
- Architecture rules change.
- Tests are implemented.
- Verification results become available.
- Optional features are included or deferred.
- Defects introduce new regression obligations.

Stable identifiers must remain traceable.

Historical verification evidence must not be presented
as current evidence after relevant implementation
changes without appropriate reassessment.

## 21. Acceptance Criteria

This matrix is accepted when:

- All 18 functional requirements are mapped.
- All 12 non-functional requirements are mapped.
- All functional acceptance scenarios are referenced.
- All technical acceptance scenarios are referenced.
- All security controls have verification mappings.
- All registered threats have planned verification.
- All abuse cases have verification mappings.
- Domain invariants are traceable.
- Architecture rules are traceable.
- Quality gates have evidence requirements.
- Initial execution status is represented accurately.
- The maintainer reviews and approves the matrix.

Matrix acceptance establishes planned traceability,
not successful runtime verification.

## 22. References

- [Software requirements](../requirements/requirements.md)
- [Functional specifications](../requirements/functional-specifications.md)
- [Technical specifications](../requirements/technical-specifications.md)
- [Software architecture](../architecture/overview.md)
- [Threat model](../security/threat-model.md)
- [Security controls](../security/security-controls.md)
- [Testing strategy](testing-strategy.md)
- [Development progress](../learning/PROGRESS.md)

## 23. Revision History

| Version | Date | Description |
| --- | --- | --- |
| 1.0 | 2026-12-03 | Initial approved V1 verification traceability matrix |

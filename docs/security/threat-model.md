# DevLogAnalyzer - Threat Model

## 1. Document Information

| Property            | Value                            |
| ------------------- | -------------------------------- |
| Project             | DevLogAnalyzer                   |
| Development version | V1                               |
| Document version    | 1.0                              |
| Roadmap step        | 15                               |
| Related issue       | #7                               |
| Status              | Approved                         |
| Last updated        | 2026-12-03                       |
| Methodology         | STRIDE and risk-based assessment |

## 2. Purpose

This document identifies security threats affecting
DevLogAnalyzer V1 and establishes their treatment priorities.

It defines protected assets, security assumptions, attack
surfaces, trust boundaries, threat classifications, initial
risk estimates and residual risk considerations.

The model supports security by design and subsequent
security verification.

Documented mitigations are implementation obligations,
not evidence of operational effectiveness.

## 3. Scope

### 3.1. In Scope

The threat model covers:

- Command-line argument processing.
- Local filesystem access.
- Input file validation.
- Incremental and bounded reading.
- UTF-8 decoding.
- Log parsing.
- Statistical analysis.
- Keyword searching.
- Event filtering.
- Terminal output.
- Sensitive data redaction.
- Optional recurring error analysis.
- Optional JSON report export.
- Error handling.
- Dependency and build integrity.

### 3.2. Out of Scope

The following capabilities are not part of V1:

- Remote authentication.
- REST APIs.
- Network-facing services.
- Database persistence.
- Distributed processing.
- Multi-tenant access control.
- Web interfaces.
- AI-assisted log analysis.

A revised threat model is required before introducing
these capabilities.

### 3.3. Security Objectives

The primary objectives are:

- Confidentiality of sensitive log-derived information.
- Integrity of source files and generated results.
- Availability within defined resource constraints.
- Controlled handling of untrusted input.
- Prevention of unintended filesystem modifications.
- Secure and understandable failure behavior.

## 4. Security Assumptions

| ID          | Assumption                                                       |
| ----------- | ---------------------------------------------------------------- |
| ASM-SEC-001 | The operating system provides functioning access controls.       |
| ASM-SEC-002 | Users are authorized to access the supplied log files.           |
| ASM-SEC-003 | The application normally runs without administrative privileges. |
| ASM-SEC-004 | The Java runtime originates from a trusted distribution.         |
| ASM-SEC-005 | Build dependencies are obtained from approved repositories.      |
| ASM-SEC-006 | Input logs may contain malicious or misleading content.          |
| ASM-SEC-007 | Local files may be modified by concurrent processes.             |
| ASM-SEC-008 | Redaction cannot recognize every possible sensitive value.       |

The application is not designed to defend against a fully
compromised operating system or a privileged attacker.

Operating system authorization remains authoritative.

DevLogAnalyzer must not be treated as a filesystem sandbox.

## 5. Protected Assets

| ID      | Asset                                   | Criticality |
| ------- | --------------------------------------- | ----------- |
| AST-001 | Source log content                      | Critical    |
| AST-002 | Sensitive information contained in logs | Critical    |
| AST-003 | Source file integrity                   | Critical    |
| AST-004 | Available application memory            | High        |
| AST-005 | Available processing resources          | High        |
| AST-006 | Statistical result integrity            | High        |
| AST-007 | Generated reports                       | High        |
| AST-008 | User filesystem integrity               | Critical    |
| AST-009 | Application and dependency integrity    | Critical    |
| AST-010 | Diagnostic information                  | High        |

Sensitive information may include credentials, access
tokens, personal information and internal operational data.

The absence of recognized secrets does not establish that
a log file is safe to disclose.

## 6. Threat Actors

| ID      | Actor                            | Description                                |
| ------- | -------------------------------- | ------------------------------------------ |
| ACT-001 | Malicious log producer           | Introduces hostile content into log files  |
| ACT-002 | Unintentional user               | Supplies incorrect or unsafe input         |
| ACT-003 | Local interfering process        | Modifies files or paths during processing  |
| ACT-004 | Dependency supply-chain attacker | Attempts to introduce compromised software |
| ACT-005 | Unauthorized output consumer     | Attempts to obtain exposed log information |

Threat actors may exploit legitimate application
capabilities without requiring a network interface.

## 7. Data Flow Diagram

```mermaid
flowchart LR
    User["CLI User"]
    Source["Untrusted Log File"]
    Destination["Report Destination"]

    CLI["P1: CLI and Request Validation"]
    Reader["P2: Bounded Input Reader"]
    Parser["P3: Log Parser"]
    Core["P4: Analysis Operations"]
    Protect["P5: Output Protection"]
    Output["P6: Output Adapters"]

    Terminal["Terminal"]
    Report["Optional JSON Report"]

    User -->|"TB-001: Arguments"| CLI
    CLI --> Core
    Core --> Reader
    Source -->|"TB-002: File data"| Reader
    Reader -->|"TB-003: Physical lines"| Parser
    Parser --> Core
    Core --> Protect
    Protect -->|"TB-004: Protected data"| Output
    Output --> Terminal
    Destination -->|"TB-005: Destination path"| Output
    Output --> Report
    Core -->|"TB-006: Controlled diagnostics"| CLI
    CLI --> Terminal
```

The diagram represents logical data flows.

Parsed data remains untrusted for security purposes.

Only protected log-derived representations may cross
the output boundary.

## 8. Trust Boundaries

The following trust boundaries correspond to the
software architecture defined during step 14.

| ID     | Boundary                         | Security concern                              |
| ------ | -------------------------------- | --------------------------------------------- |
| TB-001 | User to CLI                      | Untrusted commands, options and paths         |
| TB-002 | Filesystem to input adapter      | Untrusted file attributes and bytes           |
| TB-003 | Reader to parser                 | Malformed or hostile physical lines           |
| TB-004 | Application to output adapter    | Sensitive or unsafe log-derived content       |
| TB-005 | Application to filesystem output | Unsafe destination paths and file replacement |
| TB-006 | Diagnostic output boundary       | Sensitive information in error details        |

Trust boundary validation must occur at the appropriate
component boundary.

Validation at one boundary does not eliminate the need
for controls at subsequent boundaries.

## 9. Attack Surface

| ID      | Surface                | Exposure                                  |
| ------- | ---------------------- | ----------------------------------------- |
| SUR-001 | CLI arguments          | Invalid and unexpected input              |
| SUR-002 | Source paths           | Unsupported files and filesystem aliases  |
| SUR-003 | Input streams          | Excessive or changing file content        |
| SUR-004 | Character decoder      | Malformed UTF-8 sequences                 |
| SUR-005 | Physical line reader   | Excessive line length                     |
| SUR-006 | Log parser             | Invalid formats and expensive parsing     |
| SUR-007 | Search and aggregation | Excessive processing and memory use       |
| SUR-008 | Terminal rendering     | Control sequences and sensitive content   |
| SUR-009 | Report export          | Unsafe destinations and incomplete output |
| SUR-010 | Error handling         | Sensitive diagnostic information          |
| SUR-011 | Build and dependencies | Compromised software components           |
| SUR-012 | Runtime permissions    | Excessive operating system privileges     |

V1 has no intentionally exposed network service.

This does not eliminate local attack surfaces.

## 10. Threat Modeling Methodology

### 10.1. STRIDE

| Category | Meaning                | Security property                  |
| -------- | ---------------------- | ---------------------------------- |
| S        | Spoofing               | Authenticity                       |
| T        | Tampering              | Integrity                          |
| R        | Repudiation            | Accountability and non-repudiation |
| I        | Information Disclosure | Confidentiality                    |
| D        | Denial of Service      | Availability                       |
| E        | Elevation of Privilege | Authorization                      |

STRIDE is used to classify threats rather than calculate
their likelihood or impact.

A threat may belong to more than one category.

### 10.2. Likelihood

| Score | Classification |
| ----- | -------------- |
| 1     | Unlikely       |
| 2     | Possible       |
| 3     | Likely         |

### 10.3. Impact

| Score | Classification |
| ----- | -------------- |
| 1     | Low            |
| 2     | Moderate       |
| 3     | Severe         |

### 10.4. Risk Calculation

```text
Risk Score = Likelihood * Impact
```

| Score | Risk     |
| ----- | -------- |
| 1-2   | LOW      |
| 3-4   | MEDIUM   |
| 6     | HIGH     |
| 9     | CRITICAL |

Risk estimates are qualitative engineering judgments.

They must be reviewed when implementation or operational
evidence becomes available.

## 11. Threat Registry

| ID      | Threat                                              | STRIDE |   L |   I | Score | Risk     | Mitigations      |
| ------- | --------------------------------------------------- | ------ | --: | --: | ----: | -------- | ---------------- |
| THR-001 | Unauthorized source modification                    | T      |   3 |   3 |     9 | CRITICAL | MIT-001          |
| THR-002 | Excessive input file size                           | D      |   3 |   2 |     6 | HIGH     | MIT-002          |
| THR-003 | Excessive physical line length                      | D      |   3 |   2 |     6 | HIGH     | MIT-003          |
| THR-004 | Invalid character encoding                          | D      |   3 |   2 |     6 | HIGH     | MIT-004          |
| THR-005 | Excessive regex processing                          | D      |   2 |   3 |     6 | HIGH     | MIT-003, MIT-005 |
| THR-006 | Password disclosure                                 | I      |   3 |   3 |     9 | CRITICAL | MIT-006, MIT-014 |
| THR-007 | Access token disclosure                             | I      |   3 |   3 |     9 | CRITICAL | MIT-006, MIT-014 |
| THR-008 | Terminal control injection                          | T      |   3 |   2 |     6 | HIGH     | MIT-007          |
| THR-009 | Existing file overwrite                             | T      |   3 |   3 |     9 | CRITICAL | MIT-008          |
| THR-010 | Unsafe filesystem alias                             | I/T    |   2 |   3 |     6 | HIGH     | MIT-009, MIT-010 |
| THR-011 | Filesystem race condition                           | T      |   2 |   3 |     6 | HIGH     | MIT-010          |
| THR-012 | Unbounded memory growth                             | D      |   3 |   2 |     6 | HIGH     | MIT-011          |
| THR-013 | Incorrect or misleading statistics                  | T      |   3 |   2 |     6 | HIGH     | MIT-012          |
| THR-014 | Compromised software dependency                     | T/E    |   3 |   3 |     9 | CRITICAL | MIT-013          |
| THR-015 | Sensitive diagnostic disclosure                     | I      |   3 |   2 |     6 | HIGH     | MIT-014          |
| THR-016 | Resource leakage                                    | D      |   3 |   2 |     6 | HIGH     | MIT-015          |
| THR-017 | Misleading incomplete result                        | T      |   3 |   2 |     6 | HIGH     | MIT-016          |
| THR-018 | Excessive runtime privileges                        | E      |   2 |   3 |     6 | HIGH     | MIT-017          |
| THR-019 | False event provenance                              | S      |   2 |   2 |     4 | MEDIUM   | MIT-019          |
| THR-020 | Unverifiable report provenance                      | R      |   2 |   2 |     4 | MEDIUM   | MIT-019          |
| THR-021 | Unintended external data transmission               | I      |   2 |   3 |     6 | HIGH     | MIT-018          |
| THR-022 | Disclosure through search and aggregation inference | I      |   2 |   3 |     6 | HIGH     | MIT-020          |

The initial scores describe assumed risk before the
planned controls are implemented and verified.

### 11.1. Risk Distribution

| Risk     | Threat count |
| -------- | -----------: |
| CRITICAL |            5 |
| HIGH     |           15 |
| MEDIUM   |            2 |
| LOW      |            0 |
| Total    |           22 |

No listed threat is considered operationally mitigated
at this stage.

## 12. Abuse Cases

| ID      | Abuse case                                        | Expected secure behavior                            |
| ------- | ------------------------------------------------- | --------------------------------------------------- |
| ABU-001 | Supply an oversized log file                      | Controlled resource-limit failure                   |
| ABU-002 | Supply an excessively long line                   | Stop bounded line accumulation safely               |
| ABU-003 | Supply malformed UTF-8 data                       | Controlled processing failure                       |
| ABU-004 | Supply malformed timestamps or severity values    | Count malformed lines without corrupting statistics |
| ABU-005 | Include unsafe terminal control sequences         | Neutralize unsafe output characters                 |
| ABU-006 | Include recognized credential patterns            | Redact sensitive values before output               |
| ABU-007 | Request export to an existing file                | Preserve the existing file                          |
| ABU-008 | Supply an unsupported filesystem object           | Reject unsupported input                            |
| ABU-009 | Exceed aggregation or output limits               | Bound retained data and disclose incomplete output  |
| ABU-010 | Trigger a processing failure after partial output | Explicitly report incomplete processing             |
| ABU-011 | Trigger sensitive exception information           | Produce controlled diagnostics                      |
| ABU-012 | Supply maliciously structured text                | Maintain bounded processing behavior                |
| ABU-013 | Search for a recognized secret                    | Do not search raw recognized sensitive values       |

Abuse-case tests must use synthetic fixtures and
isolated temporary directories.

Security tests must not expose production credentials
or modify unrelated user files.

## 13. Filesystem Race Conditions

A Time-of-Check to Time-of-Use condition may occur
when a resource changes between validation and use.

For example, filesystem attributes observed before
opening a file may no longer describe the same resource
when the file is opened.

The application must:

- Minimize separate validation and access operations.
- Prefer restrictive open options.
- Reject detectable unsupported filesystem objects.
- Enforce actual byte-reading limits.
- Avoid assuming that path validation provides isolation.
- Use exclusive creation for report destinations.
- Avoid deleting files when ownership cannot be established.

Portable Java filesystem APIs cannot guarantee complete
protection against every concurrent filesystem attack.

Platform-specific guarantees and remaining limitations
must be documented during implementation.

## 14. Information Disclosure Threats

Log messages may contain sensitive information.

Sensitive data may be exposed through:

- Terminal output.
- Error messages.
- Exported reports.
- Exception details.
- Test fixtures.
- Debugging output.
- Search result counts.
- Aggregation results.

Redaction must occur before protected messages are
released to output components.

The application must not fall back to raw output when
a protection mechanism fails.

Data minimization remains necessary even when redaction
is available.

## 15. Availability Threats

Resource exhaustion may result from excessive input,
expensive parsing, unbounded aggregation or resource leaks.

V1 must enforce the limits defined in the technical
specifications.

A bounded input size does not eliminate the need for
safe parsing and regular expression design.

Resource consumption must be measured during testing.

A controlled rejection of oversized input is an
acceptable security behavior.

## 16. Integrity and Provenance

DevLogAnalyzer analyzes the content supplied by the user.

It does not authenticate the original log producer.

A syntactically valid log entry may contain misleading
or fabricated information.

The application must not claim that successful parsing
establishes event authenticity.

Generated reports do not provide cryptographic evidence
of source provenance.

Cryptographic log verification and report signing are
outside the initial V1 scope.

## 17. Residual Risk Registry

| ID     | Residual risk                                            | Planned treatment                                      |
| ------ | -------------------------------------------------------- | ------------------------------------------------------ |
| RR-001 | Unrecognized sensitive values                            | Document supported patterns and limitations            |
| RR-002 | Concurrent filesystem manipulation                       | Reduce race exposure and document platform limitations |
| RR-003 | Compromised operating system                             | Rely on the host security boundary                     |
| RR-004 | Fabricated log events                                    | Avoid authenticity claims                              |
| RR-005 | Unverifiable report provenance                           | Document absence of cryptographic verification         |
| RR-006 | Unknown dependency vulnerabilities                       | Maintain dependency review and update processes        |
| RR-007 | Data exposed through user-controlled output storage      | Document secure report and terminal handling           |
| RR-008 | Resource consumption within configured limits            | Measure and refine resource controls                   |
| RR-009 | Sensitive information inferred from unrecognized content | Minimize output and document detection limits          |

Residual risks are not automatically accepted.

Acceptance requires a documented assessment and
maintainer approval when appropriate.

No post-mitigation numerical risk score is claimed
before implementation evidence becomes available.

## 18. Risk Treatment Policy

| Risk     | Required treatment                                          |
| -------- | ----------------------------------------------------------- |
| CRITICAL | Mandatory treatment before affected capability is released  |
| HIGH     | Implement and verify appropriate mitigations before release |
| MEDIUM   | Treat or explicitly accept with documented justification    |
| LOW      | Monitor or accept with appropriate justification            |

Security controls must not be marked effective solely
because they are documented.

Critical or high-risk findings must not be silently
waived to meet a release deadline.

Optional features must satisfy their applicable security
requirements before being enabled.

## 19. Security Verification Strategy

Each planned security control must have:

- An identifiable implementation owner.
- An associated threat or security requirement.
- An appropriate verification method.
- Expected secure behavior.
- A recorded verification result when implemented.

The detailed test organization will be established
during step 16.

Security verification must include negative tests,
boundary-value tests and regression tests.

## 20. Threat Model Maintenance

The threat model must be reviewed when:

- A new input format is introduced.
- Filesystem behavior changes.
- A new output capability is introduced.
- Dependencies change materially.
- Resource limits change.
- A security vulnerability is discovered.
- Network-facing capabilities are introduced.
- Authentication or persistence is introduced.
- AI-assisted processing is introduced.

New threats must receive stable identifiers.

Historical risk decisions must remain traceable.

## 21. Acceptance Criteria

The threat model is accepted when:

- Protected assets are identified.
- Security assumptions and scope are documented.
- Threat actors and attack surfaces are identified.
- Data flows and trust boundaries are documented.
- STRIDE categories are evaluated.
- All registered threats have initial risk estimates.
- Planned mitigations are traceable.
- Residual risks are documented.
- Security verification obligations are established.
- The maintainer reviews and approves the document.

Document approval does not establish that the application
is secure or that mitigations are operationally effective.

## 22. References

- [Software requirements](../requirements/requirements.md)
- [Functional specifications](../requirements/functional-specifications.md)
- [Technical specifications](../requirements/technical-specifications.md)
- [Software architecture](../architecture/overview.md)
- [Security controls](security-controls.md)
- [Repository security policy](../../SECURITY.md)
- [Development progress](../learning/PROGRESS.md)

## 23. Revision History

| Version | Date       | Description                      |
| ------- | ---------- | -------------------------------- |
| 1.0     | 2026-12-03 | Initial approved V1 threat model |

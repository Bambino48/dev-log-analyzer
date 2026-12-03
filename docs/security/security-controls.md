# DevLogAnalyzer - Security Controls

## 1. Document Information

| Property            | Value          |
| ------------------- | -------------- |
| Project             | DevLogAnalyzer |
| Development version | V1             |
| Document version    | 1.0            |
| Roadmap step        | 15             |
| Related issue       | #7             |
| Status              | Approved       |
| Last updated        | 2026-12-03     |

## 2. Purpose

This document defines the security controls required
to address the DevLogAnalyzer V1 threat model.

It establishes control responsibilities, sensitive data
protection rules, secure failure behavior, verification
obligations and release security requirements.

All controls described here remain planned until
implementation and verification evidence is available.

## 3. Security Principles

| ID      | Principle                           |
| ------- | ----------------------------------- |
| SPR-001 | Security by design                  |
| SPR-002 | Secure defaults                     |
| SPR-003 | Least privilege                     |
| SPR-004 | Defense in depth                    |
| SPR-005 | Fail secure                         |
| SPR-006 | Data minimization                   |
| SPR-007 | Explicit trust boundaries           |
| SPR-008 | Controlled resource ownership       |
| SPR-009 | Verification before security claims |
| SPR-010 | Continuous security improvement     |

Security controls must remain proportionate to the
application scope and identified risks.

## 4. Mitigation Registry

| ID      | Control                                 | Responsible component             |
| ------- | --------------------------------------- | --------------------------------- |
| MIT-001 | Read-only source access                 | Filesystem adapter                |
| MIT-002 | Actual input byte limit                 | Bounded input reader              |
| MIT-003 | Bounded physical line accumulation      | BoundedLogReader                  |
| MIT-004 | Strict UTF-8 decoding                   | Filesystem adapter                |
| MIT-005 | Controlled parsing and regex processing | Parser and security adapter       |
| MIT-006 | Sensitive data redaction                | Output protection policy          |
| MIT-007 | Unsafe terminal content neutralization  | OutputSanitizer                   |
| MIT-008 | Exclusive report creation               | ReportWriter                      |
| MIT-009 | Supported filesystem object validation  | FileLogSource                     |
| MIT-010 | Filesystem race exposure reduction      | Filesystem adapter                |
| MIT-011 | Bounded aggregation and matching output | Application and domain            |
| MIT-012 | Statistical invariants                  | Domain                            |
| MIT-013 | Dependency and build governance         | Build system and maintainer       |
| MIT-014 | Controlled diagnostic output            | Application and CLI               |
| MIT-015 | Deterministic resource closure          | Application and adapters          |
| MIT-016 | Explicit incomplete-result reporting    | Application and CLI               |
| MIT-017 | Least-privilege execution guidance      | Runtime and documentation         |
| MIT-018 | Local-only runtime processing           | Architecture                      |
| MIT-019 | Accurate provenance limitations         | Reporting and documentation       |
| MIT-020 | Sensitive inference reduction           | Search and aggregation operations |

Every mitigation must have an associated verification
obligation.

Controls must not be marked as verified without evidence.

## 5. Input Validation Policy

### 5.1. Command-Line Arguments

The CLI and application boundary must validate:

- Supported commands.
- Required arguments.
- Allowed option combinations.
- Supported severity values.
- Supported timestamp representations.
- Search keyword constraints.
- Source and destination paths.
- Repeated single-value options.
- Unexpected positional arguments.

Unknown or invalid arguments must produce controlled
validation failures.

User-provided search keywords must be treated as literal
text rather than executable expressions.

### 5.2. Source File Validation

Source files must be accessible supported regular files.

The application must reject detectable unsupported
filesystem objects.

Source files must be opened without write access.

The application must not recursively scan directories
during V1 operations.

File extensions alone must not establish content validity.

### 5.3. Content Validation

The parser must independently validate:

- Timestamp syntax and calendar validity.
- Supported severity vocabulary.
- Required message content.
- Physical line structure.

Malformed input must not enter valid-event statistics.

Raw malformed lines must not be displayed directly.

## 6. Resource Protection Policy

The limits defined in the technical specifications
remain authoritative.

| Resource                        | Limit                   |
| ------------------------------- | ----------------------- |
| Input bytes                     | 104857600 bytes         |
| Physical line length            | 16384 UTF-16 code units |
| Reference JVM heap              | 256 MiB                 |
| Search keyword length           | 256 UTF-16 code units   |
| Displayed search events         | 1000                    |
| Displayed filtered events       | 1000                    |
| Recurring error groups          | 10000                   |
| Retained recurring message data | 16 MiB                  |
| Concurrent input files          | 1                       |

### 6.1. Enforcement Rules

Resource limits must be enforced while resources
are being consumed.

An initial file size check is not sufficient.

A line length check performed only after unrestricted
line accumulation is not sufficient.

Search and filter operations must not retain every
matching event in memory.

Recurring error analysis must enforce both its group
count and retained message-data limits.

The reference heap configuration is a verification
target rather than a demonstrated runtime guarantee.

### 6.2. Failure Behavior

File byte and line length violations must produce
controlled resource-limit failures.

Display truncation must be explicitly reported.

Incomplete recurring aggregation must be explicitly
identified as incomplete.

The application must not report partial processing
as a successfully completed full analysis.

## 7. Character Encoding Protection

Input decoding must use explicit UTF-8.

Invalid or unmappable input sequences must produce
controlled processing failures.

Silent replacement of invalid input is prohibited.

An initial UTF-8 byte order mark may be recognized
according to the technical specification.

Output encoding must not introduce untrusted terminal
control behavior.

JSON reports must use UTF-8 without a byte order mark.

## 8. Output Protection Architecture

### 8.1. Protection Boundary

```mermaid
flowchart TD
    Raw["Raw Event Message"]
    Canonical["Neutralize Unsafe Controls"]
    Redact["Apply Sensitive Data Rules"]
    Validate["Validate Protected Representation"]
    Safe["Protected Message"]
    Sink["Output Consumer"]
    Failure["Controlled Failure"]

    Raw --> Canonical
    Canonical --> Redact
    Redact --> Validate
    Validate -->|Success| Safe
    Safe --> Sink
    Validate -->|Failure| Failure
```

Raw messages must remain inside controlled processing
components.

Output consumers must not receive unrestricted raw
log messages.

The protected representation is a security-oriented
data type rather than a simple naming convention.

### 8.2. Protection Order

The proposed protection sequence is:

1. Neutralize unsafe control characters and sequences.
2. Apply supported sensitive data recognition rules.
3. Replace recognized sensitive values.
4. Validate the final protected representation.
5. Release only the protected representation to output.

Neutralization must not silently concatenate tokens or
transform recognizable credentials into undisclosed
partial values.

Redaction must account for supported control-character
obfuscation cases.

The final protected representation must not contain
unsafe terminal control characters.

If protection fails, the application must produce a
controlled failure without displaying the raw message.

## 9. Sensitive Data Redaction Policy

### 9.1. Supported Categories

| ID      | Category                             | Replacement              |
| ------- | ------------------------------------ | ------------------------ |
| RED-001 | Recognized password assignments      | [REDACTED_PASSWORD]      |
| RED-002 | Recognized access or refresh tokens  | [REDACTED_TOKEN]         |
| RED-003 | Recognized API key assignments       | [REDACTED_API_KEY]       |
| RED-004 | Recognized Authorization credentials | [REDACTED_AUTHORIZATION] |
| RED-005 | Recognized session identifiers       | [REDACTED_SESSION]       |
| RED-006 | Recognized private-key material      | [REDACTED_PRIVATE_KEY]   |

### 9.2. Initial Recognition Contract

The initial implementation must support documented,
bounded recognition rules for common labeled values.

| Category      | Initial recognition targets        |
| ------------- | ---------------------------------- |
| Password      | password, passwd, pwd              |
| Token         | token, access_token, refresh_token |
| API key       | api_key, apikey, x-api-key         |
| Authorization | Authorization header credentials   |
| Session       | session_id, sessionid, JSESSIONID  |
| Private key   | Recognized private-key markers     |

Recognized field names must be compared without
case sensitivity where appropriate.

Assignment-based recognition must distinguish supported
field names from unrelated substrings.

Supported value delimiters and quoting behavior must
be explicitly documented during implementation.

Private-key block recognition requires special care
because V1 processes physical lines independently.

Recognized private-key markers alone must not be
treated as evidence that an entire multiline key
has been removed.

Output containing recognized private-key material must
be suppressed conservatively when safe redaction
cannot be established.

### 9.3. Synthetic Examples

Example input:

```text
password=synthetic-example-value
```

Protected output:

```text
password=[REDACTED_PASSWORD]
```

Example input:

```text
api_key=synthetic-example-value
```

Protected output:

```text
api_key=[REDACTED_API_KEY]
```

Example input:

```text
Authorization: Bearer synthetic-example-value
```

Protected output:

```text
Authorization: [REDACTED_AUTHORIZATION]
```

These examples contain artificial values only.

### 9.4. Redaction Requirements

| ID      | Rule                                                   |
| ------- | ------------------------------------------------------ |
| RDR-001 | Never modify the original source file.                 |
| RDR-002 | Protect recognized sensitive values before output.     |
| RDR-003 | Preserve non-sensitive content where practical.        |
| RDR-004 | Do not reveal recognized secret prefixes or suffixes.  |
| RDR-005 | Do not include raw sensitive matches in diagnostics.   |
| RDR-006 | Keep recognition and replacement processing bounded.   |
| RDR-007 | Apply protection consistently across output channels.  |
| RDR-008 | Avoid fallback to raw output after protection failure. |
| RDR-009 | Use synthetic data for security verification.          |
| RDR-010 | Document unsupported patterns and residual risks.      |

### 9.5. Limitations

Pattern-based redaction is not comprehensive secret
detection or data loss prevention.

The application may fail to recognize:

- Unknown credential formats.
- Unlabeled sensitive values.
- Encoded or transformed sensitive values.
- Unsupported structured data.
- Unrecognized personal information.
- Sensitive values distributed across physical lines.

Users must review reports before external disclosure.

DevLogAnalyzer must not claim that redacted output
is automatically safe for public distribution.

## 10. Search and Aggregation Privacy

Search and aggregation capabilities can disclose
information through result counts and grouping behavior.

Keyword matching must operate on protected message
representations rather than recognized raw credentials.

A recognized sensitive value must not become searchable
through direct raw-value matching.

Recurring error grouping must use protected messages.

The application must not retain raw sensitive messages
as recurring aggregation keys.

This policy refines the functional search behavior
to prioritize protection of recognized sensitive values.

This policy has been approved by the maintainer and
incorporated into the functional, technical and
architectural specifications.

Unrecognized sensitive content remains a residual risk.

## 11. Terminal Injection Protection

Untrusted log-derived content must not execute terminal
control operations.

Unsafe control characters must be removed, escaped
or replaced using a documented policy.

The policy must consider:

- Escape characters.
- Control characters.
- Unsupported carriage returns.
- Embedded line breaks.
- Terminal control sequences.
- Characters that may manipulate display interpretation.

The implementation must preserve legitimate Unicode
text where possible.

Output protection must not depend on a specific terminal
application.

Security verification must establish that untrusted
content cannot emit prohibited control sequences.

## 12. Regular Expression Safety

Regular expressions used for parsing and redaction
must be reviewed for unnecessary ambiguity and
excessive backtracking.

The implementation must:

- Prefer simple and bounded matching strategies.
- Avoid unnecessary nested repetition.
- Avoid unrestricted processing of oversized lines.
- Treat search keywords as literal values.
- Use deterministic alternatives where practical.
- Verify processing behavior with adversarial synthetic data.

Input length limits complement safe expression design.

They do not establish that every regular expression
is computationally safe.

## 13. Filesystem Protection

### 13.1. Source Protection

The application must not modify, rename or delete
source files.

Input resources must be opened for reading only.

Unsupported filesystem objects must be rejected where
reliably detectable.

### 13.2. Symbolic Links and Aliases

Detectable symbolic links must be rejected according
to the technical specification.

The implementation must consider platform differences,
including Windows filesystem reparse behavior.

Path normalization must not be treated as proof of
filesystem identity or authorization.

Filesystem race-condition exposure must be documented.

### 13.3. Report Protection

Report destinations must be created exclusively.

Existing files must not be silently overwritten.

The application must not use an existing source file
as a report destination.

Destination parent directories must already exist.

### 13.4. Incomplete Report Cleanup

The application may attempt cleanup only when it can
establish that the incomplete file belongs to the
current operation.

Cleanup must not delete a pre-existing or substituted
filesystem object.

When safe ownership verification is unavailable,
the application must report the incomplete file rather
than perform unsafe deletion.

## 14. Error Handling Security

The application must use controlled failure categories.

| Code | Category         |
| ---- | ---------------- |
| 0    | SUCCESS          |
| 1    | INTERNAL_ERROR   |
| 2    | INVALID_ARGUMENT |
| 3    | INPUT_ERROR      |
| 4    | RESOURCE_LIMIT   |
| 5    | PROCESSING_ERROR |
| 6    | OUTPUT_ERROR     |

Error messages must avoid:

- Raw credential values.
- Raw malformed log content.
- Unnecessary absolute filesystem paths.
- Unrestricted exception stack traces.
- Sensitive internal object representations.

Unexpected failures must not trigger unrestricted
debug output.

If output protection fails, unprotected content
must not be emitted.

Previously displayed partial results must be identified
as incomplete when the operation terminates unsuccessfully.

## 15. Runtime Privileges

DevLogAnalyzer does not require administrative privileges
for ordinary local log analysis.

Documentation must recommend execution using an account
with only the permissions necessary for the intended task.

The application must not:

- Request privilege escalation automatically.
- Modify operating system security configuration.
- Bypass operating system file authorization.
- Grant additional permissions to input files.

V1 relies on the operating system security boundary.

It does not provide independent user authentication
or privilege isolation.

## 16. Dependency and Build Security

| ID      | Control                                            |
| ------- | -------------------------------------------------- |
| SUP-001 | Manage dependency versions explicitly.             |
| SUP-002 | Use trusted dependency repositories.               |
| SUP-003 | Review dependency necessity and licensing.         |
| SUP-004 | Review known dependency vulnerabilities.           |
| SUP-005 | Maintain Maven Wrapper integrity.                  |
| SUP-006 | Keep credentials outside repository content.       |
| SUP-007 | Use the protected GitHub contribution workflow.    |
| SUP-008 | Pin GitHub Actions according to repository policy. |
| SUP-009 | Maintain least-privilege workflow permissions.     |
| SUP-010 | Review security-relevant dependency changes.       |

Existing repository security settings remain applicable.

Dependency verification must use tools compatible with
the project's GitHub Free constraint.

No paid service is required or authorized by this
document.

Exact dependency and plugin versions will be selected
during Maven configuration.

## 17. Security Verification Registry

| ID     | Verification target | Expected secure behavior                                       |
| ------ | ------------------- | -------------------------------------------------------------- |
| SV-001 | MIT-001             | Source file remains unchanged                                  |
| SV-002 | MIT-002             | Excessive input bytes are rejected                             |
| SV-003 | MIT-003             | Oversized lines cannot cause unbounded accumulation            |
| SV-004 | MIT-004             | Malformed UTF-8 causes controlled failure                      |
| SV-005 | MIT-005             | Parsing remains bounded for hostile synthetic input            |
| SV-006 | MIT-006             | Supported sensitive values are redacted                        |
| SV-007 | MIT-007             | Unsafe terminal controls are neutralized                       |
| SV-008 | MIT-008             | Existing destination files remain unchanged                    |
| SV-009 | MIT-009             | Unsupported filesystem objects are rejected                    |
| SV-010 | MIT-010             | Supported race mitigations behave as documented                |
| SV-011 | MIT-011             | Aggregation and output limits are enforced                     |
| SV-012 | MIT-012             | Statistical invariants remain valid                            |
| SV-013 | MIT-013             | Dependencies and build inputs satisfy review policy            |
| SV-014 | MIT-014             | Diagnostics exclude recognized sensitive content               |
| SV-015 | MIT-015             | Resources close on success and failure                         |
| SV-016 | MIT-016             | Incomplete processing is reported explicitly                   |
| SV-017 | MIT-017             | Normal operations require no privilege escalation              |
| SV-018 | MIT-018             | Runtime analysis performs no intentional external transmission |
| SV-019 | MIT-019             | Results do not make unsupported provenance claims              |
| SV-020 | MIT-020             | Recognized raw sensitive values are not directly searchable    |

These verification entries are planned security
obligations, not executed tests.

The testing strategy will define their implementation
and organization.

## 18. Security Requirements Traceability

| Requirement | Relevant controls                  |
| ----------- | ---------------------------------- |
| FR-002      | MIT-002, MIT-009, MIT-010          |
| FR-003      | MIT-002, MIT-003, MIT-015          |
| FR-004      | MIT-004, MIT-005                   |
| FR-008      | MIT-012                            |
| FR-010      | MIT-005, MIT-020                   |
| FR-012      | MIT-006, MIT-011, MIT-020          |
| FR-014      | MIT-008, MIT-014, MIT-016          |
| FR-015      | MIT-004, MIT-005, MIT-014          |
| FR-017      | MIT-014, MIT-016                   |
| FR-018      | MIT-006, MIT-007, MIT-020          |
| NFR-001     | MIT-002, MIT-003, MIT-011          |
| NFR-002     | MIT-004, MIT-005, MIT-009          |
| NFR-003     | MIT-006, MIT-018, MIT-020          |
| NFR-004     | MIT-015                            |
| NFR-005     | Security verification registry     |
| NFR-006     | MIT-009, MIT-010                   |
| NFR-007     | MIT-014, MIT-015, MIT-016          |
| NFR-008     | MIT-014, MIT-016                   |
| NFR-009     | MIT-012, MIT-019                   |
| NFR-010     | MIT-013                            |
| NFR-011     | Controlled architecture boundaries |
| NFR-012     | MIT-001, MIT-008, MIT-010          |

This table identifies security-relevant requirements.

The complete functional traceability matrix remains
defined by the preceding design documents.

## 19. Security Control Lifecycle

Security controls use the following lifecycle.

| Status      | Meaning                                    |
| ----------- | ------------------------------------------ |
| Planned     | Control documented but not implemented     |
| Implemented | Control introduced but not fully verified  |
| Verified    | Appropriate verification evidence recorded |
| Failed      | Verification identified a control failure  |
| Deferred    | Explicitly postponed with justification    |
| Superseded  | Replaced by another documented control     |

All mitigation registry entries initially have the
Planned status.

Implementation alone does not establish effectiveness.

Verification must be repeated when relevant behavior
changes.

## 20. Security Release Gate

Before releasing V1, the project must establish that:

- Applicable critical and high-risk threats are treated.
- Required security controls have verification evidence.
- Security regression tests are successful.
- Source file integrity is preserved.
- Resource limits are enforced.
- Supported sensitive values are protected.
- Report destinations cannot be silently overwritten.
- Diagnostics do not expose recognized secrets.
- Dependency risks have been reviewed.
- Residual risks are documented.
- Known release-blocking vulnerabilities are resolved.

Optional capabilities must satisfy their applicable
security controls before release.

An unimplemented optional feature does not establish
that its planned security controls have been verified.

## 21. Security Documentation Maintenance

This document must be reviewed when the threat model,
architecture or technical constraints change.

Control identifiers must remain traceable.

Security control changes must include their rationale
and verification implications.

Conflicts with previously approved specifications
must be resolved explicitly before implementation.

The protected GitHub workflow must be used for
security-relevant changes.

## 22. Acceptance Criteria

This document is accepted when:

- All planned mitigations are documented.
- Control responsibilities are identified.
- Input and resource protection rules are defined.
- Output protection behavior is defined.
- Supported redaction categories are documented.
- Filesystem protection constraints are established.
- Secure error behavior is defined.
- Security verification obligations are traceable.
- Release security conditions are documented.
- The maintainer reviews and approves the document.

Document acceptance does not establish operational
security effectiveness.

## 23. References

- [Threat model](threat-model.md)
- [Software requirements](../requirements/requirements.md)
- [Functional specifications](../requirements/functional-specifications.md)
- [Technical specifications](../requirements/technical-specifications.md)
- [Software architecture](../architecture/overview.md)
- [Repository security policy](../../SECURITY.md)

## 24. Revision History

| Version | Date       | Description                           |
| ------- | ---------- | ------------------------------------- |
| 1.0     | 2026-12-03 | Initial approved V1 security controls |

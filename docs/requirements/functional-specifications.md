# DevLogAnalyzer - Functional Specifications

## 1. Document Information

| Property            | Value          |
| ------------------- | -------------- |
| Project             | DevLogAnalyzer |
| Development version | V1             |
| Document version    | 1.1            |
| Roadmap step        | 12             |
| Related issue       | #4             |
| Status              | Approved       |
| Last updated        | 2026-12-03     |

## 2. Purpose

This document defines the expected functional behavior of
DevLogAnalyzer V1.

It translates the software requirements into use cases,
command-line interactions, business rules, expected results
and functional acceptance scenarios.

It does not prescribe implementation classes, algorithms
or library-specific solutions.

## 3. Functional Scope

DevLogAnalyzer V1 is a local Java command-line application
that processes log files and produces diagnostic information.

Its primary capabilities are:

- Log file analysis.
- Structured event extraction.
- Severity classification.
- Event filtering.
- Keyword searching.
- Statistical reporting.
- Safe malformed-input handling.
- Sensitive data redaction.

Time-range filtering, recurring error detection and JSON
report export remain Should requirements.

All analysis operations must preserve the original input files.

## 4. Actors

### 4.1. Primary Actor

The CLI user initiates analysis operations and consumes
the resulting diagnostic information.

The user may be a software developer, system administrator,
DevOps engineer, QA engineer or computer science learner.

### 4.2. Supporting Actor

The local operating system provides file access, process
execution, terminal input and terminal output.

No external service is required for log analysis in V1.

## 5. Functional Processing Model

The application follows this conceptual processing flow:

```text
User command
    |
    v
Command validation
    |
    v
Input file validation
    |
    v
Incremental file reading
    |
    v
Log entry parsing
    |
    v
Event classification
    |
    v
Analysis, filtering or searching
    |
    v
Output sanitization and redaction
    |
    v
Terminal output or report export
```

The model describes observable processing responsibilities,
not the final software architecture.

Help commands must not require access to an input file.

## 6. Command-Line Interface

The logical application command name is `devlog`.

The final launcher and distribution mechanism will be
established during technical design and packaging.

### 6.1. Command Summary

| Command | Purpose                   | Priority |
| ------- | ------------------------- | -------- |
| analyze | Analyze a log file        | Must     |
| filter  | Filter log events         | Must     |
| search  | Search log events         | Must     |
| report  | Export an analysis report | Should   |
| help    | Display application help  | Must     |

### 6.2. Analyze Command

Syntax:

```text
devlog analyze <file>
```

Example:

```text
devlog analyze application.log
```

Expected behavior:

- Validate the supplied arguments.
- Validate the input file.
- Read the file incrementally.
- Parse supported log entries.
- Classify valid events.
- Count malformed lines.
- Calculate severity statistics.
- Display an analysis summary.

The analysis summary must distinguish valid entries from
malformed input.

### 6.3. Filter Command

Syntax:

```text
devlog filter <file> --level <levels>
```

Examples:

```text
devlog filter application.log --level ERROR
devlog filter application.log --level ERROR,FATAL
```

Supported severity values must be validated before processing.

Multiple severity values use OR semantics.

Duplicate severity values must not duplicate output events.

Optional time-range filtering:

```text
devlog filter <file> --from <timestamp> --to <timestamp>
```

Severity and time-range criteria use AND semantics when
combined.

Time-range filtering remains a Should requirement.

### 6.4. Search Command

Syntax:

```text
devlog search <file> --keyword <text> [--case-sensitive]
```

Examples:

```text
devlog search application.log --keyword "timeout"
devlog search application.log --keyword "Timeout" --case-sensitive
```

Expected behavior:

- Search protected representations of valid event messages.
- Apply sanitization and sensitive data redaction before
  keyword matching.
- Do not match keywords against recognized raw sensitive values.
- Treat the keyword as literal text.
- Perform case-insensitive matching by default.
- Support explicit case-sensitive matching.
- Preserve the original event order.
- Display sanitized and redacted matching events.
- Report the number of matching events.

An empty search keyword must be rejected.

A search with no matching events is successful.

### 6.5. Report Command

Syntax:

```text
devlog report <file> --format json --output <destination>
```

Example:

```text
devlog report application.log --format json --output report.json
```

Expected behavior:

- Analyze the supplied log file.
- Generate a structured analysis report.
- Validate the destination.
- Apply the supported output redaction rules.
- Write the generated report to the destination.
- Confirm successful report generation.

An existing destination must not be silently overwritten.

The source file must never be used as the report destination.

JSON export remains a Should requirement.

### 6.6. Help Command

Syntax:

```text
devlog help
devlog --help
devlog <command> --help
```

Expected behavior:

- Display available commands.
- Describe required and optional arguments.
- Provide representative usage examples.
- Exit successfully without processing a log file.

## 7. Log Entry Model

A valid log entry conceptually contains:

| Field     | Description                             |
| --------- | --------------------------------------- |
| Timestamp | Date and time associated with the event |
| Severity  | Event importance or severity level      |
| Message   | Text describing the event               |

The expected initial severity vocabulary is:

| Severity | Meaning                                |
| -------- | -------------------------------------- |
| TRACE    | Fine-grained diagnostic information    |
| DEBUG    | Development and diagnostic information |
| INFO     | General operational information        |
| WARN     | Potential operational problem          |
| ERROR    | Application or operation failure       |
| FATAL    | Severe failure                         |

The supported input formats and timestamp representations
will be finalized during technical specification.

Severity values outside the supported vocabulary must not
be silently classified as valid supported events.

## 8. Use Cases

### UC-001 - Analyze a Local Log File

| Property       | Value                                                  |
| -------------- | ------------------------------------------------------ |
| Primary actor  | CLI user                                               |
| Priority       | Must                                                   |
| Requirements   | FR-001 to FR-008, FR-013                               |
| Trigger        | User executes the analyze command                      |
| Preconditions  | Valid arguments and an accessible supported input file |
| Postconditions | Analysis summary displayed; source file preserved      |

Main flow:

1. The user supplies an input file.
2. The application validates the command and file.
3. The application reads the file incrementally.
4. Supported entries are parsed and classified.
5. Malformed entries are counted separately.
6. Analysis statistics are calculated.
7. A terminal report is displayed.

Alternative flows:

- An empty file produces zero-valued statistics.
- A partially malformed file produces valid-event statistics
  and a malformed-line count.
- A file containing no valid events produces a report
  indicating that no valid events were found.

Exception flows:

- Invalid arguments produce a controlled error.
- Missing or inaccessible files produce a controlled error.
- Unrecoverable reading failures terminate the operation.

### UC-002 - Filter Events by Severity

| Property       | Value                                          |
| -------------- | ---------------------------------------------- |
| Primary actor  | CLI user                                       |
| Priority       | Must                                           |
| Requirements   | FR-009                                         |
| Trigger        | User executes filter with a severity criterion |
| Preconditions  | Valid input file and supported severity values |
| Postconditions | Matching events displayed safely               |

Main flow:

1. The user selects one or more severity values.
2. The application validates the values.
3. Supported log entries are read and parsed.
4. Events matching any selected severity are selected.
5. Sanitized and redacted results are displayed.

Alternative flow:

No matching event produces an empty successful result.

Exception flow:

An unsupported severity value produces a controlled error.

### UC-003 - Search Events by Keyword

| Property       | Value                                 |
| -------------- | ------------------------------------- |
| Primary actor  | CLI user                              |
| Priority       | Must                                  |
| Requirements   | FR-010                                |
| Trigger        | User executes the search command      |
| Preconditions  | Accessible file and non-empty keyword |
| Postconditions | Matching events displayed safely      |

Main flow:

1. The user supplies a literal search keyword.
2. The application validates the keyword.
3. Valid event messages are protected and examined incrementally.
4. Matching events are selected.
5. Sanitized and redacted results are displayed.
6. The matching event count is reported.

Alternative flows:

- Case-sensitive matching is explicitly requested.
- No event matches the supplied keyword.

### UC-004 - Filter Events by Time Range

| Property       | Value                                      |
| -------------- | ------------------------------------------ |
| Primary actor  | CLI user                                   |
| Priority       | Should                                     |
| Requirements   | FR-011                                     |
| Trigger        | User supplies time-range criteria          |
| Preconditions  | Valid and comparable timestamps            |
| Postconditions | Events within the selected range displayed |

Main flow:

1. The user supplies time boundaries.
2. The application validates the boundaries.
3. Valid event timestamps are examined.
4. Events within the inclusive time range are selected.
5. Matching events are displayed safely.

Exception flows:

- Invalid timestamp representation.
- Start boundary later than the end boundary.
- Incompatible timestamp representations.

### UC-005 - Identify Recurring Errors

| Property       | Value                                      |
| -------------- | ------------------------------------------ |
| Primary actor  | CLI user                                   |
| Priority       | Should                                     |
| Requirements   | FR-012                                     |
| Trigger        | User requests recurring error analysis     |
| Preconditions  | Accessible supported input file            |
| Postconditions | Recurring error groups and counts reported |

Main flow:

1. The application identifies error events.
2. Comparable error messages are grouped.
3. Occurrences are counted.
4. Recurring error groups are reported.

A recurring group contains at least two occurrences.

The final activation syntax, grouping rules and memory
constraints will be established during technical design.

### UC-006 - Export a JSON Report

| Property       | Value                                           |
| -------------- | ----------------------------------------------- |
| Primary actor  | CLI user                                        |
| Priority       | Should                                          |
| Requirements   | FR-014                                          |
| Trigger        | User executes the report command                |
| Preconditions  | Valid source and writable permitted destination |
| Postconditions | Valid JSON report generated                     |

Main flow:

1. The user supplies source and destination paths.
2. The application validates both paths.
3. The source file is analyzed.
4. Report data is sanitized and redacted where applicable.
5. A structured JSON document is generated.
6. The report is written and completion is confirmed.

Exception flows:

- Unsupported export format.
- Existing destination.
- Destination resolves to the source file.
- Insufficient write permissions.
- Unrecoverable output failure.

A failed export must not be reported as successful.

### UC-007 - Handle Malformed Log Entries

| Property       | Value                                               |
| -------------- | --------------------------------------------------- |
| Priority       | Must                                                |
| Requirements   | FR-015                                              |
| Trigger        | Unsupported or malformed log content is encountered |
| Postconditions | Malformed input accounted for safely                |

Expected behavior:

- Distinguish malformed lines from valid events.
- Exclude malformed entries from valid-event statistics.
- Continue processing when recovery is safe.
- Avoid displaying untrusted malformed content directly.
- Report malformed-line counts.

Resource-limit violations and unrecoverable failures
must follow the technical error-handling policy.

### UC-008 - Display Application Help

| Property       | Value                                    |
| -------------- | ---------------------------------------- |
| Primary actor  | CLI user                                 |
| Priority       | Must                                     |
| Requirements   | FR-016                                   |
| Trigger        | User requests help                       |
| Postconditions | Relevant command documentation displayed |

The application must provide understandable usage
instructions without requiring an input file.

### UC-009 - Handle Execution Errors

| Property       | Value                           |
| -------------- | ------------------------------- |
| Priority       | Must                            |
| Requirements   | FR-017                          |
| Trigger        | Validation or execution failure |
| Postconditions | Controlled error result         |

Expected behavior:

- Identify the relevant error category.
- Display a concise and understandable diagnostic.
- Avoid unnecessary sensitive information.
- Return an appropriate non-zero process exit code.
- Avoid reporting failed operations as successful.

Precise exit-code values will be defined during technical
specification.

### UC-010 - Protect Sensitive Information

| Property       | Value                                        |
| -------------- | -------------------------------------------- |
| Priority       | Must                                         |
| Requirements   | FR-018                                       |
| Trigger        | Log-derived content is displayed or exported |
| Postconditions | Supported sensitive patterns are redacted    |

Expected behavior:

- Apply supported redaction rules before output.
- Sanitize unsafe terminal control sequences.
- Avoid unintended disclosure through diagnostic messages.
- Preserve the original input data.
- Perform redaction locally.

The application must not claim that supported redaction
rules detect every possible secret.

## 9. Business Rules

| ID     | Rule                                                            |
| ------ | --------------------------------------------------------------- |
| BR-001 | The original input file must never be modified.                 |
| BR-002 | Every physical line read must be accounted for.                 |
| BR-003 | Malformed lines must be distinguished from valid events.        |
| BR-004 | Severity statistics must use valid events only.                 |
| BR-005 | Keyword searches are case-insensitive by default.               |
| BR-006 | Severity comparisons are case-insensitive.                      |
| BR-007 | Empty files must not cause division-by-zero failures.           |
| BR-008 | No matching event is not an execution error.                    |
| BR-009 | Supported sensitive patterns must be redacted before output.    |
| BR-010 | Existing report files must not be silently overwritten.         |
| BR-011 | Analyzed data must remain local.                                |
| BR-012 | Unrecoverable execution failures must return controlled errors. |

A valid severity name may be normalized for classification
without modifying the source file.

## 10. Statistical Rules

### 10.1. Line Accounting

For a successfully completed analysis:

```text
Total lines = Valid entries + Malformed lines
```

Each physical input line is assigned to one category.

Blank lines are counted as malformed unless a subsequent
supported-format specification explicitly defines another
classification and updates the accounting rule.

### 10.2. Severity Distribution

```text
Valid entries =
    TRACE count
    + DEBUG count
    + INFO count
    + WARN count
    + ERROR count
    + FATAL count
```

Unsupported severity values must not contribute to
the valid severity distribution.

### 10.3. Error Rate

```text
Error rate = (ERROR count / Valid entries) * 100
```

FATAL events are counted separately.

The error rate represents ERROR-level events only.

### 10.4. Warning Rate

```text
Warning rate = (WARN count / Valid entries) * 100
```

### 10.5. Fatal Rate

```text
Fatal rate = (FATAL count / Valid entries) * 100
```

### 10.6. Empty Results

If the valid entry count is zero:

```text
Error rate   = 0.00%
Warning rate = 0.00%
Fatal rate   = 0.00%
```

All displayed percentage values use two decimal places.

## 11. Expected Outputs

### 11.1. Analysis Summary

Illustrative terminal output:

```text
DevLogAnalyzer

Analysis Summary
---------------------------------
Total lines       : 1000
Valid entries     : 980
Malformed lines   : 20

Severity Distribution
---------------------------------
TRACE             : 20
DEBUG             : 100
INFO              : 680
WARN              : 120
ERROR             : 55
FATAL             : 5

Error rate        : 5.61%
Warning rate      : 12.24%
Fatal rate        : 0.51%

Analysis completed.
```

### 11.2. Filtering Result

```text
Matching events:

2026-12-03 08:02:30 ERROR Database connection timeout
2026-12-03 08:05:42 ERROR Authentication service unavailable

Total matches: 2
```

### 11.3. Search Without Matches

```text
No matching events found.

Total matches: 0
```

### 11.4. Controlled Error

```text
Error: The specified input file could not be accessed.
```

These examples define representative functional output.

Exact formatting and report schemas will be established
during technical specification.

## 12. Functional Acceptance Scenarios

| ID     | Scenario                                 | Expected result                                    |
| ------ | ---------------------------------------- | -------------------------------------------------- |
| SC-001 | Analyze a valid log file                 | Accurate statistics and successful completion      |
| SC-002 | Analyze a nonexistent file               | Controlled failure                                 |
| SC-003 | Analyze an empty file                    | Zero-valued statistics without failure             |
| SC-004 | Analyze partially malformed content      | Valid events processed and malformed lines counted |
| SC-005 | Analyze an inaccessible file             | Controlled access error                            |
| SC-006 | Filter using an unsupported severity     | Argument rejected                                  |
| SC-007 | Search for an absent keyword             | Zero matches and successful completion             |
| SC-008 | Process recognized sensitive information | Supported patterns redacted before output          |
| SC-009 | Export to an existing destination        | Existing file preserved                            |
| SC-010 | Execute an unknown command               | Controlled error and usage guidance                |

### 12.1. Representative Test Data

```text
2026-12-03 08:00:01 INFO Application started
2026-12-03 08:00:05 INFO Database connected
2026-12-03 08:01:12 WARN Slow query detected
2026-12-03 08:02:30 ERROR Connection timeout
2026-12-03 08:03:14 INFO Connection restored
2026-12-03 08:05:42 ERROR Service unavailable
2026-12-03 08:06:10 WARN High memory consumption
2026-12-03 08:07:22 INFO Request completed
```

Expected analysis:

| Metric          | Expected value |
| --------------- | -------------: |
| Total lines     |              8 |
| Valid entries   |              8 |
| Malformed lines |              0 |
| TRACE           |              0 |
| DEBUG           |              0 |
| INFO            |              4 |
| WARN            |              2 |
| ERROR           |              2 |
| FATAL           |              0 |
| Error rate      |         25.00% |
| Warning rate    |         25.00% |
| Fatal rate      |          0.00% |

This dataset is synthetic and contains no production data.

## 13. Requirements Traceability

| Requirement | Use case |
| ----------- | -------- |
| FR-001      | UC-001   |
| FR-002      | UC-001   |
| FR-003      | UC-001   |
| FR-004      | UC-001   |
| FR-005      | UC-001   |
| FR-006      | UC-001   |
| FR-007      | UC-001   |
| FR-008      | UC-001   |
| FR-009      | UC-002   |
| FR-010      | UC-003   |
| FR-011      | UC-004   |
| FR-012      | UC-005   |
| FR-013      | UC-001   |
| FR-014      | UC-006   |
| FR-015      | UC-007   |
| FR-016      | UC-008   |
| FR-017      | UC-009   |
| FR-018      | UC-010   |

Non-functional requirements remain applicable across
all relevant use cases.

## 14. Security and Privacy Constraints

All functional operations must respect the following
constraints:

- Input files are untrusted.
- Log content must never be executed.
- Search keywords are treated as literal text.
- Input paths and arguments must be validated.
- Resource consumption must be controlled.
- Output must be sanitized and redacted as applicable.
- Original files must remain unchanged.
- Analysis must not transmit data externally.
- Error messages must avoid unnecessary sensitive content.
- Public test fixtures must use synthetic or explicitly
  reviewed data.

Detailed security controls will be established during
technical specification and threat modeling.

## 15. Out-of-Scope Behavior

V1 does not provide:

- Remote log collection.
- Continuous file monitoring.
- Distributed log processing.
- REST endpoints.
- Web interfaces.
- Database persistence.
- User authentication.
- AI-assisted analysis.
- Cloud-based log analysis.

These capabilities remain reserved for subsequent
development versions.

## 16. Pending Technical Specifications

The following matters remain open for step 13:

- Supported log formats and parsing grammar.
- Character encoding.
- Timestamp format and timezone policy.
- Maximum file size.
- Maximum line length.
- Memory and output limits.
- Exact process exit codes.
- Input and output path policy.
- JSON report structure.
- Recurring error activation and grouping.
- CLI argument validation details.
- Recoverable and unrecoverable error classification.

Architecture, threat modeling and test strategy remain
separate subsequent design activities.

## 17. Functional Specification Acceptance

This document is accepted when:

- All 18 functional requirements are traceable.
- Primary actors are identified.
- Command syntax and expected behavior are documented.
- Ten use cases are defined.
- Twelve business rules are established.
- Statistical calculations are unambiguous.
- Positive and negative acceptance scenarios are identified.
- Security and privacy constraints are preserved.
- Remaining technical decisions are explicitly identified.
- The maintainer reviews and approves the specification.

Document acceptance does not establish that the application
has been implemented or that its runtime behavior is verified.

## 18. References

- [Software requirements](requirements.md)
- [Project overview](../../README.md)
- [Security policy](../../SECURITY.md)
- [Development progress](../learning/PROGRESS.md)
- [Functional specification issue](https://github.com/Bambino48/dev-log-analyzer/issues/4)

## 19. Revision History

| Version | Date       | Description                                        |
| ------- | ---------- | -------------------------------------------------- |
| 1.0     | 2026-12-03 | Initial approved V1 functional specifications      |
| 1.1     | 2026-12-03 | Align keyword search with security control MIT-020 |

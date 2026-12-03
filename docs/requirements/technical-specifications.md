# DevLogAnalyzer - Technical Specifications

## 1. Document Information

| Property            | Value          |
| ------------------- | -------------- |
| Project             | DevLogAnalyzer |
| Development version | V1             |
| Document version    | 1.0            |
| Roadmap step        | 13             |
| Related issue       | #5             |
| Status              | Approved       |
| Last updated        | 2026-12-03     |

## 2. Purpose

This document defines the technical specifications of
DevLogAnalyzer V1.

It translates the approved software requirements and functional
specifications into implementation constraints, data representations,
processing rules, resource limits and technical acceptance conditions.

The detailed Java package architecture and component responsibilities
will be established during step 14.

The specifications describe intended behavior and constraints.
They do not establish that the application has been implemented.

## 3. Technical Environment

| Component                | Technology                    |
| ------------------------ | ----------------------------- |
| Programming language     | Java 21 LTS                   |
| Reference JDK            | Eclipse Temurin 21            |
| Build system             | Maven                         |
| Build launcher           | Maven Wrapper                 |
| Testing framework        | JUnit                         |
| Version control          | Git                           |
| Repository hosting       | GitHub Free                   |
| Continuous integration   | GitHub Actions                |
| Target operating systems | Windows and Linux             |
| Data storage             | Local filesystem              |
| Character encoding       | UTF-8                         |
| Application type         | Command-line application      |
| Network requirement      | None for runtime log analysis |

Java configuration must remain project-specific.

The V1 application must not require Spring Boot, a database,
a web server or an external service.

## 4. Technical Decision Registry

| ID     | Decision                                            |
| ------ | --------------------------------------------------- |
| TD-001 | Target Java 21 LTS                                  |
| TD-002 | Use Maven and Maven Wrapper                         |
| TD-003 | Support an initial structured plain-text log format |
| TD-004 | Use strict UTF-8 input decoding                     |
| TD-005 | Process log files incrementally                     |
| TD-006 | Enforce bounded file and line processing            |
| TD-007 | Represent timestamps using LocalDateTime            |
| TD-008 | Represent supported severity levels using an enum   |
| TD-009 | Use long values for event counters                  |
| TD-010 | Separate standard output and standard error         |
| TD-011 | Use explicit process exit codes                     |
| TD-012 | Prevent silent report overwrites                    |
| TD-013 | Use Picocli for command-line argument processing    |
| TD-014 | Use Jackson for optional JSON report serialization  |
| TD-015 | Keep analysis independent of external services      |
| TD-016 | Bound aggregation and result output                 |
| TD-017 | Preserve input files without modification           |
| TD-018 | Use automated testing with JUnit                    |

These decisions have been approved by the maintainer.

Dependency versions and Maven plugin versions will be selected
during the build configuration stages.

## 5. Supported Log Format

### 5.1. Initial Format

The initial supported format is:

```text
<DATE> <TIME> <LEVEL> <MESSAGE>
```

Example:

```text
2026-12-03 08:00:01 INFO Application started
2026-12-03 08:01:12 WARN Slow database query
2026-12-03 08:02:30 ERROR Connection timeout
```

Each physical line represents at most one log event.

The initial parser does not support multiline event reconstruction.

### 5.2. Field Definitions

| Field   | Format                  | Validation                        |
| ------- | ----------------------- | --------------------------------- |
| Date    | uuuu-MM-dd              | Valid calendar date               |
| Time    | HH:mm:ss                | Valid time of day                 |
| Level   | Supported severity name | Case-insensitive                  |
| Message | Non-blank text          | Must satisfy resource constraints |

The date and time fields are separated by one ASCII space.

One or more ASCII spaces separate the timestamp from
the severity and the severity from the message.

Leading whitespace before the timestamp is not supported.

Whitespace inside the message must be preserved.

A message containing only whitespace is malformed.

### 5.3. Parsing Rules

| ID      | Rule                                                                |
| ------- | ------------------------------------------------------------------- |
| PAR-001 | Each physical line is evaluated independently.                      |
| PAR-002 | The timestamp must satisfy strict date-time validation.             |
| PAR-003 | The severity must belong to the supported vocabulary.               |
| PAR-004 | Severity classification is case-insensitive.                        |
| PAR-005 | The message must not be blank.                                      |
| PAR-006 | Blank physical lines are malformed.                                 |
| PAR-007 | Unsupported multiline continuation lines are malformed.             |
| PAR-008 | Every accepted event receives its physical line number.             |
| PAR-009 | Malformed content is excluded from valid-event statistics.          |
| PAR-010 | Resource-limit and decoding failures follow the fatal error policy. |

A syntactically correct timestamp must also represent a valid
calendar date and time.

For example, February 30 must not be accepted.

### 5.4. Supported Severity Levels

| Severity | Meaning                                |
| -------- | -------------------------------------- |
| TRACE    | Fine-grained diagnostic information    |
| DEBUG    | Development and diagnostic information |
| INFO     | General operational information        |
| WARN     | Potential operational problem          |
| ERROR    | Application or operation failure       |
| FATAL    | Severe failure                         |

Severity values must be normalized using locale-independent
case conversion.

Unsupported values such as NOTICE or CRITICAL are malformed
in the initial format.

### 5.5. Unsupported Formats

The initial parser does not support:

- JSON logs.
- Syslog messages.
- Apache access logs.
- CSV logs.
- Multiline stack traces.
- Compressed log archives.
- Binary log formats.

Additional formats may be introduced in subsequent
development stages.

## 6. Character Encoding and Line Endings

### 6.1. Character Encoding

The application must read input files using explicit UTF-8 decoding.

Platform-default encoding must not determine input interpretation.

Malformed or unmappable UTF-8 sequences must produce a controlled
processing failure rather than silent character replacement.

A single UTF-8 byte order mark at the beginning of the file may
be recognized and skipped.

A byte order mark occurring elsewhere must not be silently removed
as though it were the initial encoding marker.

### 6.2. Supported Line Endings

The application must support:

- LF.
- CRLF.
- A final line without a terminating newline.

An isolated carriage return is not a supported line separator.

The line termination characters are excluded from the line length.

An empty file contains zero physical lines.

A terminating newline must not introduce an additional
artificial empty line.

Blank physical lines are counted as malformed.

### 6.3. Output Encoding

Exported JSON reports must use UTF-8 without a byte order mark.

Terminal output must preserve valid Unicode content where possible.

Terminal encoding behavior must be verified on the supported
operating systems.

## 7. Timestamp Policy

| Property                 | Specification                       |
| ------------------------ | ----------------------------------- |
| Java representation      | LocalDateTime                       |
| Log timestamp format     | uuuu-MM-dd HH:mm:ss                 |
| CLI timestamp format     | uuuu-MM-dd'T'HH:mm:ss               |
| Precision                | Seconds                             |
| Resolver style           | STRICT                              |
| Explicit timezone        | Not supported in the initial format |
| Automatic UTC conversion | Disabled                            |
| Time-range boundaries    | Inclusive                           |

The initial log format represents local date-time values
without timezone or offset information.

The application must not assume that these values represent UTC.

Time-range filtering compares local date-time values directly.

The start boundary must not be later than the end boundary.

Timestamps containing unsupported offsets or timezone information
must be rejected when supplied as filter arguments.

Examples:

```text
2026-12-03T08:00:00
2026-12-03T12:00:00
```

## 8. Conceptual Data Model

### 8.1. Log Entry

| Field      | Java type     | Constraint             |
| ---------- | ------------- | ---------------------- |
| lineNumber | long          | Greater than zero      |
| timestamp  | LocalDateTime | Non-null               |
| level      | LogLevel enum | Supported value        |
| message    | String        | Non-null and non-blank |

A valid log entry represents one successfully parsed event.

The line number identifies the physical source line.

The final implementation may use immutable Java records
where appropriate.

### 8.2. Log Severity

The severity model contains the following values:

```text
TRACE
DEBUG
INFO
WARN
ERROR
FATAL
```

An enum is preferred over unrestricted strings because it
constrains the accepted domain values.

### 8.3. Analysis Result

| Field          | Java type                        |
| -------------- | -------------------------------- |
| totalLines     | long                             |
| validEntries   | long                             |
| malformedLines | long                             |
| severityCounts | Map of LogLevel to long counters |
| errorRate      | double                           |
| warningRate    | double                           |
| fatalRate      | double                           |

All counters must be non-negative.

All supported severity levels must be represented in the
final statistics, including levels with zero occurrences.

Percentage values must remain within the range 0 to 100.

### 8.4. Match Summary

Filtering and searching require the following summary data:

| Field            | Java type |
| ---------------- | --------- |
| totalMatches     | long      |
| displayedMatches | long      |
| outputTruncated  | boolean   |

Matching events must be emitted incrementally.

An unbounded collection of matching entries must not be retained.

The final architecture must separate event processing from
terminal rendering.

## 9. File Processing Strategy

### 9.1. Incremental Processing

The application must process input files incrementally.

Loading the entire file into memory is prohibited for normal
analysis operations.

The conceptual sequence is:

```text
Validate input arguments
        |
        v
Validate source file
        |
        v
Open read-only input stream
        |
        v
Apply byte-counting limit
        |
        v
Decode UTF-8 strictly
        |
        v
Read a bounded physical line
        |
        v
Parse and validate
        |
        v
Update counters or emit results
        |
        v
Continue until completion or controlled failure
        |
        v
Close resources
        |
        v
Produce final result
```

### 9.2. Java API Direction

The implementation should primarily use:

- java.nio.file.Path
- java.nio.file.Files
- java.io.InputStream
- java.io.Reader
- java.nio.charset.CharsetDecoder
- java.time.LocalDateTime
- java.time.format.DateTimeFormatter
- java.util.EnumMap

Resource management must use try-with-resources where applicable.

### 9.3. Bounded Line Reading

A physical line must be limited during reading.

Checking the length only after an unrestricted readLine()
operation is insufficient.

The implementation must stop accumulating characters when
the configured line limit would be exceeded.

The operation must then terminate with a controlled
resource-limit failure.

### 9.4. File Changes During Processing

The application must enforce the actual byte-reading limit
in addition to checking the initial file size.

A file may grow between validation and processing.

The application must not claim that analysis represents an
immutable filesystem snapshot.

Detected file changes must be handled according to the
implementation and security policies.

V1 does not provide transactional snapshot guarantees for
files modified concurrently by other processes.

## 10. Resource Limits

The following limits are initial V1 engineering targets.

| ID      | Resource                              | Limit                   |
| ------- | ------------------------------------- | ----------------------- |
| LIM-001 | Input file size                       | 100 MiB                 |
| LIM-002 | Physical line length                  | 16384 UTF-16 code units |
| LIM-003 | Reference JVM heap                    | 256 MiB                 |
| LIM-004 | Search keyword length                 | 256 UTF-16 code units   |
| LIM-005 | Displayed search events               | 1000                    |
| LIM-006 | Displayed filtered events             | 1000                    |
| LIM-007 | Retained recurring error groups       | 10000                   |
| LIM-008 | Concurrent input files                | 1                       |
| LIM-009 | Retained recurring error message data | 16 MiB                  |

### 10.1. File Size Limit

The maximum input file size is:

```text
100 * 1024 * 1024 = 104857600 bytes
```

A file exactly at the limit may be accepted.

Reading beyond the limit must terminate the operation.

### 10.2. Line Length Limit

The maximum physical line length is 16384 Java UTF-16
code units, excluding line terminators.

The limit is not a count of Unicode code points.

A supplementary Unicode character may occupy two UTF-16
code units.

### 10.3. Reference Heap Limit

The reference verification environment will use:

```text
-Xmx256m
```

This setting limits the Java heap, not the total process memory.

The limit is a verification target and is not yet a
demonstrated application performance result.

### 10.4. Output Limits

Search and filter operations must display at most 1000
matching events.

The application must continue processing and counting
matches after the display limit is reached.

The summary must indicate whether output was truncated.

Example:

```text
Total matches     : 12500
Displayed matches : 1000
Output truncated  : Yes
```

### 10.5. Aggregation Limits

Recurring error analysis must enforce both:

- A maximum of 10000 distinct retained groups.
- A maximum of 16 MiB of retained message data, measured
  as UTF-8 bytes.

The message-data limit does not represent the total Java
heap occupied by aggregation structures.

If either limit prevents complete aggregation, the result
must be explicitly identified as incomplete.

These limits must be evaluated through practical testing
before V1 release acceptance.

## 11. Command-Line Argument Policy

### 11.1. Analyze

```text
devlog analyze <file>
```

The file argument is mandatory.

Unexpected arguments must be rejected.

### 11.2. Filter

```text
devlog filter <file> --level <levels>
```

Optional time-range syntax:

```text
devlog filter <file> --from <timestamp> --to <timestamp>
```

Combined criteria:

```text
devlog filter <file> --level ERROR,FATAL --from <timestamp> --to <timestamp>
```

Rules:

- At least one filtering criterion is required.
- Multiple severity values are comma-separated.
- Empty or unsupported severity values are rejected.
- Duplicate severity values are normalized without
  duplicating results.
- Severity values use OR semantics.
- Severity and time criteria use AND semantics.
- Both temporal boundaries are required when time-range
  filtering is requested.
- Time-range filtering remains a Should requirement.

### 11.3. Search

```text
devlog search <file> --keyword <text> [--case-sensitive]
```

Rules:

- A keyword is mandatory.
- Blank keywords are rejected.
- The keyword must satisfy LIM-004.
- The keyword is treated as literal text.
- Search is case-insensitive by default.
- Case-insensitive comparison must be locale-independent.
- Valid events are examined in their original order.

### 11.4. Report

```text
devlog report <file> --format json --output <destination>
```

Rules:

- The source and destination are mandatory.
- JSON is the initial supported export format.
- Unsupported formats are rejected.
- Existing destinations are rejected.
- The source file must not be used as the destination.

Report export remains a Should requirement.

### 11.5. Recurring Error Analysis

The proposed activation syntax is:

```text
devlog analyze <file> --recurring-errors
```

This capability remains a Should requirement.

Both ERROR and FATAL events are eligible for grouping.

Groups must distinguish severity levels.

Grouping uses exact message equality after the supported
redaction and sanitization operations.

A group becomes recurring when its occurrence count
reaches at least two.

The application must not claim that similar but different
messages represent the same underlying incident.

### 11.6. Help

Supported help syntax:

```text
devlog help
devlog --help
devlog <command> --help
```

Help operations must not open an input file.

An explicit help request must terminate successfully.

### 11.7. General Argument Rules

Unknown commands, unsupported options, missing required
arguments and unexpected positional arguments are rejected.

Repeated single-value options must not silently override
previous values.

Paths containing spaces must be accepted when correctly
quoted by the operating system shell.

The final launcher and executable distribution format will
be established during packaging.

## 12. Statistical Processing

### 12.1. Counters

The application must use long counters for:

- Total physical lines.
- Valid entries.
- Malformed lines.
- Severity occurrences.
- Matching events.

Counters must not become negative.

### 12.2. Accounting Invariants

For a successfully completed analysis:

```text
totalLines = validEntries + malformedLines
```

```text
validEntries = sum of all supported severity counters
```

### 12.3. Percentage Calculations

```text
errorRate = 100.0 * ERROR count / validEntries

warningRate = 100.0 * WARN count / validEntries

fatalRate = 100.0 * FATAL count / validEntries
```

When validEntries is zero, all percentages are zero.

ERROR and FATAL statistics are calculated separately.

Floating-point division must be used to avoid unintended
integer truncation.

Terminal percentages must be formatted with two decimal
places using a locale-independent decimal separator.

### 12.4. Deterministic Severity Ordering

Severity statistics must be presented in this order:

```text
TRACE
DEBUG
INFO
WARN
ERROR
FATAL
```

Output ordering must not depend on unspecified hash-map
iteration behavior.

## 13. Search and Filtering Strategy

### 13.1. Event Filtering

The filter operation must process valid log events in
their original source order.

The implementation must support membership checks against
the selected severity values.

EnumSet may be used for severity membership.

### 13.2. Literal Search

Keyword searching must not interpret user-provided keywords
as regular expressions.

A fixed literal search mechanism must be used.

Case-insensitive matching must be locale-independent.

Input data must not be modified to perform comparisons.

Keyword matching must operate on protected message
representations.

Sanitization and sensitive data redaction must occur
before keyword matching, including when the display
limit has already been reached.

Recognized raw sensitive values must not be used
as searchable message content.

This policy implements security control MIT-020.

### 13.3. Result Processing

Matching events must be sanitized and redacted before
terminal output.

Only the first permitted number of matching events may
be displayed.

All valid matching events must contribute to the total
match counter, including undisplayed events.

## 14. Input and Output Path Policy

### 14.1. Source File

The source path must:

- Identify an existing accessible regular file.
- Satisfy the configured size limit.
- Be opened for reading only.

Directories, devices, named pipes and other unsupported
file types must be rejected.

V1 must not perform recursive directory traversal.

Symbolic links must be rejected where their presence
can be detected reliably through the supported Java
filesystem APIs.

Platform-specific filesystem behavior and race conditions
must be evaluated during threat modeling.

An initial path check alone must not be treated as a
complete defense against concurrent filesystem changes.

### 14.2. Report Destination

The destination parent directory must already exist.

The application must not create arbitrary directory trees
as a side effect of report generation.

The destination must not already exist.

Exclusive file creation must be used to prevent silent
overwrites.

The destination must not identify the input file through
an alternative path or filesystem alias.

### 14.3. Failed Report Generation

A failed report operation must not be reported as successful.

The implementation must attempt safe cleanup of incomplete
files created by the current operation.

It must never delete a pre-existing destination.

If cleanup cannot be completed safely, the remaining
incomplete output must be reported.

## 15. Error Handling

### 15.1. Recoverable Errors

| Condition               | Required behavior  |
| ----------------------- | ------------------ |
| Blank line              | Count as malformed |
| Invalid timestamp       | Count as malformed |
| Unsupported severity    | Count as malformed |
| Missing message         | Count as malformed |
| Unsupported line format | Count as malformed |

Recoverable line errors do not prevent subsequent valid
lines from being processed.

Raw malformed content must not be emitted directly.

### 15.2. Unrecoverable Errors

| Condition                     | Required behavior    |
| ----------------------------- | -------------------- |
| Invalid CLI arguments         | Reject command       |
| Missing input file            | Reject operation     |
| Unreadable input file         | Reject operation     |
| Unsupported file type         | Reject operation     |
| File size limit exceeded      | Terminate processing |
| Line length limit exceeded    | Terminate processing |
| Invalid UTF-8                 | Terminate processing |
| Unrecoverable I/O failure     | Terminate processing |
| Report destination exists     | Reject export        |
| Report write failure          | Fail export          |
| Unexpected internal exception | Controlled failure   |

An incomplete analysis must never be presented as a
successfully completed full analysis.

If search or filter output has already been emitted,
the final diagnostic must clearly indicate that the
operation was incomplete.

### 15.3. Diagnostic Policy

Error messages must be concise and understandable.

Raw exception stack traces must not be displayed during
normal user-facing execution.

Sensitive log content must not be included in diagnostic
messages unless safely sanitized and redacted.

## 16. Process Exit Codes

| Code | Identifier       | Meaning                                      |
| ---- | ---------------- | -------------------------------------------- |
| 0    | SUCCESS          | Operation completed successfully             |
| 1    | INTERNAL_ERROR   | Unexpected internal failure                  |
| 2    | INVALID_ARGUMENT | Invalid command or argument                  |
| 3    | INPUT_ERROR      | Invalid or inaccessible input file           |
| 4    | RESOURCE_LIMIT   | Processing resource limit exceeded           |
| 5    | PROCESSING_ERROR | Unrecoverable decoding or processing failure |
| 6    | OUTPUT_ERROR     | Output generation or writing failure         |

### 16.1. Successful Conditions

The following conditions return SUCCESS when processing
completes normally:

- Empty input file.
- No matching events.
- Recoverable malformed lines.
- No valid events.
- Display truncation explicitly reported.
- Incomplete recurring aggregation explicitly reported.

The presence of ERROR or FATAL log events does not
constitute an application execution failure.

### 16.2. Process Termination

Exit-code handling must remain at the application boundary.

The reusable analysis engine must not terminate the
entire JVM directly.

Lower-level components must communicate failures through
appropriate return values or exceptions.

This allows the future backend to reuse the analysis engine.

## 17. Standard Output and Standard Error

| Stream | Responsibility                       |
| ------ | ------------------------------------ |
| stdout | Successful results, reports and help |
| stderr | Errors and operational diagnostics   |

Terminal output must not expose unsafe control sequences
originating from input data.

The application must neutralize untrusted terminal escape
sequences before rendering log-derived text.

The final exit code must communicate whether the overall
operation completed successfully.

## 18. JSON Report Specification

JSON export remains a Should requirement.

The initial report schema version is 1.

Example:

```json
{
    "schemaVersion": 1,
    "analysis": {
        "totalLines": 8,
        "validEntries": 8,
        "malformedLines": 0,
        "severityCounts": {
            "TRACE": 0,
            "DEBUG": 0,
            "INFO": 4,
            "WARN": 2,
            "ERROR": 2,
            "FATAL": 0
        },
        "errorRate": 25.0,
        "warningRate": 25.0,
        "fatalRate": 0.0
    }
}
```

### 18.1. Serialization Rules

- Use valid JSON syntax.
- Encode the report using UTF-8.
- Represent counters as JSON numbers.
- Represent percentages as finite JSON numbers.
- Include all supported severity levels.
- Do not embed raw malformed lines.
- Do not include absolute source paths by default.
- Do not include raw log messages in the initial
  statistics-only report.
- Do not serialize arbitrary internal application objects.
- Do not overwrite existing files.

JSON output must be produced using a controlled serializer
rather than manual string concatenation.

The initial report contains aggregated statistics only.

No remote transmission is required.

## 19. Dependency Strategy

### 19.1. Java Standard Library

| Dependency area  | Responsibility                            |
| ---------------- | ----------------------------------------- |
| Java NIO         | Filesystem access                         |
| Java IO          | Incremental input processing              |
| Java Time        | Strict date-time handling                 |
| Java Collections | Counters and bounded aggregation          |
| Java Regex       | Controlled parsing and redaction patterns |

Standard library capabilities must be preferred when they
satisfy the requirements without unnecessary complexity.

### 19.2. External Dependencies

| Dependency | Responsibility                   | Scope                             |
| ---------- | -------------------------------- | --------------------------------- |
| Picocli    | Command-line argument processing | Runtime                           |
| Jackson    | JSON report serialization        | Runtime when export is introduced |
| JUnit      | Automated testing                | Test                              |

Picocli is selected to reduce unnecessary manual argument
parsing complexity.

Jackson is selected to produce structured JSON safely
without manual serialization.

Jackson must not be introduced until JSON export requires it.

JUnit provides the foundation for automated Java tests.

### 19.3. Dependency Governance

Each introduced dependency must:

- Have a justified responsibility.
- Use an explicitly managed version.
- Be compatible with Java 21.
- Have an acceptable license.
- Be reviewed for known vulnerabilities.
- Avoid unnecessary transitive dependencies.

Dependency and plugin versions must be selected and
documented during Maven initialization.

No dependency installation is authorized by this
specification alone.

## 20. Security Constraints

| ID      | Constraint                                            |
| ------- | ----------------------------------------------------- |
| SEC-001 | Treat all input files as untrusted data.              |
| SEC-002 | Validate command-line arguments before processing.    |
| SEC-003 | Restrict input processing to supported regular files. |
| SEC-004 | Enforce file size limits during actual reading.       |
| SEC-005 | Enforce line limits during character accumulation.    |
| SEC-006 | Reject malformed UTF-8 input safely.                  |
| SEC-007 | Use controlled parsing and bounded input sizes.       |
| SEC-008 | Neutralize unsafe terminal control sequences.         |
| SEC-009 | Redact supported sensitive patterns before output.    |
| SEC-010 | Prevent silent report overwrites.                     |
| SEC-011 | Preserve the original source file.                    |
| SEC-012 | Avoid transmitting analyzed data externally.          |
| SEC-013 | Avoid unnecessary sensitive diagnostics.              |
| SEC-014 | Control dependency versions and vulnerabilities.      |
| SEC-015 | Bound memory-intensive processing structures.         |

### 20.1. Regular Expression Safety

Regular expressions used for parsing and redaction must
avoid unnecessary ambiguous repetition and uncontrolled
backtracking.

User search keywords must not become regular expressions.

Bounded input sizes complement safe pattern design but
do not replace it.

### 20.2. Sensitive Data Redaction

The application must apply its supported redaction rules
before releasing log-derived messages to output components.

The detailed patterns, ordering and residual disclosure
risks will be established during step 15.

Redaction must not modify the original source file.

The application must not claim comprehensive detection
of every possible sensitive value.

### 20.3. Security Verification

Documented controls are implementation obligations.

Their operational effectiveness must be established
through appropriate implementation and security tests.

## 21. Performance Characteristics

### 21.1. Processing Complexity

Let:

- B represent the number of input bytes.
- N represent the number of physical lines.
- K represent the number of supported severity levels.
- G represent the number of retained recurring error groups.

The initial analyzer must make one sequential pass over
the input file.

Severity aggregation requires a fixed number of counters
for the supported severity vocabulary.

Basic analysis must not retain all parsed events.

Processing time depends on input size and the complexity
of parsing and matching each line.

### 21.2. Memory Characteristics

Basic analysis must retain only bounded line data,
current event data and fixed-size aggregation state.

Search and filter operations must not retain an
unbounded list of matches.

Recurring error analysis must enforce both its group
count and message-data limits.

Actual heap and process memory usage must be measured
during subsequent verification.

### 21.3. Reference Verification Environment

The initial performance verification target is:

- Java 21.
- A maximum reference heap of 256 MiB.
- Synthetic UTF-8 input.
- A supported local filesystem.
- Input up to the configured 100 MiB file limit.

No throughput, execution-time or measured memory result
is claimed before practical implementation and testing.

## 22. Portability and Build Constraints

The application must support Windows and Linux.

Implementation must avoid:

- Hardcoded personal filesystem paths.
- Platform-specific path concatenation.
- Implicit platform-default input encoding.
- Unnecessary operating-system-specific commands.
- Dependence on a particular terminal application.

Maven must compile the application for Java 21.

The Maven Wrapper must provide a controlled build entry point.

Dependency and plugin versions must be managed explicitly.

Build configuration and verification commands must be
documented.

## 23. Technical Acceptance Scenarios

| ID      | Scenario                                      | Expected result                                   |
| ------- | --------------------------------------------- | ------------------------------------------------- |
| TAS-001 | Analyze a supported UTF-8 file                | Correct analysis                                  |
| TAS-002 | Analyze LF and CRLF fixtures                  | Equivalent event statistics                       |
| TAS-003 | Analyze a final unterminated line             | Final event processed                             |
| TAS-004 | Analyze an empty file                         | Zero counters and exit 0                          |
| TAS-005 | Process an impossible calendar date           | Line counted as malformed                         |
| TAS-006 | Process an unsupported severity               | Line counted as malformed                         |
| TAS-007 | Process malformed UTF-8                       | Controlled processing error                       |
| TAS-008 | Exceed the file byte limit                    | Controlled resource-limit failure                 |
| TAS-009 | Exceed the line length limit                  | Controlled resource-limit failure                 |
| TAS-010 | Exceed the displayed match limit              | Complete match count and truncation indicator     |
| TAS-011 | Supply an unsupported file type               | Input rejected                                    |
| TAS-012 | Supply an invalid CLI argument                | Exit code 2                                       |
| TAS-013 | Export to an existing destination             | Destination preserved                             |
| TAS-014 | Process unsafe terminal sequences             | Unsafe output neutralized                         |
| TAS-015 | Process supported sensitive patterns          | Sensitive output redacted                         |
| TAS-016 | Exceed recurring aggregation limits           | Incomplete aggregation explicitly reported        |
| TAS-017 | Analyze a source containing ERROR events      | Successful execution if processing succeeds       |
| TAS-018 | Analyze an input at the configured file limit | Completion within applicable resource constraints |
| TAS-019 | Compare source before and after processing    | Source content unchanged                          |
| TAS-020 | Serialize an analysis result                  | Valid UTF-8 JSON report                           |

Scenarios involving Should requirements apply when the
corresponding capabilities are introduced.

These are planned acceptance scenarios, not executed tests.

## 24. Technical Traceability

| Requirement | Technical specification |
| ----------- | ----------------------- |
| FR-001      | Sections 5, 9 and 14    |
| FR-002      | Sections 11 and 14      |
| FR-003      | Sections 9 and 10       |
| FR-004      | Sections 5 and 6        |
| FR-005      | Sections 5 and 8        |
| FR-006      | Sections 5 and 7        |
| FR-007      | Sections 8 and 12       |
| FR-008      | Section 12              |
| FR-009      | Sections 11 and 13      |
| FR-010      | Sections 11 and 13      |
| FR-011      | Sections 7, 11 and 13   |
| FR-012      | Sections 10 and 11      |
| FR-013      | Sections 12 and 17      |
| FR-014      | Sections 14 and 18      |
| FR-015      | Sections 5 and 15       |
| FR-016      | Section 11              |
| FR-017      | Sections 15 and 16      |
| FR-018      | Sections 17 and 20      |
| NFR-001     | Sections 9, 10 and 21   |
| NFR-002     | Sections 14 and 20      |
| NFR-003     | Sections 18 and 20      |
| NFR-004     | Sections 8 and 16       |
| NFR-005     | Sections 16, 19 and 23  |
| NFR-006     | Section 22              |
| NFR-007     | Sections 15 and 16      |
| NFR-008     | Sections 11 and 17      |
| NFR-009     | Sections 12 and 23      |
| NFR-010     | Sections 19 and 22      |
| NFR-011     | Sections 8 and 16       |
| NFR-012     | Sections 9, 14 and 20   |

## 25. Remaining Design Decisions

The following matters remain assigned to subsequent stages.

| ID      | Decision                                   | Target step     |
| ------- | ------------------------------------------ | --------------- |
| PTS-001 | Java package structure                     | 14              |
| PTS-002 | Component boundaries and dependencies      | 14              |
| PTS-003 | Public analysis engine contracts           | 14              |
| PTS-004 | Detailed threat model                      | 15              |
| PTS-005 | Sensitive data redaction rules             | 15              |
| PTS-006 | Filesystem race-condition mitigations      | 15              |
| PTS-007 | Automated test organization                | 16              |
| PTS-008 | Measurable quality and performance targets | 16              |
| PTS-009 | Maven plugin and dependency versions       | 17-18           |
| PTS-010 | Launcher and distribution mechanism        | Packaging stage |

These decisions must be resolved when relevant.

The technical specifications may be refined when
implementation evidence reveals a justified limitation.

## 26. Technical Specification Acceptance

This document is accepted when:

- The initial log format is explicitly defined.
- Parsing and encoding policies are documented.
- Timestamp and severity representations are established.
- File processing and resource limits are specified.
- CLI argument validation is defined.
- Statistical calculations are unambiguous.
- Error categories and exit codes are documented.
- Input and output path policies are established.
- Dependencies are selected and justified.
- Security constraints are identified.
- Technical acceptance scenarios are documented.
- All 30 functional and non-functional requirements
  are referenced.
- Remaining design decisions are assigned to appropriate
  roadmap stages.
- The maintainer reviews and approves the document.

Document approval does not establish implementation
completion, performance compliance or security effectiveness.

## 27. References

- [Software requirements](requirements.md)
- [Functional specifications](functional-specifications.md)
- [Project overview](../../README.md)
- [Security policy](../../SECURITY.md)
- [Contribution guidelines](../../CONTRIBUTING.md)
- [Development progress](../learning/PROGRESS.md)
- [Technical specification issue](https://github.com/Bambino48/dev-log-analyzer/issues/5)

## 28. Revision History

| Version | Date       | Description                                   |
| ------- | ---------- | --------------------------------------------- |
| 1.0     | 2026-12-03 | Initial approved V1 technical specifications  |
| 1.1     | 2026-12-03 | Establish protected-message search processing |

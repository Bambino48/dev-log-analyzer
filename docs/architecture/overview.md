# DevLogAnalyzer - Software Architecture

## 1. Document Information

| Property            | Value                            |
| ------------------- | -------------------------------- |
| Project             | DevLogAnalyzer                   |
| Development version | V1                               |
| Document version    | 1.8                              |
| Roadmap step        | 14                               |
| Related issue       | #6                               |
| Status              | Approved                         |
| Last updated        | 2026-12-20                       |
| Architecture style  | Pragmatic Hexagonal Architecture |
| Build structure     | Single Maven module              |

## 2. Purpose

This document defines the software architecture of DevLogAnalyzer V1.

It establishes component responsibilities, package boundaries,
dependency rules, application contracts, processing flows,
security boundaries and architectural evolution principles.

The architecture supports the approved software requirements,
functional specifications and technical specifications.

It describes the intended V1 organization and explicitly identifies
implemented components, including the integrated M02 filesystem adapter,
step 24 log-level classification, step 25 format recognition and the
integrated step 27 concrete parser and locally verified step 28 analysis service.

## 3. Architectural Drivers

| ID      | Driver                                          |
| ------- | ----------------------------------------------- |
| DRV-001 | Secure processing of untrusted log files        |
| DRV-002 | Incremental and bounded input processing        |
| DRV-003 | Accurate statistical analysis                   |
| DRV-004 | Independent component testing                   |
| DRV-005 | Separation of business logic and infrastructure |
| DRV-006 | Windows and Linux portability                   |
| DRV-007 | Local execution without external services       |
| DRV-008 | Future backend integration                      |
| DRV-009 | Maintainable and understandable source code     |
| DRV-010 | Controlled dependency management                |

These drivers guide architectural decisions throughout V1.

## 4. Architecture Principles

| ID     | Principle                    |
| ------ | ---------------------------- |
| AP-001 | Separation of concerns       |
| AP-002 | High cohesion                |
| AP-003 | Low coupling                 |
| AP-004 | Dependency inversion         |
| AP-005 | Explicit component contracts |
| AP-006 | Security by design           |
| AP-007 | Secure defaults              |
| AP-008 | Incremental complexity       |
| AP-009 | Testability                  |
| AP-010 | Framework independence       |
| AP-011 | Resource ownership           |
| AP-012 | Data minimization            |

Abstractions must introduce measurable architectural value.

Interfaces, layers and design patterns must not be added
solely to increase architectural complexity.

## 5. Architecture Style

DevLogAnalyzer V1 adopts a pragmatic implementation of
Hexagonal Architecture, also known as Ports and Adapters.

The application is organized around:

- Domain.
- Application.
- Driving adapters.
- Driven adapters.
- Bootstrap.

The first version uses one Maven module with explicit
Java package boundaries.

Physical Maven module separation may be introduced later
when justified by concrete development requirements.

The architecture does not require a dependency injection
framework.

Object construction and dependency wiring are performed
explicitly at the composition root.

See ADR-001 for the architectural style decision.

## 6. System Context

```mermaid
flowchart LR
    User["CLI User"]
    App["DevLogAnalyzer V1"]
    Input["Local Log File"]
    Terminal["Terminal"]
    Report["Optional JSON Report"]

    User -->|"Commands"| App
    Input -->|"Read-only input"| App
    App -->|"Results and diagnostics"| Terminal
    App -->|"Exclusive file creation"| Report
```

The user invokes the application through a command-line interface.

DevLogAnalyzer reads local log files and produces diagnostic
information through terminal output or optional JSON reports.

The application does not require network access during
runtime log analysis.

No database, remote API or external analysis service is
part of the V1 runtime architecture.

## 7. Logical Architecture

```mermaid
flowchart TD
    Bootstrap["Bootstrap / Composition Root"]
    CLI["CLI Driving Adapter"]
    Application["Application Use Cases"]
    Domain["Domain"]
    Ports["Application Output Ports"]
    Filesystem["Filesystem Adapter"]
    Parser["Parsing Adapter"]
    Reporting["Reporting Adapter"]
    Security["Security Adapter"]

    Bootstrap --> CLI
    Bootstrap --> Application
    Bootstrap --> Filesystem
    Bootstrap --> Parser
    Bootstrap --> Reporting
    Bootstrap --> Security

    CLI --> Application
    Application --> Domain
    Application --> Ports

    Filesystem -.->|"Implements"| Ports
    Parser -.->|"Implements"| Ports
    Reporting -.->|"Implements"| Ports
    Security -.->|"Implements"| Ports

    Parser --> Domain
    Reporting --> Domain
```

Arrows describe permitted source-code dependencies or
explicit interface implementation relationships.

Runtime communication may occur through injected
implementations of application-owned contracts.

## 8. Package Architecture

The proposed root Java package is:

```text
io.github.bambino48.devloganalyzer
```

The proposed Maven coordinates are:

```text
groupId:    io.github.bambino48
artifactId: dev-log-analyzer
```

### 8.1. Source Structure

```text
src/
├── main/
│   ├── java/
│   │   └── io/github/bambino48/devloganalyzer/
│   │       ├── bootstrap/
│   │       ├── domain/
│   │       │   ├── model/
│   │       │   ├── analysis/
│   │       │   └── exception/
│   │       ├── application/
│   │       │   ├── port/
│   │       │   │   ├── in/
│   │       │   │   └── out/
│   │       │   ├── usecase/
│   │       │   ├── model/
│   │       │   └── exception/
│   │       └── adapter/
│   │           ├── in/
│   │           │   └── cli/
│   │           │       └── command/
│   │           └── out/
│   │               ├── filesystem/
│   │               ├── parsing/
│   │               ├── reporting/
│   │               └── security/
│   └── resources/
└── test/
    ├── java/
    │   └── io/github/bambino48/devloganalyzer/
    └── resources/
        └── fixtures/
```

This structure describes the intended package organization.

Packages and classes must be introduced progressively
when required by implementation steps.

Empty architectural packages are not required before
their responsibilities are implemented.

### 8.2. Package Responsibilities

| Package                | Responsibility                                   |
| ---------------------- | ------------------------------------------------ |
| bootstrap              | Application startup and dependency assembly      |
| domain.model           | Core business data                               |
| domain.analysis        | Analysis and aggregation rules                   |
| domain.exception       | Domain-specific failures when justified          |
| application.port.in    | Public application operation contracts           |
| application.port.out   | Required technical service contracts             |
| application.usecase    | Application operation orchestration              |
| application.model      | Application requests and results                 |
| application.exception  | Application failure categories                   |
| adapter.in.cli         | Command-line integration                         |
| adapter.in.cli.command | Individual command implementations               |
| adapter.out.filesystem | Validated and bounded file access                |
| adapter.out.parsing    | Log format interpretation                        |
| adapter.out.reporting  | Terminal rendering and report serialization      |
| adapter.out.security   | Output sanitization and sensitive data redaction |

## 9. Domain Layer

The domain contains business concepts and analysis rules.

It must remain independent of:

- Picocli.
- Jackson.
- Spring Boot.
- Filesystem access.
- Terminal rendering.
- Network communication.

The domain may use appropriate Java standard library types.

### 9.1. Planned Domain Components

| ID      | Component           | Responsibility                       |
| ------- | ------------------- | ------------------------------------ |
| DOM-001 | LogLevel            | Supported severity vocabulary        |
| DOM-002 | LogEntry            | Immutable parsed log event           |
| DOM-003 | AnalysisResult      | Immutable statistical result         |
| DOM-004 | AnalysisAccumulator | Incremental statistical aggregation  |
| DOM-005 | MatchSummary        | Summary of matching events           |
| DOM-006 | SeverityStatistics  | Severity distribution representation |

Component names describe the current design direction.

They may be refined when implementation demonstrates
that a simpler representation is sufficient.

### 9.2. Domain Invariants

| ID      | Invariant                                                      |
| ------- | -------------------------------------------------------------- |
| INV-001 | A valid event has a positive physical line number.             |
| INV-002 | A valid event has a non-null timestamp.                        |
| INV-003 | A valid event has a supported severity.                        |
| INV-004 | A valid event has a non-blank message.                         |
| INV-005 | Statistical counters are non-negative.                         |
| INV-006 | Total lines equal valid entries plus malformed lines.          |
| INV-007 | Severity counters sum to the valid-entry count.                |
| INV-008 | Calculated percentages remain between zero and one hundred.    |
| INV-009 | Displayed matches do not exceed total matches.                 |
| INV-010 | Published result objects do not expose mutable internal state. |

The domain must enforce applicable invariants at
appropriate construction or operation boundaries.

Mutable aggregation state must remain encapsulated.

### 9.3. Log-Level Domain Contract

DOM-001 defines the canonical severity vocabulary and its ordering.

| Level | Internal severity |
| --- | ---: |
| TRACE | 10 |
| DEBUG | 20 |
| INFO | 30 |
| WARN | 40 |
| ERROR | 50 |
| FATAL | 60 |

Severity values are explicit internal ordering values and must not be
interpreted as external protocol severity codes.

The domain exposes:

- severity(): return the explicit ordering value.
- isAtLeast(LogLevel): compare using inclusive ordering.
- isMoreSevereThan(LogLevel): compare using strict ordering.
- fromToken(String): resolve a canonical textual severity.

Textual classification accepts only canonical ASCII severity tokens,
independently of letter case and the default locale.

Null, empty, unknown, non-ASCII, oversized and malformed tokens return
an empty Optional. Classification does not trim whitespace, recognize
aliases or assign an implicit fallback severity.

Comparison operations reject null arguments.

The domain does not extract severity tokens from complete physical
lines, detect log formats, access files, aggregate statistics or render
output. Format-specific token extraction belongs to parsing adapters.

Successful severity classification does not establish the trustworthiness
of the remaining event content.

The step 24 implementation passed all 74 dedicated tests and achieved
100% instruction, line and branch coverage in the local Windows build
on 2026-12-17. PR #31 contribution CI passed all 394 tests with
100% instruction, line and branch coverage; post-integration main
run 49971779494 succeeded.

## 10. Application Layer

The application layer coordinates business operations.

It invokes domain behavior and technical services through
explicit contracts.

It does not directly depend on external frameworks.

### 10.1. Application Operations

| ID      | Operation              | Responsibility                               |
| ------- | ---------------------- | -------------------------------------------- |
| APP-001 | AnalyzeLogs            | Analyze an input source                      |
| APP-002 | FilterLogs             | Select matching events                       |
| APP-003 | SearchLogs             | Search event messages                        |
| APP-004 | ExportReport           | Generate an optional JSON report             |
| APP-005 | AnalyzeRecurringErrors | Perform optional recurring error aggregation |

Operations APP-004 and APP-005 remain associated with
Should requirements.

Recurring error analysis may be implemented as an optional
analysis capability rather than a separate public use case.

### 10.2. Application Responsibilities

The application layer is responsible for:

- Coordinating validated operation requests.
- Acquiring and releasing input resources.
- Invoking the configured parser.
- Coordinating incremental aggregation.
- Applying match criteria.
- Enforcing application-level output limits.
- Protecting log-derived content before output.
- Returning operation results.
- Propagating controlled failure information.

The application layer must not terminate the JVM.

### 10.3. Step 28 Analysis Service Checkpoint

`AnalyzeLogsService` implements PIN-001 using injected LogSource and
LogParser ports, without concrete adapter dependencies. The service owns
the opened LogLineReader and closes it using try-with-resources. Each
physical line is processed once; sequential line numbers and parser
outcome identity are checked. Valid entries contribute to severity counts;
malformed outcomes contribute only to the malformed count. Counters use
checked arithmetic and AnalysisResult enforces aggregate invariants.

```mermaid
flowchart TD
    Service[AnalyzeLogsService] --> Reader[LogLineReader]
    Reader --> Parser[LogParser]
    Parser -->|Valid| Valid[Valid and severity counts]
    Parser -->|Malformed| Invalid[Malformed count]
    Valid --> Result[AnalysisResult after successful closure]
    Invalid --> Result
    Reader -->|Fatal I/O failure| Failure[LogAnalysisException]
```

No partial result is returned after a fatal read or closure failure.
The aggregate-only operation emits no log messages; sanitization,
redaction, event sinks and CLI composition remain separate work.

## 11. Application Ports

Ports define contracts between application operations
and their external callers or required services.

Interfaces must be introduced only when they provide
a meaningful architectural boundary.

### 11.1. Input Ports

| ID      | Port                | Responsibility                |
| ------- | ------------------- | ----------------------------- |
| PIN-001 | AnalyzeLogsUseCase  | Expose log analysis           |
| PIN-002 | FilterLogsUseCase   | Expose event filtering        |
| PIN-003 | SearchLogsUseCase   | Expose keyword searching      |
| PIN-004 | ExportReportUseCase | Expose optional report export |

Input ports must not expose framework-specific types.

Application requests and results must be usable without
Picocli or Spring Boot.

### 11.2. Output Ports

| ID       | Port            | Responsibility                             |
| -------- | --------------- | ------------------------------------------ |
| POUT-001 | LogSource       | Provide controlled incremental input       |
| POUT-002 | LogParser       | Convert physical lines into parse outcomes |
| POUT-003 | SafeEventSink   | Consume protected matching events          |
| POUT-004 | ReportWriter    | Persist an optional analysis report        |
| POUT-005 | OutputSanitizer | Neutralize unsafe output content           |
| POUT-006 | DataRedactor    | Apply supported sensitive data protection  |

Output ports are owned by the application layer.

Technical adapters implement the corresponding contracts.

The final Java method signatures will be established
during implementation.

### 11.3. Resource Ownership

A source-reading session must have an explicit owner.

The application use case owns the resources acquired
for the operation.

Resources must be released on:

- Successful completion.
- Validation or processing failure.
- Resource-limit violation.
- Output failure.
- Unexpected exceptions.

The input contract must support deterministic closure.

A closeable reader or cursor is preferred over an
unbounded collection of input lines.

### 11.4. Parse Outcomes

Parsing must distinguish:

- A valid structured event.
- A recoverable malformed line.

Unrecoverable decoding, resource-limit and I/O failures
must not be incorrectly classified as ordinary malformed lines.

The representation of parse outcomes must be explicit.

Returning null to represent every possible parsing
failure is discouraged.

## 12. Driving Adapters

Driving adapters initiate application operations.

### 12.1. CLI Adapter

The V1 driving adapter is the command-line interface.

Picocli is responsible for command and option processing.

The CLI adapter is responsible for:

- Command registration.
- Argument interpretation.
- Application request construction.
- Application operation invocation.
- User-facing diagnostic selection.
- Standard output and standard error integration.
- Process exit-code mapping.

### 12.2. Planned CLI Components

| ID      | Component      | Responsibility             |
| ------- | -------------- | -------------------------- |
| CLI-001 | RootCommand    | Root command configuration |
| CLI-002 | AnalyzeCommand | Analysis command           |
| CLI-003 | FilterCommand  | Filtering command          |
| CLI-004 | SearchCommand  | Search command             |
| CLI-005 | ReportCommand  | Optional export command    |

Help behavior may be provided through Picocli where
it satisfies the functional requirements.

The CLI adapter must not implement domain statistics
or directly bypass application security policies.

## 13. Driven Adapters

Driven adapters implement technical capabilities
required by the application layer.

### 13.1. Planned Components

| ID      | Component               | Responsibility                      |
| ------- | ----------------------- | ----------------------------------- |
| ADP-001 | FileLogSource           | Open validated local input sources  |
| ADP-002 | BoundedLogReader        | Enforce incremental line limits     |
| ADP-003 | PlainTextLogParser      | Interpret the supported text format |
| ADP-004 | TerminalReportRenderer  | Render protected analysis output    |
| ADP-005 | JsonReportWriter        | Write optional UTF-8 JSON reports   |
| ADP-006 | TerminalOutputSanitizer | Neutralize unsafe terminal content  |
| ADP-007 | SensitiveDataRedactor   | Apply supported redaction rules     |

### 13.2. Filesystem Adapter

The filesystem adapter owns technical file-access logic.

It must:

- Validate supported file types.
- Open source files in read-only mode.
- Enforce actual byte-reading limits.
- Decode input using strict UTF-8.
- Read bounded physical lines.
- Release acquired resources.

The adapter must not calculate business statistics.

#### M02 Implementation Checkpoint

The locally verified filesystem implementation preserves the existing
`LogSource.open(Path)` and `LogLineReader.readNext()` contracts. The
caller owns the returned reader and must close it.

```mermaid
flowchart TD
    PORT["LogSource port"] --> SOURCE["FileLogSource"]
    SOURCE --> VALIDATOR["FileSourceValidator"]
    SOURCE --> CHANNEL["Read-only channel"]
    CHANNEL --> BYTES["BoundedInputStream"]
    BYTES --> DECODER["Strict UTF-8 decoder"]
    DECODER --> READER["BoundedLogReader"]
    READER --> RAW["RawLogLine / EOF"]
```

`FileSourceValidator` checks path components, file type, accessibility
and metadata size. `FileLogSource` opens the channel and rechecks type,
file keys and size; its internal `FileAccess` boundary supports controlled
failure tests without changing the public ports. `BoundedInputStream`
counts bytes and probes one extra byte at the limit without delivering it.
`BoundedLogReader` incrementally assembles physical lines, handles LF,
CRLF, one initial BOM and final unterminated lines, and returns numbered
`RawLogLine` instances or EOF. Empty files produce no lines. Fatal read
errors are terminal. `InputResourceLimitException` is an application-owned
`IOException` subtype for resource-limit violations.

These components do not parse log entries, redact secrets, calculate
statistics or map CLI exit codes. Metadata rechecks do not establish
atomic file identity, a snapshot or a sandbox. See the security policy
for remaining filesystem races and safe operating assumptions.

### 13.3. Parsing Adapter

The parser converts a bounded physical line into a
structured parse outcome.

It must implement the supported log format described
in the technical specifications.

It must not:

- Read the complete source file.
- Calculate application statistics.
- Write directly to terminal output.
- Terminate the JVM.

#### Step 25 Format Recognition Checkpoint

`PlainTextLogFormat` is a package-private, stateless component in
`adapter.out.parsing`. It supports the initial structured plain-text
format only: `<DATE> <TIME> <LEVEL> <MESSAGE>`. It validates fixed-width
ASCII timestamps using strict calendar resolution and LocalDateTime,
without timezone inference. It delegates severity classification to
LogLevel and preserves message content after consuming ASCII separator
spaces. Blank messages and embedded CR/LF are rejected.

The component returns an Optional of immutable Fields or an empty
Optional for malformed content. Null and input exceeding 16384 UTF-16
code units are precondition failures, not recoverable malformed results.
Fields redact message content in toString; successful recognition does
not sanitize or redact the underlying message. The duplicated line
limit must remain aligned with bounded ingestion.

Step 25 introduced no file I/O, dependencies, format registry or public
port changes. PR #32 contribution CI passed all 507 tests with 100%
instruction, line and branch coverage; main run 49993164589 succeeded.

#### Step 27 Concrete Parser Checkpoint

ADP-003 `PlainTextLogParser` is a public final, stateless implementation
of POUT-002 `LogParser`. It delegates recognition to PlainTextLogFormat
and preserves the physical line number in either parse outcome.

```mermaid
flowchart TD
    Raw[RawLogLine] --> Parser[PlainTextLogParser]
    Parser --> Format[PlainTextLogFormat]
    Format -->|Recognized fields| Entry[LogEntry]
    Entry --> Valid[ParseResult.Valid]
    Format -->|Malformed content| Malformed[ParseResult.Malformed]
    Format -->|Oversized input| Failure[Propagated exception]
```

Null input raises NullPointerException; oversized content raises
IllegalArgumentException. Neither is converted into a malformed result.
The adapter does not catch arbitrary failures, access files, log raw
content, sanitize messages or calculate statistics. Output protection
remains mandatory before display or export. Composition-root wiring
remains pending; aggregate orchestration is locally verified in step 28.

| Requirement | Adapter-level status |
| --- | --- |
| PAR-001 | Independent physical lines verified |
| PAR-002 | Strict timestamp validation verified |
| PAR-003 | Supported severity vocabulary verified |
| PAR-004 | Case-insensitive severity recognition verified |
| PAR-005 | Non-blank message validation verified |
| PAR-006 | Blank lines rejected |
| PAR-007 | Nonconforming continuation lines rejected |
| PAR-008 | Physical line number preserved |
| PAR-009 | Statistical exclusion locally verified in step 28 |
| PAR-010 | Oversized input failure propagated; fatal decoding and resource failures locally verified through step 28 service |

All 52 parser tests and 113 format tests passed locally. The parsing
package achieved 100% instruction, line and branch coverage. PR #33
passed all 559 tests on Linux with 100% global coverage on these metrics;
main run 50306974578 succeeded.

### 13.4. Reporting Adapter

Reporting components transform approved results into
user-facing representations.

Terminal rendering must consume safe output data.

JSON reporting must use an explicit report representation.

Report writers must not overwrite existing destinations.

### 13.5. Security Adapter

Security components implement technical output-protection
mechanisms.

They must provide:

- Neutralization of unsafe control characters.
- Supported sensitive data redaction.
- Bounded and controlled pattern processing.

The exact protection policy will be established during
threat modeling.

## 14. Bootstrap and Composition Root

The bootstrap package contains application construction
and startup responsibilities.

The planned entry point is:

```text
DevLogApplication
```

The composition root must:

1. Construct domain-independent technical adapters.
2. Construct application services.
3. Inject the required output-port implementations.
4. Configure the CLI adapter.
5. Execute the requested application command.
6. Map the final result to a process exit code.

Dependency wiring must remain explicit.

A dependency injection framework is not required for V1.

System.exit may only be invoked at the outermost
application entry point.

The core engine must remain usable in tests without
terminating the test JVM.

## 15. Dependency Rules

| ID      | Rule                                                                 |
| ------- | -------------------------------------------------------------------- |
| DEP-001 | Domain must not depend on application or adapters.                   |
| DEP-002 | Domain must not depend on bootstrap.                                 |
| DEP-003 | Domain must not depend on external frameworks.                       |
| DEP-004 | Application may depend on domain.                                    |
| DEP-005 | Application owns its input and output ports.                         |
| DEP-006 | Application must not depend on concrete adapters.                    |
| DEP-007 | Driving adapters may depend on application contracts.                |
| DEP-008 | Driven adapters implement application-owned contracts.               |
| DEP-009 | Adapters must not depend on bootstrap.                               |
| DEP-010 | Bootstrap may assemble all required components.                      |
| DEP-011 | Cyclic dependencies between architectural boundaries are prohibited. |
| DEP-012 | Framework-specific types must not cross core boundaries.             |

### 15.1. Dependency Matrix

| Source package | Domain  | Application | Adapters   | Bootstrap |
| -------------- | ------- | ----------- | ---------- | --------- |
| Domain         | Allowed | Forbidden   | Forbidden  | Forbidden |
| Application    | Allowed | Allowed     | Forbidden  | Forbidden |
| Adapters       | Allowed | Allowed     | Restricted | Forbidden |
| Bootstrap      | Allowed | Allowed     | Allowed    | Allowed   |

Adapter-to-adapter dependencies require explicit justification.

Cross-adapter communication should normally be coordinated
through application operations or shared contracts.

See ADR-002 for the dependency direction decision.

## 16. Analysis Processing Flow

````mermaid
sequenceDiagram
    actor User
    participant CLI
    participant UseCase as AnalyzeLogs
    participant Source as LogSou----------------------- |
| DEP-001 | Domain must not depend on application or adapters.                   |
| DEP-002 | Domain must not depend on bootstrap.                                 |
| DEP-003 | Domain must not depend on external frameworks.                       |
| DEP-004 | Application may depend on domain.                                    |
| DEP-005 | Application owns its input and output ports.                         |
| DEP-006 | Application must not depend on concrete adapters.                    |
| DEP-007 | Driving adapters may depend on application contracts.                |
| DEP-008 | Driven adapters implement application-owned contracts.               |
| DEP-009 | Adapters must not depend on bootstrap.                               |
| DEP-010 | Bootstrap may assemble all required components.                      |
| DEP-011 | Cyclic dependencies between architectural boundaries are prohibited. |
| DEP-012 | Framework-specific types must not cross core boundaries.             |

### 15.1. Dependency Matrix

| Source package | Domain  | Application | Adapters   | Bootstrap |
| -------------- | ------- | ----------- | ---------- | --------- |
| Domain         | Allowed | Forbidden   | Forbidden  | Forbidden |
| Application    | Allowed | Allowed     | Forbidden  | Forbidden |
| Adapters       | Allowed | Allowed     | Restricted | Forbidden |
| Bootstrap      | Allowed | Allowed     | Allowed    | Allowed   |

Adapter-to-adapter dependencies require explicit justification.

Cross-adapter communication should normally be coordinated
through application operations or shared contracts.

See ADR-002 for the dependency direction decision.

## 16. Analysis Processing Flow

```mermaid
sequenceDiagram
    actor User
    participant CLI
    participant UseCase as AnalyzeLogs
    participant Source as LogSource
    participant Parser as LogParser
    participant Accumulator as AnalysisAccumulator

    User->>CLI: analyze file
    CLI->>UseCase: execute request
    UseCase->>Source: open bounded session

    loop Each physical line
        UseCase->>Source: read next line
        Source-->>UseCase: bounded line
        UseCase->>Parser: parse line
        Parser-->>UseCase: parse outcome
        UseCase->>Accumulator: update counters
    end

    UseCase->>Source: close session
    UseCase->>Accumulator: create result
    Accumulator-->>UseCase: immutable result
    UseCase-->>CLI: analysis result
    CLI-->>User: statistical summary
````

The use case must ensure resource closure even when
processing fails before normal completion.

Statistical aggregation must not retain every parsed event.

## 17. Search and Filter Processing Flow

```mermaid
flowchart TD
    Request["Validated operation request"]
    Read["Read bounded physical line"]
    Parse["Parse line"]
    Valid{"Valid event?"}
    Mode{"Search operation?"}
    ProtectSearch["Protect message before keyword matching"]
    Match{"Matches criteria?"}
    Count["Increment match counter"]
    Limit{"Display capacity available?"}
    ProtectOutput["Ensure protected output representation"]
    Sink["Emit protected event"]
    Next["Continue processing"]
    Summary["Return match summary"]

    Request --> Read
    Read --> Parse
    Parse --> Valid
    Valid -->|No| Next
    Valid -->|Yes| Mode
    Mode -->|Yes| ProtectSearch
    ProtectSearch --> Match
    Mode -->|No| Match
    Match -->|No| Next
    Match -->|Yes| Count
    Count --> Limit
    Limit -->|Yes| ProtectOutput
    ProtectOutput --> Sink
    Sink --> Next
    Limit -->|No| Next
    Next -->|More lines| Read
    Next -->|End of input| Summary
```

Keyword search must evaluate protected message
representations in accordance with MIT-020.

Severity and timestamp filtering may evaluate structured
event metadata without inspecting raw message content.

All displayed events must cross the protected output
boundary.

Previously protected messages should be reused to avoid
unnecessary repeated protection processing.

Search and filter operations must preserve source order.

Only the permitted number of matching events may be emitted.

All matching events must contribute to the final count.

An unbounded result collection is prohibited.

The processing summary must report output truncation.

## 18. Report Export Flow

```mermaid
flowchart TD
    Request["Report request"]
    Validate["Validate source and destination"]
    Analyze["Execute analysis"]
    Result["Immutable analysis result"]
    Map["Map to explicit report representation"]
    Write["Exclusive destination creation"]
    Serialize["Serialize UTF-8 JSON"]
    Complete["Confirm successful completion"]

    Request --> Validate
    Validate --> Analyze
    Analyze --> Result
    Result --> Map
    Map --> Write
    Write --> Serialize
    Serialize --> Complete
```

Report generation must not silently overwrite an
existing file.

The initial JSON report contains aggregated statistics only.

Export failure must be reported as a failure.

Incomplete output must be handled according to the
technical specification.

## 19. Security Architecture

### 19.1. Trust Boundaries

| ID     | Boundary                         | Untrusted data                          |
| ------ | -------------------------------- | --------------------------------------- |
| TB-001 | User to CLI                      | Commands, options and paths             |
| TB-002 | Filesystem to input adapter      | File attributes and source bytes        |
| TB-003 | Reader to parser                 | Decoded physical lines                  |
| TB-004 | Application to output adapter    | Log-derived content                     |
| TB-005 | Application to filesystem output | Destination paths                       |
| TB-006 | Diagnostic output boundary       | Error details and exception information |

Input data must not become trusted merely because it has
been parsed successfully.

### 19.2. Protected Output Boundary

```mermaid
flowchart LR
    Raw["Raw log-derived data"]
    Policy["Application output policy"]
    Protection["Sanitization and redaction"]
    Safe["Protected output representation"]
    Output["Output adapter"]

    Raw --> Policy
    Policy --> Protection
    Protection --> Safe
    Safe --> Output
```

Raw event messages must not be passed directly to
terminal renderers.

A protected output representation must distinguish
display-ready content from raw source data.

Its construction must be controlled by the output
protection policy.

The final sanitization and redaction order will be
established during threat modeling.

Output failure must not cause a fallback to raw,
unprotected content.

### 19.3. Architectural Security Controls

| ID      | Control                                            |
| ------- | -------------------------------------------------- |
| ASC-001 | Validate external operation requests.              |
| ASC-002 | Restrict access to supported regular files.        |
| ASC-003 | Open source files without write access.            |
| ASC-004 | Enforce bounded byte and line processing.          |
| ASC-005 | Keep raw log-derived data outside output adapters. |
| ASC-006 | Protect messages before display or export.         |
| ASC-007 | Prevent silent report overwrites.                  |
| ASC-008 | Restrict sensitive diagnostic information.         |
| ASC-009 | Avoid runtime external data transmission.          |
| ASC-010 | Maintain controlled dependency versions.           |
| ASC-011 | Release resources on failure.                      |
| ASC-012 | Bound aggregation and matching output.             |

These controls are architectural obligations.

Their effectiveness must be established through
implementation and security verification.

## 20. Error Architecture

### 20.1. Failure Categories

| Category           | Responsibility                             | Exit code |
| ------------------ | ------------------------------------------ | --------- |
| Internal failure   | Unexpected internal error                  | 1         |
| Argument failure   | Invalid operation request                  | 2         |
| Input failure      | Invalid or inaccessible source             | 3         |
| Resource failure   | Configured resource limit exceeded         | 4         |
| Processing failure | Unrecoverable decoding or processing error | 5         |
| Output failure     | Report or output generation failure        | 6         |

Successful execution returns exit code 0.

### 20.2. Exception Boundaries

Domain components must communicate domain-related failures
without knowledge of CLI exit codes.

Application components may translate technical failures
into meaningful operation-level failure categories.

Adapters must not terminate the entire process.

The CLI boundary translates final operation failures
into diagnostics and exit codes.

Unexpected exception details must not be exposed
indiscriminately to the user.

Malformed log entries are recoverable parse outcomes,
not application exceptions in the implemented analysis service.

Step 28 translates opening, reading and closure IOException failures into
LogAnalysisException with a fixed primary diagnostic. The original cause
and suppressed exceptions remain internal and may contain sensitive data.
Unexpected runtime and contract failures propagate; no partial aggregate
is returned. CLI exit-code mapping is not implemented by this service.

## 21. Resource Management Architecture

| Resource                    | Responsible component                  |
| --------------------------- | -------------------------------------- |
| Input file handle           | Filesystem adapter and owning use case |
| Byte-counting state         | Input reading adapter                  |
| Line buffer                 | BoundedLogReader                       |
| Current event               | Application operation                  |
| Severity counters           | AnalysisAccumulator                    |
| Matching output budget      | Application operation                  |
| Recurring aggregation state | Optional analysis component            |
| Report output handle        | ReportWriter implementation            |

The implementation must define explicit resource
ownership and deterministic release.

The limits defined in the technical specifications
remain authoritative.

Important limits include:

- Maximum input size of 100 MiB.
- Maximum line length of 16384 UTF-16 code units.
- Reference JVM heap of 256 MiB.
- Maximum displayed matching events of 1000.
- Maximum recurring error groups of 10000.
- Maximum retained recurring message data of 16 MiB.

The M02 input and line limits are locally verified. The reference heap
was verified for six Windows resource tests, not total process memory.
The search and aggregation limits remain future implementation targets.

## 22. Testing Architecture

The architectural boundaries must support the following
verification categories.

| Test category                | Primary target                               |
| ---------------------------- | -------------------------------------------- |
| Domain unit tests            | Domain invariants and analysis rules         |
| Parser unit tests            | Supported and malformed log formats          |
| Application unit tests       | Use-case orchestration                       |
| Filesystem integration tests | Input validation and bounded reading         |
| Security unit tests          | Redaction and sanitization                   |
| Reporting integration tests  | Report generation and file protection        |
| CLI integration tests        | Commands, diagnostics and exit codes         |
| End-to-end tests             | Complete user operations                     |
| Architecture tests           | Dependency boundaries                        |
| Performance tests            | Resource consumption and processing behavior |

Application operations should be testable through
controlled implementations of required ports.

Tests must not require external services for normal
V1 log processing.

The detailed testing strategy will be established
during step 16.

## 23. Build and Deployment Architecture

V1 uses a single Maven module.

The initial application is distributed as a local
Java command-line application.

The build must:

- Target Java 21.
- Use Maven and Maven Wrapper.
- Manage dependency and plugin versions explicitly.
- Support automated verification.
- Produce a reproducible build process.
- Avoid hardcoded machine-specific configuration.

The packaging and launcher mechanisms will be selected
at the appropriate development stage.

V1 does not require containers, cloud infrastructure
or distributed deployment.

### 23.1. Continuous Integration

The contribution workflow `.github/workflows/ci.yml` runs on Ubuntu
24.04 with Temurin Java 21 and Maven Wrapper 3.10.2. Maven remains the
source of truth for tests, coverage and static analysis. The workflow
uses SHA-pinned actions, read-only repository permissions, no persisted
checkout credentials, a 15-minute timeout and 14-day report retention.
It triggers on pull requests to main, pushes to main and manual dispatch.
The active main ruleset requires the named GitHub Actions check with
strict freshness and no bypass actors. PR #26 validated nominal CI;
PR #27 validated intentional failure and observed merge blocking.
PR #26 was integrated on 2026-12-08; main push run 48061769828 passed.
M02 was integrated through PR #29; main push run 49191727779 passed. Official closure was completed on 2026-12-15. CI is a build-time concern and adds
no runtime dependency to V1.

## 24. Architectural Evolution

| Version | Planned direction                                  |
| ------- | -------------------------------------------------- |
| V1      | Java CLI and reusable analysis engine              |
| V2      | Performance and concurrent processing              |
| V3      | Spring Boot backend integration                    |
| V4      | Angular web interface                              |
| V5      | Real-time event processing                         |
| V6      | AI-assisted analysis capabilities                  |
| V7      | Deployment, observability and operational maturity |

### 24.1. Future Backend Integration

```mermaid
flowchart TD
    CLI["CLI Adapter"]
    REST["Future Spring Boot REST Adapter"]
    Application["Reusable Application Operations"]
    Domain["Reusable Domain Engine"]

    CLI --> Application
    REST --> Application
    Application --> Domain
```

Future backend integration must reassess security,
resource ownership and input contracts.

The current architecture supports reuse but does not
guarantee that all future requirements can be introduced
without architectural changes.

## 25. Architecture Traceability

| Requirement | Architectural responsibility                   |
| ----------- | ---------------------------------------------- |
| FR-001      | LogSource and filesystem adapter               |
| FR-002      | Request validation and filesystem adapter      |
| FR-003      | BoundedLogReader and application operations    |
| FR-004      | LogParser and PlainTextLogParser               |
| FR-005      | LogLevel and parsing adapter                   |
| FR-006      | LogEntry and parsing adapter                   |
| FR-007      | AnalysisAccumulator                            |
| FR-008      | AnalysisResult and AnalysisAccumulator         |
| FR-009      | FilterLogs application operation               |
| FR-010      | SearchLogs application operation               |
| FR-011      | Optional temporal filtering                    |
| FR-012      | Optional recurring error analysis              |
| FR-013      | TerminalReportRenderer                         |
| FR-014      | Optional ReportWriter                          |
| FR-015      | Parse outcomes and application error policy    |
| FR-016      | CLI adapter                                    |
| FR-017      | Bootstrap and CLI error mapping                |
| FR-018      | Controlled output protection boundary          |
| NFR-001     | Incremental and bounded processing             |
| NFR-002     | Input trust boundaries                         |
| NFR-003     | Local runtime architecture                     |
| NFR-004     | Explicit architectural responsibilities        |
| NFR-005     | Ports and independent testing                  |
| NFR-006     | Java standard APIs and portability constraints |
| NFR-007     | Validation and controlled failure categories   |
| NFR-008     | CLI commands and diagnostics                   |
| NFR-009     | Domain invariants and statistical rules        |
| NFR-010     | Maven build architecture                       |
| NFR-011     | Framework-independent core                     |
| NFR-012     | Read-only source access                        |

## 26. Architecture Decision Records

| ID      | Decision                         | Status   |
| ------- | -------------------------------- | -------- |
| ADR-001 | Pragmatic hexagonal architecture | Accepted |
| ADR-002 | Inward dependency direction      | Accepted |

Architecture decisions must remain traceable.

Accepted decisions must not be silently rewritten when
implementation constraints require a different approach.

A replacement decision should explain its rationale and
reference the superseded decision.

## 27. Architectural Risks

| ID     | Risk                                | Mitigation direction                       |
| ------ | ----------------------------------- | ------------------------------------------ |
| AR-001 | Excessive abstraction               | Introduce interfaces only when justified   |
| AR-002 | Framework coupling                  | Keep framework types outside the core      |
| AR-003 | Unbounded memory growth             | Enforce resource and aggregation limits    |
| AR-004 | Security boundary bypass            | Require protected output representations   |
| AR-005 | Filesystem race conditions          | Analyze platform-specific access risks     |
| AR-006 | Inconsistent statistics             | Enforce domain invariants                  |
| AR-007 | Resource leaks                      | Define ownership and deterministic closure |
| AR-008 | Cyclic dependencies                 | Establish and verify dependency rules      |
| AR-009 | Premature future-version complexity | Implement only current requirements        |
| AR-010 | Architecture documentation drift    | Review changes against accepted decisions  |

Detailed security threats and their mitigations will be
formalized during step 15.

## 28. Architecture Acceptance

The architecture design stage is accepted when:

- The architecture style is documented.
- Architectural drivers are identified.
- Component responsibilities are defined.
- Java package boundaries are established.
- Input and output contracts are described.
- Dependency direction is explicit.
- Resource ownership is defined.
- Analysis and output flows are documented.
- Security boundaries are identified.
- All 30 software requirements are referenced.
- Architectural risks are identified.
- Architecture decisions are recorded.
- The maintainer reviews and approves the architecture.

Architecture approval does not establish implementation
completion or operational security effectiveness.

## 29. References

- [Software requirements](../requirements/requirements.md)
- [Functional specifications](../requirements/functional-specifications.md)
- [Technical specifications](../requirements/technical-specifications.md)
- [ADR-001](decisions/ADR-001-architecture-style.md)
- [ADR-002](decisions/ADR-002-dependency-direction.md)
- [Security policy](../../SECURITY.md)
- [Development progress](../learning/PROGRESS.md)
- [Architecture issue](https://github.com/Bambino48/dev-log-analyzer/issues/6)

## 30. Revision History

| Version | Date       | Description                                                |
| ------- | ---------- | ---------------------------------------------------------- |
| 1.0     | 2026-12-03 | Initial approved V1 software architecture                  |
| 1.1     | 2026-12-03 | Align search processing flow with security control MIT-020 |
| 1.2     | 2026-12-07 | Local testing and quality gate documentation checkpoint |
| 1.3     | 2026-12-08 | Document validated contribution CI and strict merge protection |
| 1.4     | 2026-12-12 | Document M02 local implementation and step 22 closure      |
| 1.5     | 2026-12-17 | Document the locally verified step 24 log-level contract   |
| 1.6     | 2026-12-17 | Record step 24 integration and step 25 format recognition |
| 1.7     | 2026-12-17 | Record step 25 integration and step 27 concrete parser |
| 1.8     | 2026-12-20 | Record step 27 integration and step 28 analysis service |

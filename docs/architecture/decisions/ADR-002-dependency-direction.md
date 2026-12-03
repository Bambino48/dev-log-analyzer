# ADR-002 - Enforce Inward Dependency Direction

## Status

## Status

Accepted

## Date

2026-12-03

## Context

DevLogAnalyzer uses a pragmatic Hexagonal Architecture.

The analysis engine must remain independent of
command-line frameworks, filesystem implementations,
serialization libraries and future backend frameworks.

Without explicit dependency rules, technical concerns
could gradually become coupled to business logic.

This would reduce maintainability, testability and
future reuse.

## Decision Drivers

- Framework independence.
- Independent domain testing.
- Controlled technical dependencies.
- Explicit application contracts.
- Prevention of cyclic dependencies.
- Future reuse of the analysis engine.
- Maintainable security boundaries.

## Considered Alternatives

### Alternative 1 - Unrestricted Dependencies

Components may directly depend on any other component.

This approach minimizes initial architectural restrictions
but increases the risk of cyclic dependencies and
technical coupling.

### Alternative 2 - Traditional Outward Dependencies

Application logic directly depends on concrete
filesystem and reporting implementations.

This approach can be simple but couples business
operations to technical details.

### Alternative 3 - Inward Dependencies

Core components own their contracts.

Technical adapters implement these contracts.

The composition root constructs and connects
the concrete implementations.

## Decision

Adopt Alternative 3.

Enforce inward source-code dependencies across
architectural boundaries.

The domain must remain independent of application,
adapters and bootstrap packages.

The application layer may depend on domain components
but must not depend on concrete adapters.

Input and output ports belong to the application layer.

Adapters depend on the core contracts they use
or implement.

Bootstrap owns concrete dependency construction
and wiring.

## Dependency Model

```mermaid
flowchart TD
    Bootstrap["Bootstrap"]
    CLI["Driving Adapter"]
    Application["Application and Ports"]
    Domain["Domain"]
    Infrastructure["Driven Adapters"]

    Bootstrap --> CLI
    Bootstrap --> Application
    Bootstrap --> Infrastructure

    CLI --> Application
    Application --> Domain
    Infrastructure --> Application
    Infrastructure --> Domain
```

The arrows represent permitted source-code dependencies.

Runtime calls through injected interfaces do not
reverse the source-code dependency direction.

## Mandatory Rules

| ID        | Rule                                                            |
| --------- | --------------------------------------------------------------- |
| ADR2-R001 | Domain must not import adapter classes.                         |
| ADR2-R002 | Domain must not import application classes.                     |
| ADR2-R003 | Domain must not import bootstrap classes.                       |
| ADR2-R004 | Application must not import concrete adapter classes.           |
| ADR2-R005 | Application must not import bootstrap classes.                  |
| ADR2-R006 | Core contracts must not expose framework-specific types.        |
| ADR2-R007 | Technical implementations must depend on owned contracts.       |
| ADR2-R008 | Bootstrap may construct concrete dependencies.                  |
| ADR2-R009 | Cyclic architectural dependencies are prohibited.               |
| ADR2-R010 | Process termination must remain at the application entry point. |

## Positive Consequences

- Domain behavior is independent of technical frameworks.
- Application operations are easier to test.
- Technical implementations can be replaced when needed.
- Future backend integration can reuse application operations.
- Infrastructure responsibilities remain identifiable.
- Architectural security boundaries become easier to inspect.

## Negative Consequences

- Developers must maintain explicit contracts.
- Dependency wiring introduces additional code.
- Some technical failures require translation between layers.
- Incorrect abstractions may increase complexity.

## Trade-offs

Dependency inversion must be applied to meaningful
architectural boundaries.

Not every class requires a corresponding interface.

Simple domain calculations may use concrete domain
classes directly.

Interfaces are justified when they isolate infrastructure,
external integrations or significant application contracts.

## Verification

Dependency rules must be verified through:

- Code review.
- Package and import inspection.
- Independent core compilation checks where appropriate.
- Domain and application tests.
- Automated architecture checks when introduced.

An architecture-testing dependency may be introduced
later if justified by the testing strategy.

No additional dependency is authorized by this ADR alone.

## Reconsideration Triggers

Reconsider this decision if:

- A boundary introduces unnecessary indirection.
- A future requirement exposes a missing core contract.
- Physical module separation becomes justified.
- Framework integration requires a revised adapter strategy.

Changes must preserve framework independence unless
a replacement architectural decision explicitly
justifies an exception.

## References

- [Software architecture](../overview.md)
- [ADR-001](ADR-001-architecture-style.md)
- [Software requirements](../../requirements/requirements.md)

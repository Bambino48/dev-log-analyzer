# ADR-001 - Adopt Pragmatic Hexagonal Architecture

## Status

## Status

Accepted

## Date

2026-12-03

## Context

DevLogAnalyzer V1 is a local Java command-line application
responsible for secure and incremental log processing.

Future development versions are expected to introduce
backend services, web interfaces, concurrent processing,
real-time capabilities and AI-assisted analysis.

The software must remain maintainable, testable and
independent of unnecessary framework dependencies.

The initial architecture must support future evolution
without introducing premature enterprise complexity.

## Decision Drivers

- Framework-independent business logic.
- Independent component testing.
- Explicit security boundaries.
- Maintainable source code.
- Incremental development.
- Future backend integration.
- Controlled resource consumption.
- Minimal initial infrastructure requirements.

## Considered Alternatives

| Alternative                      | Evaluation                                         |
| -------------------------------- | -------------------------------------------------- |
| Unstructured monolith            | Simple initially but difficult to evolve           |
| Traditional layered architecture | Viable but requires careful dependency control     |
| Pragmatic hexagonal architecture | Strong boundaries with controlled complexity       |
| Comprehensive Clean Architecture | More abstraction than currently required           |
| Microservices                    | Unjustified operational and distributed complexity |

## Decision

Adopt a pragmatic Hexagonal Architecture organized around:

- Domain.
- Application.
- Driving adapters.
- Driven adapters.
- Bootstrap.

Use a single Maven module during V1.

Introduce explicit ports where they provide meaningful
isolation from technical dependencies.

Keep domain and application components independent
of Picocli, Jackson and future Spring Boot integration.

Perform dependency assembly explicitly through a
composition root.

Do not introduce a dependency injection framework
during V1.

## Positive Consequences

- Business rules remain reusable.
- Technical dependencies are isolated.
- Application operations can be tested independently.
- Security responsibilities have explicit boundaries.
- Future entry points can reuse application contracts.
- Initial deployment remains simple.

## Negative Consequences

- Additional architectural organization is required.
- Some interfaces increase the initial implementation effort.
- Dependency direction requires development discipline.
- Developers must understand component boundaries.

## Trade-offs

The architecture introduces more structure than a simple
unstructured command-line application.

This additional structure is justified by the project's
long-term evolution and learning objectives.

However, interfaces and packages must not be introduced
without a concrete responsibility.

A single Maven module provides logical separation
without enforcing physical module isolation.

## Implementation Constraints

- Java 21 LTS.
- Single Maven module.
- No mandatory runtime external service.
- No Spring Boot dependency during V1.
- No database dependency during V1.
- No unnecessary infrastructure abstraction.
- Explicit resource ownership.
- Framework-independent analysis engine.

## Verification

The decision will be verified through:

- Source package inspection.
- Dependency boundary checks.
- Independent domain and application tests.
- CLI adapter integration tests.
- Resource management verification.

Operational verification will occur after implementation.

## Reconsideration Triggers

Reconsider this decision if:

- Physical Maven module separation becomes necessary.
- Backend integration exposes architectural limitations.
- Component boundaries cannot be maintained reliably.
- New requirements justify a different architecture.
- Existing abstractions introduce unjustified complexity.

Any replacement decision must reference this ADR.

## References

- [Software architecture](../overview.md)
- [Technical specifications](../../requirements/technical-specifications.md)
- [ADR-002](ADR-002-dependency-direction.md)

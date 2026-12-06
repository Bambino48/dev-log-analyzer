# Code Quality and Build Governance

| Document property | Value          |
| ----------------- | -------------- |
| Project           | DevLogAnalyzer |
| Document version  | 1.0            |
| Status            | Active         |
| Target release    | V1             |
| Java baseline     | Java 21 LTS    |
| Last updated      | 2026-12-06     |

## 1. Purpose

This document defines the code quality requirements, build governance
mechanisms, static analysis tools, verification procedures, and known
limitations applicable to DevLogAnalyzer.

The quality toolchain aims to:

- Maintain consistent source code formatting.
- Enforce Java coding conventions.
- Detect representative programming defects.
- Prevent non-compliant builds from being accepted.
- Improve maintainability and reproducibility.
- Reduce software supply chain risks.
- Preserve separation between build tools and application dependencies.

Quality tools complement human review, automated testing, architecture
verification, and security assessment. They do not replace them.

## 2. Scope

This policy applies to:

- Java production sources.
- Java test sources when introduced.
- Maven build configuration.
- Quality tool configuration.
- Contributions affecting application or build behavior.

Synthetic log fixtures must retain their intended content and must not
be modified indiscriminately by source code formatters.

## 3. Toolchain Baseline

| Component               | Version  | Responsibility                |
| ----------------------- | -------- | ----------------------------- |
| Java                    | 21 LTS   | Compilation and execution     |
| Maven Wrapper           | 3.3.4    | Reproducible Maven invocation |
| Maven                   | 3.10.2   | Build lifecycle               |
| Maven Enforcer Plugin   | 3.7.0    | Build governance              |
| Spotless Maven Plugin   | 3.12.0   | Source formatting             |
| Eclipse Formatter       | 4.41     | Java formatting engine        |
| Maven Checkstyle Plugin | 3.6.0    | Coding conventions            |
| Checkstyle              | 14.5.0   | Convention analysis engine    |
| Exec Maven Plugin       | 3.8.0    | PMD process execution         |
| PMD CLI                 | 7.30.0   | Source code analysis          |
| SpotBugs Maven Plugin   | 4.10.5.0 | Bytecode quality gate         |
| SpotBugs                | 4.10.5   | Bytecode analysis engine      |
| Maven Surefire Plugin   | 3.6.1    | Automated test execution      |
| JUnit Jupiter           | 6.1.3    | Java testing framework        |

The validated Windows environment uses Eclipse Temurin 21.0.12.1.

Tool versions are explicitly controlled through the Maven configuration.
Version upgrades require compatibility, security, and regression checks.

## 4. Build Lifecycle

| Phase        | Quality mechanism        |
| ------------ | ------------------------ |
| validate     | Maven Enforcer           |
| validate     | Spotless                 |
| validate     | Checkstyle               |
| compile      | Java compilation         |
| test-compile | Java test compilation    |
| test         | Maven Surefire           |
| package      | Application JAR creation |
| verify       | PMD CLI                  |
| verify       | SpotBugs                 |

The complete quality gate is the Maven verify phase.

A successful package phase alone does not establish that all quality
controls have passed.

An artifact produced by a failed verification build must not be
published or distributed as a validated release.

## 5. Maven Enforcer

Maven Enforcer validates the build environment and dependency governance.

The configured rules are:

- RequireJavaVersion.
- RequireMavenVersion.
- RequireReleaseDeps.
- BanDynamicVersions.
- DependencyConvergence.
- BanDuplicatePomDependencyVersions.
- RequirePluginVersions.

The project requires Java 21 and the Maven version range declared
in the POM.

Dynamic dependency versions are prohibited by the configured rules.
Dependency convergence checks apply to the project dependency graph
within the scope of Maven Enforcer.

Plugin dependency graphs require additional review because they are
not fully covered by application dependency convergence checks.

## 6. Spotless

Spotless enforces Java source formatting.

Configuration file:

`config/quality/eclipse-formatter.xml`

The project uses Eclipse Formatter 4.41.

The configured formatting policy includes:

- UTF-8 source encoding.
- LF line endings.
- Removal of trailing whitespace.
- A final newline.
- Explicit Java formatting configuration.
- Production and test Java source coverage.

Automatic member sorting is disabled.

Formatting verification is non-mutating.

Formatting corrections must be deliberately requested and reviewed
before being committed.

The formatter must not modify unrelated resources or synthetic log
fixtures.

## 7. Checkstyle

Checkstyle enforces the Java coding conventions declared in:

`config/quality/checkstyle.xml`

The configured checks are:

| Category         | Checks                                          |
| ---------------- | ----------------------------------------------- |
| Imports          | AvoidStarImport, UnusedImports, RedundantImport |
| Naming           | PackageName, TypeName, MethodName, MemberName   |
| Naming           | ParameterName, LocalVariableName, ConstantName  |
| Structure        | OneTopLevelClass, OuterTypeFilename             |
| Statements       | NeedBraces, EmptyStatement, FallThrough         |
| Statements       | MultipleVariableDeclarations, ArrayTypeStyle    |
| Object contracts | EqualsHashCode                                  |

The configuration contains 18 individual checks.

Violations are reported with error severity.

The Maven quality gate permits zero Checkstyle violations.

The XML report is generated at:

`target/checkstyle-result.xml`

Test sources are included when available.

## 8. PMD

PMD performs static analysis of Java source code.

The project uses PMD CLI through Exec Maven Plugin instead of the
Maven PMD reporting plugin.

This integration avoids the previously observed HTML reporting
dependency path.

Configuration file:

`config/quality/pmd-ruleset.xml`

The ruleset contains the following rules:

### 8.1. Error-prone programming practices

- EmptyCatchBlock.
- ReturnFromFinallyBlock.
- AssignmentInOperand.
- BrokenNullCheck.
- CompareObjectsWithEquals.

### 8.2. Programming best practices

- UnusedPrivateField.
- UnusedPrivateMethod.
- UnusedLocalVariable.
- PreserveStackTrace.
- AvoidReassigningParameters.

### 8.3. Execution policy

PMD is executed during the verify phase.

The execution identifier is:

`enforce-pmd-analysis`

The configured analysis uses:

- Java 21 language level.
- UTF-8 encoding.
- XML reporting.
- One analysis thread.
- Disabled incremental cache.
- A bounded external process timeout.
- A classpath containing the required analysis dependencies.

The PMD Designer dependency is excluded.

The report is generated at:

`target/pmd.xml`

PMD violations and processing failures must prevent successful
verification.

Copy-paste detection is not enabled in the current quality baseline.

## 9. SpotBugs

SpotBugs analyzes compiled Java bytecode.

The native Maven integration is retained.

The execution identifier is:

`enforce-bytecode-quality`

SpotBugs executes during the verify phase.

| Setting                    | Value     |
| -------------------------- | --------- |
| Analysis effort            | Max       |
| Detection threshold        | Low       |
| Failure threshold          | Low       |
| Fail on error              | true      |
| Maximum allowed violations | 0         |
| Include tests              | true      |
| XML output                 | true      |
| HTML output                | false     |
| Maximum analysis heap      | 512 MB    |
| Configured timeout         | 120000 ms |
| Allow empty class analysis | false     |

No initial exclusion filter is configured.

The report is generated at:

`target/spotbugsXml.xml`

The quality gate must reject detected violations according to the
configured failure threshold.

Analysis errors and missing classes must be investigated.

Security-specific detector extensions are not part of the current
baseline.

## 10. Developer Commands

Run commands from the repository root.

### 10.1. Verify the environment

Windows PowerShell:

    java -version
    .\mvnw.cmd --version

Linux:

    java -version
    ./mvnw --version

### 10.2. Verify the complete project

Windows PowerShell:

    .\mvnw.cmd --batch-mode --no-transfer-progress --strict-checksums clean verify

Linux:

    ./mvnw --batch-mode --no-transfer-progress --strict-checksums clean verify

### 10.3. Verify with cached dependencies

Windows PowerShell:

    .\mvnw.cmd --offline --batch-mode --no-transfer-progress --strict-checksums clean verify

Linux:

    ./mvnw --offline --batch-mode --no-transfer-progress --strict-checksums clean verify

Offline execution requires a previously populated dependency cache.

### 10.4. Check formatting

Windows PowerShell:

    .\mvnw.cmd spotless:check

Linux:

    ./mvnw spotless:check

### 10.5. Apply formatting corrections

Windows PowerShell:

    .\mvnw.cmd spotless:apply

Linux:

    ./mvnw spotless:apply

Review the resulting Git diff before proceeding.

### 10.6. Check coding conventions

Windows PowerShell:

    .\mvnw.cmd validate

Linux:

    ./mvnw validate

### 10.7. Review repository changes

    git status --short
    git diff --check
    git diff --stat

## 11. Quality Gate Acceptance Criteria

A successful quality verification requires:

- A supported Java environment.
- A supported Maven environment.
- Successful Maven Enforcer checks.
- Source formatting compliance.
- Zero Checkstyle violations.
- Successful Java compilation.
- Successful execution of applicable automated tests.
- Zero PMD violations.
- Zero PMD processing errors.
- Zero SpotBugs violations.
- Zero SpotBugs analysis errors.
- No unresolved missing classes in SpotBugs analysis.
- Successful application artifact creation.

Required controls must not be silently skipped.

A successful build does not establish functional correctness or
complete security.

Automated application tests and coverage requirements are introduced
and enforced according to the project testing strategy.

## 12. Supply Chain Security

### 12.1. Dependency governance

The following principles apply:

- Explicit dependency and plugin versions.
- Controlled Maven Wrapper distribution.
- Distribution checksum verification.
- Strict checksum mode for dependency retrieval.
- Review of transitive dependencies.
- Targeted vulnerability remediation.
- Separation of application and build dependencies.
- Preservation of dependency audit evidence.

Checksums establish integrity against the available reference.
They do not independently establish publisher authenticity.

### 12.2. Security overrides

Security-related dependency overrides are maintained within the
affected plugin configuration.

They must not introduce unnecessary application dependencies.

Previously validated remediations include:

- Plexus Utils overrides for affected build plugins.
- Commons Lang3 override for Checkstyle.
- Snappy 0.5 overrides for Checkstyle and SpotBugs.

Each override must be reassessed when its owning plugin is upgraded.

### 12.3. Retired components

The Maven PMD reporting plugin was replaced by PMD CLI.

The current observed quality execution excludes:

- The former Maven PMD Plugin.
- PMD Designer.
- Maven Fluido Skin reporting activation.

These components must not be reintroduced without explicit review.

### 12.4. Maven Site restriction

Maven Site is not approved for execution in the current baseline.

Known vulnerable dependencies remain within its previously identified
dependency graph.

Contributors must not:

- Execute the Maven site lifecycle.
- Enable Maven Site in continuous integration.
- Publish Maven Site reports.

The dependency graph must be reassessed and applicable vulnerabilities
remediated before this restriction is removed.

This restriction is a project governance requirement. It is not
currently enforced by a dedicated technical blocking mechanism.

## 13. Consolidated Audit Baseline

Audit date: 2026-12-06.

| Metric                                          | Recorded result |
| ----------------------------------------------- | --------------- |
| Application dependency coordinates              | 10              |
| Plugin dependency coordinates                   | 257             |
| Combined unique coordinates                     | 266             |
| Observed Maven plugin class realms              | 10              |
| Observed realm artifact occurrences             | 237             |
| Unique observed realm coordinates               | 183             |
| Observed coordinates outside resolved inventory | 0               |
| OSV coordinate responses                        | 266             |
| Pending OSV result pages                        | 0               |
| Application vulnerability findings              | 0               |
| Observed realm vulnerability findings           | 0               |
| Vulnerable components outside observed realms   | 5               |
| Vulnerability findings outside observed realms  | 7               |
| Resolved license metadata records               | 265             |
| Unresolved license metadata records             | 1               |

The five vulnerable components correspond to the previously identified
Maven Site dependency findings.

The unresolved license metadata record concerns:

`org.codehaus.plexus:plexus-i18n:1.0-beta-10`

The absence of reported vulnerabilities is limited to the coordinates,
database coverage, and audit date.

It does not establish the absence of unknown vulnerabilities.

License metadata identification does not constitute a complete
legal or redistribution assessment.

## 14. Validation Evidence

### 14.1. Positive verification

The integrated Windows build completed successfully.

| Control                  | Observed result                 |
| ------------------------ | ------------------------------- |
| Maven Enforcer           | Seven rules passed              |
| Spotless                 | 35 compliant Java files         |
| Checkstyle               | Zero violations                 |
| Java compilation         | Successful                      |
| PMD                      | 35 files analyzed               |
| PMD violations           | Zero                            |
| PMD processing errors    | Zero                            |
| SpotBugs                 | 37 classes reported as analyzed |
| SpotBugs violations      | Zero                            |
| SpotBugs analysis errors | Zero                            |
| SpotBugs missing classes | Zero                            |
| Application JAR          | Created                         |

### 14.2. Negative verification

| Control        | Representative test                                                          |
| -------------- | ---------------------------------------------------------------------------- |
| Maven Enforcer | Unsupported build environment and selected invalid dependency configurations |
| Spotless       | Non-compliant source formatting                                              |
| Checkstyle     | Invalid Java method name                                                     |
| PMD            | Unused local variable                                                        |
| SpotBugs       | Dereference of a known null reference                                        |

The Checkstyle negative test confirmed that a naming violation
interrupts the Maven lifecycle before compilation.

The PMD negative test confirmed that a detected rule violation
interrupts verification.

The integrated SpotBugs negative test confirmed:

- PMD reported zero violations and processing errors.
- SpotBugs reported 38 analyzed classes.
- NP_ALWAYS_NULL was detected.
- NP_LOAD_OF_KNOWN_NULL_VALUE was detected.
- No unexpected defect was reported.
- No analysis error or missing class was reported.
- Maven verification failed at the SpotBugs quality gate.
- The original project remained unchanged.

The negative tests use isolated synthetic fixtures.

They provide representative evidence of blocking behavior, not
exhaustive verification of every configured rule or detector.

### 14.3. Local build reproducibility

Two local Windows builds produced identical application JAR hashes.

Recorded SHA-256:

    398F92AD180F7A2E0BB8D663A885A07F3B27DD9A76D8C03A5F9F3D802C8ADCFA

This is evidence of reproducibility under the tested local conditions.

Cross-platform and continuous integration reproducibility remain
subject to additional verification.

## 15. Known Limitations and Residual Risks

| Reference     | Limitation                                             | Required treatment                        |
| ------------- | ------------------------------------------------------ | ----------------------------------------- |
| BUILD-OBS-002 | Effective POM capture unavailable in the offline cache | Deferred                                  |
| SCA-DEC-001   | Known Maven Site dependency vulnerabilities            | Keep site execution prohibited            |
| SCA-OBS-002   | Legacy repository and PKIX observation                 | Review before CI activation               |
| SCA-OBS-003   | Unresolved Plexus i18n license metadata                | Resolve before applicable redistribution  |
| SCA-OBS-004   | Incomplete source artifact evidence for Plexus i18n    | Maintain the documented reservation       |
| SCA-OBS-007   | Different Maven Resolver dependency versions           | Monitor compatibility                     |
| SCA-OBS-008   | Snappy maintenance risk                                | Monitor upstream dependency changes       |
| QLT-OBS-001   | Empty test class directory                             | Reassess after introducing tests          |
| QLT-OBS-002   | PMD platform classpath warning                         | Reassess Java platform configuration      |
| QLT-OBS-003   | Combined PMD execution and project classpath           | Reassess isolation when justified         |
| ENC-OBS-002   | Console character encoding mismatch                    | Improve without weakening report encoding |

Additional limitations include:

- Plugin class realm inventories do not prove exhaustive class loading.
- JAR references in command logs do not prove that every class was loaded.
- Embedded third-party components are not exhaustively inventoried.
- Maven core and dynamically loaded artifacts are not fully covered.
- Rule-level negative testing is not exhaustive.
- Application coverage requirements are not yet enforced.
- Linux and CI validation are not established by the Windows results.

Residual risks must remain visible until they are resolved or formally
accepted within an appropriate scope.

## 16. Contribution Requirements

Contributors must:

1. Work on an appropriate Git branch.
2. Preserve the established build configuration.
3. Use the supported Java environment and Maven Wrapper.
4. Run the complete quality verification.
5. Review formatting changes.
6. Inspect relevant analysis reports.
7. Resolve applicable violations.
8. Review dependency changes and security implications.
9. Avoid committing generated reports or local audit logs.
10. Submit changes through the documented pull request workflow.

Contributors must not bypass quality checks merely to obtain a
successful build.

Any proposed exception requires a documented technical justification
and appropriate maintainer review.

## 17. Troubleshooting

### Formatting failures

Run Spotless formatting deliberately and review the resulting changes.

### Checkstyle failures

Identify the reported file, line, and rule.

Correct the convention violation instead of disabling the rule.

### PMD failures

Review the XML report and determine whether the issue is a genuine
defect, a configuration problem, or a justified false positive.

### SpotBugs failures

Review the reported bug type, affected class, method, priority, and
source location.

Do not introduce broad exclusion filters without evidence.

### Missing classes

Investigate the analysis classpath and dependency configuration.

### Dependency resolution failures

Inspect the repository configuration, dependency coordinates, local
cache, and certificate validation.

Do not disable TLS verification or checksum validation.

### Console encoding problems

Use the generated UTF-8 XML reports as the primary structured evidence
when console rendering is incorrect.

## 18. Evidence Management

Generated reports are build outputs and must remain outside tracked
source documentation.

Local audit evidence may contain:

- Dependency inventories.
- Vulnerability database responses.
- License metadata.
- Maven diagnostic logs.
- Classpath information.
- Synthetic negative test fixtures.
- File integrity hashes.

Raw diagnostic logs must be reviewed for sensitive information before
being shared.

Credentials, access tokens, private keys, and production log content
must never be committed as audit evidence.

## 19. Related Documents

- [Architecture overview](../architecture/overview.md)
- [Testing strategy](../testing/testing-strategy.md)
- [Traceability matrix](../testing/traceability-matrix.md)
- [Threat model](../security/threat-model.md)
- [Security controls](../security/security-controls.md)
- [Contribution guidelines](../../CONTRIBUTING.md)
- [Security policy](../../SECURITY.md)

The Maven POM and version-controlled quality configurations define
the executable build configuration.

This document must remain consistent with those files.

## 20. Revision History

| Version | Date       | Description                                              |
| ------- | ---------- | -------------------------------------------------------- |
| 1.0     | 2026-12-06 | Initial quality toolchain policy and validation baseline |

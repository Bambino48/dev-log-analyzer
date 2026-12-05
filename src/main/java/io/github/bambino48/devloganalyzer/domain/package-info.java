/**
 * Contains the business domain of DevLogAnalyzer.
 *
 * <p>The domain defines business concepts, invariants,
 * statistical models, and analysis rules independently
 * of technical infrastructure.</p>
 *
 * <h2>Architectural boundaries</h2>
 *
 * <ul>
 *     <li>The domain depends exclusively on the Java
 *         standard library.</li>
 *     <li>The domain does not depend on application
 *         orchestration or external adapters.</li>
 *     <li>Business invariants are enforced by domain
 *         components.</li>
 *     <li>External input and output policies are handled
 *         by the appropriate architectural layers.</li>
 * </ul>
 *
 * <h2>Security considerations</h2>
 *
 * <p>Domain components may process sensitive or untrusted
 * data. Raw log messages must not be exposed directly
 * through external output or diagnostic channels.</p>
 *
 * <p>Domain validation does not replace input validation,
 * resource limits, output sanitization, or sensitive
 * data redaction.</p>
 */
package io.github.bambino48.devloganalyzer.domain;

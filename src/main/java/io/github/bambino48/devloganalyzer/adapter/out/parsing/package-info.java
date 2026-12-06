/**
 * Contains adapters for parsing supported log formats.
 *
 * <p>
 * Parsers convert untrusted physical lines into validated domain entries or recoverable malformed line results.
 * </p>
 *
 * <p>
 * Parsing must preserve physical line numbers and must not expose raw sensitive content through diagnostics.
 * </p>
 */
package io.github.bambino48.devloganalyzer.adapter.out.parsing;

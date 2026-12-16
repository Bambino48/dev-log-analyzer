#!/usr/bin/env bash

set -Eeuo pipefail

readonly EXPECTED_MAVEN_VERSION="3.10.2"
readonly EXPECTED_WRAPPER_VERSION="3.3.4"

readonly EXPECTED_DISTRIBUTION_URL="https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.10.2/apache-maven-3.10.2-bin.zip"

readonly EXPECTED_DISTRIBUTION_SHA256="7d69999d218e025cf1c14691ba748a09706e47999bd505009403cef9d757c2df"

readonly WRAPPER_PROPERTIES=".mvn/wrapper/maven-wrapper.properties"

readonly MAX_ATTEMPTS=3
readonly ATTEMPT_TIMEOUT=90
readonly RETRY_DELAY=5

log() {
    printf '[maven-bootstrap] %s\n' "$1"
}

fail() {
    printf '[maven-bootstrap] ERROR: %s\n' "$1" >&2
    exit 1
}

require_command() {
    command -v "$1" >/dev/null 2>&1 ||
        fail "Required command unavailable: $1"
}

verify_property() {
    local expected="$1"

    grep -Fqx -- "$expected" "$WRAPPER_PROPERTIES" ||
        fail "Expected wrapper configuration missing: $expected"
}

diagnose_network() {
    local diagnostic_status=0

    log "Checking Maven Central connectivity."

    curl \
        --head \
        --silent \
        --show-error \
        --fail \
        --proto '=https' \
        --connect-timeout 10 \
        --max-time 20 \
        --output /dev/null \
        --write-out 'HTTP=%{http_code} TLS=%{ssl_verify_result} RemoteIP=%{remote_ip}\n' \
        "$EXPECTED_DISTRIBUTION_URL" ||
        diagnostic_status=$?

    if (( diagnostic_status != 0 )); then
        log "HTTP diagnostic failed with exit code ${diagnostic_status}."
    fi
}

main() {
    local attempt
    local bootstrap_status
    local output

    log "Verifying bootstrap prerequisites."

    require_command java
    require_command javac
    require_command curl
    require_command sha256sum
    require_command timeout
    require_command grep

    [[ -f "$WRAPPER_PROPERTIES" ]] ||
        fail "Maven Wrapper configuration is missing."

    [[ -x ./mvnw ]] ||
        fail "Maven Wrapper is not executable."

    verify_property "wrapperVersion=${EXPECTED_WRAPPER_VERSION}"
    verify_property "distributionType=only-script"
    verify_property "distributionUrl=${EXPECTED_DISTRIBUTION_URL}"
    verify_property "distributionSha256Sum=${EXPECTED_DISTRIBUTION_SHA256}"

    [[ -z "${MVNW_REPOURL:-}" ]] ||
        fail "Unexpected Maven Wrapper repository override."

    [[ -z "${MVNW_USERNAME:-}" ]] ||
        fail "Unexpected Maven Wrapper username."

    [[ -z "${MVNW_PASSWORD:-}" ]] ||
        fail "Unexpected Maven Wrapper password."

    java -version
    javac -version

    export MVNW_VERBOSE=true

    for (( attempt = 1; attempt <= MAX_ATTEMPTS; attempt++ )); do
        log "Bootstrap attempt ${attempt}/${MAX_ATTEMPTS}."

        bootstrap_status=0

        output="$(
            timeout \
                --kill-after=5s \
                "${ATTEMPT_TIMEOUT}s" \
                ./mvnw --version 2>&1
        )" || bootstrap_status=$?

        printf '%s\n' "$output"

        if (( bootstrap_status == 0 )); then
            grep -Eq \
                "^Apache Maven ${EXPECTED_MAVEN_VERSION//./\\.}([[:space:]]|$)" \
                <<< "$output" ||
                fail "Unexpected Maven runtime version."

            log "Maven bootstrap completed successfully."
            return 0
        fi

        if grep -Fqi 'Failed to validate Maven distribution SHA-256' <<< "$output"; then
            fail "Distribution integrity validation failed."
        fi

        log "Bootstrap exited with status ${bootstrap_status}."

        if ! grep -Eq \
            'wget: Failed to fetch|curl: Failed to fetch' \
            <<< "$output"; then

            if (( bootstrap_status != 124 )); then
                fail "Non-retryable Maven bootstrap failure."
            fi
        fi

        diagnose_network

        if (( attempt < MAX_ATTEMPTS )); then
            log "Retrying after ${RETRY_DELAY} seconds."
            sleep "$RETRY_DELAY"
        fi
    done

    fail "Maven bootstrap failed after ${MAX_ATTEMPTS} attempts."
}

main "$@"

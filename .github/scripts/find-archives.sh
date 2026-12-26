#!/usr/bin/env bash
set -euo pipefail

: "${MOD_ID:?MOD_ID is required}"
: "${GITHUB_OUTPUT:?GITHUB_OUTPUT is required}"

shopt -s nullglob
main_jars=()
for jar in build/libs/*.jar; do
    case "$jar" in
        *-sources.jar|*-javadoc.jar|*-dev.jar|*-slim.jar|*-shadow.jar)
            continue
            ;;
    esac
    main_jars+=("$jar")
done

if (( ${#main_jars[@]} != 1 )); then
    echo "Expected exactly one main JAR, found ${#main_jars[@]}:" >&2
    for jar in "${main_jars[@]}"; do
        echo "  $jar" >&2
    done
    exit 1
fi

main_jar="${main_jars[0]}"
main_base="${main_jar%.jar}"
expected_prefix="build/libs/${MOD_ID}-neoforge-"

if [[ "$main_base" != "${expected_prefix}"* ]]; then
    echo "Main JAR '${main_jar}' does not start with '${expected_prefix}'" >&2
    exit 1
fi

version="${main_base#"$expected_prefix"}"
if [[ -z "$version" ]]; then
    echo "Main JAR '${main_jar}' does not contain a version" >&2
    exit 1
fi

sources_jar="${main_base}-sources.jar"
if [[ ! -f "$sources_jar" ]]; then
    echo "Sources JAR not found: ${sources_jar}" >&2
    exit 1
fi

{
    echo "main_jar=${main_jar}"
    echo "sources_jar=${sources_jar}"
    echo "version=${version}"
} >> "$GITHUB_OUTPUT"

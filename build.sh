#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
for app in login tickets portal; do
    (cd "$app" && ./gradlew meakValidate test meakJar)
done

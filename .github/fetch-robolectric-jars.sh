#!/usr/bin/env bash
# Downloads Robolectric's Android image before the tests. Maven Central sometimes answers GitHub's shared runners with
# 429 (Too Many Requests), and one failed download fails the whole build. Only failed downloads are tried again.
set -uo pipefail

log=$(mktemp)
trap 'rm -f "$log"' EXIT

for wait in ${RETRY_WAITS:-30 60 120 240} last; do
  ./gradlew :app:robolectricJars 2>&1 | tee "$log" && exit 0
  if [ "$wait" = last ] || ! grep -qE "Could not (download|GET|HEAD|get resource)" "$log"; then
    exit 1
  fi
  echo "::warning::A download failed, trying again in $wait s"
  sleep "$wait"
done

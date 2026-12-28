#!/usr/bin/env bash
# Usage: play-upload.sh <package-name> <bundle.aab> <track>
# Uploads the bundle to a Google Play track through the Play Developer API and rolls it out. Until an app has been
# published for the first time, Play accepts only draft releases from the API: the release is then saved as a draft, to
# be rolled out in Play Console. SERVICE_ACCOUNT is the base64-encoded key of a service account invited to Play Console.
set -euo pipefail

package=$1
bundle=$2
track=$3
app="androidpublisher/v3/applications/$package"
host="https://androidpublisher.googleapis.com"

credentials="$RUNNER_TEMP/play-serviceaccount.json"
export CLOUDSDK_CONFIG="$RUNNER_TEMP/play-gcloud"
trap 'rm -rf "$credentials" "$CLOUDSDK_CONFIG"' EXIT
echo -n "$SERVICE_ACCOUNT" | base64 --decode > "$credentials"
gcloud auth activate-service-account --quiet --key-file="$credentials"
token=$(gcloud auth print-access-token --scopes=https://www.googleapis.com/auth/androidpublisher)
echo "::add-mask::$token"

call() {
  curl --silent --show-error --fail-with-body --header @- "$@" <<< "Authorization: Bearer $token"
}

fail() {
  echo "::error::Google Play: $1: $(jq -r '.error.message? // .' <<< "$2" 2>/dev/null || echo "$2")"
  exit 1
}

release() {
  local body
  body=$(jq -nc --arg track "$track" --arg code "$version_code" --arg status "$1" \
    '{track: $track, releases: [{versionCodes: [$code], status: $status}]}')
  response=$(call -X PUT -H "Content-Type: application/json" -d "$body" "$host/$app/edits/$edit_id/tracks/$track") &&
    response=$(call -X POST -H "Content-Length: 0" "$host/$app/edits/$edit_id:commit")
}

response=$(call -X POST -H "Content-Type: application/json" -d '{}' "$host/$app/edits") ||
  fail "could not start the upload" "$response"
edit_id=$(jq -er .id <<< "$response")

response=$(call -X POST -H "Content-Type: application/octet-stream" --upload-file "$bundle" \
  "$host/upload/$app/edits/$edit_id/bundles?uploadType=media") || fail "the bundle was not accepted" "$response"
version_code=$(jq -er .versionCode <<< "$response")

if release completed; then
  echo "::notice::Version $version_code is rolled out to the $track track"
elif grep -qi "draft app" <<< "$response"; then
  release draft || fail "the draft release was not saved" "$response"
  echo "::warning::Version $version_code is saved as a draft on the $track track: roll it out in Play Console"
else
  fail "the release was not saved" "$response"
fi

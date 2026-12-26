#!/usr/bin/env bash
set -euo pipefail

usage() {
    echo "Usage: $0 [--amend] <source-dir> <privacy|terms|dpa> <version> <effective-at>" >&2
    echo "Example: $0 ~/Documents/projects.nosync/IdeaProjects/bookk-server/docs/legal/bookkme privacy 2026-12-01 2026-12-01T00:00:00Z" >&2
    exit 1
}

amend=false
if [[ "${1:-}" == --amend ]]; then
    amend=true
    shift
fi

[[ $# -eq 4 ]] || usage
source_dir=$1
document=$2
version=$3
effective_at=$4
legal_dir=$(cd "$(dirname "$0")" && pwd)
target="$legal_dir/$document/$version"

case "$document" in
    privacy) source_name=privacy-policy; db_document=PRIVACY_POLICY ;;
    terms) source_name=terms-of-service; db_document=TERMS_OF_SERVICE ;;
    dpa) source_name=data-processing-agreement; db_document=DATA_PROCESSING_AGREEMENT ;;
    *) usage ;;
esac

[[ "$version" =~ ^[A-Za-z0-9][A-Za-z0-9._-]{0,31}$ ]] || { echo "Version must be 1-32 characters of A-Z, a-z, 0-9, '.', '_' or '-', starting with a letter or digit." >&2; exit 1; }
[[ "$effective_at" =~ ^[0-9]{4}-[0-9]{2}-[0-9]{2}T[0-9]{2}:[0-9]{2}:[0-9]{2}Z$ ]] || { echo "Effective time must be UTC, like 2026-12-01T00:00:00Z." >&2; exit 1; }

if [[ "$amend" == true ]]; then
    now=$(date -u +%Y-%m-%dT%H:%M:%SZ)
    [[ -f "$target/effective-at.txt" ]] || { echo "There is no $document/$version to amend." >&2; exit 1; }
    [[ "$(cat "$target/effective-at.txt")" > "$now" ]] || { echo "$document/$version is in effect and can't be changed. Publish a new version." >&2; exit 1; }
    [[ "$effective_at" > "$now" ]] || { echo "An amended version must take effect in the future." >&2; exit 1; }
elif [[ -e "$target" ]]; then
    echo "$document/$version already exists. Publish a new version, or use --amend if it was neither announced nor published in the database." >&2
    exit 1
fi

for language in en uk pl; do
    file="$source_dir/$source_name.$language.md"
    [[ -f "$file" ]] || { echo "Missing $file" >&2; exit 1; }
    ! grep -q '{{' "$file" || { echo "$file still contains a {{placeholder}}." >&2; exit 1; }
    head -5 "$file" | grep -qF "$version" || { echo "$file doesn't name version $version in its header." >&2; exit 1; }
done

mkdir -p "$target"
for language in en uk pl; do
    cp "$source_dir/$source_name.$language.md" "$target/$language.md"
done
echo "$effective_at" > "$target/effective-at.txt"

cd "$legal_dir"
other_versions=$(grep -vF "  $document/$version/" published.sha256 || true)
{
    [[ -z "$other_versions" ]] || printf '%s\n' "$other_versions"
    shasum -a 256 "$document/$version/"*
} > published.sha256.new
mv published.sha256.new published.sha256

echo "Imported $document/$version, effective $effective_at."
echo "Next: deploy the site and check https://bookkme.com/$document/$version is live."
database_time=${effective_at/T/ }
database_time=${database_time%Z}
echo "Then publish it in the database:"
echo "bookkme prod legal publish $document $version --effective '$database_time'"
echo "Until bookkme is released, insert it in NocoDB ('user' source) instead:"
echo "INSERT INTO \`user\`.legal_document_version (document, version, url, effective_at)"
echo "VALUES ('$db_document', '$version', 'https://bookkme.com/$document/$version', '$database_time');"

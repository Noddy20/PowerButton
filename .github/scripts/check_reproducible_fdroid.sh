#!/bin/sh
# Builds the unsigned fdroid release twice, from two copies of the source at different paths
# and without the build cache, and fails if the APKs differ. F-Droid rebuilds the app from source
# and, for reproducible builds, checks its APK against ours byte for byte.
#
# Usage: sh .github/scripts/check_reproducible_fdroid.sh [work dir]
set -eu

work="${1:-${RUNNER_TEMP:-/tmp}/reproducible-fdroid}"
apk_path=product/powerbutton/app/build/outputs/apk/fdroid/release/app-fdroid-release-unsigned.apk
# Same version in both builds; the values don't matter, only that they match.
export VERSION_CODE=1 VERSION_NAME=reproducible-check
unset RELEASE_KEYSTORE_PATH || true

rm -rf "$work"
mkdir -p "$work"
git ls-files -z | tar --null -cf "$work/source.tar" -T -

build() {
    dir="$work/$1"
    mkdir -p "$dir"
    tar -xf "$work/source.tar" -C "$dir"
    (cd "$dir" && ./gradlew --no-daemon --no-build-cache --no-configuration-cache -q assembleFdroidRelease)
    cp "$dir/$apk_path" "$work/$1.apk"
}

build first
build second-copy

first=$(sha256sum "$work/first.apk" 2>/dev/null || shasum -a 256 "$work/first.apk")
second=$(sha256sum "$work/second-copy.apk" 2>/dev/null || shasum -a 256 "$work/second-copy.apk")
first=${first%% *}
second=${second%% *}
echo "first:  $first"
echo "second: $second"

if [ "$first" != "$second" ]; then
    echo "::error::The fdroid release APK isn't reproducible. Entries that differ (CRC, name):"
    unzip -v "$work/first.apk" | awk '{print $7, $8}' | sort > "$work/first.txt"
    unzip -v "$work/second-copy.apk" | awk '{print $7, $8}' | sort > "$work/second.txt"
    diff "$work/first.txt" "$work/second.txt" || true
    exit 1
fi
echo "The fdroid release APK is reproducible."

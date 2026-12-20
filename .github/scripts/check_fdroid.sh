#!/bin/sh
# Fails when the fdroid release variant contains a proprietary SDK or can reach the network.
# F-Droid rejects builds with Google Play services, Firebase or UMP, and the TDD promises
# no INTERNET permission in this flavour. Run locally with: sh .github/scripts/check_fdroid.sh
set -eu

app=":product:powerbutton:app"
app_dir="product/powerbutton/app"
status=0

echo "Checking fdroidReleaseRuntimeClasspath for proprietary dependencies"
deps=$(./gradlew --quiet "$app:dependencies" --configuration fdroidReleaseRuntimeClasspath)
banned=$(printf '%s\n' "$deps" | grep -E 'com\.google\.android\.gms|com\.google\.firebase|com\.google\.android\.ump' || true)
if [ -n "$banned" ]; then
    echo "::error::The fdroid variant depends on proprietary libraries:"
    printf '%s\n' "$banned"
    status=1
fi

echo "Checking the fdroid release merged manifest for INTERNET"
./gradlew --quiet "$app:processFdroidReleaseMainManifest"
manifest=$(find "$app_dir/build/intermediates" -path "*fdroidRelease*" -name AndroidManifest.xml | head -n 1)
if [ -z "$manifest" ]; then
    echo "::error::Could not find the fdroid release merged manifest under $app_dir/build/intermediates."
    exit 1
fi
if grep -q 'android.permission.INTERNET' "$manifest"; then
    echo "::error::$manifest declares android.permission.INTERNET."
    status=1
fi

[ "$status" -eq 0 ] && echo "fdroid variant is clean."
exit "$status"

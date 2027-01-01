# Developing PowerButton

How the project is built, checked and released.

## Structure

```
build-logic/            convention plugins (SDK levels, namespaces, Hilt, Compose, module rules)
product/powerbutton/app/   the application module
core/
  architecture/{data,domain,presentation}/api
  ktx/{kotlin-ktx,android-ktx}
  logger, date-time-utils, design-system, edition, test-utils
  multi-threading/{api,implementation}
  storage/{api,implementation}
features/               empty, add features per project
```

- Modules are declared with the `modules { }` DSL in `settings.gradle.kts`.
- Every module applies one `convention.*` plugin from `build-logic`, which says what the module is: `jvm.library`, `android.library`, `implementation`, `android.feature` (feature presentation modules) or `android.application`. These set the SDK levels and derive the Android namespace from the module path: `com.core.*` for core and `com.feature.*` for features.
- `lib.*` plugins say what a module uses, and each adds a library group with its setup: `lib.hilt`, `lib.compose`, `lib.room`, `lib.serialization`, `lib.network`, `lib.coroutines`, `lib.navigation`, `lib.lifecycle`, `lib.test` and `lib.testfixtures`. In an `api` module the libraries are exposed as `api`, elsewhere they're `implementation`.
- Both kinds are applied type-safely from the version catalog:
  ```kotlin
  plugins {
      alias(libs.plugins.convention.implementation)
      alias(libs.plugins.lib.room)
  }
  ```
- The plugins also enforce the dependency rules when Gradle configures the build. Only the app may depend on `:implementation` modules, api modules depend only on api modules at the same or a lower layer, and core never depends on features.
- Shared constants (SDK levels, Java version) live in `build-logic/convention/src/main/kotlin/ProjectConfig.kt`.

Use the `android-modularization` skill to add features and core modules.

## Build flavours

One `distribution` dimension, set in the app's `build.gradle.kts`:

| Flavour | applicationId | What's in it |
|---|---|---|
| `playFree` | `com.nnk.powerbutton` | Ads, Firebase Analytics and Crashlytics, in-app actions only |
| `playPaid` | `com.nnk.powerbutton.pro` | No ads, Firebase Analytics and Crashlytics, every entry point |
| `fdroid` | `com.nnk.powerbutton` | No proprietary SDKs and no INTERNET permission, every entry point |

`./gradlew assembleDebug` builds all three. Screenshot images are recorded for
`playPaidDebug` only; `recordRoborazziDebug`, `verifyRoborazziDebug` and
`compareRoborazziDebug` point at it in the app.

## Code checks

| Check | Run by hand | Runs automatically |
|---|---|---|
| Module dependency rules | any Gradle build | on every build |
| ktlint (through Spotless, with the Compose rules) | `./gradlew spotlessCheck`, fix with `./gradlew spotlessApply` | `pre-commit` hook, when the commit touches `.kt` or `.kts` files |
| Android Lint, warnings count as errors | `./gradlew lint` | `pre-push` hook |
| Compose screenshot tests (Roborazzi) | `./gradlew verifyRoborazziDebug`, re-record with `./gradlew recordRoborazziDebug` | CI Unit tests job |

- ktlint covers every `.kt` and `.kts` file in the repo, `build-logic` included. Its style is set in `.editorconfig` (`android_studio` style, 120 columns, PascalCase allowed for `@Composable` functions).
- Android Lint runs in every module, the pure Kotlin ones too. The convention plugins set it up in `build-logic/.../AndroidLint.kt`, and project-wide severities live in `lint.xml`. The dependency-update checks are off there, because a new library release shouldn't make a push fail.
- **Screenshot tests:** modules that apply `convention.android.screenshot` (the app and `core:design-system` here; add it to feature presentation modules) turn every `@Preview` into a Robolectric screenshot test, with no test code to write. Reference images live in each module's `src/test/screenshots/` and are committed. When CI finds a visual change, it attaches the reference, new and diff images as the `screenshot-diffs` artifact. If the change is intended, run the **Record screenshots** workflow on your branch. Recording on CI avoids font differences between macOS and Linux. Robolectric renders with Android SDK `ProjectConfig.SCREENSHOT_TEST_SDK` (36), because it doesn't support SDK 37 yet.
- The hooks live in `.githooks/`. Turn them on once per clone with `git config core.hooksPath .githooks`. To skip them once, use `git commit --no-verify` or `git push --no-verify`.

## GitHub Actions

| Workflow | Runs | What it does |
|---|---|---|
| `ci.yml` | every push to `main` and every pull request | Validates the Gradle wrapper, then runs five parallel jobs: **ktlint**, **Android Lint** (every module, plus the app in each flavour), **Unit tests** (`./gradlew test` including the screenshot tests, with a results table on the run page), **Build debug** and **F-Droid variant** (`.github/scripts/check_fdroid.sh`: no proprietary SDKs, no INTERNET). Configuring the build also enforces the module rules. Failing jobs attach their HTML reports. |
| `record-screenshots.yml` | manually, on a branch | Re-records the screenshot reference images on the CI runner. On `main` it opens a pull request; on any other branch it commits to that branch. Needs **Settings → Actions → General → Allow GitHub Actions to create and approve pull requests** for the pull request. Its commits don't trigger CI, so push again or reopen the pull request to run the checks. |
| `instrumented-tests.yml` | manually, from the Actions tab | Runs `connectedDebugAndroidTest` (the app in playFree) on an emulator; you pick the API level. Takes 10–15 minutes. |
| `codeql.yml` | pushes and pull requests to `main`, weekly, manually | CodeQL security scan of the Kotlin and Java code; results appear under **Security → Code scanning**. In a private repository it needs GitHub Advanced Security, so it only runs there when the `CODEQL_ENABLED` variable is `true`. |
| `reproducible-fdroid.yml` | pushes to `main`, version tags `v*`, manually | Builds the unsigned fdroid release twice, from two copies of the source and without caches (`.github/scripts/check_reproducible_fdroid.sh`), and fails if the APKs differ. F-Droid publishes reproducible builds only when its rebuild matches ours byte for byte. Run the script locally the same way. |
| `release.yml` | version tags `v*`, manually from a tag | Signed bundles of both Play apps, uploaded to Google Play as drafts; see below. |
| `claude-review.yml` | pull requests opened or marked ready; `@claude` comments | Claude reviews the pull request with inline comments, and answers `@claude` requests. Uses your Claude subscription; skips until it's set up, see below. |

CI also catches anything committed or pushed with `--no-verify`. Actions
minutes are free for public repositories; private ones use the account's
monthly allowance.

**Dependabot** (`.github/dependabot.yml`) checks monthly for new versions of
the libraries and plugins in `gradle/libs.versions.toml`, the Gradle wrapper
and the actions, and opens grouped pull requests that CI then checks. Kotlin
and KSP are grouped so they move together. To check right away, open
**Insights → Dependency graph → Dependabot** and click **Check for updates**.

## Release and Google Play

`.github/workflows/release.yml` builds and uploads both Play apps, PowerButton
(`playFree`, `com.nnk.powerbutton`) and PowerButton Pro (`playPaid`,
`com.nnk.powerbutton.pro`), one job per app. Each job runs the unit tests,
lints and builds the signed bundle, checks the signature, and uploads the
bundle with its R8 mapping file to Google Play.

To release, raise `versionCode` and `versionName` in
`product/powerbutton/app/build.gradle.kts`, merge that to `main`, then tag it:

```bash
git tag v1.0.0 && git push origin v1.0.0
```

The tag must be on `main` and be `v` followed by `versionName`, or the job
stops before building. A tag push uploads both apps to the **internal** track as
**drafts**, which you roll out by hand in Play Console. To pick one app, another
track or a completed release, run the workflow from the Actions tab and choose
the tag under **Use workflow from**. Nothing secret is stored in the repo.
Without the signing variables, a local `./gradlew bundlePlayPaidRelease` still
works and produces an unsigned bundle.

### 1. Signing and Google Play (required)

Each app has its own upload keystore. Create them once and keep them safe
outside the repo (`*.jks` and `*.keystore` are git-ignored). They share one
password, alias and key password:

```bash
keytool -genkeypair -v -keystore free.keystore -alias upload -keyalg RSA -keysize 4096 -validity 10000
keytool -genkeypair -v -keystore pro.keystore -alias upload -keyalg RSA -keysize 4096 -validity 10000
base64 -i free.keystore | pbcopy   # then the same for pro.keystore
```

For Google Play:

1. Create both apps in Play Console and upload each one's first bundle by hand.
   Play doesn't accept API uploads until the app exists. Turn on Play App Signing.
2. In Google Cloud, create a service account with a JSON key. In Play Console,
   under **Users and permissions**, invite it with release permissions for
   both apps.

In GitHub, open **Settings → Environments**, create an environment named
`google-play`, and add these secrets:

| Secret | Value |
|---|---|
| `KEYSTORE_FREE_BASE64` | PowerButton's keystore, as base64 |
| `KEYSTORE_PRO_BASE64` | PowerButton Pro's keystore, as base64 |
| `STORE_PASSWORD` | keystore password |
| `KEY_ALIAS` | key alias, `upload` above |
| `KEY_PASSWORD` | key password |
| `PLAY_SERVICE_ACCOUNT_JSON` | the service account's JSON key |

If one is missing, the job stops and names it. An environment also lets you
add required reviewers before a release runs.

### 2. Firebase and AdMob config (Play builds)

The Play builds read their Firebase and AdMob values at build time; the repo
holds none of them. They aren't secret, since they ship inside the APK, but
keeping them out stops forks and local builds from sending events to our
Firebase project or serving our ad units.

**Firebase:** create one Firebase project with both Android apps,
`com.nnk.powerbutton` and `com.nnk.powerbutton.pro`, and download its
`google-services.json`. One file covers both apps.

- **Locally:** put it in `product/powerbutton/app/google-services.json`
  (git-ignored).
- **CI:** add the file's contents as the `GOOGLE_SERVICES_JSON` secret in the
  `google-play` environment:
  `gh secret set GOOGLE_SERVICES_JSON --env google-play < product/powerbutton/app/google-services.json`

There's no Google Services Gradle plugin. The build reads the file itself and
generates the four string resources Firebase reads at startup (`google_app_id`,
`gcm_defaultSenderId`, `google_api_key` and `project_id`), using the entry for
each flavour's package. It fails with a message if the file has no entry for
one of them.

**AdMob:**

- **Locally:** copy `play.properties.example` to `play.properties`
  (git-ignored) and fill in the three IDs.
- **CI:** add `ADMOB_APP_ID`, `ADMOB_BANNER_ID` and `ADMOB_INTERSTITIAL_ID` as
  secrets in the `google-play` environment.

Without any of this every variant still builds: Firebase stays off, and debug
builds always use Google's test ad IDs. Only packaging a playFree release
stops, because it must not ship without the real ad IDs. The fdroid build reads
none of these values.

### 3. Crashlytics mapping files (optional)

Release builds are shrunk with R8, so crash stack traces need the R8 mapping
file to be readable. There's no Crashlytics Gradle plugin; the release
workflow uses the Firebase CLI instead. Before the build it gives the app a
mapping file ID, and after the Play upload it sends the mapping file to
Crashlytics.

1. In Google Cloud, create a service account in the Firebase project with the
   **Firebase Crashlytics Admin** role, and create a JSON key.
2. Add the key as the `FIREBASE_SERVICE_ACCOUNT_JSON` secret in the
   `google-play` environment. The upload also needs `GOOGLE_SERVICES_JSON`,
   which gives it each app's Firebase app ID.

Without it the release still runs, but Crashlytics shows obfuscated stack
traces. If the upload itself fails (a Firebase outage, an expired key or a
missing role), the release still finishes: the step is marked failed with a
warning, and the mapping file is kept as the run's `playFree-mapping` or
`playPaid-mapping` artifact for a manual upload.

## Claude code review

`claude-review.yml` uses a Claude subscription (Pro or higher) instead of an
API key. To turn it on:

1. Install the [Claude GitHub App](https://github.com/apps/claude) on the repository.
2. Run `claude setup-token` locally. It prints a token tied to your subscription.
3. Save it as the repository secret `CLAUDE_CODE_OAUTH_TOKEN` under
   **Settings → Secrets and variables → Actions**. Never commit it.

Claude then reviews each pull request when it's opened or marked ready, and
replies to `@claude ...` comments from people with write access. Drafts and
pull requests from forks are skipped. Reviews count against the subscription's
usage limits, so it doesn't review every push; comment `@claude review` for
another pass. Edit the `prompt` in the workflow to change what it looks for.

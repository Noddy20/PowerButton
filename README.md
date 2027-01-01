# PowerButton

<img alt="Logo" src="assets/app_logo.png" width="120" />

Lock your phone, open the power menu, change the volume or take a screenshot without
pressing the hardware buttons. Handy when a button is worn out or broken, or simply
hard to reach.

-------------------------------------------------
PowerButton – Features
-------------------------------------------------

- Lock screen, power menu, volume up, volume down, mute and screenshot
- Floating button over other apps that opens all your actions, with three sizes
- Quick Settings tiles and a home-screen widget
- Screenshot delay of 3, 5 or 10 seconds, with a countdown
- Choose which actions are shown
- Starts again after the device restarts
- Haptic feedback on tap
- Open source, and it never reads what's on your screen

PowerButton is free with ads. PowerButton Pro has no ads and adds the floating button,
the Quick Settings tiles and the widget. The F-Droid build has every feature, no ads and
no internet access.

PowerButton will be available on the Google Play Store.
<a href="https://play.google.com/store/apps/details?id=com.nnk.powerbutton">
    <img alt="Get it on Google Play"
        height="80"
        src="https://play.google.com/intl/en_us/badges/images/generic/en_badge_web_generic.png" />
</a>

<div style="display:flex;">
<img alt="Home screen with the action buttons" src="assets/01_home.png" width="30%">
<img alt="Floating button opened over the app" src="assets/02_floating_button.png" width="30%">
<img alt="Settings" src="assets/03_settings.png" width="30%">
</div>

## Building

Needs JDK 25 (the Gradle daemon's JVM) and Android SDK 37.2.

| Flavour | What it is | Command |
| --- | --- | --- |
| `fdroid` | F-Droid version, no proprietary libraries and no internet access | `./gradlew assembleFdroidDebug` |
| `playFree` | PowerButton on Google Play, with ads | `./gradlew assemblePlayFreeDebug` |
| `playPaid` | PowerButton Pro on Google Play | `./gradlew assemblePlayPaidDebug` |

The Google Play flavours read their Firebase config from
`product/powerbutton/app/google-services.json` and their AdMob IDs from `play.properties`
(copy `play.properties.example`). Without them they still build, with Firebase off and
Google's test ads.

Tests: `./gradlew test`, and `./gradlew connectedPlayFreeDebugAndroidTest` with a device attached.

The project structure, code checks, CI and release setup are described in
[docs/DEVELOPMENT.md](docs/DEVELOPMENT.md).

## License

PowerButton is licensed under the [Apache License 2.0](LICENSE).

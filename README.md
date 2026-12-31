<div align="center">

<img src=".github/logo.svg" alt="Offline Pick logo" width="120" height="120">

# Offline Pick

**Choose which Android apps stay without internet. The others keep working.**<br>
A local VPN with no server, no root and no internet permission.

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![GitHub stars](https://img.shields.io/github/stars/obrenoalvim/offline-pick-android?style=flat&logo=github&color=3b82f6)](https://github.com/obrenoalvim/offline-pick-android/stargazers)
[![Android 12+](https://img.shields.io/badge/Android-12%2B-3DDC84?logo=android&logoColor=white)](#install)
[![Kotlin](https://img.shields.io/badge/Kotlin-Compose-7F52FF?logo=kotlin&logoColor=white)](app/src/main/java/com/offlinepick)

**English** · [Português](README.pt-BR.md)

[What it does](#what-it-does) · [Install](#install) · [After a restart](#after-a-restart) · [How it works](#how-it-works) · [Limits](#limits) · [FAQ](#faq)

<img src=".github/social-preview.png" alt="offline-pick-android: You pick the apps. They go offline." width="860">

</div>

---

Open the app, mark a game or any other app, and it loses access to Wi-Fi and mobile data. The screens are in Portuguese for now.

## What it does

| You | The app |
|---|---|
| Mark an app | Cuts its internet right away |
| Unmark an app | Gives its internet back |
| Turn off the switch at the top | Stops blocking and remembers the apps you marked |
| Type in **Buscar app** (search) | Filters the list by name |

The list shows apps that have an icon on the phone and use the internet. The marked ones come first the next time you open it.

## Install

### 1. Install the APK

1. On the phone, download the `.apk` file from the [latest release](https://github.com/obrenoalvim/offline-pick-android/releases/latest).
2. Open the file. Android asks you to allow installs from your browser the first time.
3. Accept the warning about an app from outside the store and tap **Install**.

**Already have a version you built yourself?** Uninstall it first, because Android only updates an app signed with the same key. You will need to set your options again.

### 2. Choose the apps

1. Open **Offline Pick** and mark an app.
2. Accept the VPN request. Android asks once.
3. The title changes to **Bloqueio ligado** (blocking is on) and the VPN icon shows up in the status bar.

## After a restart

Android can turn blocking back on when the phone restarts:

1. Tap the card **Ligar junto com o celular** (start with the phone).
2. Open the settings of **Offline Pick** and turn on **Always-on VPN**.
3. Leave **Block connections without VPN** off. With it on, the apps you did not mark lose their internet too.

Installing a new version of the app turns blocking off. Open it and turn the switch on again.

## How it works

Android lets an app create a VPN and say which apps go through it. Offline Pick puts only the marked apps in and never reads what they send, so the packets go nowhere. The other apps stay out of the VPN and use the network as usual.

The VPN also points to a DNS address that does not exist, which keeps the marked apps from looking up site names. The code is in [`Bloqueio.kt`](app/src/main/java/com/offlinepick/Bloqueio.kt).

## Build it yourself

You need JDK 17, the Android SDK (platform 37) and a USB cable.

### Prepare the phone

1. Open **Settings > About phone** and tap the build number 7 times. On Xiaomi, Redmi and POCO, tap **OS version**.
2. Open **Developer options** and turn on **USB debugging**.
3. On Xiaomi, Redmi and POCO, also turn on **Install via USB** in the same screen.
4. Connect the cable and accept the "Allow USB debugging?" prompt on the phone.

### Build and install

```bash
git clone https://github.com/obrenoalvim/offline-pick-android
cd offline-pick-android
./gradlew :app:installDebug
```

Gradle finds the SDK through the `ANDROID_HOME` variable or a `local.properties` file with `sdk.dir=/path/to/sdk`.

Keep the phone unlocked. Xiaomi phones ask you to confirm the install and cancel it after a few seconds. If you see `INSTALL_FAILED_USER_RESTRICTED`, run the command again and accept the prompt.

You can turn USB debugging and **Install via USB** off now. The app does not need them to run.

## Limits

- Android runs one VPN at a time. Turning on another one turns this one off.
- Notifications from a blocked app can still arrive, because Google Play services delivers them.
- Some games do not open without internet. Claw Master stopped at the loading screen in my test.
- I tested it on one phone, a POCO X7 Pro with Android 15. The blocked game received 0 bytes while the browser kept loading pages. Coming back after a restart is not tested.

To check it on your phone, open a blocked app and look for its uid in a `type=17` line. `rb`, the bytes received, should be 0:

```bash
adb shell dumpsys netstats detail
```

To see blocking turn on and off, run `adb logcat -s OfflinePick`.

---

## FAQ

**Can it see or send my data?**
The app never reads the traffic and has no internet permission. It keeps only the list of apps you marked, on the phone.

**Does it slow down the other apps?**
Their traffic does not go through the VPN.

**Does it need root?**
No.

## More tools by the same author

- [**feed-exit-android**](https://github.com/obrenoalvim/feed-exit-android): leaves Reels and Shorts the moment they open.
- [**smartPomodoro**](https://github.com/obrenoalvim/smartPomodoro): a Pomodoro timer that notices when you are working.

## Contributing

Bug or idea? Open an issue or a PR. See [CONTRIBUTING.md](CONTRIBUTING.md) and the [changelog](CHANGELOG.md).

## License

[MIT](LICENSE)

---

<div align="center">

If it kept a noisy app quiet, a ⭐ helps other people find it.

<sub>**Topics:** android · kotlin · jetpack-compose · vpnservice · firewall · no-root · block-internet · app-blocker · offline · privacy · digital-wellbeing</sub>

</div>

# Changelog

All notable changes to this project will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/).

## [Unreleased]

### Fixed
- Changing "Always-on VPN" or "Block connections without VPN" in Android settings shows on the screen right away, including the warning that every app is offline.

## [0.1.0] - 2026-12-28

### Added
- Signed APK in the GitHub releases.
- List of the apps that use the internet, with search and one switch per app.
- Local VPN that takes in only the chosen apps and drops their traffic, on Wi-Fi and mobile data.
- Main switch that turns blocking on and off and keeps the chosen apps.
- Shortcut to the Android VPN settings, to bring blocking back after a restart.
- Warning when "Block connections without VPN" is on, since it cuts the internet of the other apps.

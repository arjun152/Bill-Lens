<div align="center">

# BillLens

**Never miss a warranty date.**

Scan your bills, keep them organised and get reminded before warranties end.

[![Release](https://github.com/arjun152/Bill-Lens/actions/workflows/release.yml/badge.svg)](https://github.com/arjun152/Bill-Lens/actions/workflows/release.yml)
![Platform](https://img.shields.io/badge/platform-Android%208.0%2B-3DDC84)

[**Download APK**](https://github.com/arjun152/Bill-Lens/releases/latest/download/BillLens.apk) · [Releases](https://github.com/arjun152/Bill-Lens/releases) · [Report an issue](https://github.com/arjun152/Bill-Lens/issues)

</div>

## Features

| Feature | Description |
|---|---|
| Bill scanning | Reads photos and PDFs with on-device OCR |
| Vault | Keeps bills and warranty dates together |
| Reminders | Alerts you before warranties end |
| Claim help | Drafts warranty claims |
| Subscriptions | Tracks recurring payments |
| Export | Saves a copy of your data |

## Installation

1. Download the APK on your Android phone.
2. Open the file and allow installation from your browser if asked.
3. Tap **Install**.

## Updates

BillLens checks GitHub for new releases when it starts. Updates download inside the app, and you confirm each installation on Android’s screen. The first time, Android asks you to allow installs from BillLens.

## Privacy and permissions

Bill text is read on your device. Internet access is used to check for and download updates.

| Permission | Purpose |
|---|---|
| Camera | Photograph bills |
| Notifications | Show reminders |
| Run at startup | Restore reminders after a restart |
| Internet | Check for and download updates |
| Install apps | Install BillLens updates |

> **Note:** The PIN lock is a screen lock only. It does not encrypt your data.

## Tech stack

Java · Android WebView · HTML and JavaScript · [Tesseract.js](https://github.com/naptha/tesseract.js) · [PDF.js](https://github.com/mozilla/pdf.js)

## Releases

Each code change pushed to `main` is built, signed and published by GitHub Actions.

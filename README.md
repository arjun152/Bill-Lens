# BillLens

**Never miss a warranty date.** BillLens is an Android app that reads your purchase bills, keeps them organised and reminds you before warranties end.

[![Release APK](https://github.com/arjun152/Bill-Lens/actions/workflows/release.yml/badge.svg)](https://github.com/arjun152/Bill-Lens/actions/workflows/release.yml)

## [Download the latest APK](https://github.com/arjun152/Bill-Lens/releases/latest/download/BillLens.apk)

Requires Android 8.0 or later.

## Features

- Bill scanning from a photo or PDF, with on-device OCR
- A vault for bills and warranty dates
- Reminders before warranties end
- Warranty claim drafts
- Subscription tracking
- Data export

## Install

1. Download `BillLens.apk` on your phone.
2. Open it and, if asked, allow your browser to install apps.
3. Tap **Install**.

Android may warn you about apps installed from outside Google Play. Only install BillLens from this repository.

## Updates

When the app starts, it checks GitHub for a newer release and offers to download it. You confirm the installation; your data is kept.

## Permissions and privacy

| Permission | Why |
|---|---|
| Camera | Photograph bills |
| Notifications | Show reminders |
| Run at startup | Restore reminders after a restart |
| Internet | Check for updates |

Bill text is read on your device. The update check contacts GitHub. The PIN lock is a screen lock only and does not encrypt data.

## Releasing (maintainers)

Every push to `main` that changes more than documentation builds, signs and publishes a release. This needs two repository secrets under **Settings → Secrets and variables → Actions**:

- `KEYSTORE_BASE64`: the signing key, Base64 encoded
- `KEYSTORE_PASSWORD`: its password

The key alias is `k`. Keep a private backup of the key: without it, installed apps cannot be updated.

## Built with

Java, Android WebView, HTML and JavaScript, [Tesseract.js](https://github.com/naptha/tesseract.js) and [PDF.js](https://github.com/mozilla/pdf.js).

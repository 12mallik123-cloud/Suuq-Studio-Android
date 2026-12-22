# Suuq Studio

Suuq Studio is an offline-first Android app for creating local product advertisements from a photo and a few product details.

## Current MVP

- Native Android app written in Java.
- Warm visual identity: cream, sand, terracotta, mocha, and ink.
- 15 distinct static ad compositions: five visual families with three layout treatments each.
- Product photo import with downsampling to reduce memory use.
- Product name, price, offer, contact details, and category.
- Ad copy rendering in Somali, English, and Arabic, including RTL text layout for Arabic.
- Export to PNG and share through Android's share sheet.
- Output formats: 9:16, 4:5, and 1:1.
- Works offline. No AI API, account, or subscription is required.

## Build and download

The GitHub Actions workflow at .github/workflows/android.yml builds a debug APK, verifies its APK signature, calculates a SHA-256 checksum, and uploads the suuq-studio-debug-apk artifact.

To download it, open the repository's Actions tab, select the latest successful Android CI run, and download the artifact named suuq-studio-debug-apk. The ZIP contains app-debug.apk and its checksum file.

The workflow uses Java 17, Gradle 8.9, and Android SDK platform/build tools 35.

## Current scope and limitations

- This is a debug APK for installation and MVP evaluation, not a Play Store release.
- The app UI is currently English; generated advertisement text supports Somali, English, and Arabic.
- Projects are not yet saved as editable drafts.
- Video/MP4 generation is not included in this MVP.
- CI verifies compilation and APK signing. A physical-device installation and usability test are still required before calling the app production-ready.

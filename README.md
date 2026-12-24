# My Stor

My Stor is a free Android app and game catalogue with direct APK downloads from sources that publish usable integrity hashes.

## Current catalogue
- Automatically imports the official F-Droid repository index (about 5,000 listings, depending on the current index).
- Checks selected developer-published GitHub Releases for APK assets that expose SHA-256 digests.
- Refreshes the catalogue during scheduled runs (every 12 hours) and manual workflow runs.
- Keeps official store links for apps without a verified direct APK. Paid products such as Minecraft link to the official store; no pirated or cracked APKs are hosted.
- Filters age-restricted categories and terms from the catalogue.

## Download and installation
- Download is offered only when a HTTPS APK URL and a 64-character SHA-256 digest are available in the catalogue.
- My Stor computes SHA-256 after download and compares it with the catalogue value before opening Android's package installer.
- Android displays its normal install confirmation. My Stor does not silently install apps or bypass Android protections.
- A matching hash confirms the file matches the catalogue entry; it is not a guarantee that an app is harmless. Prefer official repositories and review permissions.

## Sources
- F-Droid official repository index: https://f-droid.org/docs/All_our_APIs/
- GitHub Releases API: https://docs.github.com/en/rest/releases/releases
- APKs remain hosted by their original publisher/repository; My Stor does not rehost third-party APK files.

## Build
GitHub Actions builds a debug APK on pushes and scheduled catalogue refreshes. The current APK is a debug build, not a production Play Store release.

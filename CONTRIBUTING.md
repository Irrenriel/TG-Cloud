# Contributing

Thanks for helping out. Please open an issue first for anything bigger than a small fix, so we can agree on the approach.

## Setup

- JDK 21 and the Android SDK (the shared modules need it to build)
- `./gradlew :desktop:run` starts the desktop app

## Before opening a pull request

- Run `./gradlew :shared:desktopTest :ui:desktopTest :desktop:test`
- Run `./gradlew spotlessCheck detekt` and fix what they report
- Add new strings to every `values-*` folder, not only English
- Keep one class per file and follow the existing package layout

## Releases

1. Raise `appVersion` in `gradle/libs.versions.toml`
2. Describe the changes in `RELEASE_NOTES.md`, the app shows them in the update dialog
3. Push a tag such as `v1.9.1`

GitHub Actions builds and publishes the installer. Installed copies update themselves.

## Branches

`main` is TG-Cloud. `master` mirrors TeleDrive and is only used to bring its changes in.

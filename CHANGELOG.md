# Changelog

All notable changes to Notes App are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [1.1.0] - 2026-07-19

Notes App now has a **Settings** screen, reachable from the navigation drawer, so you can
make the app look and behave the way you want.

### Added

**Language**

Choose the app's language independently of your device language:

- System default
- English
- Español (Spanish)
- Italiano (Italian)
- Deutsch (German)
- فارسی (Persian)
- Русский (Russian)

The whole interface is translated. Selecting Persian also switches the app to a
right-to-left layout. The new language is applied immediately.

**Theme**

Pick how the app looks:

- **System** – follows your device's light/dark setting and uses Material You dynamic
  colour on devices that support it
- **Light**
- **Dark**
- **Emerald** – a new custom colour palette, with its own light and dark variants

**Font**

Choose the typeface used throughout the app:

- System default, Serif, Sans-serif, Monospace, Cursive
- Roboto, Lora, and Montserrat, delivered as downloadable Google Fonts

**Note previews**

- Show or hide the note text underneath the title on the home screen
- Choose how many lines of that text to show (1–10)

**Sharing**

- Turn note sharing on or off. When it's off, the "Send" action is hidden from the note
  editor.

Every setting is saved and restored the next time you open the app.

### Technical

- Added a `UserSettings` model (theme mode, font family, language, note preview, sharing)
  to `core:model`.
- Added `SettingsRepository`, backed by `androidx.datastore.preferences` for persistent
  storage, bound through Hilt in `core:data`.
- Added `SettingsScreen` and `SettingsViewModel` to the `feature:note` module.
- Added downloadable Google Fonts (Roboto, Lora, Montserrat) via the Google Play font
  provider, with the selected typeface applied to the app's typography.
- Implemented per-app language switching by applying the saved locale in
  `MainActivity.attachBaseContext`, recreating the activity when the language changes.
  `locales_config.xml` also enables the Android 13+ system per-app language picker.
- Added the custom "Emerald" theme alongside the system, light, and dark modes.
- `NoteCard` and `AddNoteScreen` now respect the note preview and sharing preferences.
- Enabled `FeatureFlags.IS_SETTINGS_ENABLED` and added the DataStore dependencies.
- Added `values-es`, `values-it`, `values-de`, `values-fa`, and `values-ru` string
  resources.

### Release checklist

- [ ] Bump `versionCode` and `versionName` in `app/build.gradle.kts`
      (currently `1` / `1.0.0`).
- [ ] Verify the downloadable fonts on a device with Google Play services.
- [ ] Spot-check the right-to-left layout with Persian selected.

---

## Store release note (short version)

For the "What's new" field of a store listing:

> **New: Settings**
>
> • Change the app language — English, Spanish, Italian, German, Persian, and Russian
> • Switch between System, Light, Dark, and the new Emerald theme
> • Choose your font, including Roboto, Lora, and Montserrat
> • Show or hide note previews on the home screen, and set how many lines to show
> • Turn note sharing on or off
>
> Your preferences are saved automatically.

---

## [1.0.0]

Initial release.

- Create, read, update, and delete notes
- Google Keep style search across note titles and content
- Photo attachments
- Voice notes
- Labels, archive, and trash
- Offline-first local storage

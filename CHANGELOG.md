# Changelog

All notable changes to Notes App are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

---

## [1.2.0] - 2026-07-22

A big update: **Pro subscription**, **folders**, a redesigned **picture experience**, **PDF export**,
more **themes**, and dedicated **Persian fonts**.

### Added

**Folders (organize like a file manager)**

- A new **Folders** section in the navigation drawer.
- Create **folders and subfolders** (folder‑in‑folder), with a breadcrumb and up/back navigation.
- Create notes **inside** a folder, open them, and **move** an existing note into any folder from the
  note menu.
- Rename or delete folders. Deleting a folder keeps its notes (they're moved out, not deleted).

**Pictures**

- Pictures now appear as a full‑width **header** at the top of a note, taking the top third of the
  screen, with the back / pin / archive icons overlaid on top.
- Multiple pictures become a **swipeable slideshow** with page dots.
- **Swipe down** on a picture to open it **fullscreen**, with a zoom animation; swipe between pictures.
- **Long‑press** a picture to delete it.
- Each picture can have its own **caption (subtitle)**, shown over the picture and in fullscreen.
  Deleting a picture removes its caption too.

**Voice notes**

- Each voice recording can now have an editable **caption**.

**Pro (Cafe Bazaar subscription)**

- A monthly **Pro** subscription via Cafe Bazaar unlocks premium features.
- Free notes include one picture and one voice memo; **Pro** removes the limit.
- **Export as PDF** (below) is a Pro feature.

**Export a note as PDF (Pro)**

- Export the open note to an **A4 PDF** containing the title, each picture with its caption, and the
  note body, using your selected app font (Persian text uses your Persian font). Opens the share sheet.

**Appearance**

- **Nine new color themes**: Emerald, Ocean, Sunset, Rose, Violet, Amber, Forest, Crimson, Slate —
  each with light and dark variants.
- **Separate fonts for Persian and other languages**: because Persian and Latin scripts need
  different typefaces, Settings now has a Latin font and a Persian font, and the app applies the right
  one automatically. Persian fonts include Vazirmatn, Noto Naskh Arabic, Markazi Text, Amiri, Gulzar.

### Changed

- The **back button** now returns to the notes list (home) from Settings, Folders, labels, and other
  screens instead of exiting the app. Only the notes list (home) exits.

### Technical

- Added a Pro entitlement (`ProRepository`, DataStore) and Cafe Bazaar billing via Poolakey
  (`BazaarBillingManager`, `BazaarConfig`), gated behind `FeatureFlags`.
- PDF generation via `android.graphics.pdf.PdfDocument` (`NotePdfExporter`) with downloadable‑font
  typeface resolution; shared through the existing `FileProvider`.
- Added `photo.subtitle` (DB v9) and `voice.caption` (DB v8) columns with migrations; a folder
  browser (`FolderViewModel`, `FolderScreen`) over the existing folder data layer plus a
  `getAllFolders` query; and a `NoteExport` model.
- Split font settings into `latinFont` + `persianFont`; expanded `ThemeMode` with named color themes.
- New localized strings across all six languages.

### Release checklist

- [ ] Create the **subscription product** in the Bazaar panel and set `BazaarConfig.SUBSCRIPTION_SKU`
      (placeholder is `pro_monthly`). The RSA public key is already set.
- [ ] Test on a device: Pro purchase, PDF export (English, Persian, with pictures), theme/font
      switching, and the folder migrations (open a note with existing pictures).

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

For the "What's new" field of a store listing (1.2.0):

> **Folders, Pro, PDF export, and a fresh look**
>
> • Organize notes in folders and subfolders, like a file manager
> • Redesigned pictures: full‑width header, swipe between them, swipe down for fullscreen, add a caption
> • Add a caption to voice notes
> • Export a note as a PDF (Pro)
> • Pro subscription via Cafe Bazaar; free notes include one picture and one voice memo
> • 9 new color themes and separate fonts for Persian and other languages
> • Back now returns to your notes instead of exiting the app

---

## [1.0.0]

Initial release.

- Create, read, update, and delete notes
- Google Keep style search across note titles and content
- Photo attachments
- Voice notes
- Labels, archive, and trash
- Offline-first local storage

# Notes App

Notes App is a comprehensive and secure Android application designed to help you organize thoughts, capture ideas, and manage tasks efficiently.
Drawing inspiration from leading productivity tools, it provides a seamless user experience that adapts intuitively to your daily workflow.
Users can effortlessly jot down text, record on-the-go voice memos, or attach important photos to keep all related context in a single, unified workspace.
Built with a strict offline-first philosophy, the app ensures that your data remains instantly accessible and editable, even without an internet connection.
Under the hood, it leverages a robust multi-module architecture and the latest Modern Android Development practices to deliver lightning-fast performance and stability.
Whether you need a simple scratchpad or a powerful organization tool, Notes App is engineered to be your ultimate digital companion.

## Features

- **Note Management:** Create, read, update, and delete notes effortlessly.
- **Folders:** Organize notes in folders and subfolders (folder‑in‑folder), like a file manager, and move notes between them.
- **Google Keep Style Search:** A powerful, intuitive search bar that allows you to quickly find specific notes based on their content or title.
- **Photo Attachments:** A full‑width photo header with a swipeable slideshow, swipe‑down fullscreen viewer, and a caption per picture.
- **Voice Notes:** Record and attach audio memos, each with its own caption.
- **PDF Export (Pro):** Export a note to an A4 PDF (title, pictures with captions, body) in your chosen font.
- **Pro Subscription:** Monthly Cafe Bazaar subscription that unlocks unlimited attachments and PDF export.
- **Themes & Fonts:** System / Light / Dark plus nine color themes, with separate fonts for Persian and other languages.
- **Localization:** English, Spanish, Italian, German, Persian (RTL), and Russian.
- **Modern UI/UX:** Built with a clean, responsive interface inspired by modern design patterns (using Jetpack Compose).
- **Offline First:** All your notes are saved locally so you can access and edit them without an internet connection.

## Screenshots

<div align="center">
  <img src="screenshots/screenshot_1.png" width="200"/>
  <img src="screenshots/screenshot_2.png" width="200"/>
  <img src="screenshots/screenshot_3.png" width="200"/>
  <img src="screenshots/screenshot_4.png" width="200"/>
</div>

## Tech Stack

This app is built using Modern Android Development (MAD) practices:
- **Kotlin:** 100% Kotlin codebase.
- **Jetpack Compose:** For building a declarative and responsive native UI.
- **Architecture Components:** ViewModel, Navigation, etc.
- **Coroutines & Flow:** For asynchronous programming and reactive data streams.
- **Multi-Module Architecture:** The codebase is split into independent feature and core modules for high scalability, separation of concerns, and faster build times.

## Getting Started

1. Clone or download the repository.
2. Open the project in **Android Studio**.
3. Build and run the app on an Android emulator or a physical device.

## Changelog

Current version: **1.2.0** (versionCode 3).

See [CHANGELOG.md](CHANGELOG.md) for the full history. Highlights of 1.2.0:

- **Folders** — nested folders and notes, like a file manager
- **Pictures** — full‑width header, swipeable slideshow, swipe‑down fullscreen, per‑picture captions
- **Voice captions**
- **Pro** — Cafe Bazaar monthly subscription; free notes include one picture and one voice memo
- **PDF export (Pro)** — A4 PDF with title, pictures + captions, and body
- **Themes & fonts** — nine color themes; separate Persian and Latin fonts
- **Navigation** — back returns to the notes list instead of exiting the app
# Triplay

One Android app for your **videos**, your **music** and **online** streaming, in the spirit of all-in-one players like PLAYit. Free, open source, no ads, no accounts.

![Version](https://img.shields.io/badge/version-0.24.0-blue) ![License](https://img.shields.io/badge/license-GPL--3.0-green) ![Min SDK](https://img.shields.io/badge/minSdk-24-orange)

## Status

Early development. Release 0.24.0 has a bottom bar with **Videos**, **Music**, **Online** and **More** (settings, vault, trash, history).

| Release | Scope | State |
|---|---|---|
| 0.1.0 | Project shell, Videos, CI and signing | Done |
| 0.2.0 | Music tab: songs, albums, artists, background playback | Done |
| 0.2.1 | Single universal APK builds | Done |
| 0.3.0 | Music playlists, queue view and search | Done |
| 0.4.0 | Online tab: search and play | Done |
| 0.5.0 | Online watch history and downloads | Done |
| 0.6.0 | Simpler navigation: Videos, Music, Online, More | Done |
| 0.7.0 | Settings restructure and wording | Done |
| 0.8.0 | Last played bar on every tab | Done |
| 0.9.0 | Online auto next | Done |
| 0.9.1 | Build fix for Online auto next | Done |
| 0.9.2 | Lint fix | Done |
| 0.10.0 | One online player with video, quality choice and picture-in-picture | Done |
| 0.10.1 | Reliable test downloads in CI | Done |
| 0.10.2 | Lint fix | Done |
| 0.10.3 | Online lint fix | Done |
| 0.11.0 | Up Next from recommendations | Done |
| 0.12.0 | Online home feed and mood chips | Done |
| 0.12.1 | Player opens from the bottom bar | Done |
| 0.13.0 | Mixed services and history, drag to reorder, remembered quality | Done |
| 0.13.1 | Build fix for watch history | Done |
| 0.14.0 | Full-screen player, comments, details, notification controls | Done |
| 0.14.1 | Lint fix | Done |
| 0.14.2 | Build fix for details and comments | Done |
| 0.14.3 | Online lint fix | Done |
| 0.15.0 | New Music screen with genres and sorting | Done |
| 0.16.0 | Resume online songs, comment replies and more comments | Done |
| 0.16.1 | Music header matches Videos; floating play button | Done |
| 0.17.0 | Download quality picker and player download button | Done |
| 0.18.0 | Player tabs, lyrics and a simpler Online header | Done |
| 0.19.0 | Favorites, online songs in playlists, sleep timer | Done |
| 0.19.1 | Build fix for duplicate text | Done |
| 0.19.2 | Lint fix | Done |
| 0.20.0 | Retry and skip failed songs, random Home | Done |
| 0.21.0 | Equalizer | Done |
| 0.22.0 | YouTube playlist import, backup and restore | Done |
| 0.23.0 | Simpler selection bar and multi-select in Music | Done |
| 0.23.1 | Lint fix | Done |
| 0.24.0 | Download window, online menu actions, playlist order | Done |

## Features

**Music:** songs, albums and artists from your device, search, playlists, queue and play next, background playback with notification controls, now-playing bar and full player.

**Online:** network servers and streams; search YouTube, SoundCloud and Bandcamp; play as audio in the background player or as video (YouTube); watch history; downloads.

**Videos (0.1.0):**

Inherited from NextPlayer: folder and file browsing, gesture controls (brightness, volume, seek, zoom), audio and subtitle track selection, external subtitles, playback speed, picture-in-picture, background playback, network storage (SMB/FTP/SFTP/WebDAV), play from URL, search, Material 3 theming.

## Tech stack

Kotlin, Jetpack Compose, Media3 ExoPlayer and MediaSession, Room, DataStore, Koin. Multi-module: `app`, `core:*`, `feature:*` (including `feature:music`).

## Build

Requirements: JDK 17, Android SDK (compileSdk 37).

```
./gradlew assembleDebug
./gradlew test ktlintCheck
```

## CI and signing

GitHub Actions (`.github/workflows/build.yaml`) builds on every push to `master` and on pull requests. Add these repository secrets to get signed release APKs:

`SIGNING_KEYSTORE_BASE64`, `SIGNING_KEYSTORE_PASSWORD`, `SIGNING_KEY_ALIAS`, `SIGNING_KEY_PASSWORD`

Keystores and secrets are never stored in the repository.

## Privacy

Your data stays on your device. The Online tab contacts YouTube, SoundCloud or Bandcamp directly from your phone, with no account and no Triplay server. See `PRIVACY`.

## Credits and license

Videos are built on NextPlayer. The Music tab is original code inspired by Auxio. The Online tab uses NewPipeExtractor. See `NOTICE.md`. Licensed under GPL-3.0 (`LICENSE`).

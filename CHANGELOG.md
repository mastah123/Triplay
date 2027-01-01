# Changelog

All notable changes to this project are documented here.
Format: [Keep a Changelog](https://keepachangelog.com/en/1.1.0/). Versioning: [Semantic Versioning](https://semver.org/).

## [Unreleased]

## [0.24.0] - 2026-12-31

### Added
- Download window with file name, video, audio or captions, and file sizes.
- Play next, add to queue, share, open in browser, show channel and mark as watched online.

### Fixed
- Saved playlists play their next online item instead of a recommendation.

## [0.23.1] - 2026-12-30

### Fixed
- Code style violations that failed the lint step.

## [0.23.0] - 2026-12-29

### Added
- Long-press to select songs, then play, move, copy, delete or use More.

### Changed
- The video selection bar shows Play, Move, Copy, Delete and More.

### Fixed
- Selection actions hidden behind the navigation bar inside folders.

## [0.22.0] - 2026-12-27

### Added
- Import a public YouTube playlist from the Online menu.
- Backup and restore under More.

## [0.21.0] - 2026-12-26

### Added
- Equalizer in the player, with presets and a slider for each band.

## [0.20.0] - 2026-12-26

### Added
- A song that fails or keeps loading is retried 3 times, then skipped.

### Changed
- Online Home shows a random selection after you leave the app and come back.
- A divider above the player tabs, and icons for choosing and removing lyrics.

## [0.19.2] - 2026-12-26

### Fixed
- Code style violations that failed the lint step.

## [0.19.1] - 2026-12-26

### Fixed
- Build error from a text resource defined twice.

## [0.19.0] - 2026-12-26

### Added
- Favorites, from the heart button or an online song's menu.
- Online songs in playlists.
- Sleep timer: 15, 30, 45 or 60 minutes, or the end of the song.

## [0.18.0] - 2026-12-26

### Added
- Lyrics tab: choose a `.lrc` or text file, or switch on online lookup (LRCLIB).

### Changed
- The player has Player, Playlist, Lyrics, Comments and Details tabs.
- The Online tab has a title bar with search and a menu for History, Downloads and Network.

## [0.17.0] - 2026-12-25

### Added
- A quality list when downloading: video resolutions and audio formats.
- Download button in the player for online items.
- Higher video resolutions on Android 10 and newer, joined with sound on the phone.

## [0.16.1] - 2026-12-25

### Changed
- The Music header matches the Videos header.
- The floating shuffle button is now the play-last button.

## [0.16.0] - 2026-12-24

### Added
- Load more comments and show replies.

### Changed
- The Music play button also resumes online items.

## [0.15.0] - 2026-12-24

### Added
- Play-last-song button, search and sort in the Music header.
- Genres tab and a floating shuffle button.
- Next button and progress line in the bottom player bar.

### Changed
- Song rows have larger artwork and show the artist.

## [0.14.3] - 2026-12-24

### Fixed
- Import order that failed the lint step.

## [0.14.2] - 2026-12-24

### Fixed
- Compile error when reading online descriptions and comments.

## [0.14.1] - 2026-12-24

### Fixed
- Code style violation in the watch history screen.

## [0.14.0] - 2026-12-24

### Added
- Comments and Details buttons in the player for online items.
- Previous and next in the playback notification for online items.

### Changed
- The player opens full screen.

## [0.13.1] - 2026-12-24

### Fixed
- Compile error in the watch history list.

## [0.13.0] - 2026-12-24

### Added
- Online Home and Up Next mix YouTube, SoundCloud and Bandcamp.
- Songs and online items in the watch history under More.
- The chosen online video quality is remembered.

### Changed
- Up Next and the music queue are reordered by long-press and drag.
- Tapping an online item plays it as audio.

## [0.12.1] - 2026-12-24

### Fixed
- The player not opening from the bottom bar, especially for online videos.

## [0.12.0] - 2026-12-24

### Added
- Online Home tab with a mix from your history and trending music.
- Mood and genre chips, and pull to refresh.

### Changed
- The Online tab opens on Home.

## [0.11.0] - 2026-12-24

### Added
- Up Next list of recommendations in the player, with reorder, remove and tap to play.
- The Next button plays the first Up Next item.

### Changed
- The next online item is a recommendation instead of the next search result. Services without
  recommendations still follow the list.

## [0.10.3] - 2026-12-24

### Fixed
- Code style violation in the Online module.

## [0.10.2] - 2026-12-24

### Fixed
- Code style violations that failed the lint step.

## [0.10.1] - 2026-12-24

### Fixed
- CI tests failing when Maven Central limits the Robolectric download.

## [0.10.0] - 2026-12-24

### Added
- Online videos play in the same player as music, with a mini player and background play.
- Audio and video switch, and a video quality menu (720p by default).
- Picture-in-picture for online videos.
- Manual test checklist in `docs/TESTING.md`.

### Changed
- Online videos no longer open in the separate video player.

## [0.9.2] - 2026-12-24

### Fixed
- Code style violation in the Online tab that failed the lint step.

## [0.9.1] - 2026-12-24

### Fixed
- Compile errors in the Online tab: the list used for auto next is now passed to the play actions.

## [0.9.0] - 2026-12-21

### Added
- Auto next in Online: when an online song (played as audio) ends, the next item in the list you started it from plays, whether that was search results or watch history. Items that cannot be played are skipped, and it stops at the end of the list.
- A switch for it in Settings > Music player ("Auto next in Online", on by default). "Reset all settings" turns it back on.
- Unit test for choosing the next item.

### Notes
- Auto next works for audio only. Videos open in the video player and do not continue on their own.
- Live streams are skipped, since they never end.
- The list is the one you played from at that moment; results loaded afterwards with "Load more" are not included.

## [0.8.1] - 2026-12-21

### Fixed
- A code style violation in the music player controller (a call with two arguments on one line) that failed the CI lint step. No behaviour changes.

## [0.8.0] - 2026-12-20

### Added
- One "last played" bar above the bottom navigation on every tab, for whatever you played last: a video, a song or an online item.
- A song loaded in the music player shows the live player (play/pause, player sheet). Anything else, such as a video or a song after restarting the app, shows a bar with a play button that resumes it.
- Songs resume at the position where they stopped, also after the app was closed. Videos resume through the video player's own resume setting.
- Online items are looked up again from their page address when resumed, because their stream links expire.
- Videos played from folders, network servers, Network Stream, downloads and Online are all remembered.

### Changed
- The now-playing bar that appeared only on the Music and Online tabs is replaced by the new bar on every tab.

### Notes
- Resuming an online video starts it from the beginning; the video player cannot report where it stopped.
- After a restart, resuming a song plays just that song, without the old queue.

## [0.7.2] - 2026-12-20

### Fixed
- A unit test still expected the Play button on the Videos root screen, which was removed in 0.6.0. The test was removed; the Play button inside a folder is still tested.

## [0.7.1] - 2026-12-20

### Fixed
- Build failure: the "Skip silence" text was defined twice in the shared strings. The existing one is used now.

## [0.7.0] - 2026-12-20

### Added
- Music player settings: pause when headphones disconnect, and skip silence. They apply to the music player right away and are included in "Reset all settings".

### Changed
- Settings now has four entries: Video player, Music player, General and About. Video player holds Playback, Gestures, Audio, Subtitles and Library.
- Theme (dark mode and wallpaper colors) moved into General.
- About points to the Triplay GitHub page and credits NextPlayer and NewPipeExtractor. The upstream developer's donation links were removed.
- Rewrote the wording of the settings screens: shorter, consistent, sentence case ("Subtitles", "Library", "Pause when headphones disconnect", "Reset all settings").

### Removed
- Settings: high-contrast dark theme, Material You controls, thumbnail generation (the Thumbnail screen), mark last played media, mark new media, network watch history, require audio focus, system volume panel, and every per-row reset button and "reset subtitle position" row. The single "Reset all settings" stays.
- Dead code for these settings (unused view-model actions and the control button position dialog).

### Notes
- Removed settings keep their default values: network videos stay in watch history, new and last played media are still marked, audio focus is required, and the system volume panel is shown.
- Your saved video settings and the music settings are separate; "Export settings" covers the video settings only.

## [0.6.0] - 2026-12-20

### Changed
- The bottom bar now has four tabs: Videos, Music, Online and More, so the items are roomy again.
- Network (servers and Network Stream) moved into the Online tab as a fourth section next to Search, History and Downloads. The add-connection button appears there.
- Settings now opens only from More, with its own button next to Trash.

### Removed
- Playlists tab (video playlists), including its home-screen shortcut handling.
- The Play button on the Videos tab (the Play button inside a folder stays).
- The Settings icon from the Videos and Network screens, and the Settings button in More's corner.
- Unused code and tests for the removed items.

### Notes
- Saved video playlists are not deleted; they are just no longer reachable.

## [0.5.0] - 2026-12-20

### Added
- Online tab now has Search, History and Downloads sections.
- Watch history: everything played from the Online tab is remembered (newest first, up to 200 items), can be replayed, removed one by one or cleared. Stored only on the device.
- Downloads: "Download audio" and "Download video" in each item's menu. The system download manager does the transfer with a notification; files go to Downloads/Triplay on Android 10 and newer, or to Triplay's own folder on older versions.
- Downloads list with live progress, play (audio in the music player, video in the video player) and remove (deletes the file).
- Unit tests for history ordering and limit, download file names and progress.

### Notes
- Streams that only exist as HLS cannot be downloaded; the app says so.
- An item already downloaded or downloading is not downloaded twice; remove it from Downloads first to fetch it again.

## [0.4.1] - 2026-12-20

### Fixed
- The Music tab (and Online audio) crashed right after granting audio access: the music playback service was missing the intent filter that Media3 needs to connect to it.
- Gave the music session its own ID so it can never clash with the video player's session.
- Connecting to the music service no longer crashes the app if it is misconfigured; the error is logged instead.

## [0.4.0] - 2026-12-20

### Added
- Online tab: search YouTube, SoundCloud and Bandcamp (NewPipeExtractor v0.27.2), load more results, retry on errors.
- Play online items as audio in the background music player, or as video in the video player (YouTube).
- Now-playing bar and player sheet also shown on the Online tab.
- Unit tests for choosing the best audio and video stream.

### Changed
- Bottom bar has six tabs; items are slightly narrower so they still fit next to the floating button.
- Core library desugaring enabled (required by the extractor on Android 12 and older).
- The music player identifies itself with a browser user agent for online streams.
- Release builds keep the extractor's JavaScript engine and protobuf classes (R8 rules).

### Notes
- Online playback uses direct stream URLs without NewPipe's download throttling workarounds; YouTube audio and video may start slowly or stall.
- Only the best direct (non-adaptive) video stream is used, so YouTube video is typically up to 720p.
- Because of the extractor, Triplay should be distributed through GitHub or F-Droid, not the Play Store.

## [0.3.1] - 2026-12-20

### Fixed
- ktlint style violations in the music module (import order, class and function signatures, blank lines between `when` branches) that failed the CI lint step. No behaviour changes.

## [0.3.0] - 2026-12-19

### Added
- Search in the Songs, Albums and Artists tabs (title, artist and album, ignoring case); Play and Shuffle apply to the search results.
- Playlists tab: create and delete playlists, open a playlist, play or shuffle it, and remove songs from it. Playlists are saved on the device.
- Per-song menu: Play next, Add to queue, Add to playlist (with a New playlist option).
- Queue view in the player sheet; tap a song to jump to it.
- Unit tests for search, playlist operations and playlist saving.

### Notes
- Adding to the queue while nothing is playing starts playback.
- Playlist renaming, reordering and playlist search are not included yet.

## [0.2.1] - 2026-12-19

### Changed
- Builds now produce a single universal APK per build type instead of one APK per CPU architecture plus a universal one, cutting build time and artifact size.
- CI artifacts are kept for 7 days; build reports are uploaded only when a build fails.

## [0.2.0] - 2026-12-19

### Added
- Music tab in the bottom bar: songs, albums and artists, built from the device's MediaStore.
- Album and artist detail screens, play and shuffle buttons, and the current song highlighted in lists.
- Music playback in its own background service (separate from the video player) with a media notification, lock-screen controls and audio-focus handling.
- Now-playing bar and a full player sheet (seek bar, previous/next, shuffle, repeat).
- Permission screen for audio access, with a shortcut to app settings.
- Unit tests for library grouping and duration formatting.

### Changed
- Bottom bar items are slightly narrower so five tabs fit next to the floating button on small phones.

### Notes
- The Music tab is original code on Media3 and MediaStore. Auxio's engine (patched Media3 and native tag reading) is not included yet; see README roadmap.

## [0.1.0] - 2026-12-19

### Added
- Initial Triplay project, based on NextPlayer (GPL-3.0): Videos browsing and playback.
- GitHub Actions workflow for `master` that builds, tests and lints, and signs release APKs from repository secrets.
- Release signing configuration driven by environment variables (no secrets in the repo).
- README, testing checklist, attribution notice and privacy note.

### Changed
- App renamed to Triplay with application ID `app.triplay` (Kotlin package names are unchanged for now).
- Version reset to 0.1.0 (versionCode 1).

### Removed
- Upstream publishing, version-bump and emulator-test workflows, Play Store metadata, funding and issue templates, and AI-agent notes.

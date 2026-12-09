# VAYRO

[Русская версия](Readme%20ru.md)

**Version:** 1.0.0  
**Authors:** Troika, Claude Sonnet 5.5

VAYRO is an Android home-screen launcher built with Kotlin and Jetpack Compose. It is a real launcher: it registers as a HOME app, lists the installed applications and starts them, and keeps your home-screen layout across restarts and reboots. Its long-term goal is a premium "Liquid Glass" look with fully customizable glass and animations.

## Features

- Registers as a system home app and can be chosen as the default launcher
- Several home-screen pages with a configurable grid (columns, rows, number of pages)
- Dock with a configurable number of slots
- App drawer with live search; swipe up on the home screen to open it
- Add apps to the home screen or the dock from the drawer, move them between the home screen and the dock, or remove them with a long press
- App info shortcut for every app
- Icon size and labels can be changed or hidden
- Automatic update of the app list when apps are installed, updated or removed; removed apps disappear from the home screen
- The layout is stored in a local database and restored after a reboot
- Export and import of settings and layout to a versioned JSON file
- Updates install over the previous version without uninstalling
- English and Russian interface
- Unit tests for grid logic and backup format

## Roadmap

- Drag and drop, folders, widgets
- Liquid Glass engine with clear and frosted presets
- Animation engine with adjustable speed, springs and effects
- Icon packs and custom icons, wallpapers, gestures, profiles

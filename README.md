# StreamPlay

A professional Android video streaming app built with **Media3 ExoPlayer**, **MVVM**, and **Hilt Dependency Injection** — demonstrating modern Android architecture best practices.

---

## Screenshots

> *(Add your own screenshots here after running the app)*

| Home | Categories | Favorites | Player |
|------|------------|-----------|--------|
| ![Home](docs/home.png) | ![Categories](docs/categories.png) | ![Favorites](docs/favorites.png) | ![Player](docs/player.png) |

---

## Features

- **Home Feed** — Featured hero banner + scrollable video list
- **Categories** — Filter videos by genre using chip selectors
- **Favorites** — Heart any video; persisted in-memory across the session
- **Full-screen Player** — Landscape fullscreen with a persistent exit button that's always visible even when controls auto-hide
- **Adaptive Streaming** — Supports MP4, HLS (`.m3u8`), and DASH out of the box via Media3
- **Splash Screen** — Android 12+ Splash Screen API with animated logo
- **Bottom Navigation + ViewPager2** — Smooth tab switching without fragment recreation
- **Dark Theme** — Deep dark color palette optimized for OLED screens

---

## Tech Stack

| Layer | Library / Tool |
|---|---|
| Language | Kotlin 1.9.22 |
| Min SDK | 21 (Android 5.0) |
| Target SDK | 34 (Android 14) |
| Build system | Gradle 8.5 + AGP 8.2.2 |
| UI | Material Design 3, ViewBinding |
| Architecture | MVVM + Repository pattern |
| DI | Hilt 2.50 |
| Async | Kotlin Coroutines + StateFlow |
| Video | Media3 ExoPlayer 1.3.1 |
| Images | Coil 2.6.0 |
| Navigation | ViewPager2 + BottomNavigationView |
| Splash | AndroidX Core SplashScreen 1.0.1 |

---

## Architecture

```
┌──────────────────────────────────────────────┐
│                 UI Layer                      │
│  MainActivity  PlayerActivity                 │
│  HomeFragment  CategoriesFragment             │
│  FavoritesFragment                            │
└───────────┬──────────────┬────────────────────┘
            │              │
            ▼              ▼
┌───────────────┐  ┌──────────────────────────┐
│  ViewModel    │  │      PlayerManager        │
│  (HiltVM)     │  │  (@Singleton via Hilt)    │
│               │  │                           │
│ HomeViewModel │  │  - Owns ExoPlayer inst.   │
│ CategoriesVM  │  │  - play / pause / resume  │
│ FavoritesVM   │  │  - seekTo / forward / back│
│ PlayerViewModel◄──  - attachToLifecycle()    │
└───────┬───────┘  └──────────────────────────┘
        │
        ▼
┌──────────────────┐
│   Repository     │
│  (@Singleton)    │
│  VideoRepository │
└──────────────────┘
        │
        ▼
┌──────────────────┐
│   Data Model     │
│   Video.kt       │
└──────────────────┘
```

### Key Design Decisions

**Why is `PlayerManager` a Hilt `@Singleton`?**
The `PlayerManager` lives for the Application lifetime, but the `ExoPlayer` instance it holds is lazily created and explicitly released when `PlayerActivity` is destroyed. Because `PlayerActivity` declares `configChanges` in the Manifest, `onDestroy` is only triggered on a genuine finish (not rotation), so the player is never incorrectly released mid-session.

**Why does `PlayerViewModel` hold `PlayerManager`?**
`PlayerViewModel` is the single point of truth for both video metadata (`currentVideo`) and playback control. Activities and Fragments only talk to the ViewModel — they never interact with the Repository or PlayerManager directly.

**Why `activityViewModels()` for `FavoritesViewModel`?**
Favorites are shared across all three tabs. Using `activityViewModels()` means all Fragments share one instance scoped to `MainActivity`, giving consistent state without a persistence layer.

---

## Project Structure

```
app/src/main/java/com/saddar/
├── StreamPlayApp.kt                 # @HiltAndroidApp Application
│
├── data/
│   ├── model/
│   │   └── Video.kt                # Data class
│   └── repository/
│       └── VideoRepository.kt      # @Singleton data source
│
├── player/
│   └── PlayerManager.kt            # @Singleton ExoPlayer lifecycle manager
│
└── ui/
    ├── MainActivity.kt             # @AndroidEntryPoint host
    ├── main/
    │   └── MainPagerAdapter.kt     # FragmentStateAdapter for ViewPager2
    ├── home/
    │   ├── HomeFragment.kt         # @AndroidEntryPoint
    │   ├── HomeViewModel.kt        # @HiltViewModel
    │   └── VideoAdapter.kt         # RecyclerView adapter
    ├── categories/
    │   ├── CategoriesFragment.kt   # @AndroidEntryPoint
    │   └── CategoriesViewModel.kt  # @HiltViewModel, genre filtering via StateFlow
    ├── favorites/
    │   ├── FavoritesFragment.kt    # @AndroidEntryPoint
    │   └── FavoritesViewModel.kt   # @HiltViewModel (activityViewModels scope)
    └── player/
        ├── PlayerActivity.kt       # @AndroidEntryPoint
        └── PlayerViewModel.kt      # @HiltViewModel, owns PlayerManager ref
```

---

## Getting Started

### Prerequisites

- Android Studio Hedgehog or newer
- JDK 17 or 21
- Android device / emulator running API 21+

### Build & Run

```bash
# Clone the repository
git clone https://github.com/<your-username>/StreamPlay.git
cd StreamPlay

# Open in Android Studio and sync Gradle
# or build from the command line:
./gradlew assembleDebug
```

Install on a connected device:

```bash
./gradlew installDebug
```

### Gradle wrapper version

The project uses Gradle **8.5** (minimum compatible with JDK 21). If you hit a version mismatch, verify `gradle/wrapper/gradle-wrapper.properties`:

```properties
distributionUrl=https\://services.gradle.org/distributions/gradle-8.5-bin.zip
```

---

## Video Sources

All streams are publicly accessible and royalty-free:

| # | Title | Source | Format |
|---|-------|--------|--------|
| 1 | Big Buck Bunny | Google / ExoPlayer test media | MP4 |
| 2 | Oceans | VideoJS CDN | MP4 |
| 3 | Sintel Trailer | W3C | MP4 |
| 4 | Adventure Stream 4K | Apple Developer CDN | HLS fMP4 |
| 5 | Classic BipBop | Apple Developer CDN | HLS |
| 6 | Sintel Full Feature | Bitmovin / Akamai CDN | HLS |
| 7 | Bunny Trailer | W3C | MP4 |
| 8 | W3C Short Film | W3C | MP4 |
| 9 | Speed Challenge | VideoJS CDN | MP4 |
| 10 | Tech Showcase | Google / ExoPlayer test media | MP4 |

---

## Dependency Injection Graph

```
Application (@HiltAndroidApp)
    └── VideoRepository (@Singleton)
            └── HomeViewModel (@HiltViewModel)
            └── CategoriesViewModel (@HiltViewModel)
            └── FavoritesViewModel (@HiltViewModel, activity-scoped)
            └── PlayerViewModel (@HiltViewModel)
                    └── PlayerManager (@Singleton)
                            └── ExoPlayer (lazy, released on finish)
```

---

## Roadmap

- [ ] Room database for persistent favorites
- [ ] Search functionality
- [ ] Picture-in-Picture (PiP) mode
- [ ] Download for offline playback
- [ ] Cast / Chromecast support
- [ ] Unit tests for ViewModels

---

## License

```
MIT License

Copyright (c) 2024 Saddar Abbas

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
```

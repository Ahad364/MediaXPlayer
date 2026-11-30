# MediaX Player

**Application ID:** `com.mediax.player`  
**Platform:** Android Native (Java)  
**Architecture:** MVVM + Repository Pattern  
**Primary Video Engine:** AndroidX Media3 (`1.11.1`)  
**UI System:** Material Design 3 (Dark-first, Midnight Purple default)  
**Minimum SDK:** API 24 | **Target SDK:** API 36 | **Compile SDK:** API 37

## Phase Progress
- **Phase 0 — Architecture & Planning:** Completed
- **Phase 1 — Android Foundation:** Completed & CI Verified
- **Phase 2 — Premium UI/UX:** Completed & CI Verified
- **Phase 3 — Advanced Video Engine:** Completed
- **Phase 4 — Advanced Music Engine:** Pending Approval

## Phase 3 Highlights
- AndroidX Media3 `ExoPlayer` (`1.11.1`) with HLS/DASH support & decoder fallback
- Audio track & embedded/external (`.srt` / `.vtt`) subtitle selection
- Custom `AudioDelayProcessor` (-2000ms to +2000ms) & `SubtitleDelayController` (-10000ms to +10000ms)
- A-B Repeat loop, Timestamped Room Video Bookmarks, Frame-by-Frame exact stepping
- `PixelCopy` DRM-aware Screenshot capture to `Pictures/MediaX`
- Pinch-to-Zoom & Pan, Aspect Ratio modes, Configurable Video Gestures
- Custom Video Covers stored in app-private storage + Room, Video Resolution/Duration/Favorite filters
- LibVLC (`3.7.8`) technical & LGPL-2.1 evaluation (`docs/phase3/LIBVLC_EVALUATION.md`)

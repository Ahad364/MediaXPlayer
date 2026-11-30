# Phase 3 — LibVLC Optional Fallback Engine Evaluation

## 1. Candidate Artifact
- **Maven Coordinate:** `org.videolan.android:libvlc-all:3.7.8`
- **License:** LGPL-2.1 (with transitive FFmpeg codecs)

## 2. Technical Comparison vs AndroidX Media3 (`1.11.1`)
| Dimension | AndroidX Media3 `1.11.1` (Selected Primary) | LibVLC `3.7.8` (Optional Fallback) |
|---|---|---|
| **License** | Apache 2.0 | LGPL-2.1 (requires relinking notice / dynamic AAR compliance) |
| **APK Size Impact** | ~2–3 MB | +35–50 MB across arm64-v8a / armeabi-v7a / x86_64 |
| **Codec Coverage** | Hardware + OS `MediaCodec` + ExoPlayer extractors (MP4, MKV, WebM, HLS, DASH) | Software FFmpeg decoders (legacy AVI, WMV, RMVB, MPEG-2, DTS) |
| **MediaSession & Transformer** | Native unified APIs | Separate integration required |

## 3. Decision
- **Primary Engine:** AndroidX Media3 `1.11.1` is integrated cleanly as the primary video engine.
- **LibVLC Status:** Kept optional/deferred so base APK size remains lightweight (~5 MB) and licensing stays purely Apache 2.0, while codec failures surface honest device-decoder error messages. Can be added as an optional Gradle flavor in future if legacy AVI/DTS demand justifies the +40 MB size and LGPL-2.1 compliance obligations.

## 4. Documented Playback Limitations
1. **Frame-by-Frame Stepping:** Uses `SeekParameters.EXACT`. Forward/backward single-frame stepping accuracy depends on stream GOP/keyframe structure; backward stepping on long-GOP H.264/HEVC streams requires decoding from the nearest preceding I-frame.
2. **Screenshot Capture:** Uses `PixelCopy` on `SurfaceView` and intentionally blocks capture on DRM-protected streams (`drmInitData != null`).

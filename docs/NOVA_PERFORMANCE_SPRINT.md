# NOVA Music — Performance Sprint

## User-reported issue
Scrolling feels too fast/jerky across the app and animations do not feel smooth on the Samsung F17 5G (SM-E176B).

## Confirmed repository observations
- Main UI entry point is app/src/main/java/com/music/bitchord/MainActivity.kt.
- UI uses Compose, including lazy scrolling surfaces.
- Custom iOS-style overscroll and Haze/backdrop effects exist.
- Dynamic blur is already reduced by default; toggling it again is not a meaningful fix.
- No device trace or Macrobenchmark result has yet been collected. Do not claim a verified FPS/jank fix until profiling is run.

## Implementation sequence
1. Capture baseline with Macrobenchmark/Perfetto on a physical device: Home, Library, Search, scrolling fling, player open/close, source loading.
2. Audit every LazyColumn/LazyRow/LazyVerticalGrid: stable keys, contentType, immutable list snapshots, avoid nested same-direction scroll containers, avoid expensive per-item effects.
3. Move frequently changing scroll reads into draw/graphics layers where possible; avoid recomposing whole screen for scroll offset.
4. Profile and tune overscroll physics only after baseline; preserve natural fling and accessibility reduced-motion.
5. Keep expensive blur, animated gradients, and infinite transitions off scrolling rows; animate only small composited properties (alpha/translation/scale).
6. Add restrained premium transitions: shared artwork transition, spring-based player sheet, press feedback, staggered entrance only for small static groups. Never animate every list row continuously.
7. Run unit tests, lint, assembleProdDebug, and Macrobenchmark; compare frame timing and report measured results.

## Acceptance criteria
- No regressions in playback, queue, navigation, or accessibility.
- Build and tests pass.
- Report frame metrics (jank %, P50/P90 frame time) before/after on target device.
- Do not publish an APK until build succeeds and artifact is verified.

## Current status
Planning/audit notes only. This document is not a claim that code optimizations or device profiling have completed.

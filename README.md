# PICXY Gallery

Part of the **PICXY Suite** (`Media`) — a 100% native minimalist Android app crafted with **Kotlin** & **Jetpack Compose**.

## Features
- **Liquid Glass UI** powered by [Kyant0/AndroidLiquidGlass](https://github.com/Kyant0/AndroidLiquidGlass) + new PICXY color palette (`#080808` → `#F4F4F0`)
- **Pinch-to-zoom viewer** (1x–5x) with full-resolution progressive decode
- **Inline video playback** — tap to play/pause, looping
- Bundled **Inter** typography + 100% official **Tabler Icons**
- Grid of all **photos & videos** from `MediaStore` with native async thumbnails
- Fullscreen **immersive viewer** with tap-to-reveal chrome and instant share
- Native **delete** with confirmation and live grid refresh
- Built, tested, linted, and signed 100% on GitHub Actions
- **Albums, search & sort** — bucket-filter chips, instant name search, newest/oldest/A→Z toggle

---

## 🎨 Color Palette

| Role | Hex |
| :--- | :--- |
| Main Background | `#080808` |
| Secondary Background | `#151515` |
| Cards & Panels | `#1B1B1B` |
| Inner Surface | `#202020` |
| Primary White | `#F4F4F0` |
| Secondary White | `#EDEDE8` |
| Soft White | `#E3E3DC` |

## 🏗 Architecture
Single-Activity Jetpack Compose UI over a MediaStore query layer (`MainActivity` grid + fullscreen viewer + VideoView playback). Pure grouping/formatting logic lives in `GalleryLogic` and is unit-tested on the JVM.

> **Manifest note:** `allowBackup="false"` — app data is excluded from Android cloud/device backups.

## 🔐 Permissions
- `android.permission.READ_MEDIA_IMAGES`
- `android.permission.READ_MEDIA_VIDEO`
- `android.permission.READ_EXTERNAL_STORAGE`

All permissions are requested at runtime with an explanation; nothing is uploaded — every operation is local to the device.

## ✅ Testing
- `./gradlew testDebugUnitTest` — bucket grouping, label formatting, decode sizing — pure JVM, no device needed.
- CI on every push: debug + release assemble, `bundleRelease`, non-blocking osv-scanner dependency report, and SHA-256 checksums published with the GitHub release.

## Liquid Glass UI

Immersive photo browsing: glass chrome and overlays, **never blur over your photos**.

- Shared design system in `ui/theme/` (`PicxyColors`, `PicxyTypography`, `PicxyShapes`, `PicxyDimensions`, `PicxyMotion`) and `ui/glass/PicxyGlass.kt` (`GlassSurface`, `GlassButton` variants, `GlassIconButton`, `GlassToggle`, `GlassChip`, `GlassProgress`, `GlassToolbar`, `GlassTabBar`, `GlassDialog`, `glassSheet`, `GlassScrim`).
- Real backdrop rendering via [Kyant0/AndroidLiquidGlass `backdrop` 1.0.0](https://github.com/Kyant0/AndroidLiquidGlass): one `rememberLayerBackdrop` host per activity, `drawBackdrop { vibrancy + blur + lens }` in every glass component — no fake translucency, no generic blur rectangles.
- Every control keeps a **functional opaque fallback** when no backdrop is present; 48dp touch targets, TalkBack roles, reduced-motion springs.
- Monochrome 9-hex palette, Inter typeface, Tabler Outline icons only (see `STANDARDS.md` in the suite).

## License

Licensed under the [GNU General Public License v3.0](LICENSE) — see [LICENSE](LICENSE) for the full text.

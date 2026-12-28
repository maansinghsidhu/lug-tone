# LugTone — Design Identity Specification

- **App Name:** LugTone (`com.northfield.lugtone`)
- **Design Archetype:** **Anodized Chrome & Maple Shell Hardware** *(Tactile Instrument)*
- **UX Navigation Paradigm:** **Radial Circular Drumhead Lug-Map Workbench**

---

## 1. Visual Language & Material Craft

LugTone feels like a precision brass-and-steel acoustic drum technician's bench instrument—never a generic SaaS dashboard. Every screen pairs warm maple-parchment or anodized dark-slate studio surfaces with high-contrast copper-amber tension indicators and emerald lock-in telemetry.

### Color Tokens (`>= 4.5:1` WCAG AA Verified)

| Role | Light Mode (`#F5F3EE` Base) | Dark Mode (`#131417` Base) | Notes |
| --- | --- | --- | --- |
| `background` | `#F5F3EE` | `#131417` | Warm Maple Studio / Anodized Slate |
| `onBackground` | `#16171B` | `#EFECE6` | `> 14:1` contrast |
| `surface` | `#FFFFFF` | `#1B1D22` | Elevated hardware plate |
| `surfaceVariant` | `#E6E1D6` | `#252830` | Brushed aluminum control deck |
| `onSurface` | `#16171B` | `#EFECE6` | Primary text |
| `onSurfaceVariant` | `#4A4D56` | `#B8BCC6` | `> 7.0:1` secondary labels |
| `primary` | `#B94213` | `#F07442` | Copper Torque Accent (`5.3:1` on `#FFF` light; `6.5:1` on `#131417` dark) |
| `onPrimary` | `#FFFFFF` | `#131417` | Verified button contrast |
| `primaryContainer` | `#FADCD0` | `#5E220B` | Active lug badge fill |
| `onPrimaryContainer` | `#401202` | `#FFD9CA` | `> 8.0:1` contrast |
| `secondary` | `#2E6A49` | `#5DB984` | Emerald Lock-In (`6.2:1` on `#FFF`; `8.1:1` on `#0D1C13`) |
| `onSecondary` | `#FFFFFF` | `#0D1C13` | Verified lock badge contrast |
| `secondaryContainer` | `#D2ECD9` | `#1C442E` | Balanced shell banner |
| `onSecondaryContainer` | `#0B2918` | `#C7F2D7` | `> 8.0:1` contrast |
| `tertiary` | `#3F5B78` | `#8BB4DB` | Steel Resonant Mode Accent |
| `onTertiary` | `#FFFFFF` | `#0E1B29` | Verified contrast |
| `error` | `#B3261E` | `#F28B82` | Out-of-band / Over-tension alert |
| `onError` | `#FFFFFF` | `#2B0907` | Verified contrast |
| `brandCopperRing` | `#D4511E` | `#D4511E` | Signature non-text radial ring & needle stroke |
| `brandEmeraldLock` | `#3B7A57` | `#3B7A57` | Signature tolerance band arc stroke |

Material You dynamic color is available as an **opt-in toggle** in Settings (`default = false`) so the first-impression hardware identity remains unmistakable.

---

## 2. Typography Pairing (`res/font/`)

- **Display & Shell Headings:** `Syne` (`syne_variable.ttf` mapped at `FontWeight.SemiBold` / `FontWeight.Bold`) — architectural, wide-stanced hardware lettering for drum shell names and screen headers.
- **Body & Controls:** Clean sans-serif fallback paired with crisp hierarchy (`<= 65ch` line length).
- **Numeric Telemetry (`tnum`):** `JetBrains Mono` (`jetbrains_mono_regular.ttf` & `jetbrains_mono_semibold.ttf`) with `fontFeatureSettings = "tnum"` on every Hz readout, lug delta, Bessel ratio, MIDI note/cents offset, and pricing figure.
- **150% Font Scale Resilience:** All header badges, lug chips, and numeric action cards use `heightIn(min = 48.dp)` and `Modifier.verticalScroll` / `LazyColumn` wrapping so `1.5x` system font scaling never clips or overlaps.

---

## 3. Signature Custom Compose `Canvas` Engine

**`RadialDrumheadCanvas`**:
- Renders an anodized chrome hoop, concentric tension rings, and an **interactive 4-to-12-lug radial drumhead polygon radar**.
- Plots measured Hz per tension rod as a live radial spider polygon overlaid against the dashed circular **Target Hz Ring** and `±0.5 Hz` emerald lock zone.
- Draws **animated star-pattern torque arrows** pointing from the current lug across the drumhead to the next lug in the cross-torque tightening sequence.
- Displays center `(0,1)` fundamental Hz vs active `(1,1)` lug-edge mode telemetry at the center hub, with clickable `>= 48.dp` lug hit targets around the rim.

---

## 4. Native Android Superpowers

1. **Precision Haptic Lock Pulse:** Triggers a distinct crisp haptic pulse (`VibrationEffect.EFFECT_HEAVY_CLICK` / `LongPress`) the moment a measured lug enters `±0.5 Hz` of the target pitch (debounced per lock transition).
2. **Quick-Launch App Shortcuts (`shortcuts.xml`):** Long-press launcher shortcuts for **Tune Snare**, **Tune Tom**, and **Tune Kick** deep-linking directly into the active shell workbench.
3. **Jetpack Glance Home Screen Widget (`LugToneGlanceWidget`):** Displays the active drum kit's Snare/Tom/Kick target Hz and balance state with one-tap launch.

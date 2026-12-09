# SportSpot brand

![Brand board](brand-board.png)

## Idea

A night match under floodlights: dark pitch green, a bright ball-coloured accent and chalk lines.
The app should feel like a sports brand, not a settings screen.

## Mark and wordmark

- **Mark**: a location pin whose head is a ball; the ball's seam is drawn as the **S** of SportSpot
  (find a *spot* to play *sport*). Original artwork made for this project.
- Single colour with the seam cut out, so the same vector serves as the adaptive icon foreground,
  the themed (monochrome) icon, the splash icon and the in-app mark.
- **Wordmark**: "Sport" + "Spot" in Commissioner ExtraBold. On dark surfaces "Spot" is Volt; on light
  surfaces it is Pitch (Volt on white fails contrast). The name is never translated.
- Files: [`logo/mark.svg`](logo/mark.svg), [`logo/mark-mono.svg`](logo/mark-mono.svg),
  [`logo/app-icon.svg`](logo/app-icon.svg). In the app: `res/drawable/ic_brand_mark.xml`,
  `res/drawable/ic_launcher_foreground.xml`, Compose `BrandMark`, `BrandMarkTile`, `BrandLockup`
  (`core/designsystem/components/brand`).
- Keep clear space of at least half the mark's width around it. Don't recolour it outside the
  palette, add effects or rotate it.

## Colour

| Token | Hex | Use |
|---|---|---|
| Night | `#0A2F24` | Brand surfaces: app icon, splash, hero panels (with NightDeep `#051C15` at the bottom of gradients) |
| Pitch | `#0E7C66` | Primary actions and links on light surfaces |
| Volt | `#C6F432` | Accent: the mark, CTAs on Night, selected nav item, highlights. Never text on white |
| Turf | `#7FD8BF` | Primary colour in dark theme |
| Chalk | `#F5F7F2` | App background (light theme) |
| Ink | `#0F1A17` | Text |

Sport colours stay as they are (football `#2E9E4F`, basketball `#E8792B`, tennis `#B5C800`,
padel `#2F80ED`, volleyball `#F2B01E`) so each sport is recognisable everywhere.
Tokens live in `core/designsystem/theme/Color.kt`; launcher and splash colours in `res/values/colors.xml`.

## Type

| Role | Font | Where |
|---|---|---|
| Display, headline, titleLarge | Commissioner (flared cut), SemiBold / Bold / ExtraBold | Page titles, hero text, wordmark |
| Everything else | Inter Regular / Medium / SemiBold / Bold | Body, labels, buttons, numbers (tabular figures) |

Both cover Latin and Greek. Bundled in `res/font` (static instances, subset to Latin + Greek to keep
the APK small) so they work offline and without Google Play services.

## Motif and imagery

- **Chalk lines**: faint pitch markings (touchline, halfway line, centre circle, penalty box) on the
  Night gradient with a Volt "floodlight" glow from the top corner. `BrandSurface` and
  `Modifier.courtLines()`. Used for the sign-in pages, profile cards and photo placeholders.
- **Empty states**: the icon on a filled disc inside a dashed "centre circle" with the Volt ball on
  the line (`EmptyState`).
- **Photos**: venue photos come from venue owners. Where a venue has none, the placeholder is the
  Night pitch (or the sport's colour) with chalk lines, never a stock photo of somewhere else.
- **Icons**: Material Symbols, plus an original padel racket icon (`PadelIcon`) because Material has
  none and padel shouldn't look like tennis.

## Sources and licences

| Asset | Source | Licence |
|---|---|---|
| Logo mark, app icon, padel icon, chalk-line motif, empty-state illustration | Original work for SportSpot | Owned by the project |
| Commissioner | Google Fonts, [github.com/google/fonts/ofl/commissioner](https://github.com/google/fonts/tree/main/ofl/commissioner) (Kostas Bartsokas) | SIL Open Font License 1.1 |
| Inter | Google Fonts, [github.com/google/fonts/ofl/inter](https://github.com/google/fonts/tree/main/ofl/inter) (Rasmus Andersson) | SIL Open Font License 1.1 |
| Material icons | `androidx.compose.material:material-icons-extended` | Apache License 2.0 |
| Google and Facebook logos (sign-in buttons) | Provider brand kits | Used as the providers' guidelines allow |

The OFL texts ship inside the APK in `app/src/main/assets/licenses/`, as the licence requires. The
fonts were instanced (fixed weights) and subset; neither font declares a Reserved Font Name.

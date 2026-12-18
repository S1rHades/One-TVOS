# Polish brief: Pill Launcher after the skills audit

Input for the EGM design document (`egm-draft`). It gathers what each design and review
skill found on the current screens, so the design document can decide what to change.
Nothing here is decided yet.

## Scope

- **Keep**: the current design. Photos behind frosted glass, the app icons and their
  colours, the layout of the home screen, the widgets, the bar at the top right.
- **Change**: only what the audits below found, plus the navigation work already in 4.7.
- **Two surfaces**: the TV app (Jetpack Compose, `app/src/main/java/app/pill/launcher/ui`)
  and the phone page the TV serves (`app/src/main/assets/share/index.html`, one static
  HTML file with no build step).

## Direction (unslop, polish mode)

- **Product**: the home screen of an Android TV, used from the sofa with a remote: your
  apps, the time, the weather, Algeria's next match, prayer times, files from your phone.
- **Character**: calm, unhurried, a little warm.
- **World**: a living-room window at dusk: a landscape photograph seen through frosted glass.
- **Moments**: the photograph (the one bright element) and the focused app.
- **Signature**: the thick white ring that follows the remote, the same on every screen.

## What the audits found

### unslop (TV app): light slop, polish mode

1. Labels in tracked capitals: widget headers ("NEXT · AFCON QUALIFIER",
   `WidgetCards.kt:334`), notification group headers (`NotificationBar.kt:296`), settings
   section labels (`SettingsParts.kt:74`), page labels (`Overlay.kt:138`), prayer names
   and the mosque name on the prayer card (`PrayerWidget.kt:93`, `:202`). Arabic is already
   exempt: `tracking()` returns 0 in right-to-left languages (`WidgetCards.kt:346`).
2. Coloured shadows and glows: All apps cards cast a shadow in the app's colour
   (`AllApps.kt` `ambientShadowColor`/`spotShadowColor`), the selected chip glows white
   (`AllApps.kt:127`); six coloured or white shadows in all.
3. Symbol characters used as icons: "▶" on the websites' Play buttons (`TvSite.kt`), "⌫"
   on the search grid's Delete key, "⌕" in the websites' top line.
4. Spacing off the 4 dp grid: about 300 values (10 dp ×51, 14 dp ×49, 6 dp ×40, 18 dp ×40,
   22 dp ×26, 5 dp ×20, 7 dp ×11, 9 dp ×8 …).
5. Bouncy springs: the focus spring has damping 0.6 (`AppTile.kt:70`), the speed-test
   result pops in with 0.55 (`InternetPage.kt:189`).
6. Heavy weights: 20 places use 700 or more, mostly scores and initials.
7. The greeting headline ("Good evening"): unslop's copy pass prefers the context as the
   title. It is a feature of the launcher, so this is a suggestion, not a change.

What works and stays: the motion that explains something (the live-match pulse, the
headline timer, the move nudges, the idle drift that has its own setting), Arabic
letter spacing, a single accent, no exclamation marks, no emoji in the TV app's copy.

### Hallmark (phone page, `audit`, render tier run)

Floor failures (`.hallmark/before.txt` of the run):

- 10a: the progress bar animates `width` (`index.html:30`).
- 26a: no `:focus-visible` style anywhere.
- 34: no `overflow-x: clip` on `html` and `body`.
- 40: a field's edge is under 3:1 contrast against the page (1440 px render).
- 67: `.label` is uppercase and tracked at 12 px (`index.html:22`).

Reflexes: seven spacing values off the 4 px scale (`index.html:16`, `:17` …), no `:active`
or `:disabled` styles, controls 57 px tall (app controls are 32 to 40 px with a 44 px target).
Finish: one straight quote in prose (`:46`), no `text-wrap: balance` on the heading, no
meta description. Judged: 63, the subtitle "Pill Launcher · Files" joins meta with a middle
dot.

### ponytail-review (the 4.7 change)

- Should fix: after a held Up jumps to the bar, a flag that eats the held key's repeats is
  only cleared by a release seen on the home screen. Hold Up to the bar, open Search from
  it and launch an app: back home, the first Up or Down press does nothing. Fix: remember
  the held press by its down time instead of a flag (done on the 4.7 branch).
- Nice to have: the bar's name label wrote Compose state during composition; it now keeps
  the last name in a plain holder (done).
- Copy: the All apps hint used "▼" as a word; it now says "Hold Down to jump there" (done).

### Astryx (phone page)

- `astryx build` matched no page template closely; the nearest are
  `documentation-technical` and `file-explorer`, both React pages.
- Astryx ships a prebuilt stylesheet with its tokens (spacing, colour, radius, focus ring,
  control heights, motion). The phone page could take the tokens as CSS variables and keep
  its plain HTML, or be rebuilt as a React page bundled into one file.

### Hairline (phone page)

- One illustration could replace nothing and add one moment: the empty list of the TV's
  files, or the send step. Three concepts are offered to the user; none is built yet.

## Open questions for the design document

1. Which of the TV-app findings 1 to 7 to fix, and in which release.
2. The phone page: tokens from Astryx in plain HTML, or a React rebuild with Astryx
   components (adds a build step to the APK's assets).
3. Whether the phone page gets a Hairline figure, and which concept.
4. How the 4 dp spacing pass is checked without changing the look by accident (the
   screenshot tests re-render every screen).

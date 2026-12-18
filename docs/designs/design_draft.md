# Pill Launcher polish: the TV screens first, then the phone page

*   **Author:** S1rHades
*   **Status:** Draft
*   **Date:** 2026-12-18
*   **Predecessor:** [polish-brief.md](polish-brief.md)
*   **Pictures:** before and after screenshots for each change are on the review page (https://claude.ai/artifact/WCfd35TGEdU65tJMKou7kC)

--------------------------------------------------------------------------------

## Overview

Pill Launcher is the home screen of an Android TV, used from the sofa with a
D-pad remote, about three metres from a 1080p panel. The author asked for this
work to centre on the TV screens: the home screen, All apps, the hold-OK menus
and Settings. Part A covers them; Part B, the web page phones open to send files,
follows as drafted earlier.

Two rounds already shipped and are context, not scope:

*   **4.7, navigation:** hold Up or Down to jump, return to the favourite you left,
    a letter grid for search, names in the top bar.
*   **4.8, unslop polish (pull request #78):** sentence-case labels, neutral
    shadows, drawn icons, spacing on a 4 dp grid, calmer focus springs.

```text
 What a remote press reaches on the home screen today

   [ bar: Home  Search  Wi-Fi  Settings ]  <- hold Up
   [ widgets: clock | weather | football ]
   [ notification bar                    ]
   [ favourites: C  L  M  P  P           ]  <- starting focus
     All apps, 18   Hold Down to jump there
   [ All apps: chips + coloured cards    ]  <- hold Down

 Hold OK on an app      -> menu: Add to Favorites, Rename..., App info, Uninstall
 Hold OK on a widget    -> menu: Widget settings, Move left, Move right, Remove
 Hold OK on a favourite -> move mode: Left / Right in place, OK to drop
```

## Part A: the TV screens

### The Problem

What is still wrong after 4.8, from the 4.8 screenshots and the audits:

*   **Two ways to move one kind of thing.** A favourite moves in place: hold OK,
    then Left and Right, then OK. A widget moves through its menu, one step per
    "Move left" or "Move right", reopening the menu each time. Someone who learnt
    one will try it on the other and it will not work.
*   **Menus are plain text lists.** The app menu and the widget menu are lists of
    words with no icons, the focused line a white bar. "Rename..." uses three
    full stops. Destructive lines (Uninstall, Remove widget) are only told apart
    by red text. At three metres the eye reads shapes before words, so every
    line costs a read.
*   **Settings hides where you are.** It is one overlay list; opening a section
    replaces the list, so the path back is not visible. Row descriptions are cut
    off ("Updates, backup, free up memory, network, displ...").
*   **Small text.** 15 places still set text at 12 sp or less (11 sp once): card
    sub-labels, prayer times, menu sub-lines, the All apps card categories. On
    a 1080p TV at sofa distance these are the first words that blur.
*   **Two looks for one app.** On the home screen an app is its icon. In All apps
    it is a card tinted with its colour, a letter tile and a name. Both are fine
    alone; side by side they make the same app look like two things.

What could argue against doing this round at all:

*   4.7 and 4.8 already changed much; a third round soon after risks change for
    its own sake. Each fix below names the press or the read it saves, and is
    dropped if it saves none.
*   The 4 dp spacing and sentence-case labels in 4.8 have not yet been seen on
    the real TV. If they read worse there, that comes before anything here.

### Goals

*   **T1. One way to move.** Widgets move like favourites: hold OK, Left and
    Right in place, OK to drop. "Move left" and "Move right" leave the widget
    menu. Checked by a screenshot test that moves a widget with three presses.
*   **T2. Menus you read by shape.** Every hold-OK menu line gets a drawn line
    icon in the stroke of the bar's icons; destructive lines sit last behind a
    divider; a real ellipsis replaces "...". Checked by the menu screenshots and
    a test that every menu line has an icon.
*   **T3. Settings shows where you are.** Sections on the left stay visible while
    a section's rows show on the right, each row with its current value on the
    right edge. Back goes to the section list. Checked by the Settings
    screenshots and a navigation test (Right into rows, Back out).
*   **T4. Readable from the sofa.** No text under 13 sp anywhere on the TV.
    Checked by a unit test that scans the UI sources for smaller sizes.
*   **T5. Nothing slower.** Every task in the 4.7 press counts (open an app,
    search "maps", reach Settings) takes the same or fewer presses.

### Non-Goals

*   Changing the photos, the frosted glass, the layout of the home screen or the
    widgets themselves.
*   The website TV view (the shortcut sites): set aside by the author until later.
*   New features or new settings.

### Open Questions

*   **All apps: cards or icons?** Keep the coloured cards, or show the same
    icon as the home screen with the name under it.
*   **13 sp or larger?** Whether T4's floor should be 14 sp, which pushes some
    card lines out on narrow cards.
*   **The greeting.** unslop prefers the context ("Friday evening") to a greeting
    ("Good afternoon"); it is a feature, so it stays unless the author says.

### Technical Plan

All TV changes are in `app/src/main/java/app/pill/launcher/ui`. No new files are
needed except one test; no new dependencies.

#### T1. Widgets move like favourites

Today a favourite's move mode lives in `LauncherScreen.kt`: `var moving: String?`
holds the package being moved, `FavoritesRow.kt` gives that tile an
`onPreviewKeyEvent` that turns Left and Right into `onMove` and OK or Back into
`onMoveDone`, and draws `MoveArrows` over it. Widgets have none of this: the
widget menu (`LauncherScreen.kt`, the `MenuCard` built from `widgetMenu`) adds
"Move left" and "Move right" lines that each rewrite `settings.widgets` once.

```text
 Today                                   Proposed
 hold OK on a favourite                  hold OK on a favourite or a widget
   -> moving = pkg                         -> app menu / widget menu
   -> Left/Right: swap in pins                 "Move" line (widgets, as apps have)
   -> OK/Back: moving = null               -> moving = that item
 hold OK on a widget                       -> Left/Right: swap in its list
   -> menu: Move left | Move right         -> OK/Back: moving = null, save
        (one step, menu closes)
```

*   The widget menu loses "Move left" and "Move right" and gains one "Move" line.
*   `WidgetRow` (in `WidgetCards.kt`) takes a `moving` widget and the same key
    handling as a moving favourite, and draws `MoveArrows` over the card.
*   Each Left or Right swaps the widget with its neighbour in
    `settings.widgets` (reusing the `rowStep` the menu lines use today, so right
    to left languages still move the way the screen reads). `LazyRow`'s
    `animateItem` already animates the swap.
*   While a widget moves, the hold-to-jump keys stay off, as they do for a
    moving favourite (`LauncherScreen.kt` checks `moving != null`).

**Decided by the author: one shared tracker.** `var moving: String?` in
`LauncherScreen.kt` becomes `var moving: Moving?`, where `Moving` is either
`App(pkg)` or `Widget(kind)`. One key handler (taken out of `FavoritesRow.kt`
into a small `Modifier.moveKeys(onStep, onDone)`) serves both rows, so only one
thing can move at a time and both move the same way. The cost the author
accepted: the working favourites code changes, so the existing favourites move
tests (`Screenshots.kt`, the move and pin tests) must pass unchanged before the
widget side is added.

#### T2. Menus with icons

Every hold-OK menu is a `MenuCard` built from a list of `MenuChoice(title, hint,
warning, act)` (`AppMenu.kt`). Six places build one: the app menu, the widget
menu, the file menu, the web page menu, and two questions (delete an APK, accept
a file from a phone).

*   `MenuChoice` gains an `icon` (a small drawn line icon, the same stroke as
    `SearchIcon` and `GearIcon` in `SettingsPill.kt`).
*   `MenuItem` draws the icon in an 18 dp box before the title, coloured like
    the title.
*   `MenuCard` puts every `warning` choice last, after a hairline divider.
*   "Rename..." becomes "Rename…" (and its French and Arabic entries).
*   About eight new icons, drawn on a `Canvas` like the existing ones: star,
    pencil, info, trash, move, gear, check, open. The two questions keep their
    words-only answers (Delete, Keep), since a yes/no needs no shape.

#### T3. Settings in two panes

`SettingsPanel.kt` keeps `var page` (null for the list of categories,
otherwise that category's page) and draws either the list or the page in one
column, sliding between them.

```text
 Today (one column, page replaces list)     Proposed (two panes)
 +----------------------------+            +-------------+-----------------------+
 | Settings                   |            | Settings    | Home screen           |
 | > Home screen              |   OK  ->   | > Home scr. |  Photos      Every 20 s|
 |   Widgets                  |            |   Widgets   |  Scroll      On        |
 |   ...                      |            |   ...       |  Idle screen 2 min     |
 +----------------------------+            +-------------+-----------------------+
                                              Up/Down: preview the section on the right
                                              Right or OK: into its rows; Back: out
```

*   The panel widens from about 40% to about 70% of the screen and draws the
    category list on the left at all times, the focused category's page on the
    right.
*   Moving Up and Down in the list shows that category's page at once (a
    preview, not focused). Right or OK moves focus into it; Back returns to the
    list, a second Back closes Settings, as today.
*   Each row shows its current value at the right edge. Most rows already have
    a summary line; it moves from under the title to the right.
*   **The risk:** the Widgets pages use the home screen as a live preview and so
    do not dim it (`customizing` in `SettingsPanel.kt`). A 70% panel would hide
    the preview. The Widgets pages keep today's narrow single column; only the
    other categories use two panes.

#### T4. A floor for text size

*   Raise the 15 sizes at 12 sp or less to 13 sp (or the author's floor).
*   A unit test in `DataTest` reads the `ui` sources and fails on any
    `fontSize = N.sp` or `lineStyle(N.sp` below the floor. It is a source scan,
    not a render check: a size computed at run time escapes it, which is
    accepted because the code has none today.

#### T5. Press counts

The 4.7 press counts (open an app, search "maps", reach Settings) are re-run by
hand against the screenshot tests' key presses and written into the pull request.
T3 adds one press to reach a setting inside a category only if Right is needed
after OK; the plan above makes OK go straight in, so the count stays the same.

--------------------------------------------------------------------------------

## Part B: the phone page

### Overview

Pill Launcher runs a small web server on the TV (`FileShare.kt`). A phone on the
same Wi-Fi opens it, pairs once with a 6-digit code shown on the TV, then sends
files and links and downloads what the TV holds. The page the phone sees is one
hand-written file, `app/src/main/assets/share/index.html` (9.3 KB: markup, styles
and script together, no build step). The server reads it from the APK and serves
it as it is.

```text
 Today                                    After the rebuild
 -----                                    -----------------
 Phone browser                            Phone browser
     |  GET /                                 |  GET /
     v                                        v
 FileShare.kt (TV) ── reads ──┐           FileShare.kt (TV) ── reads ──┐
     |  /api/pair /files       |              |  same /api/* calls       |
     |  /upload /link          |              |                          |
     v                         v              v                          v
 index.html, 9.3 KB, written by hand      index.html, built by Node in CI
                                          from React + Astryx + Handoff figure
                                          (one file, styles and script inside)

 Build:  Gradle ──> APK                   Build:  Node bundle ──> assets/ ──> Gradle ──> APK
```

```text
 Page size (raw, before gzip)
 today's page          |█ 9.3 KB
 Astryx stylesheet     |██████████████████████████████████████ 341 KB (whole sheet, unminified)
 React + React DOM     |███████████████ about 140 KB (minified)
```

This document decides how to rebuild that page with the Astryx design system,
add the Hairline "Handoff" figure, and clear the five floor failures Hallmark's
audit found. The author has already chosen a full rebuild in React with Astryx
components, bundled into one file at build time. The document works out what
that costs and how to do it without breaking pairing or uploads.

Part B comes second: the author put the TV screens first. Its goals are numbered
P1 to P6 so they do not mix with Part A's.

### The Problem

What is wrong today, from the audits in the brief:

*   **The page fails basic craft checks.** Hallmark's render-tier audit found
    five floor failures: the upload progress bar animates `width`, nothing has a
    visible keyboard focus style, `html` and `body` have no `overflow-x: clip`, a
    text field's edge is under 3:1 contrast, and the section labels are tracked
    capitals at 12 px. It also found seven spacing values off the 4 px scale,
    controls 57 px tall, and no pressed or disabled states.
*   **It does not look like part of the launcher.** It has its own colours,
    radii and type, chosen ad hoc when the page was written. Nothing ties it to
    the TV screens it sends files to.
*   **Nothing on the page shows what it does.** A first-time visitor sees a code
    field or a file picker. The Handoff figure (a phone on the TV stand sending a
    photo card to the TV) is meant to say "this sends things to your TV" before
    any text is read.

What the rebuild puts at risk, stated before any benefit:

*   **Size.** The page goes from 9.3 KB to something much larger. Astryx's
    prebuilt stylesheet alone is 341 KB unminified (version 0.7.28); React and
    the components add more. The page is served over the home network, so
    download time is small, but the APK grows and an old phone parses more.
*   **A build step the project does not have.** Today CI builds the APK with
    Gradle only. A React bundle needs Node in CI and a step that writes the
    bundled file into `assets/` before Gradle packages it. If that step breaks
    or is skipped, the APK ships a stale or missing page.
*   **Pairing and upload are the parts that must not change.** The page talks to
    `/api/pair`, `/api/files`, `/api/file`, `/api/upload` and `/api/link`, with a
    token in a header. A rewrite can change behaviour by accident (an upload that
    no longer reports progress, a pairing poll that never stops).
*   **The problem could be fixed without a rebuild.** All five floor failures
    can be fixed by hand in the current file, in under an hour. The rebuild is
    justified only by the second and third points above (the launcher's look and
    the figure), which are about appearance, not function. That trade is the
    author's to make, and it was made; this document records the cost so it is
    made with eyes open.

### Goals

*   **P1. Same behaviour.** Every flow that works today still works: pair with a
    code, see the TV's files, download one, upload one or more with progress,
    send a link, and the error messages when the TV stops sharing. Checked by a
    test that drives the built page against a fake server.
*   **P2. Hallmark floor clean.** `sloplint --render` on the built page reports 0
    FAIL. Each REFLEX is fixed or waived with a written reason.
*   **P3. One file at runtime.** The server keeps serving a single
    `share/index.html` with its script and styles inside. No change to
    `FileShare.kt` beyond what the size needs, and no network requests to
    anywhere but the TV.
*   **P4. A reproducible build.** One command builds the page. CI runs it before
    Gradle, and fails the build if the committed page differs from a fresh build.
*   **P5. Size budget.** The built page stays under a limit the author sets in
    this document (see Open Questions), measured gzipped and raw.
*   **P6. The Handoff figure on the first screen**, with a still drawing when
    reduced motion is on, and no effect on how fast the code field or file picker
    can be used.

### Non-Goals

*   Changing the server's API, the pairing scheme or the token.
*   New features on the phone page (folders, previews, delete from the phone).
*   The TV app's screens: Part A covers them.
*   A second page, routing, or a service worker. The page stays one screen with
    two states (ask for the code, then share).
*   Theming the phone page from the TV's current photo or accent.

### Open Questions

*   **Size budget (P5).** What is the largest built page acceptable in the APK and
    on an old phone: 150 KB, 300 KB, or no limit?
*   **How much of Astryx to load.** Can the bundle tree-shake the 341 KB
    stylesheet down to the components used, or does Astryx require the whole
    sheet?
*   **Arabic and French.** The TV app is translated; the phone page is English
    only today. Does the rebuild keep that, or take the TV's language?

### Technical Plan

```text
 phone/ (new, not shipped)            CI (build.yml)                    APK
 +----------------------+   npm ci    +------------------------+       +-----------------+
 | src/App.tsx          |  -------->  | npm run build           |  -->  | assets/share/   |
 | src/handoff.js       |             | -> one index.html       |       |   index.html    |
 | package.json (pinned)|             | git diff --exit-code    |       | served by       |
 +----------------------+             | size check              |       | FileShare.kt    |
                                      +------------------------+       +-----------------+
```

*   A new `phone/` folder holds the page's source: React, `@astryxdesign/core`
    and the CLI pinned to one exact version, the Handoff figure from
    `docs/designs/hairline/handoff.js` with the Hairline kernel, and a small
    `api.ts` that keeps today's calls word for word (`/api/pair`, `/api/files`,
    `/api/file`, `/api/upload`, `/api/link`, the token header).
*   `npm run build` bundles everything into one `index.html` with the script and
    styles inlined, and writes it to `app/src/main/assets/share/index.html`.
*   `FileShare.kt` does not change: it already reads that file and serves it.
*   CI gains a job step before Gradle: set up Node, `npm ci`, `npm run build`,
    then fail if the result is over the size budget.
*   A Playwright test (`phone/test/flows.spec.ts`) serves the built file from a
    fake server that answers the five calls, and walks pairing, listing,
    downloading, uploading with progress and sending a link (goal P1).
*   Hallmark's `sloplint --render` runs on the built file in the same job (P2).

**Decided by the author: the built page is committed.** Every change under
`phone/` also commits the rebuilt `app/src/main/assets/share/index.html`. CI
rebuilds it and runs `git diff --exit-code` on that file, so a forgotten rebuild
fails the pull request instead of shipping a stale page. Gradle and the local
tests keep working without Node. The cost the author accepted: a file of a few
hundred kilobytes changes in every pull request that touches the page.


--------------------------------------------------------------------------------

## Alternatives Considered

The predecessor brief has no list of rejected options, so this section records
the ones the author turned down in the conversation that led here, with the
reason each lost.

### Direction for the TV look

*   **A new look from a purple Smart-TV dashboard reference** (big coloured app
    cards, a central search field, a bold dated header). Rejected by author: set
    aside in favour of a second reference; the favourites-as-cards part also
    undid the icons-only favourites chosen in 3.3.1.
*   **A "Command" look from a HUD reference** (tabs instead of the icon bar, a
    big capital title, one NOW panel of thin numbers, framed squares with corner
    brackets). Rejected by author: "I did not like the last plan." It replaced
    the photo-and-glass character the launcher is built around.
*   **Chosen: keep the current design and fix what the audits found** (4.7
    navigation, 4.8 unslop polish, this document's T1 to T5).

### T1: where the moving state lives

*   **A separate widget tracker beside the favourites one.** Rejected by author:
    two near-copies of the key handling would have to change together.
*   **Moving state kept inside the widget row.** Rejected by author: the state
    could be lost when the row redraws or scrolls.
*   **Chosen: one shared tracker** (Technical Plan, T1).

### T3: Settings

*   **Keep one column, add a breadcrumb line** ("Settings › Home screen") at the
    top of each page. Smaller change, but the list of sections stays hidden, so
    moving to another section still costs Back then Down. Not put to the author
    as a choice: it fixes only the "where am I" half of the problem, not the
    "where else can I go" half.
*   **Two panes everywhere, Widgets pages included.** Rejected in the plan: the
    wide panel would cover the home screen those pages use as a live preview.

### Phone page

*   **Astryx tokens only in the existing hand-written page.** Fixes Hallmark's
    floor and takes Astryx's spacing, colour and focus values with no build
    step and no size growth. Rejected by author: chose the full React rebuild
    with Astryx components.
*   **Fix Hallmark's floor failures by hand, no Astryx.** Under an hour of
    work. Rejected by author for the same reason: it brings neither the
    design system nor the figure's setting.
*   **Built page made only in CI.** Rejected by author: local builds and tests
    without Node would ship no phone page.
*   **Hairline figures "Tray" (an empty drawer for the empty file list) and
    "Keypad" (keycaps for the pairing code).** Rejected by author in favour of
    "Handoff", which shows what the page is for at the moment you use it.

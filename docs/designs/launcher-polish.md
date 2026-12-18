# Pill Launcher polish: the TV screens first, then the phone page

*   **Author:** S1rHades
*   **Status:** Approved
*   **Date:** 2026-12-18
*   **Predecessor:** [polish-brief.md](polish-brief.md)
*   **Pictures:** before and after screenshots for each change are on the review page (https://claude.ai/artifact/WCfd35TGEdU65tJMKou7kC)

*   **Against the brief:** the brief limited changes to what the audits found; the
    author kept T1 to T3 from the navigation plan as well. The brief's open
    question 2 (phone page build) was answered with the Astryx rebuild, which
    adds the build step the brief's scope line ruled out.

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
*   **T4. Readable from the sofa.** No text under 13 sp anywhere on the TV (floor
    chosen by the author).
    Checked by a unit test that scans the UI sources for smaller sizes.
*   **T5. Nothing slower.** Every task in the 4.7 press counts (open an app,
    search "maps", reach Settings) takes the same or fewer presses.

### Non-Goals

*   Changing the photos, the frosted glass, the layout of the home screen or the
    widgets themselves.
*   The website TV view (the shortcut sites): set aside by the author until later.
*   New features or new settings.

### Decided Questions

*   **All apps keeps its coloured cards** (author). The two looks for one app stay
    in this round; Problem's last point is accepted, not fixed.
*   **The text floor is 13 sp** (author).
*   **The greeting stays** as it is.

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

*   Raise the 15 sizes at 12 sp or less to 13 sp.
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
P1 to P7 so they do not mix with Part A's.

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
    `share/index.html` with its script and styles inside, and the page makes no
    network requests to anywhere but the TV. `FileShare.kt` changes in one
    place only: it writes the TV's language into the page as it serves it.
*   **P4. A reproducible build.** One command builds the page. CI runs it before
    Gradle, and fails the build if the committed page differs from a fresh build.
*   **P5. Size budget.** The built page stays under 300 KB raw (author's
    limit); CI fails the build above it.
*   **P6. The Handoff figure on the first screen**, with a still drawing when
    reduced motion is on, and no effect on how fast the code field or file picker
    can be used.
*   **P7. The TV's language.** The page shows English, French or Arabic to
    match the TV, right to left for Arabic (author's choice).

### Non-Goals

*   Changing the server's API, the pairing scheme or the token.
*   New features on the phone page (folders, previews, delete from the phone).
*   The TV app's screens: Part A covers them.
*   A second page, routing, or a service worker. The page stays one screen with
    two states (ask for the code, then share).
*   Theming the phone page from the TV's current photo or accent.

### Decided Questions

*   **Size budget:** 300 KB raw (author).
*   **Built page committed to the repository** (author; see Technical Plan).
*   **Language:** follows the TV's (author).
*   **Trimming Astryx (checked while drafting):** Astryx's documented setup
    imports the whole prebuilt `astryx.css` (341 KB). Its components are StyleX
    atomic classes whose names appear as plain strings in the bundled script, so
    removing every class the final script never names should trim the sheet to
    the components used. This is unproven; step B1 of the implementation measures
    it before anything else is built.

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

--------------------------------------------------------------------------------

## Non-Functional Requirements

*   **Security:** the phone page talks only to the TV, with the same token as
    today. The bundle must not load fonts, scripts or images from the internet
    (checked by the Playwright test, which fails on any request off the fake
    server). The TV's language is written into the page from a fixed list of
    three tags, never from a request.
*   **Performance:** the TV changes add no work per frame. Widget moves reuse
    `LazyRow.animateItem`. The phone page stays under 300 KB raw.
*   **Rollout:** two releases, so the TV half ships without waiting on the
    phone half. Rolling back either is reverting its pull request; there is no
    stored data to migrate (`settings.widgets` keeps its format).

--------------------------------------------------------------------------------

## Detailed Implementation Plan

Two pull requests, in this order. Paths are from the repository root.

### Release 4.9: the TV screens (goals T1 to T5)

#### 1. `app/src/main/java/app/pill/launcher/ui/LauncherScreen.kt`, `ui/LauncherParts.kt` (Modify)

*   **Type / Scope:** home screen state and menus.
*   **Proposed Changes:**
    *   `var moving: String?` becomes `var moving: Moving?` with
        `sealed interface Moving { data class App(val pkg: String); data class Widget(val kind: WidgetKind) }`,
        declared in `LauncherParts.kt` next to `WidgetMenuRequest`.
    *   The pins guard (`if (moving != null && moving !in pins)`) checks only
        `Moving.App`; a new guard drops a `Moving.Widget` whose kind left
        `settings.widgets`.
    *   The widget menu: remove the "Move left" and "Move right" choices; add one
        `MenuChoice(tr("Move"), icon = MoveIcon)` shown when there are two or
        more widgets, which sets `moving = Moving.Widget(kind)`.
    *   Pass `moving` and `onMove`/`onMoveDone` to `WidgetRow`; `onMove` swaps the
        kind with its neighbour at `index + rowStep(step)` in `settings.widgets`
        and calls `onSettingsChange`.
    *   Every `MenuChoice(...)` built here gets an `icon`.

#### 2. `app/src/main/java/app/pill/launcher/ui/FavoritesRow.kt` (Modify)

*   **Type / Scope:** favourites row.
*   **Proposed Changes:** the moving tile's `onPreviewKeyEvent` block becomes a
    shared `fun Modifier.moveKeys(onStep: (Int) -> Unit, onDone: () -> Unit)`,
    declared in this file and used by both rows. `moving: String?` becomes
    `moving: Moving.App?`. Behaviour unchanged.

#### 3. `app/src/main/java/app/pill/launcher/ui/WidgetCards.kt` (Modify)

*   **Type / Scope:** widget row.
*   **Proposed Changes:** `WidgetRow` takes `moving: WidgetKind?`, `onMove`,
    `onMoveDone`. The moving card gets `Modifier.moveKeys(...)`, draws
    `MoveArrows` (from `FavoritesRow.kt`, made `internal`) over itself, and
    keeps focus while it moves (a `FocusRequester` per card, requested after
    each swap). Two `12.sp` texts (card sub-lines) become `13.sp`.

#### 4. `app/src/main/java/app/pill/launcher/ui/AppMenu.kt` (Modify)

*   **Type / Scope:** the shared menu.
*   **Proposed Changes:** `class MenuChoice(title, hint, warning, act, icon: (@Composable (Color, Dp) -> Unit)? = null)`.
    `MenuItem` draws the icon in an 18 dp box with a 12 dp gap before the
    title, tinted with the title's colour. `MenuCard` sorts `warning` choices
    last and draws a 1 dp line at 10% white above the first one. The app menu's
    choices get icons; "Rename..." becomes "Rename…".

#### 5. `app/src/main/java/app/pill/launcher/ui/MenuIcons.kt` (Create)

*   **Type / Scope:** drawn icons.
*   **Proposed Changes:** eight `Canvas` icons in the stroke of `SearchIcon`
    (`SettingsPill.kt`): `StarIcon`, `PencilIcon`, `InfoIcon`, `TrashIcon`,
    `MoveIcon`, `OpenIcon`, `CheckIcon` (moved from `NotificationBar.kt`),
    `SlidersIcon` (widget settings). Same signature as the existing icons:
    `(tint: Color, iconSize: Dp)`.

#### 6. `app/src/main/java/app/pill/launcher/ui/FilesPage.kt`, `ui/WebAppPage.kt` (Modify)

*   **Type / Scope:** the file menu and the web page menu.
*   **Proposed Changes:** icons on their `MenuChoice`s. The two yes/no
    questions in `LauncherScreen.kt` (delete an APK, accept a file) keep no
    icons.

#### 7. `app/src/main/java/app/pill/launcher/ui/SettingsPanel.kt` (Modify)

*   **Type / Scope:** Settings.
*   **Proposed Changes:**
    *   A new `var listFocus: SettingsPage` (the category under the remote).
        When `customizing` is false the panel is about 70% of the screen
        wide and draws two columns: the category list (always) and
        `page ?: listFocus` on the right.
    *   Up and Down in the list update `listFocus` only (the right column
        follows, not focusable). OK or Right sets `page = listFocus` and moves
        focus to the page's first row. Back with `page != null` sets
        `page = null` and returns focus to that category; Back on the list
        closes, as today.
    *   When `customizing` is true (Widgets pages) the panel keeps today's
        width and single column.
    *   `startPage` (opening straight onto Updates) opens with that category
        focused on the left and its page focused on the right.

#### 8. `app/src/main/java/app/pill/launcher/ui/SettingsParts.kt` (Modify)

*   **Type / Scope:** settings rows.
*   **Proposed Changes:** the row that opens a page shows its summary at the
    right edge (one line, ellipsis) instead of under the title when the panel is
    in two-column mode; the under-title summary stays in single-column mode.

#### 9. The 13 sp floor (Modify)

*   **Files:** every `ui/*.kt` holding one of the 15 sizes at or under 12 sp
    (listed by `grep -nE "(fontSize = |lineStyle\()(1[0-2]|[0-9])\.sp" app/src/main/java/app/pill/launcher/ui/*.kt`
    when the pull request starts). Each becomes `13.sp`.

#### 10. `app/src/main/java/app/pill/launcher/Translations.kt` (Modify)

*   **Proposed Changes:** French and Arabic for "Move" and "Rename…" (the old
    "Rename..." keys removed).

#### 11. `app/src/test/java/app/pill/launcher/DataTest.kt` (Modify)

*   **Type / Scope:** unit test.
*   **Proposed Changes:** `textFloor()`: reads every file in
    `app/src/main/java/app/pill/launcher/ui` and fails, naming file and line, on
    any `fontSize = N.sp` or `lineStyle(N.sp` with N under 13.

#### 12. `app/src/test/java/app/pill/launcher/Screenshots.kt` (Modify)

*   **Type / Scope:** screenshot and navigation tests.
*   **Proposed Changes:**
    *   `moveWidget`: hold OK on the weather widget, OK on Move, Right twice,
        OK; assert the widget order changed by two and capture `widget-move.png`.
    *   `menuIcons`: open the app menu and the widget menu; assert every choice
        node has an icon (a content description per icon); recapture
        `menu.png` and `widget-menu.png`.
    *   `settingsTwoPane`: open Settings, Down twice (right column shows
        Notifications), Right (focus in its first row), Back (focus on
        Notifications in the list), Back (closed); capture `settings.png` and a
        new `settings-two-pane.png`.
    *   The existing favourite move and pin tests run unchanged and must pass
        before the widget side is added (the cost of the shared tracker).

#### 13. `README.md`, `CHANGELOG.md`, `app/build.gradle.kts` (Modify)

*   **Proposed Changes:** README: widgets move like favourites (Using it table:
    hold OK on a widget, Move), menus with icons, two-pane Settings, the new
    pictures with captions; `MenuIcons.kt` in the Architecture list. CHANGELOG
    `## 4.9`. Version 4.9, code 65.

### Release 5.0: the phone page (goals P1 to P7)

#### B1. Measure first (no file kept)

A spike in a scratch folder bundles a page with the Astryx components the
plan uses (Button, TextInput, Card, ProgressBar, List) and the trimming step,
and records the raw and gzipped size. If it is over 300 KB raw, stop and bring
the numbers back to the author before step B2.

#### B2. `phone/package.json`, `phone/package-lock.json` (Create)

*   **Type / Scope:** build configuration.
*   **Proposed Changes:** exact versions (no `^`) of `react`, `react-dom` (19),
    `@astryxdesign/core` and `@astryxdesign/cli` (0.7.28),
    `@stylexjs/stylex`, `@astryxdesign/theme-neutral`, `vite`,
    `vite-plugin-singlefile`, `purgecss`, `@playwright/test`. Scripts:
    `build` (Vite, then trim, then copy to
    `../app/src/main/assets/share/index.html`), `test` (Playwright).

#### B3. `phone/vite.config.ts`, `phone/scripts/trim.mjs` (Create)

*   **Proposed Changes:** Vite builds `phone/index.html` into one file with
    `vite-plugin-singlefile` (script and CSS inlined). `trim.mjs` runs PurgeCSS
    over the inlined CSS with the bundled script as its content, keeps the
    Astryx theme variables and `:root` rules, writes the result, and exits
    non-zero over 300 KB raw.

#### B4. `phone/src/api.ts` (Create)

*   **Type / Scope:** the TV calls.
*   **Proposed Changes:** one function per call, copied in behaviour from
    today's `index.html`: `pair(code)`, `waitForPair(id)`, `listFiles()`,
    `fileUrl(name)`, `upload(file, onProgress)` (XMLHttpRequest `PUT`, for
    progress), `sendLink(url)`. Same header, same error texts.

#### B5. `phone/src/App.tsx`, `phone/src/Ask.tsx`, `phone/src/Share.tsx` (Create)

*   **Proposed Changes:** the two states of today's page (ask for the code,
    then share) built from the Astryx components the `astryx build` scaffold
    picks, with Astryx tokens only (no hex or px values). `Share.tsx` shows the
    Handoff figure at the top.

#### B6. `phone/src/handoff.ts` (Create)

*   **Proposed Changes:** mounts the figure from
    `docs/designs/hairline/handoff.js` on the Hairline kernel (imported from the
    skill's `kernel.js`, copied into `phone/src/vendor/`), with reduced motion
    showing the rest pose.

#### B7. `phone/src/strings.ts` (Create)

*   **Proposed Changes:** every string on the page in English, French and
    Arabic. The page reads `document.documentElement.lang` and sets `dir`.

#### B8. `app/src/main/java/app/pill/launcher/FileShare.kt` (Modify)

*   **Proposed Changes:** the `page` lambda replaces the first
    `<html lang="en">` with `<html lang="${Lang.current.tag}">` when serving.
    `Lang.current` is set whenever the launcher starts, which is before the file
    server can be reached.

#### B9. `app/src/main/assets/share/index.html` (Modify, generated)

*   **Proposed Changes:** replaced by the build output; committed.

#### B10. `phone/test/flows.spec.ts` (Create)

*   **Type / Scope:** Playwright end-to-end test.
*   **Proposed Changes:** a small Node server serves the built file and fakes
    the five calls. Cases: pair with a code; list files and download one;
    upload two files and see progress reach 100%; send a link; the TV stops
    sharing (the error text shows); `lang="ar"` lays the page out right to left;
    no request leaves the fake server.

#### B11. `app/src/test/java/app/pill/launcher/FileShareTest.kt` (Modify)

*   **Proposed Changes:** the served page carries the current language tag.

#### B12. `.github/workflows/build.yml` (Modify)

*   **Proposed Changes:** before the Gradle steps: `actions/setup-node`
    (Node 22), `npm ci` and `npm run build` in `phone/`,
    `git diff --exit-code app/src/main/assets/share/index.html`, then
    `npm test` in `phone/`.

#### B13. `README.md`, `CHANGELOG.md`, `app/build.gradle.kts`, `.gitignore` (Modify)

*   **Proposed Changes:** README: the phone page section with its new
    screenshot, the build step under building from source, `phone/` in the
    Architecture list. CHANGELOG `## 5.0`, version 5.0, code 66.
    `.gitignore`: `phone/node_modules`, `phone/dist`.

### Verification Plan

*   **Build:** `gradle assembleDebug`; for 5.0 also `npm run build` in `phone/`.
*   **Unit and screenshot tests:** `gradle :app:testDebugUnitTest` (all of
    today's tests plus `textFloor`, `moveWidget`, `menuIcons`,
    `settingsTwoPane`).
*   **README:** `python3 .github/scripts/check_readme.py`.
*   **Phone page:** `npm test` in `phone/`; Hallmark's
    `sloplint.mjs app/src/main/assets/share/index.html --render` reports 0
    FAIL; the size check passes at 300 KB raw.
*   **Review:** `/ponytail-review` on each pull request before merging; the
    unslop checklist on the 4.9 screenshots.
*   **On the TV:** the author checks moving a widget, a menu and Settings on
    the Shield, since the screenshot tests run without the real photos.

--------------------------------------------------------------------------------

*Drafted with EGM*

# Phone page rebuild: Astryx, the Handoff figure and Hallmark's floor

*   **Author:** S1rHades
*   **Status:** Draft
*   **Date:** 2026-12-18
*   **Predecessor:** [polish-brief.md](polish-brief.md)

--------------------------------------------------------------------------------

## Overview

Pill Launcher runs a small web server on the TV (`FileShare.kt`). A phone on the
same Wi-Fi opens it, pairs once with a 6-digit code shown on the TV, then sends
files and links and downloads what the TV holds. The page the phone sees is one
hand-written file, `app/src/main/assets/share/index.html` (9.3 KB: markup, styles
and script together, no build step). The server reads it from the APK and serves
it as it is.

This document decides how to rebuild that page with the Astryx design system,
add the Hairline "Handoff" figure, and clear the five floor failures Hallmark's
audit found. The author has already chosen a full rebuild in React with Astryx
components, bundled into one file at build time. The document works out what
that costs and how to do it without breaking pairing or uploads.

The TV app's own polish (the unslop passes: sentence-case labels, neutral
shadows, drawn icons, the 4 dp grid, calmer springs) was approved on its own and
is being built separately. It is context here, not part of this design.

## The Problem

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

## Goals

*   **G1. Same behaviour.** Every flow that works today still works: pair with a
    code, see the TV's files, download one, upload one or more with progress,
    send a link, and the error messages when the TV stops sharing. Checked by a
    test that drives the built page against a fake server.
*   **G2. Hallmark floor clean.** `sloplint --render` on the built page reports 0
    FAIL. Each REFLEX is fixed or waived with a written reason.
*   **G3. One file at runtime.** The server keeps serving a single
    `share/index.html` with its script and styles inside. No change to
    `FileShare.kt` beyond what the size needs, and no network requests to
    anywhere but the TV.
*   **G4. A reproducible build.** One command builds the page. CI runs it before
    Gradle, and fails the build if the committed page differs from a fresh build.
*   **G5. Size budget.** The built page stays under a limit the author sets in
    this document (see Open Questions), measured gzipped and raw.
*   **G6. The Handoff figure on the first screen**, with a still drawing when
    reduced motion is on, and no effect on how fast the code field or file picker
    can be used.

## Non-Goals

*   Changing the server's API, the pairing scheme or the token.
*   New features on the phone page (folders, previews, delete from the phone).
*   The TV app's screens. The unslop passes are tracked separately.
*   A second page, routing, or a service worker. The page stays one screen with
    two states (ask for the code, then share).
*   Theming the phone page from the TV's current photo or accent.

## Open Questions

*   **Size budget (G5).** What is the largest built page acceptable in the APK and
    on an old phone: 150 KB, 300 KB, or no limit?
*   **Committed output or built in CI only.** Is the bundled `index.html`
    committed to the repository (reviewable, works without Node locally), or only
    produced in CI (no duplicate in git, but the local Robolectric tests and
    anyone building without Node get no page)?
*   **How much of Astryx to load.** Can the bundle tree-shake the 341 KB
    stylesheet down to the components used, or does Astryx require the whole
    sheet?
*   **Arabic and French.** The TV app is translated; the phone page is English
    only today. Does the rebuild keep that, or take the TV's language?

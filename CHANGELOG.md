# Changelog

Pill Launcher is built from `main` on every change; the newest build is always the
[`latest` release](https://github.com/S1rHades/One-TVOS/releases/tag/latest).

## 4.9 (December 2026)

Easier to find your way, from the polish design (`docs/designs/launcher-polish.md`):

- **Widgets move like favourites**: hold **OK** on a widget, choose **Move**, then **Left** / **Right** and **OK**. It replaces the separate Move left and Move right choices.
- **Menus with icons**: every choice in the app, widget, file and website menus has a line icon, and the choice that removes something sits apart at the bottom.
- **Settings in two panes**: the categories stay on the left, and the page of the one under the remote shows beside them. **Right** or **OK** goes in, **Back** comes back to its category. The Widgets pages keep one column, beside the live preview.
- **Larger small print**: no text on the TV is smaller than 13 sp.

## 4.8 (December 2026)

A calmer, more even look, from an unslop design pass over every screen. Nothing moves or works differently:

- **Labels in plain case**: card, page, notification and Settings labels read "Next match" and "Your teams" instead of spaced-out capitals, a little larger so they read from the sofa. Prayer names and the mosque name on the prayer card too.
- **Neutral shadows**: the focused app and All apps cards lift on a soft grey shadow instead of a coloured or white glow.
- **Drawn icons**: Play on a website's details, Search in a website's top line and Delete on the search grid use drawn icons instead of text symbols.
- **Even spacing**: gaps and padding sit on a 4 dp grid, so rows and cards line up the same way on every screen.
- **Steadier focus**: the focus ring and the Settings highlight settle without a bounce, and the speed test's verdict fades in.
- **Lighter headings**: titles and scores use a semi-bold weight instead of bold.

## 4.7 (December 2026)

Quicker to get around, from a design and accessibility review of every screen:

- **Hold to jump**: holding **Up** goes straight to the bar from anywhere on the home screen or in All apps; holding **Down** on the first page goes straight to All apps. A tap still moves one row.
- **Back where you were**: coming back to the favourites (from the bar, the notification bar, All apps, or with Back) lands on the favourite you left, not the first.
- **Search in a grid**: the letters are a grid seven to a row, like a TV keyboard, instead of one long strip; typing "maps" takes about half the presses. Matches fill in beside the grid; digits are one key away (123).
- **The bar says its names**: while it has focus, the focused item's name shows beside it. Being offline is a note beside the greeting, and the Wi-Fi button no longer turns into a red crossed-out icon.
- **All apps is signposted**: a line under the favourites says it is one press down, how many apps there are, and that holding Down jumps there.
- **Clearer focus in All apps**: the focused card gets the same thick white ring as a focused favourite.

## 4.6.1 (November 2026)

Fixes from a pass over every screen and the remote's moves:

- **Websites' TV apps**: Back on a card's page while it was still loading could let that page take over the first screen when it arrived; the page now stops, and the first screen keeps to its own page once it has been read. The remote's ⏯ plays from a details screen, the banner or a card, as **Play** does (the launcher's player and the page view already answered it).
- **Files** says "Back to close" in its title for the first few pages opened, as every other page does.
- **README**: two pictures of the banner-style favourites removed in 3.x were left in `docs/screenshots`; they are gone, and the README check now fails on pictures nothing renders or shows.

## 4.6 (November 2026)

Updating ends at the launcher:

- **A page while it updates**: once an update is downloaded and handed to Android, the launcher shows **Updating Pill Launcher to …** full screen (Back hides it), instead of dropping back to the app that was open before when Android stops the launcher to replace it.
- **Back to the home screen by itself**: the update is noted when it starts; the new version opens its home screen as soon as Android has put it in place (when it is told the app was replaced, or when the Home button helper comes back), and says **Pill Launcher updated to …** for a few seconds. A cancelled or failed install forgets it.

## 4.5 (November 2026)

Websites' TV apps, fixed on a real site:

- **The top carousel works**: the banner is found from the site's slider itself (the common slider libraries, or anything named hero, banner, slider or carousel), every slide of it, including the ones not showing and titles drawn as pictures, without the copies sliders make for looping. It turns every eight seconds while the remote rests on it; **Left** / **Right** past its buttons still go through it, and **Play** presses the slide's own Watch button.
- **Pictures fit**: each row keeps the shape the site draws its pictures in (posters, 16:9, wide banners), and the picture behind the top of the screen is shown in its own shape when it is a wide one, rather than cut to fit. The top line is darkened so it reads over any picture.
- **Rows with tabs**: tabs beside a row's heading (Films | Series, Today | This week) show on the TV; **Up** from the row reaches them and **OK** presses the tab on the site, after which the row shows its new cards.
- **Search**: **Search** at the right of the top line, the remote's search button, or the menu opens the TV's keyboard (with voice search). The words go to the site's search address when it has one; otherwise they are typed into its search box out of sight (after opening its search button or page), and the address the results come to is remembered for next time. The results are rows.
- **Sign in**: **Sign in** opens the site's sign-in page as the page itself; back from it, the first screen is read again and Sign in goes once the site shows someone signed in.

## 4.4 (November 2026)

Websites open as TV apps:

- **Drawn by the launcher**: a website's tile opens as a TV app instead of a web page. The site runs out of sight (signed in, ads blocked) and a scanner reads its page, only reading it: the site's menu, its banner or slider, every row of pictures under its heading (carousels and pictures that load on scrolling included), and a page's facts (schema.org and OpenGraph: title, year, length, genre, description, poster). The launcher draws its own screens from that.
- **Screens**: the menu along the top; the banner with **Play** and **More info** (Left / Right past the buttons go through its pictures); rows of wide cards or posters, the focused one ringed and grown, its picture and title filling the top of the screen; a details screen for a page about one film, episode or video, with **Play**, **Open as web page** and **More like this**; a loading screen with the card's picture while a page comes.
- **Play** presses the site's play button out of sight (or starts its video) and plays what it asks for in the launcher's player from 4.3; when no video comes, the page itself shows.
- **Back** goes up a level: a row to the top of the screen, a screen to the one before, a section of the menu to the first, then out. A held **OK** (or **Menu**) has **Open as web page**, **Reload** and **Back to the launcher**.
- **The page itself** (the viewer from 4.1 to 4.3, with its pointer and menu) is now for pages the TV app can't draw (signing in, forms) and for **Open as web page**; Back from its first page returns to the TV app.
- **Opens at once**: each site's first screen is kept and shown straight away next time, then freshened from the page.

## 4.3 (November 2026)

Websites' videos in the launcher's own player:

- **Full screen plays in Pill Launcher's player**: the viewer notes the videos a page asks for (HLS, DASH or a file, from any frame, an embedded player from another site included, with the headers and cookies it used). The site's full-screen button, or **Video full screen** in the viewer's menu, pauses the site's player and plays that video full screen in the launcher's own player (Media3), from where the page's own video had got to when the page holds it.
- **Worked as Netflix is**: the title at the top; a red progress bar with what has loaded in grey and the time left; controls that come up on any key and go five seconds later while it plays (and stay while paused, over a dimmed picture); **OK** plays or pauses with a big sign in the middle; **Left** / **Right** skip ten seconds and, held, scrub 10, then 30, then 60 seconds a step with the time shown over the bar, jumping when let go; **Down** to **Audio & Subtitles** (the video's own audio languages and subtitles) and **Speed** (0.5x to 1.5x); **Back** closes a panel, hides the controls, then returns to the site; ⏯ ⏪ ⏩ work; leaving the launcher pauses it.
- **When it can't**: a video the player can't play (protected, or refused outside its site's player) says why, and the site's own full screen is used for it from then on.
- **Down in the site's full screen** brings the pointer again (back from 4.2.1).

## 4.2.1 (November 2026)

- **Down clears a full-screen video**: the pointer and the note on the keys go at once, and the player is told the pointer has left, so most players fade their controls. **Up** brings the pointer for the player's buttons, as before.

## 4.2 (November 2026)

Websites with the remote:

- **Sideways rows and carousels**: at the left or right edge the arrows move the row under the pointer: they scroll it, or, for a carousel that only moves when dragged, swipe it as a finger would, a step each moment the arrow is held.
- **Videos as in a TV app**: **Video full screen** in the viewer's menu fills the screen with the video playing. In full screen, **OK** plays or pauses, **Left** / **Right** skip back or on (more while held), **Up** or **Down** brings the pointer for the player's own buttons (subtitles, episodes, quality), **Back** puts it away and then leaves full screen. A note says so when a video goes full screen. Before, the remote did little there and the pointer couldn't reach the player.
- **Media keys**: the remote's ⏯, ⏪ and ⏩ work on any page.
- The viewer's menu drops **Back to the home screen** (the Home button does it), leaving room for **Video full screen**.

## 4.1.7 (November 2026)

- **Websites work again**: since 4.1.2 the viewer fitted a page by rewriting a line in it as it loaded, and sites whose code checks their own page (as modern ones do) stopped there: no buttons, no carousels, pictures that never came, a page that never finished. Now the page is never touched: the viewer lays it out on a laptop-sized screen and draws that screen shrunk to the TV, like a picture, and the pointer's clicks are placed on it to match. The wider-page fallback (which shrank this site to a tiny wide layout) is gone with it.

## 4.1.6 (November 2026)

- **Websites work as on a computer**: the viewer now tells sites it is a computer's Chrome, so they send their full version, made for a mouse, rather than a phone's, whose buttons and carousels waited for a touch screen and didn't respond to the pointer. It is still fitted to the screen.
- **Ads and pop-ups blocked**: the web viewer loads nothing from known ad, pop-under and tracking networks, lets no page open a new window (a same-site link meant for a new tab opens in place), stops pages sending you to ad networks, and opens other apps only from a press of OK. Its menu counts what was stopped and can allow them on one site.
- **The TV version fits**: a site's TV version is laid out at a full-HD TV's width (1920 web pixels), the size TV versions are made for, and fitted to the screen.

## 4.1.5 (November 2026)

- **Carousels turn and fill in**: a page wider than the screen is now laid out at the width it needs rather than zoomed out, which upset the sizes carousels measure; pictures and videos a secure page fetches over plain http show, as in Chrome; and the pages' timers are kept running, so a carousel goes on turning.

## 4.1.4 (November 2026)

- **Clicks work in websites**: OK now taps the page the way a finger on a touch screen does (pressed, then let go a moment later), instead of an event the TV's web engine could ignore and that could leave the page waiting for the finger to lift, so it seemed frozen.
- **Scrolling where the pointer is**: on a page fitted to the screen, the arrows at an edge scroll the box under the pointer (a list, a menu) rather than one elsewhere.

## 4.1.3 (November 2026)

- **Websites edge to edge**: now that pages are fitted to the screen, the margin round them is gone (and with it **Use the whole screen**): a site fills the TV.

## 4.1.2 (November 2026)

- **Websites fit the TV**: every page is laid out as on a laptop screen (1280 web pixels wide) and scaled so that whole width fills the viewer, whatever size the site asks for; anything still wider is zoomed out until it fits. Sites no longer run off the right of the screen or below it. **Page size** now lays the page out wider (up to a full-HD screen's 1920 at 67%), so everything is smaller.

## 4.1.1 (November 2026)

The web viewer, after a first try on a TV:

- **A sharper pointer**: an arrow like a computer's, dark with a white edge and a soft shadow, drawn as a smooth shape so it stays crisp at any size; a click presses it in, with a ring from the tip.
- **A smooth pointer**: it glides by time instead of jumping at each key repeat. Held, it sets off slowly and speeds up smoothly; a quick tap moves it a little; at the edge the page scrolls on smoothly. A release the remote never sends no longer leaves it running.
- **Clear of the TV's edges**: the page keeps the launcher's own margin, since many TVs cut off the edges of the picture (pages ran off the right side). **Use the whole screen** in the viewer's menu turns it off for a TV that shows everything.
- **Page size**: 100%, 90%, 80% or 67% in the viewer's menu, so a page made for a wider screen fits. Each site keeps its own.

## 4.1 (November 2026)

Apps and websites from a link:

- **Add an app or website**: **Settings → Home screen → Add an app or website** takes a link, typed on the TV or sent from a phone, and works out what it is. A website becomes a tile in Favorites with the site's own name and icon; a link to an `.apk` is downloaded and handed to Android's install screen; a Play Store link opens the app's page. A new app joins Favorites once it is installed.
- **Send a link from your phone**: the phone's Files page has **Send a link**; the link arrives in the notification bar, and OK on it opens the page with it checked.
- **The web viewer**: a website opens full screen with a pointer the arrows move (OK clicks, the edge scrolls), or jumping between links for pages made for a remote. Back goes back a page and leaves from the first; holding OK opens Reload, Text size, the links mode, Ask for the TV version and Back to the home screen. Each site keeps its choices and stays signed in, and videos play full screen.
- **Web shortcuts are tiles like apps**: in Favorites, All apps and Search, renamed and moved the same way, and removed with **Remove shortcut** in their menu.
- **Updates**: the download and install code is shared with installing from a link; a failed install says why in words for each.
- **Screenshots**: the README pictures use the photos bundled with the launcher, so they no longer depend on a photo site answering.

## 4.0 (November 2026)

Pill Launcher in French and Arabic:

- **Three languages**: everything the launcher says is now in **English**, **French** or **Arabic**: the greeting, the widgets, every page, Settings and its own notifications, about 700 texts in all. It follows the TV's language when it is one of the three, and **Settings → TV & system → Language** chooses one whatever the TV is set to.
- **Arabic runs right to left**: the whole screen is mirrored, with the bar at the top left and the favourites starting from the right. **Left** / **Right** move along a row the way it reads (the football card's teams, the prayer times, the forecast's days, moving a favourite or a widget), the forecast's week and the prayer page's day line run from the right, and a score keeps its order ("2–1"). A card too full for its Arabic text leaves out its last line (the football card's last result) rather than cutting it in half.
- **Dates in the language**: day and month names follow the language (Arabic as written in Algeria), always with Western digits.
- **What stays as it comes**: app names, headlines, team names, the mosque's name and other apps' notifications are not translated, and the page a phone opens to send files is still in English.
- **Forecast fix**: "rain likely" for tomorrow went by the English word for the sky; it now goes by the forecast's own code, so it is right in every language.
- **For later changes**: text in the code stays in English and is translated when shown; a test fails the build if any text lacks a French or an Arabic translation.

## 3.9.1 (November 2026)

- **Nothing to see**: the three largest source files are split into smaller ones (the settings pages, the widget cards and the home screen's smaller pieces each get files of their own), so later changes touch less at a time. The launcher behaves exactly as before.

## 3.9 (November 2026)

Prayer times that hold up, and a backup:

- **Right on a day the TV can't ask**: MAWAQIT's page carries the mosque's calendar for the whole year, and it is now saved with the day's times. When the TV is offline at midnight, or for days, the card shows each day's own times from the saved calendar instead of yesterday's, and the prayer page says they are from the calendar.
- **Tomorrow's Fajr at tomorrow's time**: after Isha, the countdown is to tomorrow's own Fajr from the calendar, not today's time again.
- **A notice at each prayer's time**: the prayer, its time and its iqama join the notification bar for a quarter of an hour, with a crescent; **OK** opens the prayer page. **Settings → Notifications → Prayer times** turns it off.
- **The Friday prayer**: where the mosque gives its time, it is on the prayer page under the five, and on a Friday the compact card shows it until it begins.
- **The Islamic date on the prayer page**, as the mosque counts it: the Umm al-Qura calendar (already on the clock page), moved by the day or two MAWAQIT says the mosque is off it.
- **Back up and restore your settings**: **Settings → TV & system → Back up settings** saves your favourites, the names you gave apps, widgets, teams, mosque, weather town and every switch as one file in Files, to send to your phone. **Restore settings** puts the newest backup in Files back, on this TV or another, after a second **OK**.

## 3.8 (November 2026)

Fresher and faster:

- **Up to date when the TV wakes**: the weather, football, headlines, prayer times and online photos each wait their interval between refreshes, but timers stand still while the TV sleeps, so a card could wake up showing the evening before for up to half an hour. A refresh that came due during sleep now happens the moment the TV wakes or the launcher comes back to the front.
- **Back the moment the internet is**: after a failed refresh the cards used to wait out a retry delay of up to five minutes. They now try again as soon as the connection returns.
- **The weather goes by your mosque**: with the weather location on **Automatic** and a mosque chosen under Prayer times, the forecast is for the mosque's place (MAWAQIT says where it is) instead of wherever the TV's internet address points, which is often the nearest city. The town's name is looked up once on OpenStreetMap. A town you choose still wins.
- **Getting started asks for your town**: a fifth step, **Choose your town**, opens the weather location page. It is already done when a mosque is chosen or no weather widget is on.
- **Apps at once**: the app list as it was last seen is saved, so a cold start shows your favourites and All apps straight away instead of after every app's icon has been read again. And when one app is installed, updated or removed, only that app is read again, not all of them.
- **Files: what to check on the phone**: until a phone has reached the TV, the Files page says what to do when the phone reports that the site can't be reached: allow **Nearby devices** for Chrome in the phone's settings (Android 17 keeps Chrome off the home network until then), and stay on the same Wi-Fi without a VPN.
- **Every test before every release**: the build now runs all the tests, the remote-navigation ones included, before it builds or publishes anything. Before, only some of them could stop a release.

## 3.7.2 (November 2026)

- **Files: scanning the code, again.** Two more ways the scan could fail are fixed:
  - **Spare connections:** a phone's browser opens a few connections to the TV ahead of time and may leave them unused. They used to take all four of the TV's threads, so the phone's real request waited unanswered for up to half a minute. Each connection now gets its own thread, up to 32. A request is answered at once, even with eight unused connections open (it took 24 seconds before).
  - **Cut-off timing:** unused connections are now kept for a minute instead of half a minute. That is longer than a browser holds one, so the TV no longer closes a connection just as the phone starts using it. Repeated closes like that are what make Chrome retry and then give up with ERR_TOO_MANY_RETRIES.
- **Files: when the TV's address changes** (a new address from the router, or switching between Wi-Fi and cable), the code moved to the new address but the TV kept listening on the old one. The TV now moves with it, and the Files page checks every few seconds while it is open.

## 3.7.1 (November 2026)

- **The bar follows your press**: pressing **OK** on Home, Search, Wi-Fi or Settings in the bar now glides the grey "you are here" disc from the page you were on into the item you pressed, under the white focus disc, which then fades.
- **No dart to Home**: opening Settings (or any page) from the bar, the white focus disc used to jump to Home on the bar and back, because the page's window handed focus to the bar's first button before the page took it. The bar now waits for the page to take focus first.

## 3.7 (November 2026)

Every press answers back, the last part of the UX-laws plan (the Doherty threshold, feedback loops, recognition over recall, Postel's and Tesler's laws, the goal-gradient effect, and the peak-end rule):

- **Getting started**: a new install shows a card above the favourites with a ring that fills as the steps are done (installed, the home screen, your favourite apps, the widgets), the next step's button, and **Not now**. It starts one step in, says **You're set** at the end, and goes.
- **Refresh answers**: on the prayer page and in its settings, the refresh arrows turn while MAWAQIT is asked, and the button says **Updated ✓** for a moment once the new times are in.
- **The refresh icon**: redrawn as an open circle with a solid arrowhead. It used to be an arc with two loose strokes at one end, which looked broken.
- **Refresh fixes**: Refresh keeps the times on screen while it asks, instead of first switching the card back to the saved copy. A mosque ID is asked of its MAWAQIT page only (the community API can't look up IDs), so a refresh no longer waits through three sources. **Refresh now** in Settings answers even while a refresh is under way, and works with the prayer widget turned off.
- **The mosque by name**: after typing an ID, the prayer settings say **✓ Found:** and the mosque's name, so the right one is recognised rather than trusted. Mosques that worked before stay under **Recent**.
- **Forgiving search**: accents, capitals and hyphens don't matter ("ain" finds "Aïn"), and with nothing found, one slip in a word of four letters or more is allowed ("recipies" finds Recipes).
- **Time zone changes**: changing the TV's time zone, date or clock fetches the prayer times again by itself.
- **The speed test's end**: its verdict springs in under the number when the test finishes.
- **Widgets lay out for their room, without "…"**: every line on a card now has fuller and shorter versions, most important first, and the card shows the fullest that fits, whether one widget is on or four. The weather keeps the town and drops the sky's description (the icon shows it), football falls back to team codes and "Next" or "Live", the prayer card keeps the mosque's name and drops how old the times are, and lines that aren't needed go rather than being cut.
- **Football on match day**: the card still turns only between the teams that play, but **Left** / **Right** now reach every team you follow, and the card comes back to the match after one turn.
- **Finding your town for the weather**: the town search under **Settings → Widgets → Weather location** now also tries the name without accents or with hyphens and spaces swapped ("Béni-Saf", "beni saf"), and when Open-Meteo finds nothing it asks OpenStreetMap, which knows small towns everywhere. **Automatic** still follows your internet connection, which for many providers is the nearest big city, so choosing your town is what makes the weather local.
- **Other prayer times on the card**: with the prayer card focused, **Left** / **Right** step through the day's prayers, each with its time and how long ago or until it; the card goes back to the next prayer after ten seconds or when focus moves on.

## 3.6 (November 2026)

Clear at a glance, the second part of the UX-laws plan (proximity, similarity, common region, visual hierarchy, the Von Restorff effect, Jakob's law, and the aesthetic-usability effect):

- **A widget's own menu**: hold **OK** (or press **Menu**) on a widget for **Widget settings** (straight to its page: location for the weather, teams for football, the mosque for prayer times), **Move left** / **Move right**, and **Remove widget**, the way apps already work.
- **Notifications grouped by where they came from**: Pill Launcher, Files, football, the connection and each app, each on its own card under its name.
- **One button shape**: the home-screen prompt and the update card now use the same button as the pages (Refresh, Start test), so alike actions look alike.
- **Spacing and type tokens**: the pages share one type scale, and groups in Settings stand a little further apart than the rows inside them.
- A new test checks that only the focused item is drawn solid white, in Settings and in the app menu, so focus stays the one thing that stands out.

## 3.5 (November 2026)

Fewer presses and fewer choices, the first part of a plan built on well-known UX laws (Hick's, Fitts's and Miller's laws, the serial position effect, progressive disclosure, and Occam's razor):

- **Settings has six categories instead of nine**, so the whole list fits without scrolling. **Home screen** holds Background, Favorites row and Idle screen; **Updates** moved under **TV & system**.
- **Widgets settings**: the widgets that are on sit in their own numbered group, apart from the ones available. Turning one on or off moves it to the other group, and focus goes with it.
- **The remote's search key** opens Search directly. (Some remotes send their microphone button to Google Assistant instead; those still use Search in the bar.)
- **Favourites by use**: **Settings → Home screen → Favorites row → Order** can put the app you open most first and the next most opened last, with the rest in your own order. Move is hidden in the app menu while it's on.
- **Advanced**: the prayer times' API address and the list of trusted phones are folded under an **Advanced** row on their pages.
- **"Back to close"** shows on the first three pages you open, then the titles drop it.
- A new test keeps a press budget: Search one press, All apps one, Settings no more than six.

## 3.4.5 (November 2026)

More animation fixes, from a frame-by-frame look at the menus and pages the last round didn't cover:

- **Dims fade in**: the app menu, Rename, Search and Settings now fade the screen behind them down. The dim used to appear at full strength in the first frame.
- **Settings**: moving between the list and a page, the old rows fade before the new ones come in, so the two no longer lie over each other mid-slide. The heading changes with the page instead of a moment before it. Long lists go soft at an edge with more beyond it instead of cutting a row in half, and the row with focus stops clear of that edge.
- **Search**: the card grows to fit the matches instead of jumping to its new height. Its letters and matches come in once the glass is there and leave before it, so they no longer show over the home screen or All apps while it opens and closes.
- **Pages from the widgets** (weather, football, news, clock, prayer times, Internet): the page's text now waits for the blurred photo to hide the home screen. Closing, the page fades straight away and the photo clears after it. It used to stand still for a third of a second, then show through the home screen as both faded together.

## 3.4.4 (November 2026)

Animation fixes, found by rendering the main transitions frame by frame:

- **The bar at the top right**: leaving it, the white disc now fades where it is. It used to glide back towards Home while fading, sweeping a ghost disc across the bar and leaving the item it left dark for a moment; opening Settings made it slide left and back. The disc's glow is gone too: the bar's glass cut it flat at the top and bottom.
- **Opening a page** (Internet, weather, football, news, clock, prayer times): the blurred photo behind it now comes up ahead of the page, so the page's title and buttons no longer appear over the home screen's greeting and widgets for the first third of a second.
- **The notification bar**: opening the list, the old line fades before the new one comes in instead of both showing at once, and Favorites fade out faster so they no longer show through the list as it opens.
- **Files**: the last-phone line on the Files page is updated as the TV answers, not just after, so it can't lag a step behind.

## 3.4.3 (November 2026)

- **Prayer times by mosque ID**: type the number at the bottom left of the mosque's MAWAQIT screen (or "ID 1234" as it shows it) under **Settings → Widgets → Prayer times**. A mawaqit.net address still works too.
- **Times straight from MAWAQIT**: the times are now read from the mosque's own MAWAQIT page, where its screen gets them, and the community API is only a fallback, so the widget no longer depends on that third-party server. When nothing works, the message names what each source answered.

## 3.4.2 (November 2026)

- **Files: scanning the code** still ended in Chrome's ERR_TOO_MANY_RETRIES for some phones. The TV now always answers: when something goes wrong while it answers a phone, the phone gets a page saying what, instead of a connection closed with no answer (which is what makes Chrome retry until it gives up). The Files page also shows the last phone that reached the TV, from which address, and how that went, so a scan that never reaches the TV (a phone on mobile data or a VPN, say) can be told apart from one that does.
- **Prayer times**: a mosque address MAWAQIT doesn't know now says so ("MAWAQIT has no mosque at …"), instead of "Can't reach MAWAQIT: HTTP 404". Every failed check shows when it was made, so **Refresh** visibly tries again. The settings page explains how to find a mosque's address (MAWAQIT doesn't allow other apps to search its mosques).

## 3.4.1 (November 2026)

- **Weather for your own town**: the weather was for the place the TV's internet address points to, often the nearest city. **Settings → Widgets → Weather location** now lets you choose a town by name, using Open-Meteo's place search (it covers small towns and villages), or type a latitude and longitude. The forecast, sunrise and sunset are then for that exact place. **Automatic** keeps the old behaviour.

## 3.4 (November 2026)

- **Prayer times widget**: today's five prayers from your mosque on [MAWAQIT](https://mawaqit.net), through the community API. The card names the mosque, shows the next prayer with its time and a countdown that ticks every minute, and the five along the bottom with the next one marked; compact, it shows the one after instead. **OK** opens the prayer page: the next prayer large, the day as a line from Fajr to Isha, every prayer with its adhan and iqama times, when the times last came, and a **Refresh** button. Times are saved on the TV, so the card has them at once after a restart or offline (marked as saved), and they refresh on their own just after midnight; failures retry and keep the saved copy. Choose the mosque under **Settings → Widgets → Prayer times** (the name from its MAWAQIT address; the whole address pastes too), with **Refresh now** and, for anyone running their own copy of the API, its address.

## 3.3.4 (November 2026)

- **Notification bar focus**: the bell and Files no longer show a bump when focused (their white glow was cut off by the bar's rounded edge; the white disc alone marks focus now).
- **Down from any widget** lands at the start of the notification bar (the newest notification, or "All caught up") instead of skipping the bar or jumping to the bell; "All caught up" also takes focus across the whole bar.
- **Down from the notification bar** always goes to the first app in Favorites, at the left, wherever on the bar you were.

## 3.3.3 (November 2026)

- **Fix**: scanning the Files code could end in Chrome's "This site can't be reached" (ERR_TOO_MANY_RETRIES). Pairing now answers with the page straight away instead of sending the phone to a second address, and connections the browser opens ahead of time and never uses are closed quietly instead of being answered with an error the browser later trips over.

## 3.3.2 (November 2026)

- **Files asks before deleting an APK**: once the app inside an APK is installed, the notification bar asks instead of deleting it. **OK** offers **Keep it** (focused first) or **Delete**; holding **OK** keeps it, and each APK is asked about once. The setting is now **Offer to delete installed APKs** (Settings → Files). Nothing in Files is deleted without you, apart from **Remove files after 30 days** when you turn it on.

## 3.3.1 (November 2026)

- **Icons only**: favourite banners are gone, along with the Tile style setting. Favorites are app icons, and the launcher no longer keeps every app's banner in memory.
- **Lighter behind other apps**: the slideshow waits while another app is in front, instead of downloading and blurring photos nobody sees. The app list is read again only when an app is installed, removed or updated (and after an hour away), so Home comes back faster. One network watcher serves the whole launcher. Widget data still refreshes, so it's current the moment you return.
- **Files pairing**: scanning the QR code pairs a phone at once (it carries a long random key); typing the new six-digit code asks **Allow** or **Block** on the TV. Paired phones stay trusted for 90 days, listed in the new **Settings → Files**, where one can be removed or every phone signed out. Sharing listens only on the TV's home-network address, answers only requests made to that address and, for changes, from its own page, and handles at most 4 connections and 2 uploads at once.
- **Files runs while the launcher is on screen**, so a phone can send without the Files page open; **Keep receiving** now means 15 more minutes after another app comes to the front.
- **Files tidies itself**: an APK goes once its app is installed (on by default), and optionally files go after 30 days, with a notice the day before.
- **Hide private messages** (Settings → Notifications): another app's private notification shows as just "New notification".
- **Safe mode**: two crashes within a minute start the launcher with only the photo and Favorites, saying what failed, with **Try normally**.

## 3.3 (November 2026)

- **Notification bar**: a new glass bar under the widgets, as wide as them. The newest notification is on the left (**OK** does what it says, holding **OK** dismisses it); the bell and **Files** are on the right. **OK** on the bell opens the bar downwards into every notification, with **Clear all**; a red dot marks anything new, and the bell swings when something arrives.
- **What it shows**: Pill Launcher's own notices (an update, "Updated to …" with what was new, why an update failed, kick-off reminders, goals and wins, the connection dropping and coming back, files received) and, once the TV allows Notification access, other apps' notifications. **Settings → Notifications** sets which, and mutes single apps.
- **Updates** and the **kick-off reminder** moved into the notification bar: the update card above Favorites and the banner at the bottom are gone.
- **Files**: a page of its own, from the notification bar. Scan its code with a phone and send photos, videos, apps or documents from the phone's browser, with nothing to install, and save the TV's files back to the phone. Files show as cards with chips by kind; **OK** opens one (photos in the launcher's own viewer, an APK with Android's installer), and holding **OK** offers **Send to phone** and **Delete**. Sharing runs while the page is open, or 15 more minutes with **Keep receiving**, and only for the home network and the code shown on the TV.

## 3.2.1 (November 2026)

- **Updates**: downloading tries a second link (the version's own release), waits longer on slow connections, and says what went wrong, separately for the download and the install. If Android's background installer refuses, its own install screen opens instead.
- **Settings → Updates**: every line of what's new can be reached with **Down**, so the page scrolls to the end.
- **Idle screen**: the update card and the home-screen reminder no longer show over the widgets.

## 3.2 (November 2026)

- **Football card**: a thin line along its bottom fills up until the next team takes over. With the card focused it waits, and **Left** / **Right** switch between the teams by hand (also inside a widget stack).
- **Football page**: the league table column is gone (the free data has nothing worth showing there); the next match and the latest result fill the page.
- **All apps**: going down into it is now a page turn. The first page fades and settles back, All apps rises into place and its apps wave in, and the scroll eases in more slowly. The line beside the All apps title, which ran under the bar, is gone.
- **Chips**: the focused chip lifts and glows, instead of the dark ring.
- **Internet page**: it opens with focus on **Network settings**; **Down** goes to **Start test**.

## 3.1.2 (November 2026)

- **Internet page**: **Network settings** moved to the top left, level with the bar and above the Internet title. **Start test** stays in the dial's card.
- **Settings from the bar** opens over the page you're on (the Internet page, a widget's page, Search or All apps) instead of going back to the home screen; Back returns to that page.
- **Bar**: the grey disc stays on the page you're on while the white focus disc moves along the bar.

## 3.1.1 (November 2026)

- **Fix**: Down from the bar at the top right now always moves: to the widgets when one takes focus, else the first favourite, and to the top of All apps when that is on screen (or there is nothing else). Before, focus stayed stuck on the bar.
- **Fix**: Home in the bar while Settings is open now goes to the first favourite, rather than back to the gear.
- **Bar**: the name no longer pops up under the focused icon; the white disc shows where you are.
- **Bar**: the Internet button is always a plain Wi-Fi symbol, also on a wired connection (red and crossed out when offline).
- **All apps**: going down into the chips lands on the selected one.
- **Idle screen**: no more text on the photo. The place and photographer moved off the screen; the full credit and licence are still under **Settings → Background**.

## 3.1 (November 2026)

The five planned features, a navigation bar at the top right, and a quieter greeting.

- **Navigation bar**: Home, Search, then a divider, Wi-Fi and Settings, in a glass bar at the top right that stays put on every page and panel. Pages, Settings and Search now start below it, so nothing sits under it. Up from the widgets reaches it. All apps has no button any more: it is where it always was, below Favorites.
- **Greeting**: just "Good evening" (or morning, afternoon, night), level with the bar. The date and place were already on the clock and weather cards.
- **Rename apps**: the app menu has **Rename…**. The new name shows everywhere in the launcher (Favorites, All apps, search); the app itself keeps its own, and **Use its own name** brings it back. **App info** stays in the menu.
- **Widget stack**: a new widget that holds several others and slides up to the next every 8 seconds, with dots down its side. With it focused, **Up** / **Down** flips through by hand and OK opens the page of the one showing. Choose what goes in it under **Settings → Widgets → Widget stack**; hold OK on one, then **Left** / **Right**, to move it, the same way as moving a favourite. While Settings → Widgets is open, the home screen steps aside to the left as a live preview, undimmed.
- **Update from the launcher**: when a newer release is on GitHub, a card above Favorites says so. **Update** downloads it with a progress bar, then Android asks to confirm; settings and favourites stay. **Settings → Updates** checks by hand, shows what's new, and turns the automatic check off.
- **Letter strip search**: Search opens on a strip of letters. **Left** / **Right** and OK spell a name without the keyboard, the results narrow as you go, and letters no app's name continues with are dimmed. The TV keyboard is still on the search field.
- **Goals and wins**: when a team you follow scores, its football card flashes green, the score flips to the new one and the card says "Goal · Algeria 78'". A win ends at full time in a short burst of confetti. A widget stack holding the football card brings it forward. Everything stays inside the card: long team names give way with an ellipsis before the score does, and nothing moves on the idle screen.

## 3.0 (October 2026)

A new look, built from the 3.0 mockup video.

- **Side rail**: Home, All apps, Search, Internet and Settings now sit in a slim rail down the left, instead of the buttons at the top right. A disc marks where you are; go Left onto the rail and it turns white and glides with you, and the item's name appears beside it.
- **Greeting**: "Good evening" (or morning, afternoon, night) above the widgets, with the date and your city. It goes with the rail and favourites when the screen rests.
- **Glass motion**: everything now moves the same way. Pages and panels arrive frosted and come into focus, their parts in a wave from top left; the photo goes soft behind them; markers glide from item to item instead of jumping. Going idle and waking up use the same dissolve. On TVs older than Android 12 the frost is left out and the rest stays.
- **All apps**: chips above the grid (All, Video, Music, Games, Other) filter it, with a white pill gliding between them; apps show as frosted cards in each app's own colour. **Apps** on the rail jumps straight there.
- **Weather page**: OK on the weather card opens a dashboard: feels like (with the next day's trend), humidity, wind and UV across the top; the week as a chart of each day's range, which follows **Left** / **Right** with the day's details; and a Today list (the next sunrise or sunset, when rain is likely, the warmest or coolest hour to come, and tomorrow).
- **Football page**: three columns. Your teams down the left (**Up** / **Down** picks one), the match centre with a countdown in days, hours and minutes and the latest result, and the team with where it stands and the top of its table.
- **News page**: OK on the headlines card lists every headline, with the story beside it; **Up** / **Down** moves through them.
- **Internet page** (new, on the rail): **Start test** measures ping, download (on a dial, with a graph as it runs) and upload against Cloudflare's speed test, then says what the speed is good for. **Test again** runs it again; **Network settings** opens the TV's own. The last result is kept.

## 2.8 (October 2026)

- **Wallpaper tinting**: the launcher takes a little of each photo's own colour (amber at sunset, sea blue on the coast, leaf green in a forest). It shows in the glass of the widgets, panels and pages, their edges, the clock and weather cards, and the glow under the app you're on. It drifts to the next photo's colour over three seconds, after the photos have changed. Focus outlines and highlighted rows stay white, and the match-day green and headline pink keep their meaning. The build checks that text stays readable on the tinted glass over every bundled photo.
- **Smoother wake-up**: leaving the idle screen no longer lurches. The widgets glide back over about a second, starting and ending gently. The apps and buttons fade in just after they set off. The photo eases out of its slow zoom, and the small anti-burn-in offset glides back instead of jumping.
- **Livelier weather icons**: they now move all the time, gently, instead of in short bursts. The sun's glow breathes and its rays turn and shimmer, cloud puffs swell and drift (two layers at their own pace when it's cloudy), rain and snow fall steadily, fog rolls, lightning flickers, and stars twinkle by the moon. They pause on the idle screen and with Android's "remove animations".

## 2.7 (October 2026)

- **Clock page**: the clock card now takes focus like the other widgets, and OK opens a page with the time to the second, the full date and the Islamic (Umm al-Qura) date, this month's calendar, and the time in Algiers, London, Mecca, Moscow and New York.
- **APK files named by version**: every release's APK is now `pill-launcher-2.7.apk` (and so on), the latest release included, so downloaded files can be told apart. `latest/launcher.apk` stays as the link that always gets the newest.
- **Focused widgets aren't cut off**: the card at either end of the row used to lose its edge when it grew on focus.
- **Ambient light removed**: the photo is no longer tinted with the focused app's colour, and the setting is gone.
- **Quieter idle screen**: the line at the bottom now says only where the photo was taken and who took it. The full credit and licence stay in Settings → Background.

## 2.6 (October 2026)

- **Uninstall Pill Launcher** from **Settings → TV & system**. Press OK twice (so a stray press does nothing), then the TV asks to confirm. Afterwards the TV's own home screen takes over. Each release's notes say how to uninstall, right under the install link.
- **Releases named by version**: each version now keeps its own release (**Pill Launcher 2.6**, tag `v2.6`, with `pill-launcher-2.6.apk`), so older versions stay downloadable and are easy to tell apart. `latest` still holds the newest, now titled **Pill Launcher 2.6 (latest)**, at the same download link. 2.5 gets its own release (`v2.5`) when 2.6 is published.

## 2.5 (October 2026)

- **Football for any team**: the Algeria widget is now the football widget. Algeria stays first; add up to five more clubs or national teams under **Settings → Widgets → Football teams**, by searching. The card takes turns between them every 20 seconds. The fixtures mirror now keeps copies for about 120 teams (`.github/mirror/teams.txt`), so they load on TVs that can't reach TheSportsDB; search says which ones need a direct connection.
- **Match day**: on the day a followed team plays, the card turns green and counts down to kick-off, and ten minutes before, a banner says who's about to kick off. It's information only: it never takes focus, **Back** hides it, and it goes by itself after 30 seconds. All teams, Algeria only, or off.
- **Football page**: OK on the football card opens the next match (with venue and countdown), the latest result and the top five of the league table, for each followed team.
- **Forecast**: OK on the weather card opens the forecast: now (feels like, humidity, wind, UV, sunrise and sunset), the next twelve hours and seven days. The last reading is saved, so the weather shows at once after a restart.
- **Headlines widget**: Al Jazeera English and RT English, one story at a time, picked by topic (Algeria, Russia and International politics by default; Africa & Middle East, Economy and Sport too). OK opens the summary. Al Jazeera falls back to a GitHub copy; RT is read directly only and never copied, and where it's blocked the widget carries on with Al Jazeera.
- Widgets with a page take focus like apps (a white edge and a slight lift) when you go up to them.
- The build now also checks the football, weather and headline parsers against saved real answers from each service.

## 2.4 (October 2026)

- **Wakes up awake**: turning the TV on now lands on the home screen, never the idle screen. The idle timer used to keep counting while the TV was off; it now restarts whenever the screen comes on or you come back from an app.
- **Settings in pages**: settings open on a short list (Background, Widgets, Favorites row, Idle screen, Home & startup, TV & system), each with a one-line summary of its current setting. OK opens a category's own page; Back returns to the list.
- **TV & system**: Free up memory (closes apps running in the background and says how much came free), plus shortcuts to the TV's Network, Display, Sound, Storage, System update, Date & time and About screens.
- **Widgets fill the row**: cards share the full width in proportion, so two widgets stretch across it and four tighten into compact layouts, resizing smoothly when you add or remove one. Their contents are centred. The weather card always names the city.
- **System widget**: free storage and memory, each with a bar (amber when running low), the connection with VPN, and the Android version.
- **Idle screen**: the widgets glide to the middle of the screen and grow, then hold perfectly still. The constant slow wander (which looked like jitter) is gone. To spare plasma and OLED screens, they step a few dp to a new spot every 3 minutes instead.

## 2.3 (October 2026)

- **Online nature photos**: the slideshow now shows a new set of 24 landscape photos every day: mountains, waterfalls, coasts and forests from Wikimedia Commons' Featured Pictures. A daily workflow resizes them for TV and publishes them on GitHub, which TVs that refused other photo sites can reach. Offline, the last set (kept on the TV) and the 12 built-in photos fill in. The photographer and licence show on the idle screen and in Settings. Turn it off under **Settings → Online nature photos** to use only the built-in set.

## 2.2.1 (October 2026)

- **Home screen reminder**: until Pill Launcher is the TV's home screen (or the Home button helper is on), closing an app goes to the TV's own launcher. A reminder on the home screen now says so, and **Set up** makes Pill Launcher the home screen where the TV allows it, or opens the helper's switch where it doesn't. The README covers an ADB route for TVs that allow neither.
- The weather card's text no longer wraps: cards share out spare room, allow for a larger TV text size, and the compact card shows the high and low as "11° / 4°".

## 2.2 (October 2026)

- **Status bar**: the capsule at the top right now starts with the connection: Wi-Fi with its signal strength, Ethernet, or crossed out (in red) when offline. Press OK on it to open the TV's Wi-Fi settings. A green key appears beside it while a VPN is on. The white highlight slides across all the buttons.
- The System info widget shows the same connection and says when a VPN is on.
- **App menu**: holding OK on an app (or pressing Menu) now opens a menu instead of pinning straight away: Add to / Remove from Favorites, Move, App info and Uninstall (Uninstall only for apps you installed). The release of the held OK never picks anything by itself.
- **Reorder favourites**: choose Move, then press Left / Right to slide the app along the favourites row, and OK or Back when it's in place.

- **Algeria widget loads on more TVs**: when a TV can't reach TheSportsDB directly, the widget now reads a copy of the fixtures that GitHub refreshes every 30 minutes. If neither works, Settings → Widgets shows why under the Algeria row, and the card says it can't reach the data rather than suggesting the TV is offline.
- The widget cards and the search/settings capsule no longer cast a shadow; their glass edge sets them apart.

## 2.1 (October 2026)

- **Widgets**: the clock and weather are now frosted-glass cards in one band across the top (the divider between them is gone), each with a soft wash of colour that follows what it shows. Cards rise in when turned on, fade out when turned off and glide when moved.
- **Les Fennecs**: a new widget for Algeria's national team, showing the next match (competition, crests, kick-off in your time zone) and the latest result with W / D / L. During a match it shows LIVE and the score. It keeps the last copy for when the TV is offline.
- **Sunrise & sunset** and **System info** (connection and free storage) widgets.
- **Settings → Widgets**: turn each widget on or off, up to four at once. Turning on a fifth explains the limit. Press Left / Right on a widget that's on to move it. The weather's on/off switch moved here; the °C / °F choice stays under Home screen.

## 2.0 (October 2026)

- **Icons with depth**: when you focus an app whose icon has layers, the artwork lifts a little off its background, like on Apple TV.
- **Softer All apps edge**: rows of apps fade gently into the bottom of the screen until you reach them, so it's clear there's more below.
- **Sliding highlight**: in the search and settings capsule, one white highlight glides between the two buttons instead of each lighting up on its own.

## 1.9 (October 2026)

- **Animated weather**: the sun's rays turn, clouds drift, rain and snow fall and lightning flashes, in short bursts when the weather updates and every 40 seconds, so the screen can rest in between. The icons stay still on the idle screen and when the TV's "remove animations" setting is on.
- **Easier to read on bright photos**: the top of the screen is a little darker behind the clock and weather, the faintest text is a little brighter, and frosted panels are slightly deeper. All text now meets the WCAG AA contrast standard on every built-in photo, checked automatically on every build.
- Focus can no longer get lost or end up off screen, however fast you press the remote's arrows.

## 1.8 (October 2026)

**A new look**
- **App artwork**: favourites now show each app's wide TV banner; apps without one get a card made from their icon and colours. Prefer square icons? **Settings → Favorites row → Tile style**.
- **Focus that glows**: the selected app springs up, glows in its own colour, keeps a crisp white outline and shows its name in bold.
- **Ambient light**: the photo picks up a soft wash of the selected app's colour (**Settings → Home screen → Ambient light** to turn it off).
- **Frosted glass** for search, settings, messages and the new combined search-and-settings button.
- **New typeface**: Roboto Flex throughout, with a light, elegant clock.
- All apps sits on a blurred version of the photo, with a cleaner section header; pinned apps carry a small star.

## 1.7.1 (October 2026)

- The favourites row now fades softly into the screen edges: apps beyond the edge recede (fainter and slightly smaller) instead of being cut off, and a slim bar under the row shows where you are in it. This replaces the round arrow markers.

## 1.7 (October 2026)

**New**
- **Search**: a magnifier button next to Settings finds your apps by name, and links to the TV's own search when it has one.
- **Idle screen**: after a while without a key press, the apps fade away and only the clock and weather stay, with a slow photo zoom and a gentle drift that spares plasma and OLED screens. The first key press just wakes it. Set the time (or Off) and the animation in **Settings → Idle screen**.
- **Favorites row settings**: choose **Scroll** (one row that slides and fades into the screen edges) or **Wrap** (as many as fit across, the rest on rows below), and turn the row's animations on or off. Left and Right stop at the ends of a row instead of jumping elsewhere.
- **Open at startup**: show Pill Launcher when the TV turns on (**Settings → Home & startup**). Settings tells you if Android needs one more permission for it.

**Cleaner first page**
- No "Favorites" heading, no pin hints and no "All apps" label: just the clock, the weather and a slightly smaller row of your favourite apps.

## 1.6 (October 2026)

- **Settings → Default home screen** makes Pill Launcher the TV's home screen, so Home and closing or killing an app always bring you back here.
- **Settings → Home button helper**, for TVs that don't allow another home screen (most Google TV devices): once turned on in Accessibility settings, it brings Pill Launcher back whenever the TV's own home screen opens. It only checks which app came to the front, never what's on screen.

## 1.5 (October 2026)

- **Background photos are built into the app**, so they always appear, even on networks that block photo sites. Twelve nature photos: mountains, lakes, coasts, forests and a waterfall.
- **Weather has a second source.** If Open-Meteo can't be reached, the forecast comes from MET Norway instead. Settings names both services if neither answers.

## 1.4 (October 2026)

- **Holding OK now pins and unpins apps** on every remote. Hold for half a second; a quick press still opens the app. Some remotes (especially TV remotes passed through HDMI) never sent the signal the old long press needed.
- The remote's **Menu** (☰) button also pins or unpins the focused app.

## 1.3 (October 2026)

**Photos and weather on more TVs**
- Background photos and the weather now keep retrying until the internet is ready, instead of giving up when the TV starts before Wi-Fi connects.
- Works on older Android TV boxes whose built-in security certificates are out of date.
- If photos or the weather still can't load, **Settings** says why under their rows.
- New hand-picked nature photos: mountains, lakes, coasts, forests and waterfalls.

**Calmer and quicker**
- The clock shows hours and minutes only.
- Scrolling to All apps is quick and smooth instead of a slow crawl.

## 1.2 (October 2026)

**Smoother everyday use**
- **Back** in All apps and **Home** while already home take you back to the first page (Home also closes settings).
- The pin/unpin message now appears at the bottom, so it no longer covers the weather.
- The focus ring on the first favourite is no longer cut off at the left edge.
- The weather fades in when it arrives instead of popping in.
- Focus reliably starts on your first favourite.
- The "All apps" arrow bobs a few times and then rests, so the TV is not redrawing the screen constantly.
- All apps shows "Hold OK to pin", and small grey text is easier to read over bright photos.
- Updates now install over the previous version: builds are signed with one permanent key. (Uninstall once more before installing this version.)

## 1.1 (October 2026)

**A calmer home screen**
- The home screen now shows only the clock, the weather and your favourites. **All apps** waits one press below, and the grid slides up a page at a time with a smooth animation while the photo dims behind it.
- New weather widget beside the clock: current conditions, today's high and low, and your area. Choose °C, °F or Off in settings.
- App icons fill their tile with no see-through backing. Focus (or a pointer) adds a crisp white ring with a small gap, a lift shadow and a gentle bounce.
- Favourites slide into place when you pin or unpin one.
- A sharper, slimmer gear in a round button that turns when focused.
- Settings is now a floating card with grouped options, an accent switch and the weather unit.

## 1.0 (October 2026)

**README and screenshots**
- A README with install steps, remote controls and screenshots rendered from the app itself.

**Home screen**
- The whole home screen now scrolls as one page. Going down into **All apps** moves the clock and favourites out of the way, so the grid uses the full screen instead of a clipped strip at the bottom.
- Focus starts on your first favourite (or first app) instead of the settings button.
- Tiles lift, glow and get a white ring when focused, and draw above their neighbours.
- Pinning or unpinning shows a short confirmation, and focus stays in Favorites after you unpin one.
- A loading message while apps are read, and a hint on how to pin when Favorites is empty.
- Sharper app icons on 1080p TVs, and the date follows your language's own format.

**Settings**
- The panel slides out when closed, with grouped options and descriptions.
- A real on/off switch for the slideshow, and **Left** / **Right** to change how often the photo changes.

## Earlier

- Photo slideshow background, clock and date, settings pill and side panel.
- First version: favourites row and All apps grid for Android TV.

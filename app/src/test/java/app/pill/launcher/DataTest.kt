package app.pill.launcher

import androidx.test.core.app.ApplicationProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import androidx.compose.ui.graphics.toArgb
import java.io.File
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset

/**
 * The parsers and rules behind the football, weather and headlines widgets, checked
 * against real answers saved from each service (src/test/resources/data).
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DataTest {

    private fun data(name: String): String = javaClass.classLoader!!.getResource("data/$name")!!.readText()

    private val utc = ZoneId.of("UTC")

    /** Readable from the sofa: no text on the TV under 13 sp. */
    @Test
    fun textFloor() {
        // Any size written in sp (0.sp is letter spacing, not a size)
        val small = Regex("""(?<![\d.])()(\d+(\.\d+)?)\.sp""")
        val found = File("src/main/java/app/pill/launcher/ui").listFiles()!!.sortedBy { it.name }.flatMap { f ->
            f.readLines().withIndex().flatMap { (i, line) ->
                small.findAll(line).filter { it.groupValues[2].toDouble().let { v -> v > 0 && v < 13 } }.map { "${f.name}:${i + 1} ${it.value}" }.toList()
            }
        }
        assertTrue("Text under 13 sp: $found", found.isEmpty())
    }

    // ---- Football ----------------------------------------------------------------------

    @Test
    fun algeriaFixtures() {
        val f = parseFixtures(data("next-algeria.json"), data("last-algeria.json"), Instant.now())
        val next = f.next!!
        assertEquals("Algeria", next.ours.name)
        assertEquals("Togo", next.opponent.name)
        assertEquals("5520", next.leagueId)
        assertEquals("2027", next.season)
        assertEquals("Stade Nelson-Mandela", next.venue)
        assertEquals(Instant.parse("2026-11-11T17:00:00Z"), next.kickoff)
        val last = f.last!!
        assertEquals('W', last.outcome)
        assertEquals(2, last.ourScore)
        assertTrue(last.isFinished)
    }

    /** "Ours" follows the followed team, home or away. */
    @Test
    fun awayTeamPerspective() {
        val arsenal = Team("133604", "Arsenal")
        val f = parseFixtures(data("next-arsenal.json"), data("last-arsenal.json"), Instant.now(), arsenal)
        assertEquals("Arsenal", f.next!!.ours.name)
        assertEquals("Liverpool", f.next!!.opponent.name)
        assertEquals('W', f.last!!.outcome)
        assertNotNull("the crest comes from the feed", f.team.badge)
    }

    @Test
    fun teamSearchAndTable() {
        val hits = parseTeamSearch(data("search-mcalger.json"))
        assertEquals("MC Alger", hits.single().name)
        assertEquals("Algerian Ligue 1", hits.single().league)
        val table = parseTable(data("table-epl.json"))
        assertEquals(5, table.rows.size)
        assertEquals(1, table.rows.first().rank)
        assertEquals("4328", table.leagueId)
    }

    @Test
    fun localSearchIgnoresCaseAndAccents() {
        val teams = listOf(Team("1", "ES Sétif", league = "Algerian Ligue 1"), Team("2", "Arsenal", country = "England"), Team("3", "MC Alger"))
        assertEquals(listOf("ES Sétif"), searchTeams(teams, "setif").map { it.name })
        assertEquals(listOf("MC Alger", "ES Sétif"), searchTeams(teams, "alger").map { it.name })
        assertTrue(searchTeams(teams, "  ").isEmpty())
    }

    @Test
    fun followedTeamsKeepAlgeriaFirst() {
        assertEquals(listOf(Algeria), teamsFromJson(null))
        assertEquals(listOf(Algeria), teamsFromJson("not json"))
        val arsenal = Team("133604", "Arsenal", league = "English Premier League")
        val stored = teamsToJson(listOf(arsenal, Algeria))
        assertEquals(listOf(AlgeriaId, "133604"), teamsFromJson(stored).map { it.id })
        assertEquals("English Premier League", teamsFromJson(stored)[1].league)
        val many = (1..10).map { Team("$it", "Team $it") }
        assertEquals(MaxTeams, withAlgeriaFirst(many).size)
        assertTrue(withAlgeriaFirst(many).first().isAlgeria)
    }

    /** Saved layouts from before 2.5 name the football widget "Fennecs"; they still load. */
    @Test
    fun oldWidgetLayoutsLoad() {
        assertEquals(listOf(WidgetKind.Clock, WidgetKind.Weather, WidgetKind.Fennecs), parseWidgets("Clock,Weather,Fennecs"))
        assertEquals(listOf(WidgetKind.Headlines, WidgetKind.Clock), parseWidgets("Headlines,Gone,Clock"))
    }

    @Test
    fun settingsRoundTrip() {
        val store = SettingsStore(ApplicationProvider.getApplicationContext())
        val fresh = store.load()
        assertEquals(listOf(Algeria), fresh.teams)
        assertEquals(MatchDayMode.All, fresh.matchDay)
        assertEquals(NewsTopic.Defaults, fresh.newsTopics)
        val changed = fresh.copy(
            teams = listOf(Algeria, Team("139283", "MC Alger")),
            matchDay = MatchDayMode.AlgeriaOnly,
            newsTopics = setOf(NewsTopic.Russia, NewsTopic.Economy),
            widgets = listOf(WidgetKind.Clock, WidgetKind.Headlines),
        )
        store.save(changed)
        val loaded = store.load()
        assertEquals(changed.teams.map { it.id }, loaded.teams.map { it.id })
        assertEquals(changed.matchDay, loaded.matchDay)
        assertEquals(changed.newsTopics, loaded.newsTopics)
        assertEquals(changed.widgets, loaded.widgets)
    }

    // ---- Match day ---------------------------------------------------------------------

    private fun event(id: String, home: String, homeId: String, away: String, awayId: String, at: LocalDateTime, status: String = "NS", hs: Int? = null, aws: Int? = null) =
        """{"idEvent":"$id","strHomeTeam":"$home","idHomeTeam":"$homeId","strAwayTeam":"$away","idAwayTeam":"$awayId",""" +
            """"strLeague":"African Cup of Nations Qualifying","idLeague":"5520","strSeason":"2027","strTimestamp":"$at:00",""" +
            """"intHomeScore":${hs ?: "null"},"intAwayScore":${aws ?: "null"},"strStatus":"$status"}"""

    private fun algeriaAt(kickoff: LocalDateTime, status: String = "NS"): Fixtures =
        parseFixtures("""{"events":[${event("1", "Algeria", AlgeriaId, "Togo", "136484", kickoff, status)}]}""", """{"results":[]}""", Instant.now())

    @Test
    fun matchDayTimeline() {
        val kickoff = LocalDateTime.of(2026, 11, 11, 17, 0)
        val f = algeriaAt(kickoff)
        fun at(h: Int, m: Int = 0) = LocalDateTime.of(2026, 11, 11, h, m).toInstant(ZoneOffset.UTC)
        assertEquals(MatchPhase.None, matchPhase(f, LocalDateTime.of(2026, 11, 10, 20, 0).toInstant(ZoneOffset.UTC), utc))
        assertEquals(MatchPhase.Today, matchPhase(f, at(9), utc))
        assertEquals(MatchPhase.Today, matchPhase(f, at(16, 49), utc))
        assertEquals(MatchPhase.Soon, matchPhase(f, at(16, 50), utc))
        assertEquals(MatchPhase.Live, matchPhase(f, at(17, 30), utc))
        assertEquals(MatchPhase.None, matchPhase(algeriaAt(kickoff, "FT"), at(19), utc))
    }

    @Test
    fun kickoffBanner() {
        val kickoff = LocalDateTime.of(2026, 11, 11, 17, 0)
        val f = algeriaAt(kickoff)
        fun at(h: Int, m: Int) = LocalDateTime.of(2026, 11, 11, h, m).toInstant(ZoneOffset.UTC)
        assertNull(dueBanner(listOf(f), MatchDayMode.All, at(16, 49), emptySet()))
        val due = dueBanner(listOf(f), MatchDayMode.All, at(16, 51), emptySet())
        assertNotNull(due)
        assertEquals("Les Fennecs kick off in 9 minutes", bannerTitle(due!!.first, due.second, at(16, 51)))
        assertNotNull("a TV switched on just after kick-off still sees it", dueBanner(listOf(f), MatchDayMode.All, at(17, 3), emptySet()))
        assertNull(dueBanner(listOf(f), MatchDayMode.All, at(17, 6), emptySet()))
        assertNull("once dismissed it stays away", dueBanner(listOf(f), MatchDayMode.All, at(16, 55), setOf("1")))
        assertNull(dueBanner(listOf(f), MatchDayMode.Off, at(16, 55), emptySet()))
    }

    @Test
    fun algeriaOnlyMatchDay() {
        val kickoff = LocalDateTime.now(ZoneOffset.UTC).plusMinutes(5).withSecond(0).withNano(0)
        val club = Team("139283", "MC Alger")
        val clubDay = parseFixtures("""{"events":[${event("2", "MC Alger", club.id, "CRB", "1", kickoff)}]}""", "{}", Instant.now(), club)
        val quiet = algeriaAt(kickoff.plusDays(9))
        val now = Instant.now()
        assertNotNull(dueBanner(listOf(quiet, clubDay), MatchDayMode.All, now, emptySet()))
        assertNull(dueBanner(listOf(quiet, clubDay), MatchDayMode.AlgeriaOnly, now, emptySet()))
        // On a match day the card stays on the team that plays
        assertEquals(listOf(club.id), cardTeams(listOf(quiet, clubDay), MatchDayMode.All, now, utc).map { it.team.id })
        assertEquals(2, cardTeams(listOf(quiet, clubDay), MatchDayMode.AlgeriaOnly, now, utc).size)
        assertEquals("MC Alger kick off in 1 minute", bannerTitle(club, clubDay.next!!, kickoff.minusSeconds(40).toInstant(ZoneOffset.UTC)))
    }

    // ---- Weather -----------------------------------------------------------------------

    @Test
    fun openMeteoForecast() {
        val w = parseOpenMeteo(data("openmeteo.json"), "Lisbon", 38.7, -9.1, Instant.now())
        val f = w.forecast!!
        assertEquals(16.1, w.tempC, 0.01)
        assertEquals(12, f.hours.size)
        assertEquals(7, f.days.size)
        assertEquals(15.6, f.feelsLikeC!!, 0.01)
        assertEquals(68, f.humidity)
        assertEquals("N", compassPoint(f.windFromDeg!!))
        assertEquals(f.days.first().highC, w.highC, 0.01)
        assertTrue(f.days.all { it.highC >= it.lowC })
        assertEquals("Open-Meteo", f.source)
    }

    @Test
    fun metNorwayForecast() {
        val w = parseMetNorway(data("metno.json"), "Lisbon", 38.7, -9.1, Instant.now(), ZoneId.of("Europe/Lisbon"))
        val f = w.forecast!!
        assertEquals(18.6, w.tempC, 0.01)
        assertTrue(w.highC >= w.tempC && w.lowC <= w.tempC)
        assertEquals(24, f.hours.size)
        assertTrue(f.days.size in 5..7)
        assertTrue(f.days.all { it.highC >= it.lowC && it.rainMm != null })
        assertNull("MET Norway has no feels-like", f.feelsLikeC)
        assertEquals(10.4, f.windKmh!!, 0.1) // 2.9 m/s
        // Days follow each other without gaps
        f.days.zipWithNext { a, b -> assertEquals(a.date.plusDays(1), b.date) }
    }

    @Test
    fun compass() {
        assertEquals("N", compassPoint(350.0))
        assertEquals("NW", compassPoint(315.0))
        assertEquals("E", compassPoint(95.0))
        assertEquals("N", compassPoint(-10.0))
    }

    // ---- Headlines ---------------------------------------------------------------------

    @Test
    fun alJazeeraFeed() {
        val items = parseRss(data("aljazeera.xml"), NewsSource.AlJazeera)
        assertEquals(25, items.size)
        val first = items.first()
        assertTrue(first.title.startsWith("Patrick Stewart"))
        assertEquals("Stewart died in Los Angeles after living with Alzheimer's disease and Lewy body dementia.", first.summary)
        assertEquals("editorial", first.section)
        assertEquals(Instant.parse("2026-10-29T22:36:06Z"), first.published)
        assertTrue(items.any { it.section == "news" })
    }

    @Test
    fun rtFeed() {
        val items = parseRss(data("rt.xml"), NewsSource.RT)
        assertEquals(12, items.size)
        for (h in items) {
            assertFalse(h.summary, "<" in h.summary)
            assertFalse(h.summary, "Read Full Article" in h.summary)
            assertTrue(h.title.isNotBlank())
        }
        assertTrue(items.first().summary.startsWith("Binance is investigating"))
    }

    /** A stray character half-way through a feed keeps the stories before it. */
    @Test
    fun brokenFeedKeepsWhatItRead() {
        val xml = data("rt.xml")
        val cut = xml.indexOf("<item>", xml.indexOf("<item>", xml.indexOf("<item>") + 1) + 1)
        val broken = xml.substring(0, cut) + "<item><title>Broken & <here</title>"
        assertEquals(2, parseRss(broken, NewsSource.RT).size)
    }

    @Test
    fun topics() {
        val russia = parseRss(data("rt-russia.xml"), NewsSource.RT)
        assertTrue(russia.all { it.section == "russia" })
        val aj = parseRss(data("aljazeera.xml"), NewsSource.AlJazeera)
        val news = News(mapOf(NewsSource.RT to russia, NewsSource.AlJazeera to aj), emptyMap(), Instant.now())

        val picked = pickHeadlines(news, setOf(NewsTopic.Russia))
        assertTrue(picked.isNotEmpty())
        assertTrue(picked.all { it.topic == NewsTopic.Russia })

        // Newest first, across both sources
        val all = pickHeadlines(news, NewsTopic.entries.toSet(), limit = 50)
        val times = all.mapNotNull { it.headline.published }
        assertEquals(times.sortedDescending(), times)

        // Nothing matches: the newest stories, as top stories
        val none = pickHeadlines(News(mapOf(NewsSource.AlJazeera to aj.take(3)), emptyMap(), Instant.now()), setOf(NewsTopic.Algeria))
        assertTrue(none.isNotEmpty() && none.all { it.topic == null })

        val algeria = Headline("Algeria and Togo meet in AFCON qualifier", "https://www.aljazeera.com/sports/x", "", null, NewsSource.AlJazeera, "sports")
        assertEquals(NewsTopic.Algeria, pickHeadlines(News(mapOf(NewsSource.AlJazeera to listOf(algeria)), emptyMap(), Instant.now()), NewsTopic.entries.toSet()).single().topic)
        // Whole words only: "Unite" is not the UN, "Moscow" is Russia
        assertFalse(NewsTopic.World.matches(Headline("Unite for a cause", "", "", null, NewsSource.RT, null)))
        assertTrue(NewsTopic.Russia.matches(Headline("Talks in Moscow", "", "", null, NewsSource.AlJazeera, null)))
        assertTrue(NewsTopic.AfricaMiddleEast.matches(Headline("Moroccan fans", "", "", null, NewsSource.AlJazeera, null)))
    }

    @Test
    fun mirroredHeadlines() {
        val json = """{"items":[{"title":"A","link":"https://www.aljazeera.com/news/2026/1/1/a","summary":"S","published":"2026-10-29T22:36:06Z","section":""}]}"""
        val h = headlinesFromJson(json, NewsSource.AlJazeera).single()
        assertEquals("news", h.section)
        assertEquals(Instant.parse("2026-10-29T22:36:06Z"), h.published)
    }

    @Test
    fun ages() {
        val now = Instant.parse("2026-10-29T12:00:00Z")
        assertEquals("Just now", app.pill.launcher.ui.ageText(now.minusSeconds(20), now))
        assertEquals("12 min ago", app.pill.launcher.ui.ageText(now.minus(Duration.ofMinutes(12)), now))
        assertEquals("3 h ago", app.pill.launcher.ui.ageText(now.minus(Duration.ofHours(3)), now))
        assertEquals("Yesterday", app.pill.launcher.ui.ageText(now.minus(Duration.ofHours(30)), now))
    }

    @Test
    fun photoCaptionIsPlaceAndPhotographer() {
        assertEquals("Iceland, Gullfoss", placeOf("Iceland - 2017-02-22 - Gullfoss - 3684"))
        assertEquals("Lake Bled, Slovenia", placeOf("Lake_Bled, Slovenia (DSC 0412)"))
        val photo = parsePhotoFeed(
            """{"photos":[{"file":"a.jpg","title":"Iceland - 2017-02-22 - Gullfoss - 3684","artist":"Pierre-Selim Huard","license":"CC BY 4.0"}]}""",
        ).single()
        assertEquals("Iceland, Gullfoss · Pierre-Selim Huard", photo.caption)
        // The full credit, with the licence, stays for Settings
        assertEquals("Iceland - 2017-02-22 - Gullfoss - 3684 · Pierre-Selim Huard · CC BY 4.0 · Wikimedia Commons", photo.credit)
    }

    @Test
    fun clockPageOffsetsAndIslamicDate() {
        val here = java.time.ZonedDateTime.of(2026, 10, 30, 23, 30, 0, 0, ZoneId.of("Europe/Moscow"))
        fun at(zone: String) = here.withZoneSameInstant(ZoneId.of(zone))
        assertEquals("Same time", app.pill.launcher.ui.offsetText(here, at("Asia/Riyadh")))
        assertEquals("−3 h", app.pill.launcher.ui.offsetText(here, at("Europe/London")))
        assertEquals("+6 h, tomorrow", app.pill.launcher.ui.offsetText(here, at("Asia/Tokyo")))
        assertEquals("+2 h 30 min, tomorrow", app.pill.launcher.ui.offsetText(here, at("Asia/Kolkata")))
        // 1 Muharram 1448 fell in June 2026
        val hijri = app.pill.launcher.ui.hijriDate(java.time.LocalDate.of(2026, 10, 30), java.util.Locale.ENGLISH)
        assertNotNull(hijri)
        assertTrue(hijri!!, "1448" in hijri)
    }

    @Test
    fun wallpaperTintFollowsThePhotosColour() {
        fun px(vararg colors: Int) = IntArray(400) { colors[it % colors.size] }
        // A sunset: mostly orange, some dark ground. The tint is a soft orange
        val sunset = app.pill.launcher.ui.tintFromPixels(px(0xFFE07A20.toInt(), 0xFFE07A20.toInt(), 0xFF201810.toInt()))
        val hsv = FloatArray(3).also { android.graphics.Color.colorToHSV(sunset.toArgb(), it) }
        assertTrue("hue ${hsv[0]}", hsv[0] in 20f..40f)
        // Greys only (fog, snow): the neutral tint
        assertEquals(app.pill.launcher.ui.NeutralTint, app.pill.launcher.ui.tintFromPixels(px(0xFF808080.toInt(), 0xFFF0F0F0.toInt(), 0xFF101010.toInt())))
        // A little colour in a grey photo doesn't take over
        val mostlyGrey = IntArray(1000) { if (it < 5) 0xFF2060E0.toInt() else 0xFF7A7A7A.toInt() }
        assertEquals(app.pill.launcher.ui.NeutralTint, app.pill.launcher.ui.tintFromPixels(mostlyGrey))
    }

    // ---- 3.0: glass motion, the rail, All apps chips, the Internet page --------------------

    @Test
    fun glassMotionWavesInReadingOrder() {
        // Each step starts one step later, and every step is fully in by the end of the wave
        val at = 200f
        val steps = (0..9).map { app.pill.launcher.ui.waveProgress(at, it) }
        assertTrue("earlier steps lead: $steps", steps.zipWithNext().all { (a, b) -> a >= b })
        assertEquals(0f, app.pill.launcher.ui.waveProgress(0f, 3), 1e-3f)
        assertEquals(1f, app.pill.launcher.ui.waveProgress(app.pill.launcher.ui.Motion.RevealMs.toFloat(), 20), 1e-3f)
        // A long list stops waiting after the cap
        assertEquals(app.pill.launcher.ui.waveDelay(8), app.pill.launcher.ui.waveDelay(40))
        // One value drives a group: all in at 1, all out at 0, the first step leading
        for (step in 0..2) {
            assertEquals(1f, app.pill.launcher.ui.staggered(1f, step, 3), 0f)
            assertEquals(0f, app.pill.launcher.ui.staggered(0f, step, 3), 0f)
        }
        assertTrue(app.pill.launcher.ui.staggered(0.5f, 0, 3) > app.pill.launcher.ui.staggered(0.5f, 2, 3))
    }

    @Test
    fun appCategoriesForTheChips() {
        assertEquals(AppCategory.Games, categoryOf(-1, true, "Asphalt", "com.gameloft.asphalt"))
        assertEquals(AppCategory.Video, categoryOf(android.content.pm.ApplicationInfo.CATEGORY_VIDEO, false, "Anything", "a.b"))
        assertEquals(AppCategory.Music, categoryOf(android.content.pm.ApplicationInfo.CATEGORY_AUDIO, false, "Anything", "a.b"))
        assertEquals(AppCategory.Video, categoryOf(-1, false, "YouTube", "com.google.android.youtube.tv"))
        assertEquals(AppCategory.Video, categoryOf(-1, false, "Live TV", "app.example.livetv"))
        assertEquals(AppCategory.Music, categoryOf(-1, false, "Spotify", "com.spotify.tv.android"))
        assertEquals(AppCategory.Music, categoryOf(-1, false, "Radio", "app.example.radio"))
        // "tv" in a package alone doesn't make an app a video app
        assertEquals(AppCategory.Other, categoryOf(-1, false, "Settings", "com.android.tv.settings"))
        assertEquals(AppCategory.Other, categoryOf(-1, false, "Maps", "app.example.maps"))
    }

    @Test
    fun internetSpeedsInPlainWords() {
        // 10 MB in one second is 80 Mbps
        assertEquals(80.0, mbps(10_000_000, 1_000_000_000), 0.001)
        assertEquals(0.0, mbps(1000, 0), 0.0)
        assertEquals("Good for 4K streaming", speedVerdict(87.4))
        assertEquals("Good for HD streaming", speedVerdict(12.0))
        assertEquals("Fine for standard video", speedVerdict(5.0))
        assertEquals("Slow: video may stop to load", speedVerdict(1.5))
    }

    @Test
    fun greetingAndPlaces() {
        assertEquals("Good morning", app.pill.launcher.ui.greetingFor(8))
        assertEquals("Good afternoon", app.pill.launcher.ui.greetingFor(16))
        assertEquals("Good evening", app.pill.launcher.ui.greetingFor(20))
        assertEquals("Good night", app.pill.launcher.ui.greetingFor(2))
        assertEquals(listOf("1st", "2nd", "3rd", "4th", "11th", "12th", "13th", "21st", "22nd", "101st"), listOf(1, 2, 3, 4, 11, 12, 13, 21, 22, 101).map { app.pill.launcher.ui.ordinal(it) })
    }

    @Test
    fun widgetStackKeepsEachWidgetInOnePlace() {
        val base = LauncherSettings(widgets = listOf(WidgetKind.Clock, WidgetKind.Stack), stack = listOf(WidgetKind.Fennecs, WidgetKind.Headlines))
        assertEquals(setOf(WidgetKind.Clock, WidgetKind.Fennecs, WidgetKind.Headlines), base.activeWidgets())
        // Turning a stack widget on by itself takes it out of the stack
        val football = base.withRowToggled(WidgetKind.Fennecs)
        assertEquals(listOf(WidgetKind.Clock, WidgetKind.Stack, WidgetKind.Fennecs), football.widgets)
        assertEquals(listOf(WidgetKind.Headlines), football.stack)
        // Adding one to the stack takes it off the home screen
        val back = football.withStackToggled(WidgetKind.Fennecs)
        assertEquals(listOf(WidgetKind.Clock, WidgetKind.Stack), back.widgets)
        assertEquals(listOf(WidgetKind.Headlines, WidgetKind.Fennecs), back.stack)
        assertEquals(listOf(WidgetKind.Fennecs, WidgetKind.Headlines), back.withStackMoved(WidgetKind.Fennecs, -1).stack)
        assertEquals(back, back.withStackMoved(WidgetKind.Fennecs, 1))
        // A stack never holds itself, and the stack's widgets need data only while it is on
        assertEquals(back, back.withStackToggled(WidgetKind.Stack))
        assertEquals(listOf(WidgetKind.Clock, WidgetKind.Weather), parseStack("Clock,Stack,Clock,Weather,Nope"))
        assertEquals(setOf(WidgetKind.Clock), base.copy(widgets = listOf(WidgetKind.Clock)).activeWidgets())
    }

    @Test
    fun renamedAppsKeepTheirOwnName() {
        assertNull(cleanName("  ", "Cinema"))
        assertNull(cleanName("Cinema", "Cinema"))
        assertEquals("Films and series", cleanName("  Films   and series ", "Cinema"))
        assertEquals(MaxNameLength, cleanName("x".repeat(80), "Cinema")!!.length)
        val names = mapOf("app.films" to "Films")
        assertEquals(names, namesFromJson(namesToJson(names)))
        assertEquals(emptyMap<String, String>(), namesFromJson("not json"))
    }

    @Test
    fun letterStripDimsLettersThatLeadNowhere() {
        val labels = listOf("Music", "Maps", "Cinema")
        assertEquals(setOf('u', 'a'), nextLetters(labels, "m"))
        // Anywhere in a name, as search matches
        assertEquals(setOf('n'), nextLetters(labels, "ci"))
        assertEquals(emptySet<Char>(), nextLetters(labels, "zz"))
        assertTrue('c' in nextLetters(labels, ""))
    }

    @Test
    fun updatesFromGitHubReleases() {
        assertTrue(isNewer("3.1", "3.0"))
        assertTrue(isNewer("3.10", "3.9"))
        assertTrue(isNewer("4", "3.9"))
        assertFalse(isNewer("3.0", "3.0"))
        assertFalse(isNewer("2.9", "3.0"))
        val json = """{"name":"Pill Launcher 3.1 (latest)","body":"Install with Downloader\n\n## 3.1 (November 2026)\n\n- **Widget stack**: several widgets in one place.\n- Rename apps in the launcher.\n- Search with a strip of `letters`.\n- Fourth\n\n## 3.0\n- old",""" +
            """"assets":[{"name":"launcher.apk","browser_download_url":"https://x/launcher.apk","size":1},""" +
            """{"name":"pill-launcher-3.1.apk","browser_download_url":"https://x/pill-launcher-3.1.apk","size":9100000}]}"""
        val release = parseRelease(json)!!
        assertEquals("3.1", release.version)
        assertEquals("https://x/pill-launcher-3.1.apk", release.apkUrl)
        assertEquals(listOf("Widget stack: several widgets in one place.", "Rename apps in the launcher.", "Search with a strip of letters."), release.notes)
        assertNull(parseRelease("""{"assets":[{"name":"launcher.apk","browser_download_url":"u"}]}"""))
    }

    private fun liveMatch(us: Int?, them: Int?, status: String, kickoff: Instant, opponent: String = "Togo") = Match(
        id = "77", home = Side(AlgeriaId, "Algeria", null), away = Side("136484", opponent, null), homeScore = us, awayScore = them,
        competition = "African Cup of Nations Qualifying", leagueId = null, season = null, kickoff = kickoff, status = status, venue = null, teamId = AlgeriaId,
    )

    @Test
    fun goalsAndWinsBetweenFetches() {
        val now = Instant.parse("2026-11-01T18:10:00Z")
        val kickoff = Instant.parse("2026-11-01T17:00:00Z")
        fun f(m: Match, at: Instant = now) = listOf(Fixtures(Algeria, m.takeIf { !it.isFinished }, m.takeIf { it.isFinished }, at))
        val goal = footballMoments(f(liveMatch(0, 0, "2H", kickoff)), f(liveMatch(1, 0, "2H", kickoff)), now).single()
        assertEquals(MomentKind.Goal, goal.kind)
        assertEquals(56, goal.minute)
        assertEquals("Goal · Algeria 56'", momentText(goal, compact = false))
        assertEquals("Goal · 56'", momentText(goal, compact = true))
        // The other side scoring is no moment; nor is the first load
        assertTrue(footballMoments(f(liveMatch(1, 0, "2H", kickoff)), f(liveMatch(1, 1, "2H", kickoff)), now).isEmpty())
        assertTrue(footballMoments(f(liveMatch(0, 0, "2H", kickoff), Instant.EPOCH), f(liveMatch(1, 0, "2H", kickoff)), now).isEmpty())
        // Full time with Algeria ahead is a win, once
        val win = footballMoments(f(liveMatch(2, 1, "2H", kickoff)), f(liveMatch(2, 1, "FT", kickoff)), now).single()
        assertEquals(MomentKind.Win, win.kind)
        assertEquals("Algeria win 2–1", momentText(win, compact = false))
        assertTrue(footballMoments(f(liveMatch(2, 1, "FT", kickoff)), f(liveMatch(2, 1, "FT", kickoff)), now).isEmpty())
        // The minute from kick-off: first half, half-time, second half
        assertEquals(30, matchMinute(liveMatch(0, 0, "1H", kickoff), kickoff.plusSeconds(29 * 60)))
        assertEquals(45, matchMinute(liveMatch(0, 0, "HT", kickoff), kickoff.plusSeconds(52 * 60)))
        assertEquals(90, matchMinute(liveMatch(0, 0, "2H", kickoff), kickoff.plusSeconds(130 * 60)))
        assertNull(matchMinute(liveMatch(0, 0, "NS", kickoff), kickoff.minusSeconds(60)))
    }

    // Notifications

    @Test
    fun noticesNewestFirstWithoutOldOnesAndReplacingTheirOwn() {
        val now = Instant.parse("2026-11-02T12:00:00Z")
        var list = emptyList<Notice>()
        list = withNotice(list, Notice("a", NoticeKind.File, "a", "", now.minusSeconds(3600)), now)
        list = withNotice(list, Notice("b", NoticeKind.File, "b", "", now), now)
        list = withNotice(list, Notice("old", NoticeKind.File, "old", "", now.minus(Duration.ofDays(8))), now)
        list = withNotice(list, Notice("a", NoticeKind.File, "a again", "", now.minusSeconds(60)), now)
        assertEquals(listOf("b", "a"), list.map { it.id })
        assertEquals("a again", list[1].title)
        repeat(50) { list = withNotice(list, Notice("n$it", NoticeKind.File, "", "", now.minusSeconds(it.toLong())), now) }
        assertEquals(MaxNotices, list.size)
    }

    @Test
    fun noticesSurviveBeingSaved() {
        val n = Notice("file:x", NoticeKind.File, "x.jpg arrived", "3 MB", Instant.ofEpochMilli(1_700_000_000_000), target = "x.jpg")
        val app = Notice("app:k", NoticeKind.App, "Title", "Text", Instant.ofEpochMilli(1_700_000_100_000), pkg = "com.example")
        assertEquals(listOf(n, app), noticesFromJson(noticesToJson(listOf(n, app))))
        assertEquals(emptyList<Notice>(), noticesFromJson("not json"))
    }

    @Test
    fun noticeAgesReadNaturally() {
        val now = Instant.parse("2026-11-02T12:00:00Z")
        assertEquals("now", noticeAge(now.minusSeconds(20), now, utc))
        assertEquals("5 min", noticeAge(now.minusSeconds(300), now, utc))
        assertEquals("2 h", noticeAge(now.minusSeconds(7300), now, utc))
        assertEquals("Oct 20", noticeAge(Instant.parse("2026-10-20T08:00:00Z"), now, utc))
    }

    @Test
    fun anUpdateIsANoticeUntilPutOff() {
        val now = Instant.now()
        val release = Release("3.4", "https://example.com/pill-launcher-3.4.apk", 1, listOf("Something new"))
        val ready = updateNotice(UpdateState(UpdatePhase.Available, release), null, now)
        assertEquals("Pill Launcher 3.4 is ready", ready?.title)
        assertEquals("Something new", ready?.text)
        assertNull(updateNotice(UpdateState(UpdatePhase.Available, release), "3.4", now))
        assertEquals("Downloading Pill Launcher 3.4", updateNotice(UpdateState(UpdatePhase.Downloading, release, progress = 0.5f), "3.4", now)?.title)
        assertNull(updateNotice(UpdateState(UpdatePhase.UpToDate), null, now))
        assertEquals("Updated to 3.4", updatedNotice("3.4", listOf("One", "Two", "Three"), now).title)
        assertEquals("One · Two", updatedNotice("3.4", listOf("One", "Two", "Three"), now).text)
    }

    @Test
    fun theConnectionSaysHowLongItWasGone() {
        val since = Instant.parse("2026-11-02T12:00:00Z")
        assertEquals("The connection dropped for 4 min", backOnlineNotice(since, since.plusSeconds(4 * 60 + 10)).text)
        assertEquals("The connection dropped for 1 h 5 min", backOnlineNotice(since, since.plusSeconds(65 * 60)).text)
    }

    // Files

    @Test
    fun fileSizesAndKinds() {
        assertEquals("3.4 MB", fileSize(3_400_000))
        assertEquals("212 MB", fileSize(212_000_000))
        assertEquals("1.2 GB", fileSize(1_200_000_000))
        assertEquals("900 B", fileSize(900))
        assertEquals(FileKind.Photo, fileKind("IMG_001.JPG"))
        assertEquals(FileKind.Video, fileKind("match.mkv"))
        assertEquals(FileKind.App, fileKind("kinopub-2.4.apk"))
        assertEquals(FileKind.Document, fileKind("manual.pdf"))
        assertEquals(FileKind.Document, fileKind("README"))
    }

    @Test
    fun receivedNamesAreSafeAndNeverOverwrite() {
        assertEquals("passwd", safeFileName("../../etc/passwd"))
        assertEquals("My photo.jpg", safeFileName("C:\\Users\\me\\My photo?.jpg"))
        assertEquals("file", safeFileName(".."))
        assertEquals("file", safeFileName(null))
        val taken = setOf("a.jpg", "a (2).jpg", "notes")
        assertEquals("a (3).jpg", uniqueFileName("a.jpg") { it in taken })
        assertEquals("notes (2)", uniqueFileName("notes") { it in taken })
        assertEquals("b.jpg", uniqueFileName("b.jpg") { it in taken })
    }

    @Test
    fun sendersAndTheHomeNetwork() {
        assertEquals("an iPhone", senderOf("Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X)"))
        assertEquals("an Android phone", senderOf("Mozilla/5.0 (Linux; Android 14; Pixel 8) Mobile Safari/537.36"))
        assertEquals("a computer", senderOf("Mozilla/5.0 (Windows NT 10.0; Win64; x64)"))
        assertTrue(isHomeNetwork(java.net.InetAddress.getByName("192.168.1.20")))
        assertTrue(isHomeNetwork(java.net.InetAddress.getByName("10.0.0.7")))
        assertTrue(isHomeNetwork(java.net.InetAddress.getByName("fd12:3456::1")))
        assertFalse(isHomeNetwork(java.net.InetAddress.getByName("8.8.8.8")))
        assertTrue(FileShare.newCode().let { it.length == 6 && it.all(Char::isDigit) })
        assertEquals(32, FileShare.newKey().length)
        assertEquals("iPhone", deviceName("Mozilla/5.0 (iPhone; CPU iPhone OS 17_0 like Mac OS X)"))
        assertEquals("Computer", deviceName("Mozilla/5.0 (Windows NT 10.0; Win64; x64)"))
    }

    @Test
    fun twoCrashesInAMinuteMeanSafeMode() {
        val now = 1_000_000L
        assertFalse(shouldStartSafe(emptyList(), now))
        assertFalse(shouldStartSafe(listOf(now - 5_000), now))
        assertTrue(shouldStartSafe(listOf(now - 40_000, now - 5_000), now))
        assertFalse("crashes long ago don't count", shouldStartSafe(listOf(now - 600_000, now - 500_000), now))
    }

    @Test
    fun privateNotificationsCanHideTheirText() {
        val n = Notice("app:1", NoticeKind.App, "Sara", "See you at 8", Instant.EPOCH, pkg = "org.telegram", isPrivate = true)
        assertEquals("New notification", shownNotice(n, hide = true).title)
        assertEquals("", shownNotice(n, hide = true).text)
        assertEquals(n, shownNotice(n, hide = false))
        val open = n.copy(isPrivate = false)
        assertEquals(open, shownNotice(open, hide = true))
    }

    /** MAWAQIT's answer as an object of times, with iqama as offsets and as a clock time. */
    @Test
    fun prayerTimesFromMawaqit() {
        val at = Instant.parse("2026-11-03T08:00:00Z")
        val day = java.time.LocalDate.of(2026, 11, 3)
        val t = parsePrayerTimes(data("mawaqit.json"), at, day)
        assertEquals("Moscow Cathedral Mosque", t.mosque)
        assertEquals(listOf("05:15", "13:30", "16:45", "19:15", "20:30"), t.list.map { it.second.toString() })
        assertEquals("06:42", t.shuruq.toString())
        assertEquals("05:35", t.iqama.getValue(Prayer.Fajr).toString())
        assertEquals("20:45", t.iqama.getValue(Prayer.Isha).toString())
        assertFalse(t.fromCache)

        // The other shape the community API has used: a list of five, and the mosque under "name"
        val list = parsePrayerTimes("""{"name":"Al Noor","times":["5:15","13:30","16:45","19:15","20:30"],"shuruq":"06:42"}""", at, day)
        assertEquals("Al Noor", list.mosque)
        assertEquals("05:15", list.times.getValue(Prayer.Fajr).toString())
        assertEquals("06:42", list.shuruq.toString())
        // Six put sunrise second
        val six = parsePrayerTimes("""{"times":["05:15","06:42","13:30","16:45","19:15","20:30"]}""", at, day, fallbackName = "my-mosque")
        assertEquals("my-mosque", six.mosque)
        assertEquals("13:30", six.times.getValue(Prayer.Dhuhr).toString())
        assertEquals("06:42", six.shuruq.toString())

        // The prayer-times endpoint as the community API answers: flat, MAWAQIT's own names, no mosque
        val flat = parsePrayerTimes("""{"fajr":"06:01","sunrise":"07:55","dohr":"12:14","asr":"13:49","maghreb":"16:22","icha":"18:07"}""", at, day, fallbackName = mosqueName("moscow-cathedral-mosque"))
        assertEquals("Moscow Cathedral Mosque", flat.mosque)
        assertEquals(listOf("06:01", "12:14", "13:49", "16:22", "18:07"), flat.list.map { it.second.toString() })
        assertEquals("07:55", flat.shuruq.toString())
        // The mosque's page data, wrapped in rawdata: the name, the five, shuruq, and today's iqama from the year's calendar
        val iqamaYear = (1..12).joinToString(",", "[", "]") { m -> if (m == 11) """{"3":["+20","+10","+10","+5","+15"]}""" else "{}" }
        val raw = parsePrayerTimes("""{"rawdata":{"name":"Al Noor","times":["06:01","12:14","13:49","16:22","18:07"],"shuruq":"07:55","iqamaCalendar":$iqamaYear}}""", at, day)
        assertEquals("Al Noor", raw.mosque)
        assertEquals("16:22", raw.times.getValue(Prayer.Maghrib).toString())
        assertEquals("07:55", raw.shuruq.toString())
        assertEquals("06:21", raw.iqama.getValue(Prayer.Fajr).toString())
        assertEquals("18:22", raw.iqama.getValue(Prayer.Isha).toString())
        // Another day of the year has no iqama in this calendar
        assertTrue(parsePrayerTimes("""{"rawdata":{"times":["06:01","12:14","13:49","16:22","18:07"],"iqamaCalendar":$iqamaYear}}""", at, day.plusDays(1)).iqama.isEmpty())

        // Missing or unreadable entries are left out; no prayers at all is an error
        val partial = parsePrayerTimes("""{"mosque":"X","times":{"fajr":"05:15","dhuhr":"noon","isha":null}}""", at, day)
        assertEquals(listOf(Prayer.Fajr), partial.list.map { it.first })
        assertTrue(partial.iqama.isEmpty())
        assertTrue(runCatching { parsePrayerTimes("""{"mosque":"X","times":{}}""", at, day) }.isFailure)
        assertTrue(runCatching { parsePrayerTimes("not json", at, day) }.isFailure)
        assertTrue(runCatching { parsePrayerTimes("", at, day) }.isFailure)
    }

    /** The next prayer follows the clock round the day, then on to tomorrow's Fajr. */
    @Test
    fun nextPrayerAndCountdown() {
        val day = java.time.LocalDate.of(2026, 11, 3)
        val t = parsePrayerTimes(data("mawaqit.json"), Instant.EPOCH, day)
        val zone = ZoneId.of("Europe/Moscow")
        fun at(h: Int, m: Int) = java.time.ZonedDateTime.of(day, java.time.LocalTime.of(h, m), zone)
        val morning = nextPrayer(t, at(8, 0))!!
        assertEquals(Prayer.Dhuhr, morning.prayer)
        assertFalse(morning.tomorrow)
        assertEquals("in 5 h 30 min", untilText(morning.at, at(8, 0)))
        val evening = nextPrayer(t, at(18, 33))!!
        assertEquals(Prayer.Maghrib, evening.prayer)
        assertEquals("in 42 min", untilText(evening.at, at(18, 33)))
        assertEquals("now", untilText(evening.at, at(19, 15)))
        // On the dot still counts as next
        assertEquals(Prayer.Isha, nextPrayer(t, at(20, 30))!!.prayer)
        val night = nextPrayer(t, at(23, 0))!!
        assertEquals(Prayer.Fajr, night.prayer)
        assertTrue(night.tomorrow)
        assertEquals(day.plusDays(1), night.at.toLocalDate())
        assertNull(nextPrayer(t.copy(times = emptyMap()), at(8, 0)))
    }

    /** What's typed for the mosque and the API is tidied; the saved copy is kept per mosque. */
    @Test
    fun prayerSettingsAndCache() {
        assertEquals("grande-mosquee-de-paris", cleanMosqueSlug("  https://mawaqit.net/fr/grande-mosquee-de-paris?x=1 "))
        assertEquals("al-noor_2", cleanMosqueSlug("Al-Noor_2"))
        assertEquals("grande-mosquee-de-paris", cleanMosqueSlug("mawaqit.net/fr/grande-mosquee-de-paris/"))
        assertEquals("Grande Mosquee De Paris", mosqueName("grande-mosquee-de-paris"))
        assertEquals(DefaultPrayerApi, cleanPrayerApi("   "))
        assertEquals(DefaultPrayerApi, cleanPrayerApi("mawaqit"))
        assertEquals("https://example.org/api", cleanPrayerApi("https://example.org/api/"))

        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val zone = ZoneId.of("Europe/Moscow")
        val source = PrayerSource(context, zone, site = "http://127.0.0.1:9")
        assertNull(source.cached("my-mosque"))
        // A fetch that can't reach anything fails, naming the reasons, and leaves no cache
        val failed = source.fetch("http://127.0.0.1:9", "my-mosque")
        assertTrue(failed.isFailure)
        assertTrue(failed.exceptionOrNull()!!.message!!, failed.exceptionOrNull()!!.message!!.contains("mawaqit.net: ConnectException; API: ConnectException; API times: ConnectException"))
        assertNull(source.cached("my-mosque"))
        assertTrue(source.fetch(DefaultPrayerApi, "").isFailure)
        // Saved answers come back marked, and only for their own mosque
        context.getSharedPreferences("prayers", android.content.Context.MODE_PRIVATE).edit()
            .putString("slug", "my-mosque").putString("body", data("mawaqit.json")).putLong("at", 1_700_000_000_000L).putString("date", "2026-11-02").apply()
        val saved = source.cached("my-mosque")!!
        assertTrue(saved.fromCache)
        assertEquals(java.time.LocalDate.of(2026, 11, 2), saved.forDate)
        assertNull(source.cached("other-mosque"))
        // After a good fetch the next one is just past midnight
        val wait = source.untilNextDay(java.time.ZonedDateTime.of(2026, 11, 3, 22, 0, 0, 0, zone))
        assertTrue(wait.toMinutes() in 120..121)
    }

    @Test
    fun prayerSettingsRoundTrip() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val store = SettingsStore(context)
        store.save(LauncherSettings(mosque = "my-mosque", prayerApi = "https://example.org/v1", widgets = listOf(WidgetKind.Clock, WidgetKind.Prayers)))
        val loaded = store.load()
        assertEquals("my-mosque", loaded.mosque)
        assertEquals("https://example.org/v1", loaded.prayerApi)
        assertEquals(listOf(WidgetKind.Clock, WidgetKind.Prayers), loaded.widgets)
    }

    /** A town found by name: Open-Meteo's place search, down to small towns such as Beni Saf. */
    @Test
    fun placesFromTheSearch() {
        val found = parsePlaces(data("geocoding-beni-saf.json"))
        // The entry without coordinates is skipped
        assertEquals(1, found.size)
        val beniSaf = found.single()
        assertEquals("Beni Saf", beniSaf.name)
        assertEquals("Beni Saf, Aïn Témouchent, Algeria", beniSaf.label)
        assertEquals(35.30099, beniSaf.lat, 1e-6)
        assertEquals(-1.38226, beniSaf.lon, 1e-6)
        // Nothing matched: the answer has no results at all
        assertTrue(parsePlaces("""{"generationtime_ms":0.2}""").isEmpty())
        assertTrue(runCatching { parsePlaces("not json") }.isFailure)
        // Saved and read back with the settings
        assertEquals(beniSaf, placeFromJson(placeToJson(beniSaf)))
        assertNull(placeFromJson(null))
        assertNull(placeFromJson("""{"name":"x","lat":95,"lon":0}"""))
    }

    /** Coordinates typed in are a place of their own; anything else is searched for. */
    @Test
    fun coordinatesAsAPlace() {
        val p = coordinatesPlace(" 35.30, -1.38 ")!!
        assertEquals(35.30, p.lat, 1e-9)
        assertEquals(-1.38, p.lon, 1e-9)
        assertEquals("35.300, -1.380", p.name)
        assertEquals(listOf(p), searchPlaces("35.30 -1.38"))
        assertNull(coordinatesPlace("Beni Saf"))
        assertNull(coordinatesPlace("95, 10"))
        assertNull(coordinatesPlace("35.3, 190"))
        assertTrue(searchPlaces("B").isEmpty())
    }

    /** The saved reading belongs to the place it was fetched for. */
    @Test
    fun weatherCacheFollowsThePlace() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val beniSaf = parsePlaces(data("geocoding-beni-saf.json")).single()
        val prefs = context.getSharedPreferences("weather", android.content.Context.MODE_PRIVATE)
        // A reading saved before places existed counts as the approximate location's
        prefs.edit().putString("service", "open-meteo").putString("body", data("openmeteo.json")).putLong("at", 1_700_000_000_000L)
            .putString("place", "Oran").putFloat("lat", 35.7f).putFloat("lon", -0.6f).apply()
        val source = WeatherSource(context)
        assertEquals("Oran", source.cached()!!.place)
        assertNull(source.cached(beniSaf))
        prefs.edit().putString("for", beniSaf.key).putString("place", "Beni Saf").apply()
        assertEquals("Beni Saf", source.cached(beniSaf)!!.place)
        assertNull(source.cached())

        val store = SettingsStore(context)
        store.save(LauncherSettings(weatherPlace = beniSaf))
        assertEquals(beniSaf, store.load().weatherPlace)
        store.save(LauncherSettings(weatherPlace = null))
        assertNull(store.load().weatherPlace)
    }

    /** A mosque address MAWAQIT doesn't know says so plainly, with when it was checked. */
    @Test
    fun aMosqueThatIsNotThere() {
        // A stand-in for the API that knows no mosque: every request gets 404
        val server = java.net.ServerSocket(0, 8, java.net.InetAddress.getByName("127.0.0.1"))
        Thread {
            while (!server.isClosed) {
                val c = runCatching { server.accept() }.getOrNull() ?: break
                c.use {
                    val input = it.getInputStream().bufferedReader()
                    while (input.readLine().orEmpty().isNotEmpty()) Unit
                    it.getOutputStream().write("HTTP/1.1 404 Not Found\r\nContent-Length: 0\r\nConnection: close\r\n\r\n".toByteArray())
                }
            }
        }.apply { isDaemon = true }.start()
        try {
            val context = ApplicationProvider.getApplicationContext<android.content.Context>()
            val failed = PrayerSource(context, site = "http://127.0.0.1:${server.localPort}").fetch("http://127.0.0.1:${server.localPort}/api/v1", "benisaf")
            val error = failed.exceptionOrNull()!!
            assertTrue(error.toString(), error is NoSuchMosque)
            assertEquals("MAWAQIT has no mosque “benisaf”. Type its ID (the number at the bottom left of its MAWAQIT screen) or the end of its mawaqit.net address · checked 12:31", prayerProblem(error, "12:31"))
            assertEquals("Can't get the times (SocketTimeoutException) · checked 12:31", prayerProblem(java.io.IOException(java.net.SocketTimeoutException()), "12:31"))
            assertEquals("Can't get the times (mawaqit.net: HTTP 403; API: HTTP 500) · checked 12:31", prayerProblem(java.io.IOException("mawaqit.net: HTTP 403; API: HTTP 500"), "12:31"))
        } finally {
            server.close()
        }
    }

    /** A mosque's MAWAQIT page carries its data as `confData`; it is taken whole, braces in strings and all. */
    @Test
    fun mosqueDataFromItsPage() {
        val page = """<html><script>var x = 1;</script><script>
            let confData = {"name":"مسجد عبادة بن الصّامت","label":"Beni Saf { ; }","times":["06:12","12:49","15:47","18:11","19:31"],"shuruq":"07:38","iqamaCalendar":[{},{},{},{},{},{},{},{},{},{},{"4":["+20","+10","+10","+5","+10"]},{}],"note":"a \"quoted\" } brace"};
            var other = {};</script></html>"""
        val json = confDataIn(page)
        assertTrue(json.endsWith("brace\"}"))
        val t = parsePrayerTimes(json, Instant.EPOCH, java.time.LocalDate.of(2026, 11, 4))
        assertEquals("مسجد عبادة بن الصّامت", t.mosque)
        assertEquals(listOf("06:12", "12:49", "15:47", "18:11", "19:31"), t.list.map { it.second.toString() })
        assertEquals("07:38", t.shuruq.toString())
        assertEquals("12:59", t.iqama.getValue(Prayer.Dhuhr).toString())
        assertTrue(runCatching { confDataIn("<html>No mosque here</html>") }.isFailure)
        assertTrue(runCatching { confDataIn("var confData = {\"times\": [") }.isFailure)
    }

    /** A mosque ID (as its MAWAQIT screen shows it) or an address, typed any way, is tidied. */
    @Test
    fun mosqueIdsAndAddresses() {
        assertEquals("1234", cleanMosqueSlug("1234"))
        assertEquals("1234", cleanMosqueSlug(" ID 1234 "))
        assertEquals("1234", cleanMosqueSlug("id:1234"))
        assertEquals("obada-benisaf", cleanMosqueSlug("https://mawaqit.net/en/obada-benisaf"))
        assertEquals("Mosque 1234", mosqueName("1234"))
    }

    /** By ID the times come from the mosque's page on MAWAQIT itself; the community API is only a fallback. */
    @Test
    fun timesByMosqueId() {
        val asked = java.util.Collections.synchronizedList(ArrayList<String>())
        val page = """<html><script>var confData = {"name":"Obada","times":["06:12","12:49","15:47","18:11","19:31"],"shuruq":"07:38"};</script></html>"""
        val server = java.net.ServerSocket(0, 8, java.net.InetAddress.getByName("127.0.0.1"))
        Thread {
            while (!server.isClosed) {
                val c = runCatching { server.accept() }.getOrNull() ?: break
                c.use {
                    val input = it.getInputStream().bufferedReader()
                    val path = input.readLine().orEmpty().split(' ').getOrElse(1) { "" }
                    asked += path
                    while (input.readLine().orEmpty().isNotEmpty()) Unit
                    val body = if (path == "/fr/id/4321") page.toByteArray() else ByteArray(0)
                    val status = if (path == "/fr/id/4321") "200 OK" else "404 Not Found"
                    it.getOutputStream().write("HTTP/1.1 $status\r\nContent-Type: text/html; charset=utf-8\r\nContent-Length: ${body.size}\r\nConnection: close\r\n\r\n".toByteArray() + body)
                }
            }
        }.apply { isDaemon = true }.start()
        try {
            val context = ApplicationProvider.getApplicationContext<android.content.Context>()
            val base = "http://127.0.0.1:${server.localPort}"
            val source = PrayerSource(context, site = base)
            val t = source.fetch("$base/api/v1", "4321").getOrThrow()
            assertEquals("Obada", t.mosque)
            assertEquals("18:11", t.times.getValue(Prayer.Maghrib).toString())
            assertEquals(listOf("/fr/id/4321"), asked.toList())
            // Saved for next time, under the ID
            assertEquals("Obada", source.cached("4321")!!.mosque)
            // An ID MAWAQIT doesn't know: every source says "not found"
            assertTrue(source.fetch("$base/api/v1", "999").exceptionOrNull() is NoSuchMosque)
            assertEquals(listOf("/fr/id/4321", "/fr/id/999"), asked.toList())
        } finally {
            server.close()
        }
    }

    /** By use: the most opened first, the runner-up last, the rest in their own order. */
    @Test
    fun favouritesByUse() {
        val pins = listOf("a", "b", "c", "d", "e")
        assertEquals(listOf("c", "a", "b", "e", "d"), orderByUse(pins, mapOf("c" to 9, "d" to 4, "a" to 1)))
        // Nothing opened yet, or too few to reorder: as placed
        assertEquals(pins, orderByUse(pins, emptyMap()))
        assertEquals(listOf("a", "b"), orderByUse(listOf("a", "b"), mapOf("b" to 3)))
        // Only one ever opened: it goes first, nothing is put last
        assertEquals(listOf("d", "a", "b", "c", "e"), orderByUse(pins, mapOf("d" to 2)))
        // A tie goes to the one placed earlier
        assertEquals(listOf("b", "a", "c", "e", "d"), orderByUse(pins, mapOf("d" to 5, "b" to 5)))
        // Counts survive storage, junk is skipped
        assertEquals(mapOf("a" to 3, "b" to 1), usesFromStored(usesToStored(mapOf("a" to 3, "b" to 1)) + ",bad,=4,c=x"))
    }

    /** Search takes names however they're typed: accents, case and hyphens aside, and one slip in a longer word. */
    @Test
    fun forgivingSearch() {
        assertTrue(matchesQuery("Aïn Témouchent", "ain tem"))
        assertTrue(matchesQuery("Béni-Saf", "beni saf"))
        assertFalse(matchesQuery("Netflix", "netflx"))
        assertTrue(nearlyMatches("Netflix", "netflx"))
        assertTrue(nearlyMatches("Spotify", "spotfy"))
        assertFalse(nearlyMatches("Netflix", "ntx"))
        assertFalse(nearlyMatches("Music", "photos"))
        assertTrue(oneEditApart("cinema", "cinemas"))
        assertFalse(oneEditApart("cinema", "kinemas"))
        assertTrue('e' in nextLetters(listOf("Télé"), "t"))
    }

    /** Recent mosques: newest first, no repeats, four at most, and they survive storage. */
    @Test
    fun recentMosques() {
        var recent = emptyList<Pair<String, String>>()
        for (id in listOf("1", "2", "3", "4", "5")) recent = withRecentMosque(recent, id, "Mosque $id")
        recent = withRecentMosque(recent, "3", "Mosque Three")
        assertEquals(listOf("3", "5", "4", "2"), recent.map { it.first })
        assertEquals("Mosque Three", recent.first().second)
        assertEquals(recent, recentMosquesFromStored(recentMosquesToStored(recent)))
        assertEquals(emptyList<Pair<String, String>>(), recentMosquesFromStored(null))
    }

    /** OpenStreetMap's place search, the fallback for small towns: name, region, country and position. */
    @Test
    fun osmPlaces() {
        val body = """[
            {"lat":"35.3009","lon":"-1.3822","name":"Beni Saf","display_name":"Beni Saf, Aïn Témouchent, Algeria",
             "address":{"town":"Beni Saf","state":"Aïn Témouchent","country":"Algeria"}},
            {"lat":"35.30","lon":"-1.38","name":"","address":{"village":"Sidi Safi","state":"Aïn Témouchent","country":"Algeria"}},
            {"lat":"x","lon":"1"}
        ]"""
        val places = parseOsmPlaces(body)
        assertEquals(2, places.size)
        assertEquals("Beni Saf, Aïn Témouchent, Algeria", places[0].label)
        assertEquals(35.3009, places[0].lat, 1e-6)
        assertEquals("Sidi Safi", places[1].name)
    }

    /**
     * With no town chosen, the weather goes by the mosque's spot: MAWAQIT's page says where
     * the mosque is, and the town's name comes from the mosque's own until it is looked up.
     */
    @Test
    fun weatherAroundTheMosque() {
        val at = Instant.parse("2026-11-10T12:00:00Z")
        val day = at.atZone(ZoneOffset.UTC).toLocalDate()
        val times = parsePrayerTimes(
            """{"name":"مسجد عبادة بن الصّامت - بني-صاف","latitude":35.300411322943,"longitude":-1.378871309123,"times":["06:08","12:49","15:43","18:06","19:25"]}""",
            at, day,
        )
        val spot = times.spot!!
        assertEquals(35.3004, spot.lat, 1e-4)
        assertEquals(-1.3789, spot.lon, 1e-4)
        assertEquals("بني-صاف", spot.name)
        // No coordinates, or MAWAQIT's 0, 0 for a mosque it can't place: no spot
        assertNull(parsePrayerTimes("""{"name":"Al Noor","times":["06:08","12:49","15:43","18:06","19:25"]}""", at, day).spot)
        assertNull(parsePrayerTimes("""{"name":"Al Noor","latitude":0,"longitude":0,"times":["06:08","12:49","15:43","18:06","19:25"]}""", at, day).spot)

        // OpenStreetMap's reverse lookup names the town
        assertEquals("Béni Saf", parseOsmTown("""{"name":"Béni Saf","address":{"town":"Béni Saf","state":"Aïn Témouchent","country":"Algeria"}}"""))
        assertEquals("Sidi Safi", parseOsmTown("""{"name":"","address":{"village":"Sidi Safi","country":"Algeria"}}"""))
        assertNull(parseOsmTown("""{"error":"Unable to geocode"}"""))

        // A saved reading for the approximate location isn't shown as the mosque's, nor the other way round
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val prefs = context.getSharedPreferences("weather", android.content.Context.MODE_PRIVATE)
        prefs.edit().clear().putString("service", "open-meteo").putString("body", data("openmeteo.json")).putLong("at", 1_700_000_000_000L)
            .putString("place", "Oran").putFloat("lat", 35.7f).putFloat("lon", -0.6f).apply()
        val source = WeatherSource(context)
        assertEquals("Oran", source.cached()!!.place)
        assertNull(source.cached(near = spot))
        prefs.edit().putString("for", "near:" + spot.key).putString("place", "Béni Saf").apply()
        assertEquals("Béni Saf", source.cached(near = spot)!!.place)
        assertNull(source.cached())
    }

    /**
     * A wait between fetches ends early on a nudge only when it is over by the clock (the TV
     * slept through it) or follows a failure (the internet is back); otherwise it carries on.
     */
    @Test
    fun nudgesEndOverdueWaits(): Unit = runBlocking {
        var clock = 0L
        val nudges = Nudges { clock }
        // Not due and nothing failed: a nudge changes nothing
        val waiting = async(Dispatchers.Default) { nudges.wait(60_000) }
        delay(150)
        nudges.nudge()
        delay(150)
        assertTrue("still waiting: not due yet", waiting.isActive)
        // The TV slept: half an hour passed by the clock, none of it by the timer
        clock = 31 * 60_000L
        nudges.nudge()
        withTimeout(2_000) { waiting.await() }
        // After a failure any nudge retries at once
        val retry = async(Dispatchers.Default) { nudges.wait(300_000, failed = true) }
        delay(150)
        nudges.nudge()
        withTimeout(2_000) { retry.await() }
        // With no nudge the wait is just a wait
        val started = System.nanoTime()
        nudges.wait(200)
        assertTrue((System.nanoTime() - started) / 1_000_000 >= 190)
    }

    /** A year of the mosque's times, as MAWAQIT's page carries it: every day the same but for [special]. */
    private fun mawaqitCalendar(special: Map<java.time.LocalDate, String>): String =
        (1..12).joinToString(",", "[", "]") { month ->
            (1..31).joinToString(",", "{", "}") { day ->
                val times = special.entries.firstOrNull { it.key.monthValue == month && it.key.dayOfMonth == day }?.value
                    ?: """["06:00","07:30","12:45","15:40","18:00","19:20"]"""
                "\"$day\":$times"
            }
        }

    /**
     * MAWAQIT's page data carries the mosque's calendar for the year. A saved answer gives
     * a later day's times from it, so the card is right on a day the TV couldn't ask; and
     * after Isha the next prayer is tomorrow's own Fajr.
     */
    @Test
    fun aLaterDaysTimesFromTheMosquesCalendar() {
        val day = java.time.LocalDate.of(2026, 11, 10)
        val at = day.atTime(12, 0).toInstant(ZoneOffset.UTC)
        val calendar = mawaqitCalendar(mapOf(day.plusDays(1) to """["06:09","07:36","12:50","15:42","18:05","19:24"]"""))
        val iqama = (1..12).joinToString(",", "[", "]") { """{"10":["+15","+10","+10","+5","+10"],"11":["+20","+10","+10","+5","+10"]}""" }
        val body = """{"name":"Al Noor","times":["06:08","12:49","15:43","18:06","19:25"],"shuruq":"07:36","jumua":"13:00","hijriAdjustment":-1,
            "calendar":$calendar,"iqamaCalendar":$iqama}"""

        // The day it was fetched: the answer's own times, with tomorrow's Fajr, the Friday prayer and the mosque's Islamic date
        val fresh = parsePrayerTimes(body, at, day)
        assertEquals(java.time.LocalTime.of(6, 8), fresh.times[Prayer.Fajr])
        assertFalse(fresh.fromCalendar)
        assertEquals(java.time.LocalTime.of(6, 9), fresh.fajrTomorrow)
        assertEquals(java.time.LocalTime.of(13, 0), fresh.jumua)
        assertEquals(-1, fresh.hijriAdjustment)
        // After Isha, the next prayer is tomorrow's Fajr at tomorrow's time
        val late = day.atTime(22, 0).atZone(ZoneOffset.UTC)
        val next = nextPrayer(fresh, late)!!
        assertTrue(next.tomorrow)
        assertEquals(day.plusDays(1).atTime(6, 9).atZone(ZoneOffset.UTC), next.at)

        // The day after, from the calendar: that day's times, sunrise and iqama
        val later = parsePrayerTimes(body, at, day.plusDays(1), fromCalendar = true)
        assertTrue(later.fromCalendar)
        assertEquals(day.plusDays(1), later.forDate)
        assertEquals(java.time.LocalTime.of(6, 9), later.times[Prayer.Fajr])
        assertEquals(java.time.LocalTime.of(7, 36), later.shuruq)
        assertEquals(java.time.LocalTime.of(19, 24), later.times[Prayer.Isha])
        assertEquals(java.time.LocalTime.of(6, 29), later.iqama[Prayer.Fajr])
        // An answer with no calendar can't say: an error, not the wrong day's times
        assertTrue(runCatching { parsePrayerTimes("""{"times":["06:08","12:49","15:43","18:06","19:25"]}""", at, day.plusDays(1), fromCalendar = true) }.isFailure)

        // The saved copy on a later day: today's times from its calendar, marked as saved
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val zone = ZoneId.of("Africa/Algiers")
        val today = java.time.LocalDate.now(zone)
        val todays = mawaqitCalendar(mapOf(today to """["05:11","06:41","12:01","15:02","17:33","18:55"]"""))
        val prefs = context.getSharedPreferences("prayers", android.content.Context.MODE_PRIVATE)
        prefs.edit().putString("slug", "al-noor").putString("body", """{"name":"Al Noor","times":["06:08","12:49","15:43","18:06","19:25"],"calendar":$todays}""")
            .putLong("at", Instant.now().minusSeconds(3 * 86400).toEpochMilli()).putString("date", today.minusDays(3).toString()).apply()
        val saved = PrayerSource(context, zone).cached("al-noor")!!
        assertEquals(today, saved.forDate)
        assertTrue(saved.fromCalendar && saved.fromCache)
        assertEquals(java.time.LocalTime.of(5, 11), saved.times[Prayer.Fajr])
        // Saved today: the answer's own times, not the calendar's
        prefs.edit().putString("date", today.toString()).apply()
        val sameDay = PrayerSource(context, zone).cached("al-noor")!!
        assertFalse(sameDay.fromCalendar)
        assertEquals(java.time.LocalTime.of(6, 8), sameDay.times[Prayer.Fajr])
    }

    /** A prayer's notice shows from its time for a quarter of an hour, on the day the times are for. */
    @Test
    fun aPrayersNoticeAtItsTime() {
        val day = java.time.LocalDate.of(2026, 11, 10)
        fun t(h: Int, m: Int) = java.time.LocalTime.of(h, m)
        val times = PrayerTimes(
            "Al Noor",
            mapOf(Prayer.Fajr to t(6, 8), Prayer.Dhuhr to t(12, 49), Prayer.Asr to t(15, 43), Prayer.Maghrib to t(18, 6), Prayer.Isha to t(19, 25)),
            iqama = mapOf(Prayer.Maghrib to t(18, 11)),
            forDate = day, fetchedAt = Instant.EPOCH,
        )
        val clock = { time: java.time.LocalTime -> "%d:%02d".format(time.hour, time.minute) }
        fun at(h: Int, m: Int) = day.atTime(h, m).atZone(ZoneOffset.UTC)
        assertNull("before its time", prayerNotice(times, at(18, 5), clock))
        val notice = prayerNotice(times, at(18, 6), clock)!!
        assertEquals(NoticeKind.Prayer, notice.kind)
        assertEquals("Maghrib · 18:06", notice.title)
        assertEquals("Prayer time · Iqama 18:11", notice.text)
        assertEquals(at(18, 6).toInstant(), notice.at)
        // The same notice for the whole quarter of an hour, so dismissing it once is enough
        assertEquals(notice.id, prayerNotice(times, at(18, 20), clock)!!.id)
        assertNull("a quarter of an hour on", prayerNotice(times, at(18, 21), clock))
        // No iqama given: just the prayer
        assertEquals("Prayer time", prayerNotice(times, at(19, 30), clock)!!.text)
        // Yesterday's saved times say nothing about today
        assertNull(prayerNotice(times, day.plusDays(1).atTime(18, 7).atZone(ZoneOffset.UTC), clock))
    }

    /** A backup holds every setting, favourites and names; restoring it puts them back and leaves this TV's history alone. */
    @Test
    fun settingsBackUpAndComeBack() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val store = SettingsStore(context)
        val beniSaf = Place("Beni Saf", "Aïn Témouchent", "Algeria", 35.30099, -1.38226)
        val mine = LauncherSettings(
            weatherPlace = beniSaf, mosque = "obada-benisaf", prayerNotices = false, idleMinutes = 5,
            widgets = listOf(WidgetKind.Prayers, WidgetKind.Weather), mutedApps = setOf("tv.noisy", "tv.loud"),
        )
        store.save(mine)
        store.savePins(listOf("tv.cinema", "tv.music"))
        store.saveNames(mapOf("tv.cinema" to "Films"))
        store.lastVersion = "3.8"
        val text = store.backup("3.9", Instant.parse("2026-11-11T10:00:00Z"))
        val info = backupInfo(text)!!
        assertEquals("3.9", info.version)
        assertEquals(Instant.parse("2026-11-11T10:00:00Z"), info.at)
        assertFalse("this TV's history stays out of a backup", text.contains("lastVersion"))

        // Another TV, or this one after a reinstall: different settings, its own history
        store.save(LauncherSettings(idleMinutes = 0))
        store.savePins(listOf("tv.other"))
        store.saveNames(emptyMap())
        store.lastVersion = "3.9"
        assertTrue(store.restore(text))
        assertEquals(mine, store.load())
        assertEquals(listOf("tv.cinema", "tv.music"), store.readPins())
        assertEquals(mapOf("tv.cinema" to "Films"), store.readNames())
        assertEquals("3.9", store.lastVersion)

        // Anything else is refused, and changes nothing
        assertNull(backupInfo("""{"hello":"world"}"""))
        assertNull(backupInfo("not json"))
        assertFalse(store.restore("""{"app":"pill-launcher","backup":1,"settings":{"idle":{"t":"i","v":"soon"}}}"""))
        assertFalse(store.restore("holiday.jpg"))
        assertEquals(mine, store.load())
    }

    /** Every English text the code shows through tr(...), read from the source itself. */
    private fun textsInTheCode(): Set<String> {
        val root = File("src/main/java/app/pill/launcher")
        check(root.isDirectory) { "run from the app module: ${root.absolutePath}" }
        val call = Regex("""(?<![A-Za-z0-9_])tr\("((?:[^"\\]|\\.)*)"""")
        val escape = Regex("""\\(u[0-9a-fA-F]{4}|.)""")
        val found = HashSet<String>()
        root.walkTopDown().filter { it.extension == "kt" && it.name != "Translations.kt" && it.name != "Lang.kt" }.forEach { file ->
            for (m in call.findAll(file.readText())) {
                found += escape.replace(m.groupValues[1]) { e ->
                    val c = e.groupValues[1]
                    when {
                        c.startsWith("u") -> c.substring(1).toInt(16).toChar().toString()
                        c == "n" -> "\n"
                        c == "t" -> "\t"
                        else -> c
                    }
                }
            }
        }
        return found
    }

    /**
     * Everything the launcher says has a French and an Arabic translation, with the same
     * numbered places for values: the texts in the code, and the titles the enums carry.
     */
    @Test
    fun everyTextIsTranslated() {
        val texts = textsInTheCode() +
            WidgetKind.entries.flatMap { listOf(it.title, it.description) } + Prayer.entries.map { it.title } +
            AppCategory.entries.map { it.title } + FileKind.entries.map { it.title } + MatchDayMode.entries.map { it.title } +
            NewsTopic.entries.map { it.title } + app.pill.launcher.ui.NavItem.entries.map { it.label } +
            app.pill.launcher.ui.SettingsPage.entries.map { it.title } +
            app.pill.launcher.ui.SystemAction.entries.flatMap { listOf(it.title, it.subtitle) }
        assertTrue("found the texts (${texts.size})", texts.size > 600)
        val places = Regex("%\\d\\\$s|%%")
        fun check(name: String, map: Map<String, String>) {
            val missing = texts.filter { it !in map }
            assertTrue("$name is missing ${missing.size}: ${missing.take(8)}", missing.isEmpty())
            for ((english, translated) in map) {
                assertEquals("$name places in “$english”", places.findAll(english).map { it.value }.sorted().toList(), places.findAll(translated).map { it.value }.sorted().toList())
                assertEquals("$name spaces round “$english”", english.length - english.trim(' ').length, translated.length - translated.trim(' ').length)
            }
        }
        check("French", FrenchText)
        check("Arabic", ArabicText)
    }

    /** The language on screen: words, values in their places, the reading direction, and a slip in a translation that can't crash. */
    @Test
    fun languages() {
        try {
            assertEquals("Refresh", tr("Refresh"))
            assertEquals("Getting started · 2 of 5 done", tr("Getting started · %1\$s of %2\$s done", 2, 5))
            assertEquals(1, rowStep(1))
            assertEquals("2–1", ltr("2–1"))
            Lang.current = Language.French
            assertEquals("Actualiser", tr("Refresh"))
            assertEquals("Premiers pas · 2 sur 5", tr("Getting started · %1\$s of %2\$s done", 2, 5))
            assertEquals("Heures de prière", WidgetKind.Prayers.title)
            assertEquals("not translated stays as written", "Zzz %1\$s".format("x"), tr("Zzz %1\$s", "x"))
            assertEquals(1, rowStep(1))
            Lang.current = Language.Arabic
            assertEquals("تحديث", tr("Refresh"))
            assertEquals("المغرب", Prayer.Maghrib.title)
            assertEquals("البدء · 2 من 5", tr("Getting started · %1\$s of %2\$s done", 2, 5))
            // Right is the row's start: one step right goes back along it
            assertEquals(-1, rowStep(1))
            // A score keeps its order inside right-to-left text
            assertEquals("\u20662–1\u2069", ltr("2–1"))
        } finally {
            Lang.current = Language.English
        }
        // The launcher's language for the TV's, and one chosen in Settings
        assertEquals(Language.French, Language.of(java.util.Locale.CANADA_FRENCH))
        assertEquals(Language.Arabic, Language.of(java.util.Locale("ar", "DZ")))
        assertEquals(Language.English, Language.of(java.util.Locale.GERMANY))
        assertEquals(Language.Arabic, Language.ofTag("ar"))
        assertNull(Language.ofTag(""))
        // Dates in the TV's own region when it is in that language; Arabic as written in Algeria otherwise; Western digits always
        assertEquals("fr-CA-u-nu-latn", Lang.localeFor(Language.French, java.util.Locale.CANADA_FRENCH).toLanguageTag())
        assertEquals("ar-DZ-u-nu-latn", Lang.localeFor(Language.Arabic, java.util.Locale.US).toLanguageTag())
        assertEquals("ar-EG-u-nu-latn", Lang.localeFor(Language.Arabic, java.util.Locale("ar", "EG")).toLanguageTag())
        // The setting is saved with the rest
        val store = SettingsStore(ApplicationProvider.getApplicationContext<android.content.Context>())
        store.save(LauncherSettings(language = "ar"))
        assertEquals("ar", store.load().language)
    }

    /** Links as typed: https added or made of http, Play Store links kept as such, and nonsense refused. */
    @Test
    fun linksAreTidied() {
        assertEquals("https://youtube.com/tv", normaliseLink("  youtube.com/tv "))
        assertEquals("https://example.com/a?b=1", normaliseLink("http://example.com/a?b=1"))
        assertEquals("https://192.168.1.20:8080/", normaliseLink("192.168.1.20:8080/"))
        assertEquals("https://play.google.com/store/apps/details?id=com.netflix.ninja", normaliseLink("market://details?id=com.netflix.ninja"))
        assertNull(normaliseLink("hello"))
        assertNull(normaliseLink("two words.com"))
        assertNull(normaliseLink("ftp://example.com"))
        assertNull(normaliseLink("javascript:alert(1)"))
        assertNull(normaliseLink(""))
        assertEquals("com.netflix.ninja", playStoreId("https://play.google.com/store/apps/details?id=com.netflix.ninja&hl=fr"))
        assertNull(playStoreId("https://play.google.com/store/apps/details?id=x"))
        assertNull(playStoreId("https://example.com/store/apps/details?id=com.a.b"))
    }

    /** An APK is known by its type, the name it is sent as, or its address; a page called something.apk is not one. */
    @Test
    fun apksAreRecognised() {
        assertTrue(looksLikeApk("https://x.org/dl", "application/vnd.android.package-archive", null))
        assertTrue(looksLikeApk("https://x.org/dl?id=4", "application/octet-stream", "attachment; filename=\"Kodi 21.apk\""))
        assertTrue(looksLikeApk("https://github.com/a/b/releases/download/v1/app.apk", "application/octet-stream", null))
        assertFalse(looksLikeApk("https://apkmirror.example/app.apk", "text/html; charset=utf-8", null))
        assertFalse(looksLikeApk("https://example.com/", "text/html", null))
        assertEquals("Kodi 21", apkName("https://x.org/dl", "attachment; filename=\"Kodi 21.apk\""))
        assertEquals("pill-launcher-4.0", apkName("https://github.com/a/b/releases/download/v4.0/pill-launcher-4.0.apk", null))
    }

    /** A page's head gives its app name before its title, and its icons (with sizes) and manifest as full addresses. */
    @Test
    fun aSiteSaysWhatItIs() {
        val html = """
            <html><head><title>Watch &amp; listen - Tube</title>
            <meta property="og:site_name" content="TubeSite">
            <link rel="icon" href="/favicon-32.png" sizes="32x32">
            <link rel="apple-touch-icon" href="https://cdn.example.com/touch.png">
            <link rel=manifest href=/app.webmanifest>
            <link rel="icon" href="data:image/png;base64,AAAA">
            </head><body><link rel="icon" href="/not-in-head.png"></body></html>
        """.trimIndent()
        val info = parseSiteInfo(html, "https://www.example.com/watch")
        assertEquals("TubeSite", info.name)
        assertEquals("https://www.example.com/app.webmanifest", info.manifest)
        assertEquals(listOf(IconRef("https://www.example.com/favicon-32.png", 32), IconRef("https://cdn.example.com/touch.png", 180)), info.icons)
        assertEquals("Watch & listen - Tube", parseSiteInfo("<title>Watch &amp; listen - Tube</title>", "https://e.com").name)
        val (name, icons) = parseManifest("""{"name":"Tube for TV","short_name":"Tube","icons":[{"src":"i/512.png","sizes":"512x512"},{"src":"i/m.png","sizes":"192x192","purpose":"monochrome"},{"src":"i/192.png","sizes":"192x192"}]}""", "https://www.example.com/app.webmanifest")
        assertEquals("Tube", name)
        assertEquals(listOf("https://www.example.com/i/512.png", "https://www.example.com/i/192.png"), icons.map { it.url })
        // The smallest sharp icon first, then larger, then smaller, then the favicon
        assertEquals(
            listOf("https://e.com/192.png", "https://e.com/512.png", "https://e.com/32.png", "https://e.com/favicon.ico"),
            iconsToTry(listOf(IconRef("https://e.com/32.png", 32), IconRef("https://e.com/512.png", 512), IconRef("https://e.com/192.png", 192)), "https://e.com/page"),
        )
        assertEquals("YouTube", cleanSiteName("YouTube - Broadcast yourself", "https://youtube.com"))
        assertEquals("Wikipedia", cleanSiteName(null, "https://www.wikipedia.org/"))
        assertEquals("Netflix", cleanSiteName(playTitle("<html><head><title>Netflix - Apps on Google Play</title>"), "https://play.google.com/"))
        assertNull(playTitle("<title>Google Play</title>"))
    }

    /** Web shortcuts keep their settings through the settings file; broken ones are dropped. */
    @Test
    fun webShortcutsAreKept() {
        val list = listOf(WebShortcut("a1", "Tube", "https://tube.example/tv", tvVersion = true, textZoom = 150, pointer = false, pageZoom = 80, blockAds = false), WebShortcut("b2", "News", "https://news.example/"))
        assertEquals(list, parseWebShortcuts(webShortcutsJson(list)))
        assertEquals(list.take(1), parseWebShortcuts(webShortcutsJson(list).replace("news.example", "news example")))
        assertEquals(emptyList<WebShortcut>(), parseWebShortcuts("nonsense"))
        assertEquals(listOf(125, 150, 175, 100), listOf(100, 125, 150, 175).map(::nextTextZoom))
        assertEquals("web:a1", list[0].pkg)
        assertEquals(listOf(90, 80, 67, 100), listOf(100, 90, 80, 67).map(::nextPageZoom))
        // A laptop's width at 100%, wider (so drawn smaller) below
        assertEquals(listOf(1280, 1422, 1600, 1910), listOf(100, 90, 80, 67).map(::fitWidth))
    }

    /** Ad networks are blocked by host, subdomains too; a site's own hosts and look-alikes aren't; sites are told apart. */
    @Test
    fun adsAreKnown() {
        assertTrue(isAdHost("securepubads.g.doubleclick.net"))
        assertTrue(isAdHost("pagead2.googlesyndication.com"))
        assertTrue(isAdHost("a.exoclick.com"))
        assertTrue(isAdHost("POPADS.NET."))
        assertTrue(isAdHost("cdn.taboola.com"))
        assertFalse(isAdHost("www.youtube.com"))
        assertFalse(isAdHost("notdoubleclick.net"))
        assertFalse(isAdHost("net"))
        assertFalse(isAdHost(null))
        assertEquals("example.co.uk", siteOf("www.example.co.uk"))
        assertEquals("movy.cc", siteOf("api.cdn.movy.cc"))
        assertEquals("example.com.dz", siteOf("shop.example.com.dz"))
        assertTrue(sameSite("https://www.movy.cc/a", "https://movy.cc/b"))
        assertFalse(sameSite("https://movy.cc/", "https://ads.example.com/"))
        assertFalse(sameSite("https://movy.cc/", null))
    }

    /** The viewer hides that it is inside an app, and adds a TV's mark when asked for the TV version. */
    @Test
    fun theViewerIntroducesItself() {
        val webView = "Mozilla/5.0 (Linux; Android 11; SHIELD Android TV Build/RQ1A; wv) AppleWebKit/537.36 (KHTML, like Gecko) Version/4.0 Chrome/120.0 Mobile Safari/537.36"
        // A computer's Chrome, of the TV's Chrome version: sites send their full version
        assertEquals("Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0 Safari/537.36", agentFor(webView, tv = false))
        assertFalse(agentFor(webView, tv = true).contains("; wv"))
        assertEquals(1920, fitWidth(100, tv = true))
        assertTrue(agentFor(webView, tv = true).endsWith(" SMART-TV"))
        assertFalse(agentFor(webView, tv = true).contains("Mobile"))
        assertTrue(scrollScript(10f, 20f, 0f, -108f).endsWith("(10.0,20.0,0.0,-108.0)"))
        assertTrue("scrolls at the page's scale", scrollScript(1f, 1f, 0f, 1f).contains("visualViewport.scale"))
        assertTrue("says when nothing scrolls sideways, for a swipe", scrollScript(1f, 1f, 5f, 0f).contains("return 'none'"))
    }


    /**
     * The scanner's reading of two sample pages (made by running assets/tvscan.js in Chrome,
     * quoted as the page hands it over): the menu, the banner, rows with their headings,
     * lazy pictures, buttons as cards, and a film's details.
     */
    @Test
    fun sitesAreRead() {
        val home = parseSiteScan(data("sitescan-home.json"))!!
        assertEquals("Harbour TV", home.site)
        assertEquals(listOf("Home", "Films", "Series"), home.nav.map { it.title }) // Sign in left out
        // The banner: every slide of the slider, the hidden ones and the title drawn as a picture
        // (its alt text) included, its copy for looping left out, each in its own wide shape
        assertEquals(listOf("Night Harbour", "Ember Road", "Greenline"), home.heroes.map { it.title })
        assertEquals("A ferry captain finds a ledger.", home.heroes[0].description)
        assertEquals("https://harbour.example/watch/2", home.heroes[1].url)
        assertTrue(home.heroes.all { it.ratio > 2f })
        assertEquals(listOf("Trending now", "Top 10", "Collections"), home.rows.map { it.title })
        val trending = home.rows[0]
        // A carousel's copy of its first card is dropped; a lazy picture's real address is used
        assertEquals(listOf("Velvet Hours", "Dust and Gold", "Tidewater"), trending.cards.map { it.title })
        assertEquals("https://img.example/1.jpg", trending.cards[0].image)
        assertFalse(trending.tall)
        val top10 = home.rows[1]
        assertTrue(top10.tall)
        assertNull(top10.cards[0].url)
        assertNotNull(top10.cards[0].path) // a button: clicked where it is on the page
        assertEquals("https://harbour.example/p3.jpg", top10.cards[2].image)
        // Its tabs, Films showing
        assertEquals(listOf("Films" to true, "Series" to false), top10.tabs.map { it.title to it.on })
        assertTrue(home.rows[0].tabs.isEmpty())
        // Wide banners keep their shape (three times as wide as tall), not cut to 16:9
        assertEquals(3f, home.rows[2].shape, 0.01f)
        assertEquals(16f / 9f, trending.shape, 0.02f)
        assertEquals("https://harbour.example/search?q={q}", home.search)
        assertNotNull(home.searchButton)
        assertEquals("https://harbour.example/login", home.login?.url)
        assertFalse(home.signedIn)
        assertEquals(SiteScreenKind.Browse, home.kind(start = true))
        assertEquals(SiteScreenKind.Browse, home.kind(start = false))

        val film = parseSiteScan(data("sitescan-detail.json"))!!
        assertEquals("Ember Road", film.detail.title)
        assertEquals(listOf("2025", "2h 4m", "Thriller", "Drama"), film.detail.facts)
        assertTrue(film.detail.media)
        assertEquals("body>button:nth-child(3)", film.detail.play) // Watch now, not Trailer
        assertEquals("https://img.example/ember.jpg", film.detail.image)
        assertEquals(SiteScreenKind.Details, film.kind(start = false))
        assertEquals("More like this", film.rows.single().title)

        // A site searched by typing into its box, already signed in: two results under a heading are a row
        val results = parseSiteScan(data("sitescan-search.json"))!!
        assertNull(results.search)
        assertNotNull(results.searchInput)
        assertTrue(results.searchable && results.signedIn)
        assertNull(results.login)
        assertEquals(listOf("Red Lantern", "Redline"), results.rows.single().cards.map { it.title })
        // A search address learnt from where a typed search ended up
        assertEquals("https://x.example/find?query={q}&page=1", learnSearch("https://x.example/find?query=red+lantern&page=1", "red lantern"))
        assertEquals("https://x.example/search/{q}", learnSearch("https://x.example/search/red%20lantern", "red lantern"))
        assertNull(learnSearch("https://x.example/results", "red lantern"))

        // A page with nothing to draw is the page itself; a reading that isn't one is nothing
        assertEquals(SiteScreenKind.Page, SiteScan("https://x.example/login", "X").kind(start = false))
        assertNull(parseSiteScan("null"))
        assertNull(parseSiteScan("not json"))
        assertEquals("https://x.example/s?q=night+harbour", searchUrl("https://x.example/s?q={q}", " night harbour "))
        assertTrue(app.pill.launcher.ui.sameUrl("https://x.example/a/", "https://x.example/a#top"))
        assertFalse(app.pill.launcher.ui.sameUrl("https://x.example/a", "https://x.example/b"))
    }

    /** Videos are known by their address: streams and files, not their pieces or pictures. */
    @Test
    fun videosAreFound() {
        assertEquals(MediaKind.Hls, mediaKindOf("https://cdn.example.com/hls/master.m3u8?token=1"))
        assertEquals(MediaKind.Hls, mediaKindOf("https://e.com/play?src=video.m3u8"))
        assertEquals(MediaKind.Dash, mediaKindOf("https://e.com/manifest.mpd"))
        assertEquals(MediaKind.File, mediaKindOf("https://e.com/films/a.MP4"))
        assertNull(mediaKindOf("https://e.com/seg-001.ts"))
        assertNull(mediaKindOf("https://e.com/poster.jpg"))
        assertNull(mediaKindOf("blob:https://e.com/1234"))
        // The master list first, before its variants; a stream before a file; failed ones skipped
        var t = 1_000_000L
        val c = MediaCatch { t }
        c.note("https://e.com/trailer.mp4", emptyMap())
        t += 1000
        c.note("https://e.com/master.m3u8", mapOf("Referer" to "https://e.com/"))
        t += 500
        c.note("https://e.com/720p/index.m3u8", emptyMap())
        assertEquals("https://e.com/master.m3u8", c.pick()?.url)
        c.failed("https://e.com/master.m3u8")
        assertEquals("https://e.com/720p/index.m3u8", c.pick()?.url)
        t += 11 * 60_000L
        assertNull("old ones are forgotten", c.pick())
        // Who asked and the cookies go with it
        val h = mediaHeaders(mapOf("referer" to "https://player.example.net/embed/9"), "a=1", "https://site.com/")
        assertEquals("https://player.example.net/embed/9", h["Referer"])
        assertEquals("https://player.example.net", h["Origin"])
        assertEquals("a=1", h["Cookie"])
        assertEquals("https://site.com/", mediaHeaders(emptyMap(), null, "https://site.com/")["Referer"])
        assertEquals("4:05", playerTime(245_000))
        assertEquals("1:02:33", playerTime(3_753_000))
    }

}

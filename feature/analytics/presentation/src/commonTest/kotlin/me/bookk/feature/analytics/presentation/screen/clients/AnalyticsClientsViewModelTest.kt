package me.bookk.feature.analytics.presentation.screen.clients

import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.format
import dev.mokkery.answering.calls
import dev.mokkery.answering.returns
import dev.mokkery.answering.throws
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.matcher.any
import dev.mokkery.mock
import dev.mokkery.verify.VerifyMode
import dev.mokkery.verifySuspend
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.android.feature.analytics.resources.AnalyticsRes
import me.bookk.core.presentation.VmArgs
import me.bookk.core.test.given
import me.bookk.core.test.runUnitTest
import me.bookk.core.test.then
import me.bookk.core.test.whenn
import me.bookk.designsystem.resources.color.ColorToken
import me.bookk.designsystem.test.FakeDateLocalizer
import me.bookk.designsystem.test.FakeErrorMapper
import me.bookk.designsystem.test.TestException
import me.bookk.designsystem.test.ViewModelTestDispatchers
import me.bookk.feature.analytics.domain.api.GetAnalyticsClientDetails
import me.bookk.feature.analytics.domain.api.ObserveAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.SelectAnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsAccountGroup
import me.bookk.feature.analytics.domain.api.entity.AnalyticsBucket
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientCounts
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientDetails
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientFigures
import me.bookk.feature.analytics.domain.api.entity.AnalyticsClientTotals
import me.bookk.feature.analytics.domain.api.entity.AnalyticsLostClient
import me.bookk.feature.analytics.domain.api.entity.AnalyticsNoShowClient
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriod
import me.bookk.feature.analytics.domain.api.entity.AnalyticsPeriodSelection
import me.bookk.feature.analytics.domain.api.entity.AnalyticsReport
import me.bookk.feature.analytics.domain.api.entity.AnalyticsTopClient
import me.bookk.feature.analytics.presentation.AnalyticsDestinations
import me.bookk.feature.analytics.presentation.FakeAnalyticsStateFactory
import me.bookk.feature.analytics.presentation.headlines
import me.bookk.feature.analytics.presentation.ids
import me.bookk.feature.analytics.presentation.screen.clients.AnalyticsClientsDestinations.Back
import me.bookk.feature.analytics.presentation.screen.clients.AnalyticsClientsDestinations.Client
import me.bookk.feature.analytics.presentation.screen.clients.AnalyticsClientsDestinations.LostClients
import me.bookk.feature.analytics.presentation.screen.figures.AnalyticsFormat
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsAccounts
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsClientList
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsComingBack
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsHeadline
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsHeatmap
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsLeadTime
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsLostClients
import me.bookk.feature.analytics.presentation.screen.figures.UIAnalyticsNewClients
import me.bookk.feature.analytics.presentation.section
import me.bookk.feature.analytics.presentation.stubClientTotals
import me.bookk.feature.analytics.presentation.stubFigures
import me.bookk.feature.analytics.presentation.stubMonth
import me.bookk.feature.analytics.presentation.stubToday
import me.bookk.feature.analytics.presentation.stubTotals
import me.bookk.feature.analytics.presentation.uah
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.uuid.Uuid

class AnalyticsClientsViewModelTest {

    private val dispatchers = ViewModelTestDispatchers()
    private val businessId = Uuid.random()
    private val employeeId = Uuid.random()
    private val anna = Uuid.random()
    private val boris = Uuid.random()

    @BeforeTest
    fun setUp() {
        dispatchers.install()
    }

    @AfterTest
    fun tearDown() {
        dispatchers.uninstall()
    }

    private inner class Fixture(
        val args: AnalyticsClientsArgs = AnalyticsClientsArgs(businessId, null, null),
    ) {
        val selection = MutableStateFlow(AnalyticsPeriodSelection(stubMonth, stubToday))
        val details = MutableStateFlow(stubDetails())
        val observeAnalyticsPeriod = mock<ObserveAnalyticsPeriod> {
            every { flow(businessId) } returns selection
        }
        val selectAnalyticsPeriod = mock<SelectAnalyticsPeriod> {
            everySuspend { invoke(any(), any()) } calls { (_: Uuid, period: AnalyticsPeriod) ->
                selection.value = AnalyticsPeriodSelection(period, stubToday)
            }
        }
        val getAnalyticsClientDetails = mock<GetAnalyticsClientDetails> {
            every { flow(businessId, args.employeeId) } returns details
            everySuspend { refresh(any(), any(), any(), any()) } returns Unit
        }

        fun sut() = AnalyticsClientsViewModel(
            args = args,
            observeAnalyticsPeriod = observeAnalyticsPeriod,
            selectAnalyticsPeriod = selectAnalyticsPeriod,
            getAnalyticsClientDetails = getAnalyticsClientDetails,
            dateLocalizer = FakeDateLocalizer(),
            stateFactory = FakeAnalyticsStateFactory(),
            vmArgs = VmArgs(FakeErrorMapper()),
        )

        fun holdRefresh(): CompletableDeferred<Unit> {
            val refresh = CompletableDeferred<Unit>()
            everySuspend { getAnalyticsClientDetails.refresh(any(), any(), any(), false) } calls
                { refresh.await() }
            return refresh
        }
    }

    private fun employeeArgs(): AnalyticsClientsArgs {
        return AnalyticsClientsArgs(businessId, employeeId, "Olena Kovalenko")
    }

    private fun stubDetails(
        isSynced: Boolean = true,
        report: AnalyticsReport = AnalyticsReport(true, stubFigures(), isRefreshable = true),
        current: AnalyticsClientTotals = stubClientTotals(),
        previous: AnalyticsClientTotals = stubClientTotals(),
        newClients: Int = 0,
        previousNewClients: Int = 0,
        businessCounts: AnalyticsClientCounts? = stubCounts(),
        lostClients: List<AnalyticsLostClient> = emptyList(),
        topClients: List<AnalyticsTopClient> = emptyList(),
        repeatedNoShows: List<AnalyticsNoShowClient> = emptyList(),
    ): AnalyticsClientDetails {
        return AnalyticsClientDetails(
            isSynced = isSynced,
            report = report,
            figures = AnalyticsClientFigures(
                period = stubMonth,
                current = current,
                previous = previous,
                topClients = emptyList(),
                repeatedNoShows = emptyList(),
            ),
            newClients = newClients,
            previousNewClients = previousNewClients,
            businessCounts = businessCounts,
            lostClients = lostClients,
            topClients = topClients,
            repeatedNoShows = repeatedNoShows,
        )
    }

    private fun stubCounts(
        newOnline: Int = 0,
        newByTeam: Int = 0,
        withAccount: Int = 0,
        withoutAccount: Int = 0,
    ): AnalyticsClientCounts {
        return AnalyticsClientCounts(newOnline, newByTeam, withAccount, withoutAccount)
    }

    private fun reportWith(
        completedByWeekdayHour: Map<DayOfWeek, Map<Int, Int>> = emptyMap(),
        leadTimeDays: List<AnalyticsBucket> = emptyList(),
    ): AnalyticsReport {
        val figures = stubFigures(current = stubTotals().copy(leadTimeDays = leadTimeDays))
            .copy(completedByWeekdayHour = completedByWeekdayHour)
        return AnalyticsReport(true, figures, isRefreshable = true)
    }

    private fun AnalyticsClientsViewModel.headline(id: String): UIAnalyticsHeadline {
        return uiState.sections.headlines.first { it.id == id }
    }

    private fun AnalyticsClientsViewModel.clientList(id: String): UIAnalyticsClientList? {
        return uiState.sections.items.filterIsInstance<UIAnalyticsClientList>()
            .firstOrNull { it.id == id }
    }

    @Test
    fun `titles the screen clients`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(AnalyticsRes.strings.analytics_clients_title.desc(), sut.uiState.appBar.title)
        assertNull(sut.uiState.appBar.subtitle)
    }

    @Test
    fun `shows the employee's name under the title`() = runUnitTest {
        given()
        val fixture = Fixture(employeeArgs())

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals("Olena Kovalenko".desc(), sut.uiState.appBar.subtitle)
    }

    @Test
    fun `shows the business's sections in order`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(
            report = reportWith(
                completedByWeekdayHour = mapOf(DayOfWeek.MONDAY to mapOf(10 to 1)),
                leadTimeDays = listOf(AnalyticsBucket(start = 1, count = 1)),
            ),
            topClients = listOf(stubTopClient(anna)),
            repeatedNoShows = listOf(stubNoShowClient(boris)),
        )

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf(
                "headlines",
                "new_clients",
                "coming_back",
                "lost_clients",
                "accounts",
                "top_clients",
                "no_shows",
                "heatmap",
                "lead_time",
            ),
            sut.uiState.sections.ids,
        )
    }

    @Test
    fun `hides the owner-only cards outside the business`() = runUnitTest {
        given()
        val fixture = Fixture(employeeArgs())
        fixture.details.value = stubDetails(businessCounts = null)

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(listOf("headlines", "coming_back", "lost_clients"), sut.uiState.sections.ids)
    }

    @Test
    fun `shows the headline numbers`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(
            current = stubClientTotals(active = 214, lost = 11, wonBack = 3),
            newClients = 23,
        )

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf("23".desc(), "214".desc(), "11".desc(), "3".desc()),
            sut.uiState.sections.headlines.map { it.value },
        )
    }

    @Test
    fun `shows more new clients than before as a good change`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(newClients = 15, previousNewClients = 10)

        whenn()
        val change = fixture.sut().headline("new").change

        then()
        assertEquals(ColorToken.Success, change?.color)
        assertEquals(
            AnalyticsRes.strings.analytics_change_up.format(AnalyticsFormat.percent(0.5)),
            change?.text,
        )
    }

    @Test
    fun `shows more lost clients than before as a bad change`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(
            current = stubClientTotals(lost = 6),
            previous = stubClientTotals(lost = 4),
        )

        whenn()
        val change = fixture.sut().headline("lost").change

        then()
        assertEquals(ColorToken.Error, change?.color)
    }

    @Test
    fun `explains active clients and won back clients`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_clients_active_note.desc(),
            sut.headline("active").note,
        )
        assertEquals(
            AnalyticsRes.strings.analytics_clients_won_back_note.desc(),
            sut.headline("won_back").note,
        )
    }

    @Test
    fun `splits the new clients into booked online and added by the team`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(
            newClients = 23,
            businessCounts = stubCounts(newOnline = 17, newByTeam = 6),
        )

        whenn()
        val card = assertNotNull(fixture.sut().uiState.sections.section<UIAnalyticsNewClients>())

        then()
        assertEquals(listOf("17".desc(), "6".desc()), card.legend.map { it.value })
        assertEquals(listOf(17f, 6f), card.segments.map { it.weight })
    }

    @Test
    fun `shows how many clients came in for a first visit`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(
            current = stubClientTotals(firstVisits = 19),
            newClients = 23,
            businessCounts = stubCounts(newOnline = 17, newByTeam = 6),
        )

        whenn()
        val card = assertNotNull(fixture.sut().uiState.sections.section<UIAnalyticsNewClients>())

        then()
        assertEquals(AnalyticsRes.strings.analytics_first_visits.desc(), card.firstVisits.label)
        assertEquals("19".desc(), card.firstVisits.value)
    }

    @Test
    fun `shows more first visits than new clients without comparing them`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(
            current = stubClientTotals(firstVisits = 11),
            newClients = 10,
        )

        whenn()
        val card = assertNotNull(fixture.sut().uiState.sections.section<UIAnalyticsNewClients>())

        then()
        assertEquals("11".desc(), card.firstVisits.value)
    }

    @Test
    fun `shows the returning visits, the returns within 60 days and the median gap`() =
        runUnitTest {
            given()
            val fixture = Fixture()
            fixture.details.value = stubDetails(
                current = stubClientTotals(
                    completedVisits = 188,
                    returningVisits = 169,
                    returnsWithin60Days = 108,
                    medianDaysBetweenVisits = 32,
                ),
            )

            whenn()
            val card =
                assertNotNull(fixture.sut().uiState.sections.section<UIAnalyticsComingBack>())

            then()
            assertEquals(
                AnalyticsRes.strings.analytics_count_of.format(169, 188),
                card.returning.value,
            )
            assertEquals(
                listOf(AnalyticsFormat.percent(108.0 / 169), AnalyticsFormat.days(32)),
                card.figures.map { it.value },
            )
        }

    @Test
    fun `shows the lost clients and the churn rate`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(
            current = stubClientTotals(lost = 11, activeAtStart = 220),
        )

        whenn()
        val card = assertNotNull(fixture.sut().uiState.sections.section<UIAnalyticsLostClients>())

        then()
        assertEquals(
            listOf("11".desc(), AnalyticsFormat.percent(11.0 / 220)),
            card.figures.map { it.value },
        )
    }

    @Test
    fun `lists the lost clients with their last visit`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(
            current = stubClientTotals(lost = 1),
            lostClients = listOf(
                AnalyticsLostClient(anna, "Anna Koval", LocalDate(2026, 8, 14), visits = 6),
            ),
        )

        whenn()
        val card = assertNotNull(fixture.sut().uiState.sections.section<UIAnalyticsLostClients>())

        then()
        val row = card.clients.single()
        assertEquals("Anna Koval".desc(), row.name)
        assertEquals(
            AnalyticsRes.strings.analytics_last_visit.format("2026-08-14", 6),
            row.details,
        )
    }

    @Test
    fun `opens a lost client`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(
            lostClients = listOf(AnalyticsLostClient(anna, "Anna Koval", stubToday, visits = 1)),
        )
        val sut = fixture.sut()
        val card = assertNotNull(sut.uiState.sections.section<UIAnalyticsLostClients>())

        whenn()
        card.clients.single().onClick()

        then()
        assertEquals(
            listOf<AnalyticsClientsDestinations>(Client(anna, "Anna Koval")),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `opens every lost client of the employee`() = runUnitTest {
        given()
        val fixture = Fixture(employeeArgs())
        fixture.details.value = stubDetails(
            current = stubClientTotals(lost = 11),
            businessCounts = null,
        )
        val sut = fixture.sut()
        val seeAll = assertNotNull(
            sut.uiState.sections.section<UIAnalyticsLostClients>()?.seeAll,
        )

        whenn()
        seeAll.onClick()

        then()
        assertEquals(AnalyticsRes.strings.analytics_see_all.format(11), seeAll.text)
        assertEquals(
            listOf<AnalyticsClientsDestinations>(
                LostClients(
                    AnalyticsDestinations.LostClients(businessId, employeeId, "Olena Kovalenko"),
                ),
            ),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `hides see all without lost clients`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val card = assertNotNull(fixture.sut().uiState.sections.section<UIAnalyticsLostClients>())

        then()
        assertNull(card.seeAll)
    }

    @Test
    fun `splits the clients by account with their shares`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(
            businessCounts = stubCounts(withAccount = 312, withoutAccount = 548),
        )

        whenn()
        val card = assertNotNull(fixture.sut().uiState.sections.section<UIAnalyticsAccounts>())

        then()
        assertEquals(
            listOf(
                AnalyticsRes.strings.analytics_count_share.format(
                    312,
                    AnalyticsFormat.percent(312.0 / 860),
                ),
                AnalyticsRes.strings.analytics_count_share.format(
                    548,
                    AnalyticsFormat.percent(548.0 / 860),
                ),
            ),
            card.legend.map { it.value },
        )
    }

    @Test
    fun `compares the no-show rate and visits per client by account`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(
            current = stubClientTotals(
                withAccount = AnalyticsAccountGroup(completed = 34, noShows = 1, clients = 10),
                withoutAccount = AnalyticsAccountGroup(completed = 22, noShows = 2, clients = 10),
            ),
        )

        whenn()
        val card = assertNotNull(fixture.sut().uiState.sections.section<UIAnalyticsAccounts>())

        then()
        assertEquals(
            listOf(
                AnalyticsFormat.percent(1.0 / 35) to AnalyticsFormat.percent(2.0 / 24),
                AnalyticsRes.strings.analytics_decimal.format(3, 4) to
                    AnalyticsRes.strings.analytics_decimal.format(2, 2),
            ),
            card.rows.map { it.first to it.second },
        )
    }

    @Test
    fun `notes when the account rates update`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val card = assertNotNull(fixture.sut().uiState.sections.section<UIAnalyticsAccounts>())

        then()
        assertEquals(AnalyticsRes.strings.analytics_accounts_note.desc(), card.note)
    }

    @Test
    fun `lists the top clients with their visits and revenue`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(
            topClients = listOf(
                stubTopClient(anna, name = "Anna Koval", visits = 4, hasAccount = true),
                stubTopClient(boris, name = "Boris Lys", visits = 3, hasAccount = false),
            ),
        )

        whenn()
        val list = assertNotNull(fixture.sut().clientList("top_clients"))

        then()
        assertEquals(
            listOf(
                AnalyticsRes.strings.analytics_client_visits_with_account.format(4),
                AnalyticsRes.strings.analytics_client_visits.format(3),
            ),
            list.clients.map { it.details },
        )
        assertEquals(uah(1240).toString().desc(), list.clients.first().value)
    }

    @Test
    fun `shows a client without a name yet without one`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(topClients = listOf(stubTopClient(anna, name = null)))

        whenn()
        val list = assertNotNull(fixture.sut().clientList("top_clients"))

        then()
        assertNull(list.clients.single().name)
    }

    @Test
    fun `opens a top client`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(topClients = listOf(stubTopClient(anna, "Anna Koval")))
        val sut = fixture.sut()

        whenn()
        assertNotNull(sut.clientList("top_clients")).clients.single().onClick()

        then()
        assertEquals(
            listOf<AnalyticsClientsDestinations>(Client(anna, "Anna Koval")),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `lists the repeated no-shows with the last one`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(
            repeatedNoShows = listOf(stubNoShowClient(boris, noShows = 3)),
        )

        whenn()
        val row = assertNotNull(fixture.sut().clientList("no_shows")).clients.single()

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_last_no_show.format(stubToday.toString()),
            row.details,
        )
        assertEquals("3".desc(), row.value)
        assertEquals(ColorToken.Error, row.valueColor)
    }

    @Test
    fun `opens a client with a no-show`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(repeatedNoShows = listOf(stubNoShowClient(boris)))
        val sut = fixture.sut()

        whenn()
        assertNotNull(sut.clientList("no_shows")).clients.single().onClick()

        then()
        assertEquals(
            listOf<AnalyticsClientsDestinations>(Client(boris, "")),
            sut.uiState.navigation.navigationDestination,
        )
    }

    @Test
    fun `spans the heatmap from the first to the last busy hour`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(
            report = reportWith(
                completedByWeekdayHour = mapOf(
                    DayOfWeek.MONDAY to mapOf(8 to 1),
                    DayOfWeek.FRIDAY to mapOf(12 to 2, 21 to 1),
                ),
            ),
        )

        whenn()
        val heatmap = assertNotNull(fixture.sut().uiState.sections.section<UIAnalyticsHeatmap>())

        then()
        assertEquals((8..21).map { it.toString() }, heatmap.hours.map { it.id })
        assertEquals(14, heatmap.rows.first().cells.size)
    }

    @Test
    fun `labels every other hour of the heatmap`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(
            report = reportWith(
                completedByWeekdayHour = mapOf(DayOfWeek.MONDAY to mapOf(9 to 1, 12 to 1)),
            ),
        )

        whenn()
        val heatmap = assertNotNull(fixture.sut().uiState.sections.section<UIAnalyticsHeatmap>())

        then()
        assertEquals(listOf("9", null, "11", null), heatmap.hours.map { it.label })
    }

    @Test
    fun `spans the heatmap from the first to the last busy weekday`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(
            report = reportWith(
                completedByWeekdayHour = mapOf(
                    DayOfWeek.MONDAY to mapOf(10 to 1),
                    DayOfWeek.SATURDAY to mapOf(10 to 1),
                    DayOfWeek.SUNDAY to mapOf(10 to 0),
                ),
            ),
        )

        whenn()
        val heatmap = assertNotNull(fixture.sut().uiState.sections.section<UIAnalyticsHeatmap>())

        then()
        assertEquals(
            DayOfWeek.entries.take(6).map { it.name },
            heatmap.rows.map { it.id },
        )
    }

    @Test
    fun `colours the busiest hour fully and an empty hour faintly`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(
            report = reportWith(
                completedByWeekdayHour = mapOf(DayOfWeek.MONDAY to mapOf(9 to 4, 11 to 1)),
            ),
        )

        whenn()
        val heatmap = assertNotNull(fixture.sut().uiState.sections.section<UIAnalyticsHeatmap>())

        then()
        val alphas = heatmap.rows.single().cells.map { it.alpha }
        assertEquals(heatmap.legendAlphas.last(), alphas[0])
        assertEquals(heatmap.legendAlphas.first(), alphas[1])
        assertEquals(heatmap.legendAlphas[1], alphas[2])
    }

    @Test
    fun `names the busiest three hours of the week`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(
            report = reportWith(
                completedByWeekdayHour = mapOf(
                    DayOfWeek.MONDAY to mapOf(9 to 5),
                    DayOfWeek.SATURDAY to mapOf(11 to 3, 12 to 3, 13 to 3, 14 to 1),
                ),
            ),
        )

        whenn()
        val heatmap = assertNotNull(fixture.sut().uiState.sections.section<UIAnalyticsHeatmap>())

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_heatmap_busiest.format(
                LocalDate(2026, 12, 12).toString(),
                AnalyticsRes.strings.analytics_range.format("11:00", "14:00"),
            ),
            heatmap.subtitle,
        )
    }

    @Test
    fun `hides the heatmap without completed visits`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertNull(sut.uiState.sections.section<UIAnalyticsHeatmap>())
    }

    @Test
    fun `groups how far ahead clients book into five bars`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(
            report = reportWith(
                leadTimeDays = listOf(
                    AnalyticsBucket(start = 0, count = 1),
                    AnalyticsBucket(start = 2, count = 1),
                    AnalyticsBucket(start = 5, count = 2),
                    AnalyticsBucket(start = 7, count = 2),
                    AnalyticsBucket(start = 10, count = 2),
                    AnalyticsBucket(start = 61, count = 2),
                ),
            ),
        )

        whenn()
        val lead = assertNotNull(fixture.sut().uiState.sections.section<UIAnalyticsLeadTime>())

        then()
        assertEquals(
            listOf(0.1, 0.1, 0.4, 0.2, 0.2).map { AnalyticsFormat.percent(it) },
            lead.bars.map { it.value },
        )
        assertEquals(listOf(0.25f, 0.25f, 1f, 0.5f, 0.5f), lead.bars.map { it.fraction })
    }

    @Test
    fun `gives the median of how far ahead clients book`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.details.value = stubDetails(
            report = reportWith(leadTimeDays = listOf(AnalyticsBucket(start = 5, count = 3))),
        )

        whenn()
        val lead = assertNotNull(fixture.sut().uiState.sections.section<UIAnalyticsLeadTime>())

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_lead_time_subtitle.format(AnalyticsFormat.days(5)),
            lead.subtitle,
        )
    }

    @Test
    fun `hides how far ahead clients book without bookings`() = runUnitTest {
        given()
        val fixture = Fixture()

        whenn()
        val sut = fixture.sut()

        then()
        assertNull(sut.uiState.sections.section<UIAnalyticsLeadTime>())
    }

    @Test
    fun `shows zero figures without lists while the clients are not synced`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.holdRefresh()
        fixture.details.value = stubDetails(
            isSynced = false,
            current = stubClientTotals(active = 214, lost = 11),
            newClients = 23,
            topClients = listOf(stubTopClient(anna)),
            lostClients = listOf(AnalyticsLostClient(anna, "Anna", stubToday, visits = 1)),
        )

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            listOf("0".desc(), "0".desc(), "0".desc(), "0".desc()),
            sut.uiState.sections.headlines.map { it.value },
        )
        assertNull(sut.clientList("top_clients"))
        assertEquals(emptyList(), sut.uiState.sections.section<UIAnalyticsLostClients>()?.clients)
        assertFalse(sut.uiState.sections.isInitialLoading)
    }

    @Test
    fun `shows the loading pill while the refresh of unsynced clients runs`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.holdRefresh()
        fixture.details.value = stubDetails(isSynced = false)

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(AnalyticsRes.strings.analytics_loading.desc(), sut.uiState.period.loading)
    }

    @Test
    fun `does not refresh again when a new day keeps the shown period`() = runUnitTest {
        given()
        val fixture = Fixture()
        fixture.sut()

        whenn()
        fixture.selection.value = AnalyticsPeriodSelection(
            stubMonth,
            stubToday.plus(1, DateTimeUnit.DAY),
        )

        then()
        verifySuspend(VerifyMode.exactly(1)) {
            fixture.getAnalyticsClientDetails.refresh(any(), any(), any(), any())
        }
    }

    @Test
    fun `refreshes the shown period of the employee on open`() = runUnitTest {
        given()
        val fixture = Fixture(employeeArgs())

        whenn()
        fixture.sut()

        then()
        verifySuspend {
            fixture.getAnalyticsClientDetails.refresh(businessId, employeeId, stubMonth, false)
        }
    }

    @Test
    fun `forces the refresh on pull`() = runUnitTest {
        given()
        val fixture = Fixture()
        val sut = fixture.sut()

        whenn()
        sut.uiState.refresh.onRefresh()

        then()
        verifySuspend {
            fixture.getAnalyticsClientDetails.refresh(businessId, null, stubMonth, true)
        }
    }

    @Test
    fun `shows the refresh failed strip beside the cached figures`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend {
            fixture.getAnalyticsClientDetails.refresh(any(), any(), any(), any())
        } throws
            TestException()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            DesignSystem.strings.error_refresh_failed.desc(),
            sut.uiState.sections.bannerError?.text,
        )
        assertNotNull(sut.uiState.sections.section<UIAnalyticsComingBack>())
    }

    @Test
    fun `shows access denied in the error strip when the figures are not allowed`() = runUnitTest {
        given()
        val fixture = Fixture()
        everySuspend {
            fixture.getAnalyticsClientDetails.refresh(any(), any(), any(), any())
        } throws GetAnalyticsClientDetails.Error.AccessDenied()

        whenn()
        val sut = fixture.sut()

        then()
        assertEquals(
            AnalyticsRes.strings.analytics_error_access_denied.desc(),
            sut.uiState.sections.bannerError?.text,
        )
    }

    @Test
    fun `pushes back destination on back click`() = runUnitTest {
        given()
        val sut = Fixture().sut()

        whenn()
        sut.uiState.appBar.onBackClick?.invoke()

        then()
        assertEquals(
            listOf<AnalyticsClientsDestinations>(Back),
            sut.uiState.navigation.navigationDestination,
        )
    }

    private fun stubTopClient(
        clientId: Uuid,
        name: String? = null,
        visits: Int = 1,
        hasAccount: Boolean = false,
    ): AnalyticsTopClient {
        return AnalyticsTopClient(clientId, visits, uah(1240), hasAccount, name)
    }

    private fun stubNoShowClient(clientId: Uuid, noShows: Int = 2): AnalyticsNoShowClient {
        return AnalyticsNoShowClient(clientId, noShows, stubToday, name = null)
    }
}

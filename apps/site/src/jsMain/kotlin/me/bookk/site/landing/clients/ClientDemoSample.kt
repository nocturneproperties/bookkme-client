package me.bookk.site.landing.clients

import androidx.compose.runtime.Composable
import dev.icerock.moko.resources.StringResource
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import library.money.api.Money
import me.bookk.designsystem.resources.AppLanguage
import me.bookk.designsystem.resources.WebLocalization
import me.bookk.designsystem.resources.localized
import me.bookk.feature.booking.demo.BookingDemoSample
import kotlin.time.Duration

class ClientDemoBusiness(
    val name: StringResource,
    val link: StringResource,
    val groups: List<ClientDemoGroup>,
    val people: List<ClientDemoPerson>,
)

class ClientDemoGroup(
    val name: StringResource,
    val services: List<ClientDemoService>,
)

class ClientDemoService(
    val name: StringResource,
    val duration: Duration,
    val price: ClientDemoPrice,
)

class ClientDemoPrice(
    val euros: Long,
    val hryvnias: Long,
    val zlotys: Long,
)

class ClientDemoPerson(
    val name: StringResource,
    val lastName: StringResource,
)

@Composable
fun ClientDemoBusiness.sample(): BookingDemoSample {
    val language = WebLocalization.language
    return BookingDemoSample(
        businessName = name.desc().localized(),
        serviceGroups = groups.map { group ->
            BookingDemoSample.ServiceGroup(
                name = group.name.desc().localized(),
                services = group.services.map { service ->
                    BookingDemoSample.Service(
                        name = service.name.desc().localized(),
                        duration = service.duration,
                        price = service.price.money(language),
                    )
                },
            )
        },
        specialists = people.map { person ->
            BookingDemoSample.Specialist(
                name = person.name.desc().localized(),
                lastName = person.lastName.desc().localized(),
            )
        },
    )
}

fun ClientDemoPrice.formatted(language: AppLanguage): StringDesc {
    return money(language).toString().desc()
}

private fun ClientDemoPrice.money(language: AppLanguage): Money {
    return when (language) {
        AppLanguage.EN -> Money(euros * CENTS, Money.SupportedCurrency.EUR)
        AppLanguage.UK, AppLanguage.RU -> Money(hryvnias * CENTS, Money.SupportedCurrency.UAH)
        AppLanguage.PL -> Money(zlotys * CENTS, Money.SupportedCurrency.PLN)
    }
}

private const val CENTS = 100L

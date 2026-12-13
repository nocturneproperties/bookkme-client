package me.bookk.feature.business.presentation.screen.dashboard.state

import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import dev.icerock.moko.resources.desc.image.ImageDesc
import me.bookk.android.feature.business.resources.BusinessRes
import me.bookk.designsystem.resources.icon.analytics
import me.bookk.designsystem.resources.icon.badge
import me.bookk.designsystem.resources.icon.category
import me.bookk.designsystem.resources.icon.download
import me.bookk.designsystem.resources.icon.extension
import me.bookk.designsystem.resources.icon.history
import me.bookk.designsystem.resources.icon.inventory
import me.bookk.designsystem.resources.icon.link
import me.bookk.designsystem.resources.icon.people
import me.bookk.designsystem.resources.icon.receipt
import me.bookk.designsystem.resources.icon.settings
import me.bookk.designsystem.resources.icon.warehouse
import me.bookk.feature.business.domain.api.entity.DashboardFeature
import me.bookk.feature.business.presentation.screen.dashboard.DashboardNavigationDestination
import kotlin.uuid.Uuid

abstract class DashboardUIItem(
    val text: StringDesc,
    val icon: ImageDesc,
    val navigation: DashboardNavigationDestination,
)

sealed class BusinessDashboardSection(
    val title: StringDesc,
    val items: List<DashboardUIItem>,
) {
    class Business(
        id: Uuid,
        features: Set<DashboardFeature>,
        items: List<DashboardUIItem> = buildList {
            if (features.contains(DashboardFeature.EMPLOYEES)) {
                add(Employees)
            }
            if (features.contains(DashboardFeature.CLIENTS)) {
                add(Clients)
            }
            if (features.contains(DashboardFeature.SERVICES)) {
                add(Services)
            }
            if (features.contains(DashboardFeature.BUSINESS)) {
                add(Analytics(id))
                if (features.contains(DashboardFeature.BUSINESS_LINK)) {
                    add(BusinessLink(id))
                }
                add(Settings)
                add(Plugins(id))
            }
            if (features.contains(DashboardFeature.DATA_EXPORT)) {
                add(DataExport(id))
            }
        },
    ) : BusinessDashboardSection(
        BusinessRes.strings.business_dashboard_business.desc(),
        items,
    ) {
        data object Employees : DashboardUIItem(
            BusinessRes.strings.business_dashboard_employees.desc(),
            ImageDesc.badge,
            DashboardNavigationDestination.Employees,
        )

        data object Clients : DashboardUIItem(
            BusinessRes.strings.business_dashboard_clients.desc(),
            ImageDesc.people,
            DashboardNavigationDestination.Clients,
        )

        data class Analytics(
            val id: Uuid,
        ) : DashboardUIItem(
            BusinessRes.strings.business_dashboard_analytics.desc(),
            ImageDesc.analytics,
            DashboardNavigationDestination.Analytics(id),
        )

        data object Settings : DashboardUIItem(
            BusinessRes.strings.business_dashboard_settings.desc(),
            ImageDesc.settings,
            DashboardNavigationDestination.Settings,
        )

        data class BusinessLink(
            val id: Uuid,
        ) : DashboardUIItem(
            BusinessRes.strings.business_dashboard_link.desc(),
            ImageDesc.link,
            DashboardNavigationDestination.BusinessLink(id),
        )

        data object Services : DashboardUIItem(
            BusinessRes.strings.business_dashboard_services.desc(),
            ImageDesc.category,
            DashboardNavigationDestination.Services,
        )

        data class Plugins(
            val id: Uuid,
        ) : DashboardUIItem(
            BusinessRes.strings.business_dashboard_plugins.desc(),
            ImageDesc.extension,
            DashboardNavigationDestination.Plugins(id),
        )

        data class DataExport(
            val id: Uuid,
        ) : DashboardUIItem(
            BusinessRes.strings.business_dashboard_data_export.desc(),
            ImageDesc.download,
            DashboardNavigationDestination.DataExport(id),
        )
    }

    class Appointments(
        businessId: Uuid,
        items: List<DashboardUIItem> = listOf(
            History(businessId),
            Settings(businessId),
        ),
    ) : BusinessDashboardSection(
        BusinessRes.strings.business_dashboard_appointments.desc(),
        items,
    ) {
        data class History(
            val businessId: Uuid,
        ) : DashboardUIItem(
            BusinessRes.strings.business_dashboard_history.desc(),
            ImageDesc.history,
            DashboardNavigationDestination.History(businessId),
        )

        data class Settings(
            val businessId: Uuid,
        ) : DashboardUIItem(
            BusinessRes.strings.business_dashboard_settings.desc(),
            ImageDesc.settings,
            DashboardNavigationDestination.AppointmentSettings(businessId),
        )
    }

    class Shop(
        items: List<DashboardUIItem> = listOf(
            Assortment,
            Warehouse,
            Orders,
        ),
    ) : BusinessDashboardSection(BusinessRes.strings.business_dashboard_shop.desc(), items) {
        data object Assortment : DashboardUIItem(
            BusinessRes.strings.business_dashboard_assortment.desc(),
            ImageDesc.inventory,
            DashboardNavigationDestination.Assortment,
        )

        data object Warehouse : DashboardUIItem(
            BusinessRes.strings.business_dashboard_warehouse.desc(),
            ImageDesc.warehouse,
            DashboardNavigationDestination.Warehouse,
        )

        data object Orders : DashboardUIItem(
            BusinessRes.strings.business_dashboard_orders.desc(),
            ImageDesc.receipt,
            DashboardNavigationDestination.Orders,
        )
    }
}

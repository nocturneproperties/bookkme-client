package me.bookk.feature.business.presentation.navigation

import androidx.compose.runtime.compositionLocalOf
import kotlin.uuid.Uuid

class BusinessNavigation(
    val toAnalytics: (Uuid) -> Unit = {},
    val toClients: () -> Unit = {},
    val toEmployees: () -> Unit = {},
    val toBusinessSettings: () -> Unit = {},
    val toBusinessServices: () -> Unit = {},
    val toBusinessPlugins: (Uuid) -> Unit = {},
    val toBusinessDataExport: (Uuid) -> Unit = {},
    val toBusinessLink: (Uuid) -> Unit = {},
    val toAppointmentSettings: (Uuid) -> Unit = {},
    val toAppointmentHistory: (Uuid) -> Unit = {},
    val toShopOrders: () -> Unit = {},
    val toShopAssortment: () -> Unit = {},
    val toShopWarehouse: () -> Unit = {},
    val toPrivacy: () -> Unit = {},
    val toKeepDemo: () -> Unit = {},
    val goBack: () -> Unit = {},
)

internal val LocalNavigation = compositionLocalOf {
    BusinessNavigation(
        toAnalytics = {},
        toClients = {},
        toEmployees = {},
        toBusinessSettings = {},
        toAppointmentSettings = {},
        toAppointmentHistory = {},
        toBusinessServices = {},
        toShopOrders = {},
        toShopAssortment = {},
        toShopWarehouse = {},
        toBusinessPlugins = {},
        toBusinessDataExport = {},
        toBusinessLink = {},
        toPrivacy = {},
        toKeepDemo = {},
        goBack = {},
    )
}

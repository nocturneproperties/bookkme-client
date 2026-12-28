package me.bookk.site.landing.business

import dev.icerock.moko.resources.ImageResource
import dev.icerock.moko.resources.desc.StringDesc
import dev.icerock.moko.resources.desc.desc
import me.bookk.android.designsystem.resources.DesignSystem
import me.bookk.site.landing.Feature
import me.bookk.site.landing.KeyHolder
import me.bookk.site.navigation.SiteLink
import me.bookk.site.navigation.SiteNavigation
import me.bookk.site.resources.SiteRes

class Step(
    val title: StringDesc,
    val description: StringDesc,
)

class ShowcaseFeature(
    val title: StringDesc,
    val description: StringDesc,
    val icon: ImageResource,
    val screenshot: String,
)

class Opinion(
    val title: StringDesc,
    val description: StringDesc,
    val proofs: List<SiteLink>,
)

object BusinessContent {
    val steps = listOf(
        Step(
            SiteRes.strings.site_step_share_title.desc(),
            SiteRes.strings.site_step_share_description.desc(),
        ),
        Step(
            SiteRes.strings.site_step_request_title.desc(),
            SiteRes.strings.site_step_request_description.desc(),
        ),
        Step(
            SiteRes.strings.site_step_approve_title.desc(),
            SiteRes.strings.site_step_approve_description.desc(),
        ),
    )

    val features = listOf(
        ShowcaseFeature(
            SiteRes.strings.site_feature_appointments_title.desc(),
            SiteRes.strings.site_feature_appointments_description.desc(),
            DesignSystem.images.material_date_range,
            "appointments",
        ),
        ShowcaseFeature(
            SiteRes.strings.site_feature_requests_title.desc(),
            SiteRes.strings.site_feature_requests_description.desc(),
            SiteRes.images.material_event_available,
            "requests",
        ),
        ShowcaseFeature(
            SiteRes.strings.site_feature_clients_title.desc(),
            SiteRes.strings.site_feature_clients_description.desc(),
            DesignSystem.images.material_people,
            "clients",
        ),
        ShowcaseFeature(
            SiteRes.strings.site_feature_services_title.desc(),
            SiteRes.strings.site_feature_services_description.desc(),
            DesignSystem.images.material_category,
            "services",
        ),
        ShowcaseFeature(
            SiteRes.strings.site_feature_team_title.desc(),
            SiteRes.strings.site_feature_team_description.desc(),
            DesignSystem.images.material_badge,
            "team",
        ),
        ShowcaseFeature(
            SiteRes.strings.site_feature_businesses_title.desc(),
            SiteRes.strings.site_feature_businesses_description.desc(),
            SiteRes.images.material_business,
            "businesses",
        ),
    )

    val rules = listOf(
        Feature(
            SiteRes.strings.site_rules_hours_title.desc(),
            SiteRes.strings.site_rules_hours_description.desc(),
        ),
        Feature(
            SiteRes.strings.site_rules_notice_title.desc(),
            SiteRes.strings.site_rules_notice_description.desc(),
        ),
        Feature(
            SiteRes.strings.site_rules_pause_title.desc(),
            SiteRes.strings.site_rules_pause_description.desc(),
        ),
    )

    val analytics = listOf(
        Feature(
            SiteRes.strings.site_analytics_revenue_title.desc(),
            SiteRes.strings.site_analytics_revenue_description.desc(),
        ),
        Feature(
            SiteRes.strings.site_analytics_clients_title.desc(),
            SiteRes.strings.site_analytics_clients_description.desc(),
        ),
        Feature(
            SiteRes.strings.site_analytics_team_title.desc(),
            SiteRes.strings.site_analytics_team_description.desc(),
        ),
    )

    val opinions = listOf(
        Opinion(
            SiteRes.strings.site_philosophy_selfhost_title.desc(),
            SiteRes.strings.site_philosophy_selfhost_description.desc(),
            listOf(SiteNavigation.selfHosting),
        ),
        Opinion(
            SiteRes.strings.site_philosophy_source_title.desc(),
            SiteRes.strings.site_philosophy_source_description.desc(),
            listOf(SiteNavigation.appSource, SiteNavigation.serverSource),
        ),
        Opinion(
            SiteRes.strings.site_philosophy_lockin_title.desc(),
            SiteRes.strings.site_philosophy_lockin_description.desc(),
            listOf(SiteNavigation.businessExportGuide),
        ),
    )

    val privacy = listOf(
        Feature(
            SiteRes.strings.site_privacy_tracking_title.desc(),
            SiteRes.strings.site_privacy_tracking_description.desc(),
        ),
        Feature(
            SiteRes.strings.site_privacy_retention_title.desc(),
            SiteRes.strings.site_privacy_retention_description.desc(),
        ),
        Feature(
            SiteRes.strings.site_privacy_passkeys_title.desc(),
            SiteRes.strings.site_privacy_passkeys_description.desc(),
        ),
    )

    val keyHolders = listOf(
        KeyHolder(
            SiteRes.strings.site_privacy_keys_sample_first.desc(),
            SiteRes.strings.site_privacy_keys_cipher_first.desc(),
            isDeleted = false,
        ),
        KeyHolder(
            SiteRes.strings.site_privacy_keys_sample_second.desc(),
            SiteRes.strings.site_privacy_keys_cipher_second.desc(),
            isDeleted = false,
        ),
        KeyHolder(
            SiteRes.strings.site_privacy_keys_sample_deleted.desc(),
            SiteRes.strings.site_privacy_keys_cipher_deleted.desc(),
            isDeleted = true,
        ),
    )
}

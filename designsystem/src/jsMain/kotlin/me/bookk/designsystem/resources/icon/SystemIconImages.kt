package me.bookk.designsystem.resources.icon

import dev.icerock.moko.resources.ImageResource
import dev.icerock.moko.resources.desc.image.ImageDesc
import dev.icerock.moko.resources.desc.image.ImageDescResource
import dev.icerock.moko.resources.desc.image.ImageDescUrl
import me.bookk.android.designsystem.resources.DesignSystem

val SystemIcon.image: ImageResource
    get() {
        return when (this) {
            SystemIcon.ChevronRight -> DesignSystem.images.material_chevron_right
            SystemIcon.ChevronLeft -> DesignSystem.images.material_chevron_left
            SystemIcon.Add -> DesignSystem.images.material_add
            SystemIcon.Remove -> DesignSystem.images.material_remove
            SystemIcon.Delete -> DesignSystem.images.material_delete
            SystemIcon.AutoDelete -> DesignSystem.images.material_auto_delete
            SystemIcon.Check -> DesignSystem.images.material_check
            SystemIcon.CheckCircle -> DesignSystem.images.material_check_circle
            SystemIcon.Warning -> DesignSystem.images.material_warning
            SystemIcon.Info -> DesignSystem.images.material_info
            SystemIcon.OpenInNew -> DesignSystem.images.material_open_in_new
            SystemIcon.Download -> DesignSystem.images.material_download
            SystemIcon.Email -> DesignSystem.images.material_email
            SystemIcon.Notifications -> DesignSystem.images.material_notifications
            SystemIcon.Shield -> DesignSystem.images.material_shield
            SystemIcon.Policy -> DesignSystem.images.material_policy
            SystemIcon.Document -> DesignSystem.images.material_description
            SystemIcon.Key -> DesignSystem.images.material_key
            SystemIcon.Logout -> DesignSystem.images.material_logout
            SystemIcon.Phone -> DesignSystem.images.material_phone
            SystemIcon.Smartphone -> DesignSystem.images.material_smartphone
            SystemIcon.Contacts -> DesignSystem.images.material_contacts
            SystemIcon.Calendar -> DesignSystem.images.material_date_range
            SystemIcon.Settings -> DesignSystem.images.material_settings
            SystemIcon.Badge -> DesignSystem.images.material_badge
            SystemIcon.People -> DesignSystem.images.material_people
            SystemIcon.Category -> DesignSystem.images.material_category
            SystemIcon.Analytics -> DesignSystem.images.material_analytics
            SystemIcon.Link -> DesignSystem.images.material_link
            SystemIcon.Extension -> DesignSystem.images.material_extension
            SystemIcon.History -> DesignSystem.images.material_history
            SystemIcon.Inventory -> DesignSystem.images.material_inventory_2
            SystemIcon.Warehouse -> DesignSystem.images.material_warehouse
            SystemIcon.Receipt -> DesignSystem.images.material_receipt_long
            SystemIcon.Refresh -> DesignSystem.images.material_refresh
            SystemIcon.Schedule -> DesignSystem.images.material_schedule
            SystemIcon.Play -> DesignSystem.images.material_play_circle
            SystemIcon.Directions -> DesignSystem.images.material_directions
            SystemIcon.Chat -> DesignSystem.images.material_chat_bubble_outline
        }
    }

val ImageDesc.url: String
    get() {
        return when (this) {
            is SystemImageDesc -> icon.image.fileUrl
            is ImageDescResource -> resource.fileUrl
            is ImageDescUrl -> url
            else -> throw IllegalArgumentException("Unsupported image description: $this")
        }
    }

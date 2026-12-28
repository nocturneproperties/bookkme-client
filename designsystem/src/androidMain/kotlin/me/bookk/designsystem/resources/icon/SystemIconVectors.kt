package me.bookk.designsystem.resources.icon

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoDelete
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Directions
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Warehouse
import androidx.compose.material.icons.outlined.Warning
import androidx.compose.ui.graphics.vector.ImageVector

val SystemIcon.imageVector: ImageVector
    get() {
        return when (this) {
            SystemIcon.ChevronRight -> Icons.Outlined.ChevronRight
            SystemIcon.ChevronLeft -> Icons.Outlined.ChevronLeft
            SystemIcon.Add -> Icons.Outlined.Add
            SystemIcon.Remove -> Icons.Outlined.Remove
            SystemIcon.Delete -> Icons.Outlined.Delete
            SystemIcon.AutoDelete -> Icons.Outlined.AutoDelete
            SystemIcon.Check -> Icons.Outlined.Check
            SystemIcon.CheckCircle -> Icons.Outlined.CheckCircle
            SystemIcon.Warning -> Icons.Outlined.Warning
            SystemIcon.Info -> Icons.Outlined.Info
            SystemIcon.OpenInNew -> Icons.AutoMirrored.Outlined.OpenInNew
            SystemIcon.Download -> Icons.Outlined.Download
            SystemIcon.Email -> Icons.Outlined.Email
            SystemIcon.Notifications -> Icons.Outlined.Notifications
            SystemIcon.Shield -> Icons.Outlined.Shield
            SystemIcon.Policy -> Icons.Outlined.Policy
            SystemIcon.Document -> Icons.Outlined.Description
            SystemIcon.Key -> Icons.Outlined.Key
            SystemIcon.Logout -> Icons.AutoMirrored.Outlined.Logout
            SystemIcon.Phone -> Icons.Outlined.Phone
            SystemIcon.Smartphone -> Icons.Outlined.Smartphone
            SystemIcon.Contacts -> Icons.Outlined.Contacts
            SystemIcon.Calendar -> Icons.Outlined.DateRange
            SystemIcon.Settings -> Icons.Outlined.Settings
            SystemIcon.Badge -> Icons.Outlined.Badge
            SystemIcon.People -> Icons.Outlined.People
            SystemIcon.Category -> Icons.Outlined.Category
            SystemIcon.Analytics -> Icons.Outlined.Analytics
            SystemIcon.Link -> Icons.Outlined.Link
            SystemIcon.Extension -> Icons.Outlined.Extension
            SystemIcon.History -> Icons.Outlined.History
            SystemIcon.Inventory -> Icons.Outlined.Inventory2
            SystemIcon.Warehouse -> Icons.Outlined.Warehouse
            SystemIcon.Receipt -> Icons.AutoMirrored.Outlined.ReceiptLong
            SystemIcon.Refresh -> Icons.Outlined.Refresh
            SystemIcon.Schedule -> Icons.Outlined.Schedule
            SystemIcon.Play -> Icons.Outlined.PlayCircle
            SystemIcon.Directions -> Icons.Outlined.Directions
            SystemIcon.Chat -> Icons.Outlined.ChatBubbleOutline
        }
    }

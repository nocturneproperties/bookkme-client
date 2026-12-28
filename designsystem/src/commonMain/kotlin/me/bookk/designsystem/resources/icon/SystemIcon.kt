package me.bookk.designsystem.resources.icon

import dev.icerock.moko.resources.desc.image.ImageDesc

enum class SystemIcon {
    ChevronRight,
    ChevronLeft,
    Add,
    Remove,
    Delete,
    AutoDelete,
    Check,
    CheckCircle,
    Warning,
    Info,
    OpenInNew,
    Download,
    Email,
    Notifications,
    Shield,
    Policy,
    Document,
    Key,
    Logout,
    Phone,
    Smartphone,
    Contacts,
    Calendar,
    Settings,
    Badge,
    People,
    Category,
    Analytics,
    Link,
    Extension,
    History,
    Inventory,
    Warehouse,
    Receipt,
    Refresh,
    Schedule,
    Play,
    Directions,
    Chat,
}

data class SystemImageDesc(
    val icon: SystemIcon,
) : ImageDesc

val ImageDesc.Companion.chevronRight: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.ChevronRight)
    }

val ImageDesc.Companion.chevronLeft: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.ChevronLeft)
    }

val ImageDesc.Companion.add: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Add)
    }

val ImageDesc.Companion.remove: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Remove)
    }

val ImageDesc.Companion.delete: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Delete)
    }

val ImageDesc.Companion.autoDelete: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.AutoDelete)
    }

val ImageDesc.Companion.check: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Check)
    }

val ImageDesc.Companion.checkCircle: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.CheckCircle)
    }

val ImageDesc.Companion.warning: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Warning)
    }

val ImageDesc.Companion.info: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Info)
    }

val ImageDesc.Companion.openInNew: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.OpenInNew)
    }

val ImageDesc.Companion.download: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Download)
    }

val ImageDesc.Companion.email: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Email)
    }

val ImageDesc.Companion.notifications: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Notifications)
    }

val ImageDesc.Companion.shield: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Shield)
    }

val ImageDesc.Companion.policy: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Policy)
    }

val ImageDesc.Companion.document: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Document)
    }

val ImageDesc.Companion.key: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Key)
    }

val ImageDesc.Companion.logout: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Logout)
    }

val ImageDesc.Companion.phone: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Phone)
    }

val ImageDesc.Companion.smartphone: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Smartphone)
    }

val ImageDesc.Companion.contacts: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Contacts)
    }

val ImageDesc.Companion.calendar: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Calendar)
    }

val ImageDesc.Companion.settings: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Settings)
    }

val ImageDesc.Companion.badge: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Badge)
    }

val ImageDesc.Companion.people: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.People)
    }

val ImageDesc.Companion.category: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Category)
    }

val ImageDesc.Companion.analytics: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Analytics)
    }

val ImageDesc.Companion.link: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Link)
    }

val ImageDesc.Companion.extension: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Extension)
    }

val ImageDesc.Companion.history: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.History)
    }

val ImageDesc.Companion.inventory: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Inventory)
    }

val ImageDesc.Companion.warehouse: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Warehouse)
    }

val ImageDesc.Companion.receipt: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Receipt)
    }

val ImageDesc.Companion.refresh: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Refresh)
    }

val ImageDesc.Companion.schedule: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Schedule)
    }

val ImageDesc.Companion.play: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Play)
    }

val ImageDesc.Companion.directions: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Directions)
    }

val ImageDesc.Companion.chat: ImageDesc
    get() {
        return SystemImageDesc(SystemIcon.Chat)
    }

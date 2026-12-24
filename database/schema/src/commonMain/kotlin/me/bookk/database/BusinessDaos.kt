package me.bookk.database

import me.bookk.database.dao.AnalyticsClientCountsDao
import me.bookk.database.dao.AnalyticsClientNameDao
import me.bookk.database.dao.AnalyticsDayDao
import me.bookk.database.dao.AnalyticsVisitDao
import me.bookk.database.dao.AppointmentDao
import me.bookk.database.dao.AppointmentRequestConflictDao
import me.bookk.database.dao.AppointmentRequestDao
import me.bookk.database.dao.AppointmentSettingsDao
import me.bookk.database.dao.BusinessDao
import me.bookk.database.dao.BusinessDataExportDao
import me.bookk.database.dao.BusinessLinkDao
import me.bookk.database.dao.BusinessLogoDao
import me.bookk.database.dao.ClientsDao
import me.bookk.database.dao.EmployeeDao
import me.bookk.database.dao.EmployeeInvitationDao
import me.bookk.database.dao.LegalDocumentStatusDao
import me.bookk.database.dao.NotificationSettingsDao
import me.bookk.database.dao.PersonalDataExportDao
import me.bookk.database.dao.ServiceDao
import me.bookk.database.dao.ServiceGroupDao
import me.bookk.database.dao.UserProfileDao

interface BusinessDaos {
    fun profileDao(): UserProfileDao
    fun notificationSettingsDao(): NotificationSettingsDao
    fun legalDocumentStatusDao(): LegalDocumentStatusDao
    fun personalDataExportDao(): PersonalDataExportDao
    fun businessDao(): BusinessDao
    fun businessDataExportDao(): BusinessDataExportDao
    fun businessLinkDao(): BusinessLinkDao
    fun businessLogoDao(): BusinessLogoDao
    fun serviceDao(): ServiceDao
    fun serviceGroupDao(): ServiceGroupDao
    fun appointmentDao(): AppointmentDao
    fun appointmentRequestDao(): AppointmentRequestDao
    fun appointmentRequestConflictDao(): AppointmentRequestConflictDao
    fun appointmentSettingsDao(): AppointmentSettingsDao
    fun clientDao(): ClientsDao
    fun employeeDao(): EmployeeDao
    fun employeeInvitationDao(): EmployeeInvitationDao
    fun analyticsDayDao(): AnalyticsDayDao
    fun analyticsVisitDao(): AnalyticsVisitDao
    fun analyticsClientNameDao(): AnalyticsClientNameDao
    fun analyticsClientCountsDao(): AnalyticsClientCountsDao
}

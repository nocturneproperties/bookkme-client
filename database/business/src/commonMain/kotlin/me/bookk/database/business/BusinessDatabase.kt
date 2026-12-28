package me.bookk.database.business

import androidx.room3.AutoMigration
import androidx.room3.ColumnTypeConverters
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import me.bookk.core.coroutine.DispatcherProvider
import me.bookk.database.BusinessDaos
import me.bookk.database.business.migration.AppointmentReminderMigration
import me.bookk.database.business.migration.DefaultBusinessRetention
import me.bookk.database.business.migration.DeleteEmployeeInvitationEmail
import me.bookk.database.business.migration.EmployeeScheduleFollowingMigration
import me.bookk.database.converter.DurationConverter
import me.bookk.database.converter.InstantConverter
import me.bookk.database.converter.LocalDateConverter
import me.bookk.database.converter.UuidConverter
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
import me.bookk.database.entity.AnalyticsClientCountsEntity
import me.bookk.database.entity.AnalyticsClientNameEntity
import me.bookk.database.entity.AnalyticsDayBucketEntity
import me.bookk.database.entity.AnalyticsDayEntity
import me.bookk.database.entity.AnalyticsDayServiceEntity
import me.bookk.database.entity.AnalyticsScheduledClientEntity
import me.bookk.database.entity.AnalyticsSyncedDayEntity
import me.bookk.database.entity.AnalyticsVisitEntity
import me.bookk.database.entity.AnalyticsVisitSyncEntity
import me.bookk.database.entity.AppointmentAdjustmentServiceEntity
import me.bookk.database.entity.AppointmentEntity
import me.bookk.database.entity.AppointmentRequestConflictEntity
import me.bookk.database.entity.AppointmentRequestEntity
import me.bookk.database.entity.AppointmentRequestServiceSnapshotEntity
import me.bookk.database.entity.AppointmentServiceSnapshotEntity
import me.bookk.database.entity.AppointmentSettingsClientReminderEntity
import me.bookk.database.entity.AppointmentSettingsDayOffEntity
import me.bookk.database.entity.AppointmentSettingsDayScheduleEntity
import me.bookk.database.entity.AppointmentSettingsEntity
import me.bookk.database.entity.AppointmentSettingsWorkHourEntity
import me.bookk.database.entity.BusinessDataExportEntity
import me.bookk.database.entity.BusinessDayOffEntity
import me.bookk.database.entity.BusinessDayScheduleEntity
import me.bookk.database.entity.BusinessEntity
import me.bookk.database.entity.BusinessExtraWorkDayEntity
import me.bookk.database.entity.BusinessLinkEntity
import me.bookk.database.entity.BusinessLogoEntity
import me.bookk.database.entity.BusinessWorkHourEntity
import me.bookk.database.entity.ClientEntity
import me.bookk.database.entity.DashboardBusinessEntity
import me.bookk.database.entity.EmployeeDayOffEntity
import me.bookk.database.entity.EmployeeDayScheduleEntity
import me.bookk.database.entity.EmployeeEntity
import me.bookk.database.entity.EmployeeExtraWorkDayEntity
import me.bookk.database.entity.EmployeeInvitationEntity
import me.bookk.database.entity.EmployeeServiceSnapshotEntity
import me.bookk.database.entity.EmployeeWorkHourEntity
import me.bookk.database.entity.LegalDocumentStatusEntity
import me.bookk.database.entity.NotificationSettingsChannelEntity
import me.bookk.database.entity.NotificationSettingsEntity
import me.bookk.database.entity.PersonalDataExportEntity
import me.bookk.database.entity.ServiceEntity
import me.bookk.database.entity.ServiceGroupEntity
import me.bookk.database.entity.UserProfileEntity

@Database(
    entities = [
        UserProfileEntity::class,
        BusinessEntity::class,
        BusinessDayScheduleEntity::class,
        BusinessWorkHourEntity::class,
        BusinessDayOffEntity::class,
        BusinessExtraWorkDayEntity::class,
        DashboardBusinessEntity::class,
        ClientEntity::class,
        ServiceEntity::class,
        ServiceGroupEntity::class,
        AppointmentEntity::class,
        AppointmentServiceSnapshotEntity::class,
        AppointmentAdjustmentServiceEntity::class,
        AppointmentSettingsEntity::class,
        AppointmentSettingsDayScheduleEntity::class,
        AppointmentSettingsWorkHourEntity::class,
        AppointmentSettingsDayOffEntity::class,
        AppointmentSettingsClientReminderEntity::class,
        AppointmentRequestEntity::class,
        AppointmentRequestServiceSnapshotEntity::class,
        AppointmentRequestConflictEntity::class,
        NotificationSettingsEntity::class,
        NotificationSettingsChannelEntity::class,
        EmployeeInvitationEntity::class,
        EmployeeEntity::class,
        EmployeeDayScheduleEntity::class,
        EmployeeWorkHourEntity::class,
        EmployeeDayOffEntity::class,
        EmployeeExtraWorkDayEntity::class,
        EmployeeServiceSnapshotEntity::class,
        LegalDocumentStatusEntity::class,
        PersonalDataExportEntity::class,
        BusinessDataExportEntity::class,
        BusinessLinkEntity::class,
        BusinessLogoEntity::class,
        AnalyticsDayEntity::class,
        AnalyticsDayBucketEntity::class,
        AnalyticsDayServiceEntity::class,
        AnalyticsSyncedDayEntity::class,
        AnalyticsVisitEntity::class,
        AnalyticsScheduledClientEntity::class,
        AnalyticsVisitSyncEntity::class,
        AnalyticsClientNameEntity::class,
        AnalyticsClientCountsEntity::class,
    ],
    version = 53,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3),
        AutoMigration(from = 3, to = 4),
        AutoMigration(from = 4, to = 5),
        AutoMigration(from = 5, to = 6),
        AutoMigration(from = 6, to = 7),
        AutoMigration(from = 7, to = 8),
        AutoMigration(from = 8, to = 9),
        AutoMigration(from = 9, to = 10),
        AutoMigration(from = 10, to = 11),
        AutoMigration(from = 11, to = 12, spec = DeleteEmployeeInvitationEmail::class),
        AutoMigration(from = 12, to = 13),
        AutoMigration(from = 13, to = 14),
        AutoMigration(from = 14, to = 15),
        AutoMigration(from = 15, to = 16),
        AutoMigration(from = 16, to = 17),
        AutoMigration(from = 17, to = 18),
        AutoMigration(from = 18, to = 19),
        AutoMigration(from = 19, to = 20),
        AutoMigration(from = 20, to = 21),
        AutoMigration(from = 21, to = 22),
        AutoMigration(from = 23, to = 24),
        AutoMigration(from = 24, to = 25),
        AutoMigration(from = 25, to = 26),
        AutoMigration(from = 26, to = 27),
        AutoMigration(from = 27, to = 28),
        AutoMigration(from = 28, to = 29),
        AutoMigration(from = 29, to = 30),
        AutoMigration(from = 30, to = 31),
        AutoMigration(from = 31, to = 32),
        AutoMigration(from = 32, to = 33),
        AutoMigration(from = 33, to = 34, spec = AppointmentReminderMigration::class),
        AutoMigration(from = 34, to = 35),
        AutoMigration(from = 35, to = 36),
        AutoMigration(from = 36, to = 37),
        AutoMigration(from = 37, to = 38),
        AutoMigration(from = 38, to = 39),
        AutoMigration(from = 39, to = 40),
        AutoMigration(from = 40, to = 41),
        AutoMigration(from = 41, to = 42),
        AutoMigration(from = 42, to = 43),
        AutoMigration(from = 44, to = 45),
        AutoMigration(from = 45, to = 46),
        AutoMigration(from = 46, to = 47),
        AutoMigration(from = 47, to = 48),
        AutoMigration(from = 48, to = 49),
        AutoMigration(from = 49, to = 50),
        AutoMigration(from = 50, to = 51),
        AutoMigration(from = 51, to = 52),
        AutoMigration(from = 52, to = 53),
    ],
)
@ColumnTypeConverters(
    UuidConverter::class,
    DurationConverter::class,
    InstantConverter::class,
    LocalDateConverter::class,
)
@ConstructedBy(BusinessDatabaseConstructor::class)
abstract class BusinessDatabase :
    RoomDatabase(),
    BusinessDaos {

    abstract override fun profileDao(): UserProfileDao
    abstract override fun businessDao(): BusinessDao
    abstract override fun clientDao(): ClientsDao
    abstract override fun serviceDao(): ServiceDao
    abstract override fun serviceGroupDao(): ServiceGroupDao
    abstract override fun appointmentDao(): AppointmentDao
    abstract override fun appointmentRequestDao(): AppointmentRequestDao
    abstract override fun appointmentRequestConflictDao(): AppointmentRequestConflictDao
    abstract override fun appointmentSettingsDao(): AppointmentSettingsDao
    abstract override fun notificationSettingsDao(): NotificationSettingsDao
    abstract override fun legalDocumentStatusDao(): LegalDocumentStatusDao
    abstract override fun personalDataExportDao(): PersonalDataExportDao
    abstract override fun businessDataExportDao(): BusinessDataExportDao
    abstract override fun businessLinkDao(): BusinessLinkDao
    abstract override fun businessLogoDao(): BusinessLogoDao
    abstract override fun employeeInvitationDao(): EmployeeInvitationDao
    abstract override fun employeeDao(): EmployeeDao
    abstract override fun analyticsDayDao(): AnalyticsDayDao
    abstract override fun analyticsVisitDao(): AnalyticsVisitDao
    abstract override fun analyticsClientNameDao(): AnalyticsClientNameDao
    abstract override fun analyticsClientCountsDao(): AnalyticsClientCountsDao

    companion object {

        const val DATABASE_NAME = "bookkme.db"
        const val LEGACY_DATABASE_NAME = "bookk_me.db"

        fun create(builder: Builder<BusinessDatabase>): BusinessDatabase {
            return builder
                .addMigrations(DefaultBusinessRetention, EmployeeScheduleFollowingMigration)
                .fallbackToDestructiveMigrationOnDowngrade(true)
                .fallbackToDestructiveMigration(true)
                .setQueryCoroutineContext(DispatcherProvider.io)
                .build()
        }
    }
}

@Suppress("NO_ACTUAL_FOR_EXPECT")
expect object BusinessDatabaseConstructor : RoomDatabaseConstructor<BusinessDatabase> {
    override fun initialize(): BusinessDatabase
}

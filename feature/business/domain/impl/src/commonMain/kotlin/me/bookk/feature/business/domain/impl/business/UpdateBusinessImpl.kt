package me.bookk.feature.business.domain.impl.business

import me.bookk.core.coroutine.runSuspendCatching
import me.bookk.core.domain.entity.onBusinessError
import me.bookk.feature.business.domain.api.business.UpdateBusiness
import me.bookk.feature.business.domain.api.entity.Business
import me.bookk.feature.business.domain.datasource.BusinessDataSource
import me.bookk.feature.business.domain.datasource.BusinessErrorCodes
import me.bookk.feature.business.domain.datasource.BusinessLogoDataSource
import me.bookk.feature.employees.domain.api.GetEmployees
import kotlin.uuid.Uuid

internal class UpdateBusinessImpl(
    private val businessDataSource: BusinessDataSource,
    private val logoDataSource: BusinessLogoDataSource,
    private val getEmployees: GetEmployees,
) : UpdateBusiness {
    override suspend fun invoke(model: Business.Update): Business {
        val currentBusiness = requireNotNull(businessDataSource.getBusinessById(model.id))
        val savedBusiness = save(currentBusiness.updatedWith(model))
        val newBusiness = model.logo?.let { saveLogo(savedBusiness, it) } ?: savedBusiness
        if (newBusiness.schedule != currentBusiness.schedule) refreshEmployees(newBusiness)
        return newBusiness
    }

    private fun Business.updatedWith(model: Business.Update): Business {
        return copy(
            name = model.name,
            description = model.description,
            address = model.address,
            location = model.location,
            currency = model.currency,
            socials = model.socials,
            schedule = model.schedule,
            clientDataRetentionMonths =
            model.clientDataRetentionMonths ?: clientDataRetentionMonths,
            isScheduleSet = true,
        )
    }

    private suspend fun save(newBusiness: Business): Business {
        return runCatching {
            businessDataSource.updateBusiness(newBusiness)
            businessDataSource.saveBusinessInDB(newBusiness)
            newBusiness
        }
            .onBusinessError {
                when (it.errorCode) {
                    BusinessErrorCodes.BUSINESS_INVALID_CURRENCY -> {
                        throw UpdateBusiness.Error.InvalidCurrency()
                    }

                    BusinessErrorCodes.BUSINESS_CURRENCY_LOCKED -> {
                        throw UpdateBusiness.Error.CurrencyLocked()
                    }

                    BusinessErrorCodes.BUSINESS_CLIENT_DATA_RETENTION_OUT_OF_RANGE -> {
                        throw UpdateBusiness.Error.InvalidRetentionPeriod()
                    }

                    BusinessErrorCodes.BUSINESS_ACTIVE_DAY_WITHOUT_WORK_HOURS -> {
                        throw UpdateBusiness.Error.ActiveDayWithoutWorkHours()
                    }

                    BusinessErrorCodes.BUSINESS_EMPTY_WORK_HOUR_RANGE -> {
                        throw UpdateBusiness.Error.EmptyWorkHourRange()
                    }

                    BusinessErrorCodes.BUSINESS_INVALID_DAY_OFF_RANGE -> {
                        throw UpdateBusiness.Error.InvalidDayOffRange()
                    }

                    BusinessErrorCodes.BUSINESS_EXTRA_WORK_DAY_WITHOUT_WORK_HOURS -> {
                        throw UpdateBusiness.Error.ExtraWorkDayWithoutWorkHours()
                    }

                    BusinessErrorCodes.BUSINESS_EXTRA_WORK_DAY_IN_PAST -> {
                        throw UpdateBusiness.Error.ExtraWorkDayInPast()
                    }

                    BusinessErrorCodes.BUSINESS_DUPLICATE_EXTRA_WORK_DAY -> {
                        throw UpdateBusiness.Error.DuplicateExtraWorkDay()
                    }

                    BusinessErrorCodes.BUSINESS_EXTRA_WORK_DAYS_LIMIT_REACHED -> {
                        throw UpdateBusiness.Error.ExtraWorkDaysLimitReached()
                    }
                }
            }
            .getOrThrow()
    }

    private suspend fun saveLogo(business: Business, image: ByteArray): Business {
        val version = uploadLogo(business.id, image)
        logoDataSource.saveLogoInDb(business.id, version, image)
        return business.copy(logoVersion = version).also { businessDataSource.saveBusinessInDB(it) }
    }

    private suspend fun uploadLogo(businessId: Uuid, image: ByteArray): String {
        return runSuspendCatching { logoDataSource.uploadLogo(businessId, image) }
            .onBusinessError {
                if (it.errorCode in REJECTED_LOGO_CODES) throw UpdateBusiness.Error.LogoRejected()
            }
            .getOrThrow()
    }

    private suspend fun refreshEmployees(business: Business) {
        if (!business.permissions.employees.view) return
        runSuspendCatching { getEmployees.refresh(business.id) }
    }
}

private val REJECTED_LOGO_CODES = setOf(
    BusinessErrorCodes.BUSINESS_LOGO_FILE_TOO_LARGE,
    BusinessErrorCodes.BUSINESS_LOGO_FORMAT_UNSUPPORTED,
    BusinessErrorCodes.BUSINESS_LOGO_NOT_SQUARE,
    BusinessErrorCodes.BUSINESS_LOGO_DIMENSIONS_TOO_LARGE,
)

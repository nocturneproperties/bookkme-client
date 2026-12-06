package me.bookk.feature.services.data.remote.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import library.money.api.Money
import library.money.api.RemoteMoneySerializer
import me.bookk.feature.services.domain.api.service.entity.Service
import kotlin.time.Duration
import kotlin.time.Instant
import kotlin.uuid.Uuid

@Serializable
internal class ServiceRequestRemote(
    @ProtoNumber(1) val id: Uuid,
    @ProtoNumber(2) val businessId: Uuid,
    @ProtoNumber(3) val group: ServiceGroupRemote,
    @ProtoNumber(4) val name: String,
    @ProtoNumber(5) val duration: Duration,
    @ProtoNumber(6)
    @Serializable(with = RemoteMoneySerializer::class)
    val price: Money,
    @ProtoNumber(7) val isAvailable: Boolean,
    @ProtoNumber(8) val createdAt: Instant,
    @ProtoNumber(9) val employees: ServiceEmployeesRemote? = null,
) {
    companion object {
        fun fromDomain(service: Service, employeeIds: Set<Uuid>?): ServiceRequestRemote {
            return ServiceRequestRemote(
                id = service.id,
                businessId = service.businessId,
                group = ServiceGroupRemote.fromDomain(service.group),
                name = service.name,
                duration = service.duration,
                price = service.price,
                isAvailable = service.isAvailable,
                createdAt = service.createdAt,
                employees = employeeIds?.let { ServiceEmployeesRemote(it.toList()) },
            )
        }
    }
}

@Serializable
internal class ServiceEmployeesRemote(
    @ProtoNumber(1) val ids: List<Uuid> = emptyList(),
)

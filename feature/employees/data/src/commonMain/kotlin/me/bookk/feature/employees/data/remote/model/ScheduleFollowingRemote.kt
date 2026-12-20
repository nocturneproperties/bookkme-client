package me.bookk.feature.employees.data.remote.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.protobuf.ProtoNumber
import me.bookk.feature.business.domain.api.entity.ScheduleFollowing

@Serializable
internal enum class ScheduleFollowingRemote {
    @ProtoNumber(0)
    OWN,

    @ProtoNumber(1)
    WORKING_WEEK,

    @ProtoNumber(2)
    FULL,
    ;

    fun toDomain(): ScheduleFollowing {
        return when (this) {
            OWN -> ScheduleFollowing.OWN
            WORKING_WEEK -> ScheduleFollowing.WORKING_WEEK
            FULL -> ScheduleFollowing.FULL
        }
    }

    companion object {
        fun fromDomain(following: ScheduleFollowing): ScheduleFollowingRemote {
            return when (following) {
                ScheduleFollowing.OWN -> OWN
                ScheduleFollowing.WORKING_WEEK -> WORKING_WEEK
                ScheduleFollowing.FULL -> FULL
            }
        }
    }
}

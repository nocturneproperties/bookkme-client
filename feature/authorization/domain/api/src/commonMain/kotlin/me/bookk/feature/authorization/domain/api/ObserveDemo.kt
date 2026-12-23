package me.bookk.feature.authorization.domain.api

import kotlinx.coroutines.flow.Flow
import me.bookk.feature.authorization.domain.entity.Demo

interface ObserveDemo {
    operator fun invoke(): Flow<Demo?>
}

package me.bookk.feature.analytics.presentation.di

import org.koin.core.module.Module
import org.koin.dsl.module

internal expect fun platformAnalyticsDiModule(): Module

fun analyticsPresentationModule() = module {
    includes(platformAnalyticsDiModule())
}

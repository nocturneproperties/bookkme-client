package library.images.impl.di

import org.koin.core.module.Module
import org.koin.dsl.module

internal expect fun platformImagesModule(): Module

fun imagesModule() = module {
    includes(platformImagesModule())
}

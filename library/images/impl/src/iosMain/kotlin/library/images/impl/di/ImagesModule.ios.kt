package library.images.impl.di

import library.images.api.ImageProcessor
import library.images.impl.IosImageProcessor
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal actual fun platformImagesModule(): Module = module {
    factoryOf(::IosImageProcessor) bind ImageProcessor::class
}

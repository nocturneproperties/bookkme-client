package library.images.impl.di

import library.images.api.ImageProcessor
import library.images.impl.AndroidImageProcessor
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal actual fun platformImagesModule(): Module = module {
    factoryOf(::AndroidImageProcessor) bind ImageProcessor::class
}

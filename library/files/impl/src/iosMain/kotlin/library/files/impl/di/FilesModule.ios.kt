package library.files.impl.di

import library.files.api.FileProvider
import library.files.impl.IosFileProvider
import org.koin.core.module.Module
import org.koin.dsl.module

internal actual fun platformFilesModule(): Module = module {
    factory<FileProvider> { IosFileProvider() }
}

package library.device.impl.di

import library.device.api.BackgroundWork
import library.device.api.DeviceFacade
import library.device.api.ExclusiveWork
import library.device.impl.IosBackgroundWork
import library.device.impl.IosDeviceFacade
import library.device.impl.ProcessExclusiveWork
import org.koin.core.module.Module
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

internal actual fun platformDeviceModule(): Module = module {
    factoryOf(::IosDeviceFacade) bind DeviceFacade::class
    factoryOf(::IosBackgroundWork) bind BackgroundWork::class
    singleOf(::ProcessExclusiveWork) bind ExclusiveWork::class
}

package me.bookk.di

import library.cache.impl.di.cacheModule
import library.credentials.impl.di.credentialsModule
import library.device.impl.di.deviceModule
import library.encryption.impl.di.encryptionModule
import library.files.impl.di.filesModule
import library.images.impl.di.imagesModule
import library.notifications.impl.di.notificationsModule
import library.permissions.impl.di.permissionsModule
import library.picker.di.pickerModule
import library.validation.impl.di.validationModule
import org.koin.dsl.module

internal fun libraryModule() = module {
    includes(
        filesModule(),
        imagesModule(),
        permissionsModule(),
        cacheModule(),
        deviceModule(),
        credentialsModule(),
        encryptionModule(),
        validationModule(),
        pickerModule(),
        notificationsModule(),
    )
}

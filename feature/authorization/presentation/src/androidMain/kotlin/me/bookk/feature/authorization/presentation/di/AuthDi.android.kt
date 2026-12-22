package me.bookk.feature.authorization.presentation.di

import me.bookk.feature.authorization.presentation.bootstrap.BootstrapViewModel
import me.bookk.feature.authorization.presentation.screen.changeemail.ChangeEmailViewModel
import me.bookk.feature.authorization.presentation.screen.demo.DemoViewModel
import me.bookk.feature.authorization.presentation.screen.demoended.DemoEndedViewModel
import me.bookk.feature.authorization.presentation.screen.keepdemo.KeepDemoViewModel
import me.bookk.feature.authorization.presentation.screen.verifyemail.VerifyEmailViewModel
import me.bookk.feature.authorization.presentation.sign_in.SignInViewModel
import me.bookk.feature.authorization.presentation.sign_up.SignUpViewModel
import me.bookk.feature.authorization.presentation.troubleshoot.TroubleshootViewModel
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

internal actual fun platformAuthDiModule(): Module = module {
    viewModelOf(::SignUpViewModel)
    viewModelOf(::SignInViewModel)
    viewModelOf(::DemoViewModel)
    viewModelOf(::KeepDemoViewModel)
    viewModelOf(::DemoEndedViewModel)
    viewModelOf(::BootstrapViewModel)
    viewModelOf(::TroubleshootViewModel)
    viewModelOf(::VerifyEmailViewModel)
    viewModelOf(::ChangeEmailViewModel)
}

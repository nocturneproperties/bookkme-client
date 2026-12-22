package me.bookk.feature.authorization.presentation

import library.validation.api.ValidateEmail
import library.validation.api.ValidateName

internal class FakeValidateEmail : ValidateEmail {
    override fun invoke(email: String): ValidateEmail.Result {
        return if ("@" in email) {
            ValidateEmail.Result.Valid
        } else {
            ValidateEmail.Result.Invalid.Format
        }
    }
}

internal class FakeValidateName : ValidateName {
    override fun invoke(name: String): ValidateName.Result {
        return if (name.length >= 2) {
            ValidateName.Result.Valid
        } else {
            ValidateName.Result.Invalid.Length
        }
    }
}

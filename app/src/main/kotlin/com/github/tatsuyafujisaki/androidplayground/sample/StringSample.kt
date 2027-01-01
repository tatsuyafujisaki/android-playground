package com.github.tatsuyafujisaki.androidplayground.sample

import android.util.Patterns

object StringSample {
    fun isValidEmailAddress(emailAddress: String) =
        Patterns.EMAIL_ADDRESS.matcher(emailAddress).matches()

    fun isValidPhoneNumber(phoneNumber: String) = Patterns.PHONE.matcher(phoneNumber).matches()
}

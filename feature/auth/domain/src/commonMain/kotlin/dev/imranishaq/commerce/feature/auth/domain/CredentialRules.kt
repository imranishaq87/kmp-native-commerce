package dev.imranishaq.commerce.feature.auth.domain

private val EMAIL = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

fun emailError(email: String): String? =
    if (EMAIL.matches(email.trim())) null else "email.invalid"

fun passwordError(password: String): String? =
    if (password.length >= 8) null else "password.tooShort"

fun nameError(name: String): String? =
    if (name.trim().length >= 2) null else "name.tooShort"

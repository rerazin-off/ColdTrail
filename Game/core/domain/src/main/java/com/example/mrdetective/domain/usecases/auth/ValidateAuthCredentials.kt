package com.example.mrdetective.domain.usecases.auth

private val EmailPattern = Regex("[^@\\s]+@[^@\\s.]+(?:\\.[^@\\s.]+)+")

/** Проверяет общие учётные данные форм входа и регистрации. */
fun validateAuthCredentials(
    email: String,
    password: String,
    register: Boolean,
): String? =
    when {
        !EmailPattern.matches(email.trim()) -> "Введите корректный адрес почты."
        password.isBlank() -> "Введите пароль."
        register && password.length < 6 -> "Пароль должен содержать не менее 6 символов."
        else -> null
    }

/** Проверяет подтверждение пароля и длину никнейма, заданную в профиле. */
fun validateRegistrationFields(
    password: String,
    passwordConfirmation: String,
    nickname: String,
): String? {
    val name = nickname.trim()
    return when {
        password != passwordConfirmation -> "Пароли не совпадают."
        name.codePointCount(0, name.length) !in 2..30 -> "Никнейм должен содержать от 2 до 30 символов."
        else -> null
    }
}

package com.example.mrdetective.data

import com.example.mrdetective.data.remote.dto.AuthRequestDto
import com.example.mrdetective.data.remote.dto.AuthResponseDto
import com.example.mrdetective.data.remote.dto.AuthUserDto
import com.example.mrdetective.data.remote.dto.SignUpRequestDto
import com.google.gson.GsonBuilder
import org.junit.Assert.assertEquals
import org.junit.Test

/** Проверяет, что имена полей JSON авторизации заданы явно. */
class AuthDtosTest {
    private val gson = GsonBuilder().setFieldNamingStrategy { "renamed_${it.name}" }.create()

    /** Проверяет имена полей в запросах регистрации и входа. */
    @Test
    fun keepsAuthRequestKeys() {
        val email = "player@example.com"
        val password = "test-password"
        val signUp = gson.toJsonTree(SignUpRequestDto(email, password)).asJsonObject
        val signIn = gson.toJsonTree(AuthRequestDto(email, password)).asJsonObject

        assertEquals(setOf("email", "password", "data"), signUp.keySet())
        assertEquals(setOf("email", "password"), signIn.keySet())
        assertEquals(email, signUp["email"].asString)
        assertEquals(password, signUp["password"].asString)
    }

    /** Проверяет ответы с идентификатором пользователя в объекте user и в корне JSON. */
    @Test
    fun readsBothAuthResponseShapes() {
        val withSession = """{"access_token":"token","user":{"id":"player-id","email":"player@example.com"}}"""
        val withoutSession = """{"id":"player-id"}"""

        assertEquals(AuthUserDto("player-id", "player@example.com"), gson.fromJson(withSession, AuthResponseDto::class.java).user)
        assertEquals("player-id", gson.fromJson(withoutSession, AuthResponseDto::class.java).id)
    }
}

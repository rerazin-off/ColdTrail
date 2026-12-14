package com.example.mrdetective.data

import com.example.mrdetective.data.remote.dto.CameraCaptureDto
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Test

/** Проверяет повторную отправку снимков, сохранённых предыдущей APK-сборкой. */
class CameraCaptureDtoTest {
    /** Читает прежние имена в очереди и сохраняет новые записи с постоянными именами. */
    @Test
    fun readsPreviousReleaseQueueEntry() {
        val gson = Gson()
        val previousPayload = """{"p_investigation":17,"b":4,"c":2,"d":"photo.jpg"}"""
        val request = gson.fromJson(previousPayload, CameraCaptureDto::class.java)

        assertEquals(CameraCaptureDto(17, 4, 2, "photo.jpg"), request)
        assertEquals(setOf("p_investigation", "puzzleId", "clueId", "filePath"), gson.toJsonTree(request).asJsonObject.keySet())
    }
}

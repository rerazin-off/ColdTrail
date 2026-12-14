package com.example.mrdetective.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Идентификатор, путь к изображению и название улики для поиска на сцене.
 *
 * @property id Идентификатор улики на сцене.
 * @property image Путь к изображению в хранилище, если оно задано.
 * @property title Название дела, улики или головоломки для отображения.
 */
data class SceneClueImageDto(
    @SerializedName("id") val id: Int,
    @SerializedName("image") val image: String?,
    @SerializedName("title") val title: String,
)

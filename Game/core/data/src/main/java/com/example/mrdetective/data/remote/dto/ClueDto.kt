package com.example.mrdetective.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * Запись улики из REST API Supabase.
 *
 * @property id Идентификатор улики.
 * @property caseId Идентификатор дела, к которому относится запись или операция.
 * @property title Название улики из Supabase.
 * @property description Текстовое описание объекта.
 * @property image Путь к изображению в хранилище, если оно задано.
 * @property createdAt Время создания записи.
 */
data class ClueDto(
    @SerializedName("id") val id: Int,
    @SerializedName("case_id") val caseId: Int,
    @SerializedName("title") val title: String,
    @SerializedName("description") val description: String,
    @SerializedName("image") val image: String?,
    @SerializedName("create_at") val createdAt: String? = null,
)

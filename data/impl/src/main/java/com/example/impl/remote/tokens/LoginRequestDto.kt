package com.example.impl.remote.tokens

import android.os.Build
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.Locale

@Serializable
data class LoginRequestDto(
    @SerialName("device_id")
    val deviceId: String,
    @SerialName("brand")
    val brand: String = Build.BRAND,
    @SerialName("model")
    val model: String = Build.MODEL,
    @SerialName("language")
    val language: String= Locale.getDefault().language,
    @SerialName("software_version")
    val softwareVersion: String = Build.VERSION.RELEASE

)

package com.pei.sigaprentan.data.model

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("status") val status: String, // success, error
    @SerializedName("message") val message: String,
    @SerializedName("data") val data: T?,
    @SerializedName("errors") val errors: Map<String, List<String>>?,
    @SerializedName("meta") val meta: Map<String, Any>?
)

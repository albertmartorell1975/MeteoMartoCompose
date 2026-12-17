package com.martorell.albert.meteomartocompose.data.city.response

import com.google.gson.annotations.SerializedName

data class Rain(
    @SerializedName("1h")
    val oneHour: Double?,
    @SerializedName("3h")
    val threeHours: Double?,
)

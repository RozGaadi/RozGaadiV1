package com.example.myapplication.model

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class Job(
    var id: String = "",
    var title: String = "",
    var description: String = "",
    var city: String = "",
    var providerId: String = "",
    var providerName: String = ""
)

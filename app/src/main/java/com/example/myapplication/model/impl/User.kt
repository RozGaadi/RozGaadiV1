package com.example.myapplication.model.impl

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class User(
    var id: String = "",
    var username: String = "",
    var email: String = "",
    var mobileNumber: String = "",
    var createdAt: Long = System.currentTimeMillis()
) {
    constructor() : this("", "", "", "", System.currentTimeMillis())
}

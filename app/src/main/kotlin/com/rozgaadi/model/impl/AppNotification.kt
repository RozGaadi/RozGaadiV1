package com.rozgaadi.model.impl

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class AppNotification(
    var id: String = "",
    var title: String = "",
    var message: String = "",
    var type: String = "", // e.g., "JobPosted", "ApplicationAccepted"
    var senderId: String = "",
    var timestamp: Long = System.currentTimeMillis(),
    var isRead: Boolean = false
) {
    constructor() : this("", "", "", "", "", System.currentTimeMillis(), false)
}

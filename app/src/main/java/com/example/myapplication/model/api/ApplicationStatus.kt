package com.example.myapplication.model.api

import androidx.compose.ui.graphics.Color

sealed class ApplicationStatus(val label: String, val color: Color) {
    object Pending : ApplicationStatus("Pending", Color(0xFFF59E0B)) // Amber
    object Accepted : ApplicationStatus("Accepted", Color(0xFF10B981)) // Success Green
    object Rejected : ApplicationStatus("Rejected", Color(0xFFEF4444)) // Red
    
    companion object {
        fun fromString(status: String): ApplicationStatus {
            return when (status.lowercase()) {
                "accepted" -> ACCEPTED
                "rejected" -> REJECTED
                else -> Pending
            }
        }
    }
}

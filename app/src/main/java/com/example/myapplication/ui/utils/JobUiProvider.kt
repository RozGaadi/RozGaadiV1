package com.example.myapplication.ui.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.myapplication.model.impl.Job

data class JobUiMetadata(
    val icon: ImageVector,
    val contentDescription: String? = null
)

object JobUiProvider {
    /**
     * Maps job types to their corresponding UI metadata.
     * This follows the Open/Closed Principle: you can extend support for new job types
     * by simply adding them to this map without changing the Screen logic.
     */
    private val typeMetadata = mapOf(
        "Farming" to JobUiMetadata(Icons.Default.Agriculture, "Farming work"),
        "Electrician" to JobUiMetadata(Icons.Default.ElectricBolt, "Electrician work"),
        "Construction" to JobUiMetadata(Icons.Default.Construction, "Construction work"),
        "General" to JobUiMetadata(Icons.Default.Work, "General work")
    )

    fun getMetadata(jobType: String): JobUiMetadata {
        return typeMetadata[jobType] ?: typeMetadata["General"]!!
    }
}

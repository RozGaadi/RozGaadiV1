package com.rozgaadi.ui.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import com.rozgaadi.R

object JobUiProvider {
    /**
     * Maps job types to their corresponding UI metadata.
     * This follows the Open/Closed Principle: you can extend support for new job types
     * by simply adding them to this map without changing the Screen logic.
     */
    private val typeMetadata = mapOf(
        "Farming" to JobUiMetadata(Icons.Default.Agriculture, "Farming work", R.string.job_type_farming),
        "Electrician" to JobUiMetadata(Icons.Default.ElectricBolt, "Electrician work", R.string.job_type_electrician),
        "Construction" to JobUiMetadata(Icons.Default.Construction, "Construction work", R.string.job_type_construction),
        "General" to JobUiMetadata(Icons.Default.Work, "General work", R.string.job_type_general)
    )

    fun getMetadata(jobType: String): JobUiMetadata {
        return typeMetadata[jobType] ?: typeMetadata["General"]!!
    }
}

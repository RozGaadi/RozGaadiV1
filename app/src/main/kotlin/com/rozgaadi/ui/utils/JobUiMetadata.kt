package com.rozgaadi.ui.utils

import androidx.compose.ui.graphics.vector.ImageVector
import com.rozgaadi.R

data class JobUiMetadata(
    val icon: ImageVector,
    val contentDescription: String? = null,
    val titleRes: Int = R.string.job_type_general
)

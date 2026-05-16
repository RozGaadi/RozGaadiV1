package com.rozgaadi.ui.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import org.junit.Assert.*
import org.junit.Test

class JobUiMetadataTest {

    @Test
    fun `JobUiMetadata stores icon and content description`() {
        val icon = Icons.Default.Home
        val description = "Home Icon"
        val metadata = JobUiMetadata(icon, description)
        
        assertEquals(icon, metadata.icon)
        assertEquals(description, metadata.contentDescription)
    }

    @Test
    fun `JobUiMetadata has default null content description`() {
        val icon = Icons.Default.Home
        val metadata = JobUiMetadata(icon)
        
        assertNull(metadata.contentDescription)
    }
}

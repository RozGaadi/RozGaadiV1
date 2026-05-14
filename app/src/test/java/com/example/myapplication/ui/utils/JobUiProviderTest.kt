package com.example.myapplication.ui.utils

import org.junit.Assert.*
import org.junit.Test

class JobUiProviderTest {

    @Test
    fun `getMetadata returns correct info for Farming`() {
        val metadata = JobUiProvider.getMetadata("Farming")
        assertEquals("Farming work", metadata.contentDescription)
        assertNotNull(metadata.icon)
    }

    @Test
    fun `getMetadata returns default for unknown type`() {
        val metadata = JobUiProvider.getMetadata("Unknown")
        assertEquals("General work", metadata.contentDescription)
    }
}

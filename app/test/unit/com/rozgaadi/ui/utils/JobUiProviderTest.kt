package com.rozgaadi.ui.utils

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import org.junit.Assert.*
import org.junit.Test

class JobUiProviderTest {

    @Test
    fun `getMetadata returns correct icon for Farming`() {
        val metadata = JobUiProvider.getMetadata("Farming")
        assertEquals(Icons.Default.Agriculture, metadata.icon)
        assertEquals("Farming work", metadata.contentDescription)
    }

    @Test
    fun `getMetadata returns correct icon for Electrician`() {
        val metadata = JobUiProvider.getMetadata("Electrician")
        assertEquals(Icons.Default.ElectricBolt, metadata.icon)
    }

    @Test
    fun `getMetadata returns correct icon for Construction`() {
        val metadata = JobUiProvider.getMetadata("Construction")
        assertEquals(Icons.Default.Construction, metadata.icon)
    }

    @Test
    fun `getMetadata returns General for unknown types`() {
        val metadata = JobUiProvider.getMetadata("UnknownType")
        assertEquals(Icons.Default.Work, metadata.icon)
        assertEquals("General work", metadata.contentDescription)
    }
}

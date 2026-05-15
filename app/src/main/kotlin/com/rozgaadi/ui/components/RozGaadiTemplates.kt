package com.rozgaadi.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Standard layout for screens in RozGaadi.
 * Designed with a modern, private-sector startup aesthetic.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RozGaadiScreen(
    title: String? = null,
    showTopBar: Boolean = true,
    navigationIcon: @Composable (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val background = MaterialTheme.colorScheme.background
    val surface = MaterialTheme.colorScheme.surface
    val gradientBrush = remember(primaryContainer, background) {
        Brush.verticalGradient(
            colors = listOf(
                primaryContainer.copy(alpha = 0.15f),
                background.copy(alpha = 0.95f),
                background
            )
        )
    }

    Scaffold(
        topBar = {
            if (showTopBar && title != null) {
                TopAppBar(
                    title = { 
                        Text(
                            text = title, 
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("screen_title")
                        ) 
                    },
                    navigationIcon = navigationIcon ?: {},
                    actions = actions,
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color.Transparent,
                        scrolledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)
                    )
                )
            }
        },
        containerColor = background
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(brush = gradientBrush)
        ) {
            content(innerPadding)
        }
    }
}

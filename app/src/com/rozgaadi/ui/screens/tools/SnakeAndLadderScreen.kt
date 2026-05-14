package com.example.myapplication.ui.screens.tools

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.components.RozGaadiScreen
import kotlin.random.Random

@Composable
fun SnakeAndLadderScreen(onBack: () -> Unit) {
    var playerPosition by remember { mutableStateOf(1) }
    var lastDiceRoll by remember { mutableStateOf(0) }
    val snakes = mapOf(17 to 7, 54 to 34, 62 to 19, 98 to 79)
    val ladders = mapOf(3 to 38, 24 to 33, 42 to 93, 72 to 84)

    fun rollDice() {
        val roll = Random.nextInt(1, 7)
        lastDiceRoll = roll
        var nextPosition = playerPosition + roll
        if (nextPosition <= 100) {
            nextPosition = snakes[nextPosition] ?: nextPosition
            nextPosition = ladders[nextPosition] ?: nextPosition
            playerPosition = nextPosition
        }
    }

    RozGaadiScreen(
        title = "Hunar Break",
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(16.dp), 
            horizontalAlignment = Alignment.CenterHorizontally, 
            verticalArrangement = Arrangement.Center
        ) {
            Text("Quick Game", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
            Spacer(modifier = Modifier.height(24.dp))
            
            Surface(
                modifier = Modifier.size(320.dp),
                shape = RoundedCornerShape(12.dp),
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primaryContainer)
            ) {
                LazyVerticalGrid(columns = GridCells.Fixed(10), modifier = Modifier.fillMaxSize().padding(4.dp)) {
                    items(100) { index ->
                        val cellNumber = 100 - index
                        val isPlayerHere = playerPosition == cellNumber
                        Box(
                            modifier = Modifier
                                .aspectRatio(1f)
                                .padding(1.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    when {
                                        isPlayerHere -> MaterialTheme.colorScheme.primary
                                        snakes.containsKey(cellNumber) -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                                        ladders.containsKey(cellNumber) -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
                                        else -> Color.White
                                    }
                                ), 
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (isPlayerHere) "●" else cellNumber.toString(), 
                                fontSize = 8.sp, 
                                fontWeight = if (isPlayerHere) FontWeight.Bold else FontWeight.Normal,
                                color = if (isPlayerHere) Color.White else Color.Black.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.size(48.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(lastDiceRoll.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
                    }
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text("Current Step", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                    Text("$playerPosition / 100", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            if (playerPosition == 100) {
                Text("Victory! 🎉", style = MaterialTheme.typography.displaySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Black)
                Button(onClick = { playerPosition = 1; lastDiceRoll = 0 }, modifier = Modifier.padding(top = 16.dp)) { Text("PLAY AGAIN") }
            } else {
                Button(
                    onClick = { rollDice() }, 
                    modifier = Modifier.fillMaxWidth().height(60.dp),
                    shape = RoundedCornerShape(16.dp)
                ) { 
                    Text("ROLL DICE 🎲", fontWeight = FontWeight.Black) 
                }
            }
        }
    }
}

package com.example.myapplication.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.components.RozGaadiScreen
import kotlin.random.Random

@Composable
fun CalculatorScreen(onBack: () -> Unit) {
    var displayText by remember { mutableStateOf("0") }
    var operand1 by remember { mutableStateOf<Double?>(null) }
    var operator by remember { mutableStateOf<String?>(null) }
    var isNewNumber by remember { mutableStateOf(true) }

    fun onNumberClick(number: String) {
        if (isNewNumber) { displayText = number; isNewNumber = false }
        else displayText = if (displayText == "0") number else displayText + number
    }

    fun onOperatorClick(op: String) { operand1 = displayText.toDoubleOrNull(); operator = op; isNewNumber = true }

    fun onEqualClick() {
        val operand2 = displayText.toDoubleOrNull()
        if (operand1 != null && operand2 != null && operator != null) {
            val result = when (operator) {
                "+" -> operand1!! + operand2
                "-" -> operand1!! - operand2
                "*" -> operand1!! * operand2
                "/" -> if (operand2 != 0.0) operand1!! / operand2 else Double.NaN
                else -> 0.0
            }
            displayText = if (result % 1 == 0.0) result.toInt().toString() else result.toString()
            operand1 = null; operator = null; isNewNumber = true
        }
    }

    fun onClearClick() { displayText = "0"; operand1 = null; operator = null; isNewNumber = true }

    RozGaadiScreen(
        title = "Utility Calculator",
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp)) {
            Surface(
                modifier = Modifier.fillMaxWidth().weight(1f),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            ) {
                Text(
                    text = displayText, 
                    modifier = Modifier.fillMaxSize().padding(24.dp).wrapContentHeight(Alignment.Bottom), 
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.End, 
                    maxLines = 2,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            val buttons = listOf(
                listOf("7", "8", "9", "/"), 
                listOf("4", "5", "6", "*"), 
                listOf("1", "2", "3", "-"), 
                listOf("C", "0", "=", "+")
            )
            
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                buttons.forEach { row ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        row.forEach { symbol ->
                            val isOperator = symbol in listOf("/", "*", "-", "+", "=")
                            val isClear = symbol == "C"
                            
                            Surface(
                                modifier = Modifier.weight(1f).aspectRatio(1f).clickable {
                                    when {
                                        symbol.all { it.isDigit() } -> onNumberClick(symbol)
                                        symbol == "C" -> onClearClick()
                                        symbol == "=" -> onEqualClick()
                                        else -> onOperatorClick(symbol)
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = when {
                                    isOperator -> MaterialTheme.colorScheme.primary
                                    isClear -> MaterialTheme.colorScheme.errorContainer
                                    else -> MaterialTheme.colorScheme.surface
                                },
                                shadowElevation = 2.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = symbol, 
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            isOperator -> Color.White
                                            isClear -> MaterialTheme.colorScheme.error
                                            else -> MaterialTheme.colorScheme.onSurface
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GoogleSearchScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    
    RozGaadiScreen(
        title = "Resource Search",
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp), 
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(100.dp),
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Search, null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text("Knowledge Base", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Black)
            Text("Find information or resources nearby", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.secondary)
            
            Spacer(modifier = Modifier.height(40.dp))
            
            OutlinedTextField(
                value = searchQuery, 
                onValueChange = { searchQuery = it }, 
                label = { Text("What are you looking for?") }, 
                placeholder = { Text("e.g. Hardware store near me") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Button(
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=$searchQuery"))
                    context.startActivity(intent)
                }, 
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(16.dp),
                enabled = searchQuery.isNotBlank()
            ) { 
                Text("SEARCH ON GOOGLE", fontWeight = FontWeight.Black) 
            }
        }
    }
}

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

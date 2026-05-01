package com.example.myapplication.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.random.Random

@Composable
fun CalculatorScreen() {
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

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(text = displayText, modifier = Modifier.fillMaxWidth().weight(1f).wrapContentHeight(Alignment.Bottom), fontSize = 64.sp, textAlign = TextAlign.End, maxLines = 2)
        val buttons = listOf(listOf("7", "8", "9", "/"), listOf("4", "5", "6", "*"), listOf("1", "2", "3", "-"), listOf("C", "0", "=", "+"))
        buttons.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { symbol ->
                    Button(onClick = {
                        when {
                            symbol.all { it.isDigit() } -> onNumberClick(symbol)
                            symbol == "C" -> onClearClick()
                            symbol == "=" -> onEqualClick()
                            else -> onOperatorClick(symbol)
                        }
                    }, modifier = Modifier.weight(1f).aspectRatio(1f), shape = MaterialTheme.shapes.medium) { Text(text = symbol, fontSize = 24.sp) }
                }
            }
        }
    }
}

@Composable
fun GoogleSearchScreen() {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("amazon") }
    Column(modifier = Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Google Search", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        OutlinedTextField(value = searchQuery, onValueChange = { searchQuery = it }, label = { Text("Search anything...") }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(16.dp))
        Button(onClick = {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/search?q=$searchQuery"))
            context.startActivity(intent)
        }, modifier = Modifier.fillMaxWidth()) { Text("Search on Google") }
    }
}

@Composable
fun SnakeAndLadderScreen() {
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

    Column(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text("Snake & Ladder", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))
        Box(modifier = Modifier.size(300.dp).background(Color.LightGray, RoundedCornerShape(8.dp)).padding(4.dp)) {
            LazyVerticalGrid(columns = GridCells.Fixed(10), modifier = Modifier.fillMaxSize()) {
                items(100) { index ->
                    val cellNumber = 100 - index
                    val isPlayerHere = playerPosition == cellNumber
                    Box(modifier = Modifier.aspectRatio(1f).padding(1.dp).background(if (isPlayerHere) Color.Red else Color.White), contentAlignment = Alignment.Center) {
                        Text(text = if (isPlayerHere) "P" else cellNumber.toString(), fontSize = 10.sp, color = if (isPlayerHere) Color.White else Color.Black)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Text("Current Position: $playerPosition", fontSize = 20.sp)
        if (lastDiceRoll > 0) Text("Last Roll: $lastDiceRoll", fontSize = 18.sp, color = Color.Gray)
        if (playerPosition == 100) {
            Text("You Won! 🎉", fontSize = 32.sp, color = Color.Green, fontWeight = FontWeight.Bold)
            Button(onClick = { playerPosition = 1; lastDiceRoll = 0 }) { Text("Restart") }
        } else {
            Button(onClick = { rollDice() }, modifier = Modifier.padding(top = 16.dp)) { Text("Roll Dice 🎲") }
        }
    }
}

package com.example.myapplication.ui.screens.tools

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.components.RozGaadiScreen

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
                    textAlign = androidx.compose.ui.text.style.TextAlign.End, 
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

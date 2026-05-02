package com.example.myapplication.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForwardIos
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun RoleCard(title: String, description: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }, 
        shape = RoundedCornerShape(20.dp), 
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f)), 
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(modifier = Modifier.padding(24.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(56.dp).background(color, CircleShape), contentAlignment = Alignment.Center) { 
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp)) 
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column { 
                Text(text = title, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = color)
                Text(text = description, fontSize = 14.sp, color = Color.DarkGray) 
            }
        }
    }
}

@Composable
fun ServiceCard(title: String, description: String, icon: ImageVector, color: Color, onClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().clickable { onClick() }, shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f)), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Row(modifier = Modifier.padding(20.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(52.dp).background(color, RoundedCornerShape(14.dp)), contentAlignment = Alignment.Center) { Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp)) }
            Spacer(modifier = Modifier.width(16.dp))
            Column { Text(text = title, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, color = color); Text(text = description, fontSize = 14.sp, color = Color.DarkGray) }
            Spacer(modifier = Modifier.weight(1f)); Icon(Icons.AutoMirrored.Filled.ArrowForwardIos, contentDescription = null, tint = color.copy(alpha = 0.7f), modifier = Modifier.size(16.dp))
        }
    }
}

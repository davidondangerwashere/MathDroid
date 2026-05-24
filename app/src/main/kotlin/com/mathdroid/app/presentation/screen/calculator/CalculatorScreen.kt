package com.mathdroid.app.presentation.screen.calculator

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun CalculatorScreen(viewModel: CalculatorViewModel = viewModel()) {
    val display by viewModel.display.collectAsState()
    
    // Full keyboard layout
    val buttons = listOf(
        "7", "8", "9", "/", "DEL",
        "4", "5", "6", "*", ",",
        "1", "2", "3", "-", "(",
        "0", ".", "=", "+", ")",
        "a", "b", "c", "x", "y",
        "sin", "cos", "tan", "int", "der"
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = display,
            onValueChange = {},
            modifier = Modifier.fillMaxWidth().weight(0.2f),
            readOnly = true,
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 24.sp)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(buttons.size) { index ->
                val btn = buttons[index]
                Button(onClick = { viewModel.onAction(btn) }, modifier = Modifier.height(50.dp)) {
                    Text(text = btn, fontSize = 14.sp)
                }
            }
        }
        Button(onClick = { viewModel.onAction("C") }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            Text("Clear All")
        }
    }
}

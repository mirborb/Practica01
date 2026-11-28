package com.example.helloword

import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding

@Composable
fun FirstScreen (onNavigateToSecondScreen:(String) -> Unit)
{
    var textoingresado by remember{
        mutableStateOf("")
    }
    Scaffold(
        containerColor = Color (0xFFE3F2FD)
    ) { innerPadding ->
    Column (
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
               .padding(16.dp),

            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        )
        {
            OutlinedTextField(
                value = textoingresado,
                onValueChange= {
                    textoingresado = it
                },
                label ={
                    Text ("escribe tu texto ")
                },
                modifier = Modifier.fillMaxWidth()

            )
            Spacer (modifier = Modifier.height(20.dp))
            Button (onClick = {
                if (textoingresado.isNotBlank()) {
                    onNavigateToSecondScreen(textoingresado)
                }
            }
            ){
                Text ("ir a secondscreen ")
            }
        }
    }
}
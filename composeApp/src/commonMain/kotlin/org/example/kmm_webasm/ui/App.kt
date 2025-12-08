package org.example.kmm_webasm.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import org.example.kmm_webasm.ui.screens.ChatScreen
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
fun App() {
    MaterialTheme {
        ChatScreen()
    }
}

@Preview
@Composable
fun Preview() {
    App()
}
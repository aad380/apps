package org.cs.pricecomparator

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Price Comparator",
        state = rememberWindowState(width = 720.dp, height = 800.dp),
    ) {
        App()
    }
}

package com.tugasku.app.ui.tasks

import androidx.compose.ui.graphics.Color
import com.tugasku.app.data.PRIORITY_HIGH
import com.tugasku.app.data.PRIORITY_LOW
import com.tugasku.app.data.PRIORITY_MEDIUM

fun priorityLabel(priority: Int): String = when (priority) {
    PRIORITY_HIGH -> "Tinggi"
    PRIORITY_LOW -> "Rendah"
    else -> "Sedang"
}

fun priorityColor(priority: Int): Color = when (priority) {
    PRIORITY_HIGH -> Color(0xFFD32F2F)
    PRIORITY_LOW -> Color(0xFF9E9E9E)
    else -> Color(0xFFF9A825)
}

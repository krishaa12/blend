package com.example.blend.util

fun Long.timeAgo(): String {
    val diff = System.currentTimeMillis() - this
    val min = 60_000L
    val hour = 60 * min
    val day = 24 * hour
    return when {
        diff < min -> "just now"
        diff < hour -> "${diff / min} min ago"
        diff < day -> "${diff / hour} hours ago"
        diff < 2 * day -> "yesterday"
        else -> "${diff / day} days ago"
    }
}

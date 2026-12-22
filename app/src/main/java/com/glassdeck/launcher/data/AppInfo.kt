package com.glassdeck.launcher.data

import android.graphics.drawable.Drawable

data class AppInfo(
    val packageName: String,
    val activityName: String,
    val label: String,
    val defaultCategory: String,
    val icon: Drawable
) {
    val sortLetter: String
        get() {
            val first = label.trim().firstOrNull()?.uppercaseChar() ?: '#'
            return if (first in 'A'..'Z') first.toString() else "#"
        }
}

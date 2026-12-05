package com.example.chordin.data.model

enum class ThemeMode {
    System,
    Light,
    Dark;

    companion object {
        fun fromStorage(value: String?): ThemeMode =
            entries.firstOrNull { it.name == value } ?: System
    }
}

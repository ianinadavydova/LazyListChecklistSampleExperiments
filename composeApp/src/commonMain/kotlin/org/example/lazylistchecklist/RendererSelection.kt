package org.example.lazylistchecklist

enum class RendererSelection(
    val label: String,
    val envValue: String?,
) {
    Default("Default", null),
    Metal("Metal", "METAL"),
    Software("Software", "SOFTWARE_COMPAT"),
}

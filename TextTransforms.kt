package com.ryb.keyboard.utilities

object TextTransforms {
    fun toTitleCase(input: String) = input.split(" ").joinToString(" ") { w -> w.lowercase().replaceFirstChar { it.uppercase() } }
    fun removeExtraSpaces(input: String) = input.lines().joinToString("\n") { it.replace(Regex("[ \t]+"), " ").trim() }
    fun removeDuplicateLines(input: String) = input.lines().distinct().joinToString("\n")
    fun reverseText(input: String) = input.reversed()
    fun sortLines(input: String) = input.lines().sorted().joinToString("\n")
}

package com.ryb.keyboard.themes

import android.graphics.Color

data class RybPalette(
    val background: Int,
    val keyboardSurface: Int,
    val keySurface: Int,
    val skyAccent: Int,
    val brownAccent: Int,
    val primaryText: Int,
    val secondaryText: Int
)

object RybThemes {
    val Dark = RybPalette(
        Color.parseColor("#17191C"), Color.parseColor("#22262B"), Color.parseColor("#30363D"),
        Color.parseColor("#83B7D2"), Color.parseColor("#94745E"), Color.parseColor("#E9EDF0"), Color.parseColor("#9BA4AC")
    )
    val Light = RybPalette(
        Color.parseColor("#ECEEF0"), Color.parseColor("#D5DBE1"), Color.parseColor("#F7F8FA"),
        Color.parseColor("#3B7898"), Color.parseColor("#7A5C47"), Color.parseColor("#17191C"), Color.parseColor("#525C66")
    )
}

package com.example.JuegaPartidos.ui

fun fecha(iso: String?): String {
    val p = iso.orEmpty().take(10).split("-")
    return if (p.size == 3) "${p[2]}/${p[1]}/${p[0]}" else iso.orEmpty()
}

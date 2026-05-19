package com.example.cookbookplanner

import com.example.cookbookplanner.R

object ImageHelper {

    // Liste des images disponibles dans drawable
    val availableImages = listOf(
        "tajine",
        "couscous",
        "harira",
        "pastilla",
        "mechoui"
        // Ajoute ici les noms de tes images (sans extension)
    )

    // Convertit le nom en ressource drawable
    fun getDrawableId(context: android.content.Context, name: String): Int {
        if (name.isEmpty() || name.isBlank()) return R.drawable.ic_launcher_background
        val id = context.resources.getIdentifier(name, "drawable", context.packageName)
        return if (id != 0) id else R.drawable.ic_launcher_background
    }
}

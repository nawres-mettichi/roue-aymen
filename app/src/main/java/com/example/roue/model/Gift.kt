package com.example.roue.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entité Room représentant un cadeau dans la roue de la chance
 * 
 * @param id Identifiant unique du cadeau
 * @param name Nom affiché du cadeau
 * @param stock Nombre d'exemplaires disponibles (0 = épuisé)
 * @param probability Probabilité de gain en pourcentage
 * @param imageResId Ressource drawable de l'image du cadeau
 */
@Entity(tableName = "gifts")
data class Gift(
    @PrimaryKey
    val id: String,
    var name: String,
    var stock: Int,
    var probability: Float,
    val imageResId: Int
) {
    /**
     * Vérifie si le cadeau est disponible (stock > 0)
     */
    fun isAvailable(): Boolean = stock > 0
}



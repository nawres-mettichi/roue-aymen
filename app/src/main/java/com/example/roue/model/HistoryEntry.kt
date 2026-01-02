package com.example.roue.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entité Room représentant une entrée dans l'historique des gains
 * 
 * @param id Identifiant unique auto-généré
 * @param date Date et heure du gain (format: dd/MM/yyyy HH:mm:ss)
 * @param giftName Nom du cadeau gagné
 * @param stockRemaining Stock restant après le gain
 * @param imageResId Ressource drawable de l'image du cadeau
 */
@Entity(tableName = "history")
data class HistoryEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,
    val giftName: String,
    val stockRemaining: Int,
    val imageResId: Int
)



package com.example.roue.data

import com.example.roue.data.dao.HistoryDao
import com.example.roue.model.HistoryEntry
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.*

/**
 * Gestionnaire de l'historique des gains avec persistance Room
 * Gère l'ajout et la récupération des entrées d'historique dans la base de données
 */
class HistoryManager(private val historyDao: HistoryDao) {
    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())

    /**
     * Ajoute une entrée à l'historique dans la base de données
     * 
     * @param giftName Nom du cadeau gagné
     * @param stockRemaining Stock restant après le gain
     * @param imageResId Ressource drawable de l'image du cadeau
     */
    suspend fun addEntry(giftName: String, stockRemaining: Int, imageResId: Int) {
        val entry = HistoryEntry(
            date = dateFormat.format(Date()),
            giftName = giftName,
            stockRemaining = stockRemaining,
            imageResId = imageResId
        )
        historyDao.insertHistoryEntry(entry)
    }

    /**
     * Récupère toutes les entrées de l'historique depuis la base de données
     * Les entrées les plus récentes sont en premier (Flow réactif)
     */
    fun getAllEntries(): Flow<List<HistoryEntry>> = historyDao.getAllHistory()

    /**
     * Récupère toutes les entrées de l'historique de manière synchrone
     * Les entrées les plus récentes sont en premier
     */
    suspend fun getAllEntriesSync(): List<HistoryEntry> = historyDao.getAllHistorySync()

    /**
     * Vérifie si l'historique est vide
     */
    suspend fun isEmpty(): Boolean {
        return historyDao.getHistoryCount() == 0
    }

    /**
     * Efface tout l'historique de la base de données
     */
    suspend fun clear() {
        historyDao.clearAllHistory()
    }

    /**
     * Récupère les N dernières entrées d'historique
     */
    fun getLastEntries(limit: Int): Flow<List<HistoryEntry>> {
        return historyDao.getLastHistoryEntries(limit)
    }

    /**
     * Récupère l'historique pour un cadeau spécifique
     */
    fun getHistoryByGiftName(giftName: String): Flow<List<HistoryEntry>> {
        return historyDao.getHistoryByGiftName(giftName)
    }

    /**
     * Récupère l'historique pour une date spécifique
     */
    fun getHistoryByDate(date: String): Flow<List<HistoryEntry>> {
        return historyDao.getHistoryByDate(date)
    }

    /**
     * Supprime une entrée d'historique spécifique
     */
    suspend fun deleteEntry(entry: HistoryEntry) {
        historyDao.deleteHistoryEntry(entry)
    }

    /**
     * Supprime une entrée d'historique par son ID
     */
    suspend fun deleteEntryById(id: Long) {
        historyDao.deleteHistoryEntryById(id)
    }
}


package com.example.roue.data

import com.example.roue.data.dao.GiftDao
import com.example.roue.model.Gift
import kotlinx.coroutines.flow.Flow

/**
 * Gestionnaire des cadeaux avec persistance Room
 * Gère toutes les opérations CRUD pour les cadeaux dans la base de données
 */
class GiftManager(private val giftDao: GiftDao) {

    /**
     * Récupère tous les cadeaux depuis la base de données (Flow réactif)
     */
    fun getAllGifts(): Flow<List<Gift>> = giftDao.getAllGifts()

    /**
     * Récupère tous les cadeaux de manière synchrone
     */
    suspend fun getAllGiftsSync(): List<Gift> = giftDao.getAllGiftsSync()

    /**
     * Récupère uniquement les cadeaux disponibles (stock > 0)
     */
    fun getAvailableGifts(): Flow<List<Gift>> = giftDao.getAvailableGifts()

    /**
     * Récupère un cadeau par son ID
     */
    suspend fun getGiftById(id: String): Gift? = giftDao.getGiftById(id)

    /**
     * Ajoute un nouveau cadeau dans la base de données
     */
    suspend fun addGift(gift: Gift): Long = giftDao.insertGift(gift)

    /**
     * Met à jour un cadeau existant
     */
    suspend fun updateGift(gift: Gift): Int = giftDao.updateGift(gift)

    /**
     * Supprime un cadeau
     */
    suspend fun deleteGift(gift: Gift): Int = giftDao.deleteGift(gift)

    /**
     * Supprime un cadeau par son ID
     */
    suspend fun deleteGiftById(id: String): Int = giftDao.deleteGiftById(id)

    /**
     * Met à jour le stock d'un cadeau
     */
    suspend fun updateGiftStock(id: String, stock: Int): Int = giftDao.updateGiftStock(id, stock)

    /**
     * Ajoute plusieurs cadeaux en une seule opération
     */
    suspend fun addAllGifts(gifts: List<Gift>) = giftDao.insertAllGifts(gifts)

    /**
     * Compte le nombre total de cadeaux
     */
    suspend fun getGiftCount(): Int = giftDao.getGiftCount()

    /**
     * Compte le nombre de cadeaux disponibles
     */
    suspend fun getAvailableGiftCount(): Int = giftDao.getAvailableGiftCount()

    /**
     * Vérifie si un cadeau est disponible
     */
    suspend fun isGiftAvailable(id: String): Boolean {
        val gift = getGiftById(id)
        return gift?.isAvailable() ?: false
    }
}

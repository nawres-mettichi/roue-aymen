package com.example.roue.data.dao

import androidx.room.*
import com.example.roue.model.Gift
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) pour les opérations sur les cadeaux
 * Gère toutes les opérations CRUD pour la table des cadeaux
 */
@Dao
interface GiftDao {
    
    /**
     * Récupère tous les cadeaux de la base de données
     * @return Flow qui émet la liste des cadeaux à chaque modification
     */
    @Query("SELECT * FROM gifts ORDER BY id")
    fun getAllGifts(): Flow<List<Gift>>
    
    /**
     * Récupère tous les cadeaux de manière synchrone
     * @return Liste des cadeaux
     */
    @Query("SELECT * FROM gifts ORDER BY id")
    suspend fun getAllGiftsSync(): List<Gift>
    
    /**
     * Récupère un cadeau par son ID
     * @param id L'identifiant du cadeau
     * @return Le cadeau correspondant ou null
     */
    @Query("SELECT * FROM gifts WHERE id = :id")
    suspend fun getGiftById(id: String): Gift?
    
    /**
     * Insère un nouveau cadeau dans la base de données
     * @param gift Le cadeau à insérer
     * @return L'ID de la ligne insérée
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGift(gift: Gift): Long
    
    /**
     * Met à jour un cadeau existant
     * @param gift Le cadeau à mettre à jour
     * @return Le nombre de lignes affectées
     */
    @Update
    suspend fun updateGift(gift: Gift): Int
    
    /**
     * Supprime un cadeau de la base de données
     * @param gift Le cadeau à supprimer
     * @return Le nombre de lignes affectées
     */
    @Delete
    suspend fun deleteGift(gift: Gift): Int
    
    /**
     * Supprime un cadeau par son ID
     * @param id L'identifiant du cadeau à supprimer
     * @return Le nombre de lignes affectées
     */
    @Query("DELETE FROM gifts WHERE id = :id")
    suspend fun deleteGiftById(id: String): Int
    
    /**
     * Met à jour le stock d'un cadeau
     * @param id L'identifiant du cadeau
     * @param stock Le nouveau stock
     * @return Le nombre de lignes affectées
     */
    @Query("UPDATE gifts SET stock = :stock WHERE id = :id")
    suspend fun updateGiftStock(id: String, stock: Int): Int
    
    /**
     * Récupère uniquement les cadeaux disponibles (stock > 0)
     * @return Flow qui émet la liste des cadeaux disponibles
     */
    @Query("SELECT * FROM gifts WHERE stock > 0 ORDER BY id")
    fun getAvailableGifts(): Flow<List<Gift>>
    
    /**
     * Insère plusieurs cadeaux en une seule opération
     * @param gifts La liste des cadeaux à insérer
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllGifts(gifts: List<Gift>)
    
    /**
     * Compte le nombre total de cadeaux
     * @return Le nombre total de cadeaux
     */
    @Query("SELECT COUNT(*) FROM gifts")
    suspend fun getGiftCount(): Int
    
    /**
     * Compte le nombre de cadeaux disponibles
     * @return Le nombre de cadeaux avec stock > 0
     */
    @Query("SELECT COUNT(*) FROM gifts WHERE stock > 0")
    suspend fun getAvailableGiftCount(): Int
}

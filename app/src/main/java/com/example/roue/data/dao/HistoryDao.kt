package com.example.roue.data.dao

import androidx.room.*
import com.example.roue.model.HistoryEntry
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) pour les opérations sur l'historique
 * Gère toutes les opérations CRUD pour la table d'historique
 */
@Dao
interface HistoryDao {
    
    /**
     * Récupère toutes les entrées d'historique par ordre décroissant de date
     * @return Flow qui émet la liste des entrées d'historique à chaque modification
     */
    @Query("SELECT * FROM history ORDER BY date DESC")
    fun getAllHistory(): Flow<List<HistoryEntry>>
    
    /**
     * Récupère toutes les entrées d'historique de manière synchrone
     * @return Liste des entrées d'historique
     */
    @Query("SELECT * FROM history ORDER BY date DESC")
    suspend fun getAllHistorySync(): List<HistoryEntry>
    
    /**
     * Récupère une entrée d'historique par son ID
     * @param id L'identifiant de l'entrée
     * @return L'entrée d'historique correspondante ou null
     */
    @Query("SELECT * FROM history WHERE id = :id")
    suspend fun getHistoryEntryById(id: Long): HistoryEntry?
    
    /**
     * Insère une nouvelle entrée dans l'historique
     * @param entry L'entrée d'historique à insérer
     * @return L'ID de la ligne insérée
     */
    @Insert
    suspend fun insertHistoryEntry(entry: HistoryEntry): Long
    
    /**
     * Met à jour une entrée d'historique existante
     * @param entry L'entrée d'historique à mettre à jour
     * @return Le nombre de lignes affectées
     */
    @Update
    suspend fun updateHistoryEntry(entry: HistoryEntry): Int
    
    /**
     * Supprime une entrée d'historique
     * @param entry L'entrée d'historique à supprimer
     * @return Le nombre de lignes affectées
     */
    @Delete
    suspend fun deleteHistoryEntry(entry: HistoryEntry): Int
    
    /**
     * Supprime une entrée d'historique par son ID
     * @param id L'identifiant de l'entrée à supprimer
     * @return Le nombre de lignes affectées
     */
    @Query("DELETE FROM history WHERE id = :id")
    suspend fun deleteHistoryEntryById(id: Long): Int
    
    /**
     * Supprime toutes les entrées d'historique
     * @return Le nombre de lignes affectées
     */
    @Query("DELETE FROM history")
    suspend fun clearAllHistory(): Int
    
    /**
     * Récupère les N dernières entrées d'historique
     * @param limit Le nombre maximum d'entrées à récupérer
     * @return Flow qui émet la liste des N dernières entrées
     */
    @Query("SELECT * FROM history ORDER BY date DESC LIMIT :limit")
    fun getLastHistoryEntries(limit: Int): Flow<List<HistoryEntry>>
    
    /**
     * Récupère les entrées d'historique pour un cadeau spécifique
     * @param giftName Le nom du cadeau
     * @return Flow qui émet la liste des entrées pour ce cadeau
     */
    @Query("SELECT * FROM history WHERE giftName = :giftName ORDER BY date DESC")
    fun getHistoryByGiftName(giftName: String): Flow<List<HistoryEntry>>
    
    /**
     * Compte le nombre total d'entrées dans l'historique
     * @return Le nombre total d'entrées
     */
    @Query("SELECT COUNT(*) FROM history")
    suspend fun getHistoryCount(): Int
    
    /**
     * Récupère les entrées d'historique pour une date spécifique
     * @param date La date au format dd/MM/yyyy
     * @return Flow qui émet la liste des entrées pour cette date
     */
    @Query("SELECT * FROM history WHERE date LIKE :date || '%' ORDER BY date DESC")
    fun getHistoryByDate(date: String): Flow<List<HistoryEntry>>
    
    /**
     * Insère plusieurs entrées d'historique en une seule opération
     * @param entries La liste des entrées à insérer
     */
    @Insert
    suspend fun insertAllHistoryEntries(entries: List<HistoryEntry>)
}

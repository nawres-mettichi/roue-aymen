package com.example.roue.data.database

import android.content.Context
import androidx.room.*
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.roue.data.dao.GiftDao
import com.example.roue.data.dao.HistoryDao
import com.example.roue.model.Gift
import com.example.roue.model.HistoryEntry
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Base de données Room principale pour l'application
 * Contient toutes les entités et définit la version de la base de données
 */
@Database(
    entities = [Gift::class, HistoryEntry::class],
    version = 1,
    exportSchema = false
)
abstract class WheelDatabase : RoomDatabase() {
    
    /**
     * DAO pour les opérations sur les cadeaux
     */
    abstract fun giftDao(): GiftDao
    
    /**
     * DAO pour les opérations sur l'historique
     */
    abstract fun historyDao(): HistoryDao
    
    companion object {
        @Volatile
        private var INSTANCE: WheelDatabase? = null
        
        /**
         * Récupère l'instance de la base de données (singleton)
         * @param context Le contexte de l'application
         * @param scope Le scope coroutine pour les opérations asynchrones
         * @return L'instance de la base de données
         */
        fun getDatabase(context: Context, scope: CoroutineScope): WheelDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    WheelDatabase::class.java,
                    "wheel_database"
                )
                .addCallback(DatabaseCallback(scope))
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
        
        /**
         * Callback pour initialiser la base de données avec des données par défaut
         */
        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch {
                        populateDatabase(database)
                    }
                }
            }
        }
        
        /**
         * Peuple la base de données avec les cadeaux initiaux
         */
        private suspend fun populateDatabase(database: WheelDatabase) {
            val giftDao = database.giftDao()
            
            // Cadeaux initiaux par défaut avec probabilités ajustées pour 1 lot sur 200 essais
            val initialGifts = listOf(
                Gift("1", "lot", 10, 0.5f, com.example.roue.R.drawable.gift),              // Lot rare : ~1/200 (0.5%)
                Gift("2", "Perdu", 999, 99.5f, com.example.roue.R.drawable.lose),            // 99.5% de perte
            )
            
            giftDao.insertAllGifts(initialGifts)
        }
    }
}

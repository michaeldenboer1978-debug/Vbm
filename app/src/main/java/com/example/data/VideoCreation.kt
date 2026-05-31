package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

/**
 * Entity representing a generated video creation.
 * Persisted using Room Database.
 */
@Entity(tableName = "video_creations")
data class VideoCreation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: String,                   // "PHOTO", "VIDEO", or "TEXT"
    val sourceUri: String?,             // URI of selected photo or video (if any)
    val prompt: String,                 // User prompt or caption text
    val chosenStyle: String,            // Fine-tuned visual AI style (e.g. "Cyberpunk", "Cinematic")
    val animationStyle: String?,        // Motion preset (e.g. "Zoom In", "Retro VHS Scanline")
    val timestamp: Long = System.currentTimeMillis(),
    val simulatedVideoSeed: Int = (1000..9999).random() // Unique seed to recreate the same aesthetic and physics loop
)

/**
 * Data Access Object for video_creations.
 */
@Dao
interface VideoCreationDao {
    @Query("SELECT * FROM video_creations ORDER BY timestamp DESC")
    fun getAllCreations(): Flow<List<VideoCreation>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCreation(creation: VideoCreation)

    @Query("DELETE FROM video_creations WHERE id = :id")
    suspend fun deleteCreationById(id: Int)

    @Query("DELETE FROM video_creations")
    suspend fun deleteAllCreations()
}

/**
 * Database class representing our local database.
 */
@Database(entities = [VideoCreation::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun videoCreationDao(): VideoCreationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "videogen_easy_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

/**
 * Repository Pattern abstracts database operations from ViewModels.
 */
class VideoRepository(private val videoCreationDao: VideoCreationDao) {
    val allCreations: Flow<List<VideoCreation>> = videoCreationDao.getAllCreations()

    suspend fun insert(creation: VideoCreation) {
        videoCreationDao.insertCreation(creation)
    }

    suspend fun deleteById(id: Int) {
        videoCreationDao.deleteCreationById(id)
    }

    suspend fun clearAll() {
        videoCreationDao.deleteAllCreations()
    }
}

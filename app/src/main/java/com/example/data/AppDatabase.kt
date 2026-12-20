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

@Entity(tableName = "custom_directions")
data class CustomDirectionEntity(
    @PrimaryKey val charKey: String,
    val encodedStrokes: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_voices")
data class CustomVoiceEntity(
    @PrimaryKey val charKey: String,
    val filePath: String,
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface HatekhoriDao {
    @Query("SELECT * FROM custom_directions")
    fun observeAllDirections(): Flow<List<CustomDirectionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDirection(entity: CustomDirectionEntity)

    @Query("DELETE FROM custom_directions WHERE charKey = :charKey")
    suspend fun deleteDirection(charKey: String)

    @Query("SELECT * FROM custom_voices")
    fun observeAllVoices(): Flow<List<CustomVoiceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertVoice(entity: CustomVoiceEntity)

    @Query("DELETE FROM custom_voices WHERE charKey = :charKey")
    suspend fun deleteVoice(charKey: String)
}

@Database(
    entities = [CustomDirectionEntity::class, CustomVoiceEntity::class],
    version = 1,
    exportSchema = false
)
abstract class HatekhoriDatabase : RoomDatabase() {
    abstract fun hatekhoriDao(): HatekhoriDao

    companion object {
        @Volatile
        private var INSTANCE: HatekhoriDatabase? = null

        fun getInstance(context: Context): HatekhoriDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    HatekhoriDatabase::class.java,
                    "hatekhori.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

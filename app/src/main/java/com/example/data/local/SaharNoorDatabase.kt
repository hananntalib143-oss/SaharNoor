package com.example.data.local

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

@Entity(tableName = "tasbih_state")
data class TasbihStateEntity(
    @PrimaryKey val zikrId: String,
    val currentCount: Int = 0,
    val targetCount: Int = 33,
    val roundsCompleted: Int = 0,
    val allTimeTotal: Long = 0L,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasbih_daily", primaryKeys = ["dateKey", "zikrId"])
data class TasbihDailyEntity(
    val dateKey: String,
    val zikrId: String,
    val count: Int = 0
)

@Entity(tableName = "custom_zikr")
data class CustomZikrEntity(
    @PrimaryKey val id: String,
    val titleEn: String,
    val titleUr: String,
    val arabic: String,
    val transliteration: String,
    val meaningEn: String,
    val meaningUr: String,
    val defaultTarget: Int,
    val colorHex: Long
)

@Entity(tableName = "prayer_logs")
data class PrayerLogEntity(
    @PrimaryKey val dateKey: String,
    val fajr: String = "NONE",
    val dhuhr: String = "NONE",
    val asr: String = "NONE",
    val maghrib: String = "NONE",
    val isha: String = "NONE",
    val qazaCounted: Int = 0
)

@Entity(tableName = "ibadah_days")
data class IbadahDayEntity(
    @PrimaryKey val dateKey: String,
    val sunnahDone: Boolean = false,
    val duhaDone: Boolean = false,
    val tahajjudDone: Boolean = false,
    val morningAdhkarDone: Boolean = false,
    val eveningAdhkarDone: Boolean = false,
    val quranPages: Int = 0,
    val fastingDone: Boolean = false,
    val sadaqahDone: Boolean = false
)

@Entity(tableName = "fasting_logs")
data class FastingLogEntity(
    @PrimaryKey val dateKey: String,
    val type: String, // RAMADAN, QAZA, VOLUNTARY
    val note: String = ""
)

@Entity(tableName = "favorites", primaryKeys = ["category", "itemId"])
data class FavoriteEntity(
    val category: String, // DUA, HADITH, NAME99, BABY, SURAH
    val itemId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ayah_notes", primaryKeys = ["surahNumber", "ayahNumber"])
data class AyahNoteEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val isBookmarked: Boolean = false,
    val noteText: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_surahs")
data class CachedSurahEntity(
    @PrimaryKey val cacheKey: String, // e.g. "1_ur.jalandhry"
    val jsonPayload: String,
    val cachedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_prayers")
data class CachedPrayerEntity(
    @PrimaryKey val cacheKey: String, // e.g. "2026-11-28_24.86_67.00_1_1"
    val fajr: Long,
    val sunrise: Long,
    val dhuhr: Long,
    val asr: Long,
    val maghrib: Long,
    val isha: Long,
    val imsak: Long,
    val midnight: Long,
    val cachedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "hifz_progress")
data class HifzProgressEntity(
    @PrimaryKey val surahNumber: Int,
    val memorizedAyahsCsv: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Dao
interface TasbihDao {
    @Query("SELECT * FROM tasbih_state")
    fun observeAllStates(): Flow<List<TasbihStateEntity>>

    @Query("SELECT * FROM tasbih_state WHERE zikrId = :id")
    suspend fun getState(id: String): TasbihStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertState(entity: TasbihStateEntity)

    @Query("SELECT * FROM tasbih_daily ORDER BY dateKey DESC")
    fun observeDailyLogs(): Flow<List<TasbihDailyEntity>>

    @Query("SELECT * FROM tasbih_daily WHERE dateKey = :dateKey AND zikrId = :zikrId")
    suspend fun getDaily(dateKey: String, zikrId: String): TasbihDailyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDaily(entity: TasbihDailyEntity)

    @Query("SELECT * FROM custom_zikr")
    fun observeCustomZikrs(): Flow<List<CustomZikrEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomZikr(entity: CustomZikrEntity)

    @Query("DELETE FROM custom_zikr WHERE id = :id")
    suspend fun deleteCustomZikr(id: String)

    @Query("DELETE FROM tasbih_state")
    suspend fun clearStates()

    @Query("DELETE FROM tasbih_daily")
    suspend fun clearDaily()

    @Query("DELETE FROM custom_zikr")
    suspend fun clearCustom()
}

@Dao
interface PrayerLogDao {
    @Query("SELECT * FROM prayer_logs ORDER BY dateKey DESC")
    fun observeAllLogs(): Flow<List<PrayerLogEntity>>

    @Query("SELECT * FROM prayer_logs WHERE dateKey = :dateKey")
    suspend fun getLog(dateKey: String): PrayerLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(entity: PrayerLogEntity)

    @Query("DELETE FROM prayer_logs")
    suspend fun clearAll()
}

@Dao
interface IbadahDao {
    @Query("SELECT * FROM ibadah_days ORDER BY dateKey DESC")
    fun observeAllDays(): Flow<List<IbadahDayEntity>>

    @Query("SELECT * FROM ibadah_days WHERE dateKey = :dateKey")
    suspend fun getDay(dateKey: String): IbadahDayEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDay(entity: IbadahDayEntity)

    @Query("SELECT * FROM fasting_logs ORDER BY dateKey DESC")
    fun observeFastingLogs(): Flow<List<FastingLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFasting(entity: FastingLogEntity)

    @Query("DELETE FROM fasting_logs WHERE dateKey = :dateKey")
    suspend fun deleteFasting(dateKey: String)

    @Query("DELETE FROM ibadah_days")
    suspend fun clearIbadah()

    @Query("DELETE FROM fasting_logs")
    suspend fun clearFasting()
}

@Dao
interface ContentDao {
    @Query("SELECT * FROM favorites")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(entity: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE category = :category AND itemId = :itemId")
    suspend fun removeFavorite(category: String, itemId: String)

    @Query("SELECT * FROM ayah_notes")
    fun observeAyahNotes(): Flow<List<AyahNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAyahNote(entity: AyahNoteEntity)

    @Query("SELECT * FROM cached_surahs WHERE cacheKey = :key")
    suspend fun getCachedSurah(key: String): CachedSurahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cacheSurah(entity: CachedSurahEntity)

    @Query("SELECT * FROM cached_prayers WHERE cacheKey = :key")
    suspend fun getCachedPrayer(key: String): CachedPrayerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cachePrayer(entity: CachedPrayerEntity)

    @Query("SELECT * FROM hifz_progress")
    fun observeHifzProgress(): Flow<List<HifzProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHifz(entity: HifzProgressEntity)

    @Query("DELETE FROM favorites")
    suspend fun clearFavorites()

    @Query("DELETE FROM ayah_notes")
    suspend fun clearAyahNotes()

    @Query("DELETE FROM hifz_progress")
    suspend fun clearHifz()
}

@Database(
    entities = [
        TasbihStateEntity::class,
        TasbihDailyEntity::class,
        CustomZikrEntity::class,
        PrayerLogEntity::class,
        IbadahDayEntity::class,
        FastingLogEntity::class,
        FavoriteEntity::class,
        AyahNoteEntity::class,
        CachedSurahEntity::class,
        CachedPrayerEntity::class,
        HifzProgressEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class SaharNoorDatabase : RoomDatabase() {
    abstract fun tasbihDao(): TasbihDao
    abstract fun prayerLogDao(): PrayerLogDao
    abstract fun ibadahDao(): IbadahDao
    abstract fun contentDao(): ContentDao

    companion object {
        @Volatile
        private var INSTANCE: SaharNoorDatabase? = null

        fun getInstance(context: Context): SaharNoorDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SaharNoorDatabase::class.java,
                    "saharnoor_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

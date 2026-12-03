/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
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
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
    val type: String,
    val note: String = ""
)

@Entity(tableName = "favorites", primaryKeys = ["category", "itemId"])
data class FavoriteEntity(
    val category: String,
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
    @PrimaryKey val cacheKey: String,
    val jsonPayload: String,
    val cachedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "cached_prayers")
data class CachedPrayerEntity(
    @PrimaryKey val cacheKey: String,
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

// === V2.0 NEW ENTITIES ===

@Entity(tableName = "wird_routines")
data class WirdRoutineEntity(
    @PrimaryKey val id: String,
    val title: String,
    val stepsJson: String,
    val reminderEnabled: Boolean = false,
    val completedCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "jamaat_times")
data class JamaatTimeEntity(
    @PrimaryKey val prayerName: String,
    val iqamahTime24: String,
    val remindMinutesBefore: Int = 10,
    val enabled: Boolean = true
)

@Entity(tableName = "ayah_highlights", primaryKeys = ["surahNumber", "ayahNumber"])
data class AyahHighlightEntity(
    val surahNumber: Int,
    val ayahNumber: Int,
    val colorIndex: Int = 0, // 0=Gold, 1=Emerald, 2=Rose, 3=Violet
    val folderName: String = "My Ayat",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "hifz_cards")
data class HifzCardEntity(
    @PrimaryKey val id: String, // "surah:ayah"
    val surahNumber: Int,
    val ayahNumber: Int,
    val stage: String = "SABAQ", // SABAQ, SABQI, MANZIL
    val easeFactor: Double = 2.5,
    val intervalDays: Int = 1,
    val repetitions: Int = 0,
    val nextReviewMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "sadaqah_logs")
data class SadaqahLogEntity(
    @PrimaryKey val id: String,
    val dateKey: String,
    val amount: Double,
    val currency: String,
    val category: String,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "journal_entries")
data class JournalEntryEntity(
    @PrimaryKey val id: String,
    val dateKey: String,
    val title: String,
    val body: String,
    val tagsCsv: String = "",
    val mood: String = "grateful",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_chat_history")
data class AiChatMessageEntity(
    @PrimaryKey val id: String,
    val isUser: Boolean,
    val text: String,
    val feedback: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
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

    @Query("SELECT * FROM wird_routines ORDER BY createdAt DESC")
    fun observeWirds(): Flow<List<WirdRoutineEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWird(entity: WirdRoutineEntity)

    @Query("DELETE FROM wird_routines WHERE id = :id")
    suspend fun deleteWird(id: String)

    @Query("DELETE FROM tasbih_state")
    suspend fun clearStates()

    @Query("DELETE FROM tasbih_daily")
    suspend fun clearDaily()

    @Query("DELETE FROM custom_zikr")
    suspend fun clearCustom()

    @Query("DELETE FROM wird_routines")
    suspend fun clearWirds()
}

@Dao
interface PrayerLogDao {
    @Query("SELECT * FROM prayer_logs ORDER BY dateKey DESC")
    fun observeAllLogs(): Flow<List<PrayerLogEntity>>

    @Query("SELECT * FROM prayer_logs WHERE dateKey = :dateKey")
    suspend fun getLog(dateKey: String): PrayerLogEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLog(entity: PrayerLogEntity)

    @Query("SELECT * FROM jamaat_times")
    fun observeJamaatTimes(): Flow<List<JamaatTimeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJamaatTime(entity: JamaatTimeEntity)

    @Query("DELETE FROM prayer_logs")
    suspend fun clearAll()

    @Query("DELETE FROM jamaat_times")
    suspend fun clearJamaat()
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

    @Query("SELECT * FROM sadaqah_logs ORDER BY createdAt DESC")
    fun observeSadaqahLogs(): Flow<List<SadaqahLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSadaqah(entity: SadaqahLogEntity)

    @Query("DELETE FROM sadaqah_logs WHERE id = :id")
    suspend fun deleteSadaqah(id: String)

    @Query("SELECT * FROM journal_entries ORDER BY createdAt DESC")
    fun observeJournalEntries(): Flow<List<JournalEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertJournalEntry(entity: JournalEntryEntity)

    @Query("DELETE FROM journal_entries WHERE id = :id")
    suspend fun deleteJournalEntry(id: String)

    @Query("DELETE FROM ibadah_days")
    suspend fun clearIbadah()

    @Query("DELETE FROM fasting_logs")
    suspend fun clearFasting()

    @Query("DELETE FROM sadaqah_logs")
    suspend fun clearSadaqah()

    @Query("DELETE FROM journal_entries")
    suspend fun clearJournal()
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

    @Query("SELECT * FROM ayah_highlights")
    fun observeAyahHighlights(): Flow<List<AyahHighlightEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHighlight(entity: AyahHighlightEntity)

    @Query("DELETE FROM ayah_highlights WHERE surahNumber = :surah AND ayahNumber = :ayah")
    suspend fun deleteHighlight(surah: Int, ayah: Int)

    @Query("SELECT * FROM cached_surahs")
    fun observeCachedSurahs(): Flow<List<CachedSurahEntity>>

    @Query("SELECT * FROM cached_surahs WHERE cacheKey = :key")
    suspend fun getCachedSurah(key: String): CachedSurahEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cacheSurah(entity: CachedSurahEntity)

    @Query("DELETE FROM cached_surahs WHERE cacheKey = :key")
    suspend fun deleteCachedSurah(key: String)

    @Query("SELECT * FROM cached_prayers WHERE cacheKey = :key")
    suspend fun getCachedPrayer(key: String): CachedPrayerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun cachePrayer(entity: CachedPrayerEntity)

    @Query("SELECT * FROM hifz_progress")
    fun observeHifzProgress(): Flow<List<HifzProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHifz(entity: HifzProgressEntity)

    @Query("SELECT * FROM hifz_cards ORDER BY nextReviewMs ASC")
    fun observeHifzCards(): Flow<List<HifzCardEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHifzCard(entity: HifzCardEntity)

    @Query("SELECT * FROM ai_chat_history ORDER BY createdAt ASC")
    fun observeAiHistory(): Flow<List<AiChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAiMessage(entity: AiChatMessageEntity)

    @Query("DELETE FROM ai_chat_history")
    suspend fun clearAiHistory()

    @Query("DELETE FROM favorites")
    suspend fun clearFavorites()

    @Query("DELETE FROM ayah_notes")
    suspend fun clearAyahNotes()

    @Query("DELETE FROM ayah_highlights")
    suspend fun clearHighlights()

    @Query("DELETE FROM hifz_progress")
    suspend fun clearHifz()

    @Query("DELETE FROM hifz_cards")
    suspend fun clearHifzCards()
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
        HifzProgressEntity::class,
        WirdRoutineEntity::class,
        JamaatTimeEntity::class,
        AyahHighlightEntity::class,
        HifzCardEntity::class,
        SadaqahLogEntity::class,
        JournalEntryEntity::class,
        AiChatMessageEntity::class
    ],
    version = 2,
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

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `wird_routines` (
                        `id` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `stepsJson` TEXT NOT NULL,
                        `reminderEnabled` INTEGER NOT NULL,
                        `completedCount` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `jamaat_times` (
                        `prayerName` TEXT NOT NULL,
                        `iqamahTime24` TEXT NOT NULL,
                        `remindMinutesBefore` INTEGER NOT NULL,
                        `enabled` INTEGER NOT NULL,
                        PRIMARY KEY(`prayerName`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ayah_highlights` (
                        `surahNumber` INTEGER NOT NULL,
                        `ayahNumber` INTEGER NOT NULL,
                        `colorIndex` INTEGER NOT NULL,
                        `folderName` TEXT NOT NULL,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`surahNumber`, `ayahNumber`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `hifz_cards` (
                        `id` TEXT NOT NULL,
                        `surahNumber` INTEGER NOT NULL,
                        `ayahNumber` INTEGER NOT NULL,
                        `stage` TEXT NOT NULL,
                        `easeFactor` REAL NOT NULL,
                        `intervalDays` INTEGER NOT NULL,
                        `repetitions` INTEGER NOT NULL,
                        `nextReviewMs` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `sadaqah_logs` (
                        `id` TEXT NOT NULL,
                        `dateKey` TEXT NOT NULL,
                        `amount` REAL NOT NULL,
                        `currency` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `note` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `journal_entries` (
                        `id` TEXT NOT NULL,
                        `dateKey` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `body` TEXT NOT NULL,
                        `tagsCsv` TEXT NOT NULL,
                        `mood` TEXT NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ai_chat_history` (
                        `id` TEXT NOT NULL,
                        `isUser` INTEGER NOT NULL,
                        `text` TEXT NOT NULL,
                        `feedback` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): SaharNoorDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SaharNoorDatabase::class.java,
                    "saharnoor_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}

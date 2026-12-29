package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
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
import kotlinx.coroutines.flow.map

private val Context.planteurDataStore by preferencesDataStore(name = "planteur_preferences")

class LocalPreferences(private val context: Context) {
  private val notificationsKey = booleanPreferencesKey("notifications_enabled")
  private val readerFontScaleKey = floatPreferencesKey("reader_font_scale")
  private val pendingWhatsappKey = stringPreferencesKey("pending_whatsapp_number")

  val notificationsEnabled: Flow<Boolean> =
    context.planteurDataStore.data.map { prefs -> prefs[notificationsKey] ?: true }

  val readerFontScale: Flow<Float> =
    context.planteurDataStore.data.map { prefs -> prefs[readerFontScaleKey] ?: 1.0f }

  val pendingWhatsappNumber: Flow<String> =
    context.planteurDataStore.data.map { prefs -> prefs[pendingWhatsappKey] ?: "" }

  suspend fun setNotificationsEnabled(enabled: Boolean) {
    context.planteurDataStore.edit { prefs -> prefs[notificationsKey] = enabled }
  }

  suspend fun setReaderFontScale(scale: Float) {
    context.planteurDataStore.edit { prefs ->
      prefs[readerFontScaleKey] = scale.coerceIn(0.85f, 1.45f)
    }
  }

  suspend fun setPendingWhatsappNumber(number: String) {
    context.planteurDataStore.edit { prefs ->
      val clean = number.trim()
      if (clean.isEmpty()) {
        prefs.remove(pendingWhatsappKey)
      } else {
        prefs[pendingWhatsappKey] = clean
      }
    }
  }

  private fun dailyPostKey(userId: String, dateKey: String) =
    androidx.datastore.preferences.core.intPreferencesKey("daily_posts_${userId}_$dateKey")

  private fun dailyCommentKey(userId: String, dateKey: String) =
    androidx.datastore.preferences.core.intPreferencesKey("daily_comments_${userId}_$dateKey")

  fun observeDailyPostCount(userId: String, dateKey: String): Flow<Int> =
    context.planteurDataStore.data.map { prefs -> prefs[dailyPostKey(userId, dateKey)] ?: 0 }

  fun observeDailyCommentCount(userId: String, dateKey: String): Flow<Int> =
    context.planteurDataStore.data.map { prefs -> prefs[dailyCommentKey(userId, dateKey)] ?: 0 }

  suspend fun incrementDailyPostCount(userId: String, dateKey: String) {
    val key = dailyPostKey(userId, dateKey)
    context.planteurDataStore.edit { prefs ->
      prefs[key] = (prefs[key] ?: 0) + 1
    }
  }

  suspend fun incrementDailyCommentCount(userId: String, dateKey: String) {
    val key = dailyCommentKey(userId, dateKey)
    context.planteurDataStore.edit { prefs ->
      prefs[key] = (prefs[key] ?: 0) + 1
    }
  }
}

@Entity(tableName = "cached_guides")
data class CachedGuideEntity(
  @PrimaryKey val guideId: String,
  val title: String,
  val author: String,
  val category: String,
  val format: String,
  val coverKey: String,
  val pageCount: Int,
  val shortDescription: String,
  val chaptersSerialized: String,
  val savedAtMillis: Long,
)

@Entity(tableName = "reading_progress")
data class ReadingProgressEntity(
  @PrimaryKey val guideId: String,
  val currentChapterIndex: Int,
  val totalChapters: Int,
  val lastReadAtMillis: Long,
)

@Entity(tableName = "seed_likes")
data class SeedLikeEntity(
  @PrimaryKey val postId: String,
  val liked: Boolean,
)

@Entity(tableName = "seed_comments")
data class SeedCommentEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val postId: String,
  val authorName: String,
  val authorRegion: String,
  val text: String,
  val createdAtMillis: Long,
)

@Dao
interface PlanteurLocalDao {
  @Query("SELECT * FROM cached_guides ORDER BY savedAtMillis DESC")
  fun observeCachedGuides(): Flow<List<CachedGuideEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCachedGuide(guide: CachedGuideEntity)

  @Query("DELETE FROM cached_guides WHERE guideId NOT IN (:validIds)")
  suspend fun deleteGuidesNotIn(validIds: List<String>)

  @Query("DELETE FROM cached_guides")
  suspend fun clearCachedGuides()

  @Query("SELECT * FROM reading_progress")
  fun observeAllProgress(): Flow<List<ReadingProgressEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProgress(progress: ReadingProgressEntity)

  @Query("SELECT * FROM seed_likes")
  fun observeSeedLikes(): Flow<List<SeedLikeEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSeedLike(like: SeedLikeEntity)

  @Query("SELECT * FROM seed_comments WHERE postId = :postId ORDER BY createdAtMillis ASC")
  fun observeSeedComments(postId: String): Flow<List<SeedCommentEntity>>

  @Query("SELECT postId, COUNT(*) as cnt FROM seed_comments GROUP BY postId")
  fun observeSeedCommentCounts(): Flow<List<PostCommentCount>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSeedComment(comment: SeedCommentEntity)
}

data class PostCommentCount(
  val postId: String,
  val cnt: Int,
)

@Database(
  entities = [
    CachedGuideEntity::class,
    ReadingProgressEntity::class,
    SeedLikeEntity::class,
    SeedCommentEntity::class,
  ],
  version = 1,
  exportSchema = false,
)
abstract class PlanteurDatabase : RoomDatabase() {
  abstract fun dao(): PlanteurLocalDao

  companion object {
    @Volatile
    private var INSTANCE: PlanteurDatabase? = null

    fun getInstance(context: Context): PlanteurDatabase {
      return INSTANCE ?: synchronized(this) {
        INSTANCE ?: Room.databaseBuilder(
          context.applicationContext,
          PlanteurDatabase::class.java,
          "planteur_connect_offline.db",
        ).build().also { INSTANCE = it }
      }
    }
  }
}

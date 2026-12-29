package com.ryb.keyboard.database

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "clipboard_entries")
data class ClipboardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val content: String,
    val createdAt: Long,
    val pinned: Boolean
)

@Dao
interface ClipboardDao {
    @Query("SELECT * FROM clipboard_entries ORDER BY pinned DESC, createdAt DESC")
    fun observeAll(): Flow<List<ClipboardEntity>>
    @Insert suspend fun insert(entry: ClipboardEntity)
    suspend fun insertAndDeduplicate(entry: ClipboardEntity) { deleteByContent(entry.content); insert(entry) }
    @Query("DELETE FROM clipboard_entries WHERE content = :content AND pinned = 0")
    suspend fun deleteByContent(content: String)
    @Query("UPDATE clipboard_entries SET pinned = :pinned WHERE id = :id")
    suspend fun updatePinned(id: Long, pinned: Boolean)
    @Query("DELETE FROM clipboard_entries WHERE id = :id")
    suspend fun deleteById(id: Long)
    @Query("DELETE FROM clipboard_entries WHERE pinned = 0 AND id NOT IN (SELECT id FROM clipboard_entries WHERE pinned = 0 ORDER BY createdAt DESC LIMIT :limit)")
    suspend fun trimUnpinned(limit: Int)
    @Query("DELETE FROM clipboard_entries")
    suspend fun clearAll()
}

@Database(entities = [ClipboardEntity::class], version = 1, exportSchema = false)
abstract class RybDatabase : RoomDatabase() {
    abstract fun clipboardDao(): ClipboardDao
    companion object {
        @Volatile private var instance: RybDatabase? = null
        fun getInstance(context: Context): RybDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context.applicationContext, RybDatabase::class.java, "ryb_clipboard.db")
                    .build().also { instance = it }
            }
    }
}

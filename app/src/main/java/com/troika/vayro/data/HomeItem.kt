package com.troika.vayro.data

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

object Containers {
    const val HOME = "home"
    const val DOCK = "dock"
}

@Entity(tableName = "home_items")
data class HomeItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val container: String,
    val page: Int,
    val cellX: Int,
    val cellY: Int,
    val packageName: String,
    val className: String
)

@Dao
abstract class HomeDao {
    @Query("SELECT * FROM home_items")
    abstract fun observeAll(): Flow<List<HomeItem>>

    @Query("SELECT * FROM home_items")
    abstract suspend fun getAll(): List<HomeItem>

    @Insert
    abstract suspend fun insert(item: HomeItem): Long

    @Insert
    abstract suspend fun insertAll(items: List<HomeItem>)

    @Update
    abstract suspend fun update(item: HomeItem)

    @Update
    abstract suspend fun updateAll(items: List<HomeItem>)

    @Query("DELETE FROM home_items WHERE id = :id")
    abstract suspend fun delete(id: Long)

    @Query("DELETE FROM home_items")
    abstract suspend fun clear()

    @Transaction
    open suspend fun replaceAll(items: List<HomeItem>) {
        clear()
        insertAll(items)
    }
}

@Database(entities = [HomeItem::class], version = 1, exportSchema = false)
abstract class VayroDb : RoomDatabase() {
    abstract fun homeDao(): HomeDao
}

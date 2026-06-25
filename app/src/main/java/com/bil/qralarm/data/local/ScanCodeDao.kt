package com.bil.qralarm.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanCodeDao {

    @Query("SELECT * FROM scan_codes ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<ScanCodeEntity>>

    @Query("SELECT * FROM scan_codes")
    suspend fun getAll(): List<ScanCodeEntity>

    @Query("SELECT * FROM scan_codes WHERE id = :id")
    suspend fun getById(id: Long): ScanCodeEntity?

    @Upsert
    suspend fun upsert(code: ScanCodeEntity): Long

    @Delete
    suspend fun delete(code: ScanCodeEntity)

    @Query("DELETE FROM scan_codes WHERE id = :id")
    suspend fun deleteById(id: Long)
}

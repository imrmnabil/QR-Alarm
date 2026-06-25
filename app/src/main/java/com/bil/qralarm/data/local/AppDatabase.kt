package com.bil.qralarm.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [AlarmEntity::class, ScanCodeEntity::class],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun alarmDao(): AlarmDao
    abstract fun scanCodeDao(): ScanCodeDao

    companion object {
        const val NAME = "qralarm.db"
    }
}

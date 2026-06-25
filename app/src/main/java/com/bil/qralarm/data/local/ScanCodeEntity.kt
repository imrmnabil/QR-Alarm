package com.bil.qralarm.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.bil.qralarm.data.model.ScanCode

@Entity(tableName = "scan_codes")
data class ScanCodeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val rawValue: String,
    val format: String,
    val createdAt: Long,
)

fun ScanCodeEntity.toDomain(): ScanCode = ScanCode(
    id = id,
    name = name,
    rawValue = rawValue,
    format = format,
    createdAt = createdAt,
)

fun ScanCode.toEntity(): ScanCodeEntity = ScanCodeEntity(
    id = id,
    name = name,
    rawValue = rawValue,
    format = format,
    createdAt = createdAt,
)

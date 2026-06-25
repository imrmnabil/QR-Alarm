package com.bil.qralarm.data.repository

import com.bil.qralarm.data.local.ScanCodeDao
import com.bil.qralarm.data.local.toDomain
import com.bil.qralarm.data.local.toEntity
import com.bil.qralarm.data.model.ScanCode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScanCodeRepository @Inject constructor(
    private val dao: ScanCodeDao,
) {
    val codes: Flow<List<ScanCode>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun getAll(): List<ScanCode> = dao.getAll().map { it.toDomain() }

    suspend fun getById(id: Long): ScanCode? = dao.getById(id)?.toDomain()

    suspend fun save(code: ScanCode): Long = dao.upsert(code.toEntity())

    suspend fun delete(code: ScanCode) = dao.deleteById(code.id)

    /**
     * Returns true if [scanned] matches the alarm's dismissal requirement.
     * When [requiredCodeId] is null any saved code matches; otherwise the
     * scanned value must equal that specific saved code's value.
     */
    suspend fun matches(scanned: String, requiredCodeId: Long?): Boolean {
        return if (requiredCodeId == null) {
            dao.getAll().any { it.rawValue == scanned }
        } else {
            dao.getById(requiredCodeId)?.rawValue == scanned
        }
    }
}

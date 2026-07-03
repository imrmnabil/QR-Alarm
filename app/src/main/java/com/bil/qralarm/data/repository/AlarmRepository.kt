package com.bil.qralarm.data.repository

import com.bil.qralarm.alarm.AlarmScheduler
import com.bil.qralarm.data.local.AlarmDao
import com.bil.qralarm.data.local.toDomain
import com.bil.qralarm.data.local.toEntity
import com.bil.qralarm.data.model.Alarm
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlarmRepository @Inject constructor(
    private val dao: AlarmDao,
    private val scheduler: AlarmScheduler,
) {
    val alarms: Flow<List<Alarm>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    fun observe(id: Long): Flow<Alarm?> = dao.observe(id).map { it?.toDomain() }

    suspend fun getById(id: Long): Alarm? = dao.getById(id)?.toDomain()

    /** Saves [alarm] and (re)schedules its OS trigger. Returns the persisted id. */
    suspend fun save(alarm: Alarm): Long {
        // @Upsert returns the new rowId only on INSERT; on an UPDATE it returns -1,
        // so for an existing alarm we must keep its original id.
        val upsertResult = dao.upsert(alarm.toEntity())
        val id = if (alarm.id != 0L) alarm.id else upsertResult
        val saved = alarm.copy(id = id)
        scheduler.cancel(id)
        if (saved.enabled) scheduler.schedule(saved)
        return id
    }

    suspend fun setEnabled(alarm: Alarm, enabled: Boolean) {
        dao.setEnabled(alarm.id, enabled)
        scheduler.cancel(alarm.id)
        if (enabled) scheduler.schedule(alarm.copy(enabled = true))
    }

    suspend fun delete(alarm: Alarm) {
        scheduler.cancel(alarm.id)
        dao.deleteById(alarm.id)
    }

    /**
     * Relaxes any alarm pinned to [codeId] back to "any saved code". Called when that code is
     * deleted so alarms don't dangle. No rescheduling — [Alarm.requiredCodeId] only affects
     * dismissal, not the OS trigger.
     */
    suspend fun clearRequiredCode(codeId: Long) = dao.clearRequiredCode(codeId)

    /** Re-arms every enabled alarm — used after device reboot. */
    suspend fun rescheduleAll() {
        dao.getEnabled().forEach { scheduler.schedule(it.toDomain()) }
    }

    /**
     * Called once an alarm has been dismissed. One-shot alarms are disabled;
     * repeating alarms are re-armed for their next occurrence.
     */
    suspend fun onDismissed(alarmId: Long) {
        val alarm = dao.getById(alarmId)?.toDomain() ?: return
        if (alarm.repeatDays.isRepeating) {
            scheduler.schedule(alarm)
        } else {
            dao.setEnabled(alarmId, false)
            scheduler.cancel(alarmId)
        }
    }
}

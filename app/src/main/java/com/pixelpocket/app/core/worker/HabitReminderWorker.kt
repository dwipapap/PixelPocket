package com.pixelpocket.app.core.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.pixelpocket.app.core.notification.NotificationHelper
import com.pixelpocket.app.domain.repository.HabitRepository
import com.pixelpocket.app.domain.repository.UserPreferencesRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.concurrent.TimeUnit

@HiltWorker
class HabitReminderWorker @AssistedInject constructor(
    @Assisted private val context: Context,
    @Assisted workerParams: WorkerParameters,
    private val habitRepository: HabitRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val notificationHelper: NotificationHelper
) : CoroutineWorker(context, workerParams) {
    
    companion object {
        const val WORK_NAME = "habit_reminder_work"
        
        fun schedule(context: Context, reminderTime: String) {
            val (hour, minute) = parseTime(reminderTime)
            val delay = calculateInitialDelay(hour, minute)
            
            val workRequest = PeriodicWorkRequestBuilder<HabitReminderWorker>(
                repeatInterval = 1,
                repeatIntervalTimeUnit = TimeUnit.DAYS
            )
                .setInitialDelay(delay, TimeUnit.MILLISECONDS)
                .build()
            
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                workRequest
            )
        }
        
        fun cancel(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }
        
        private fun parseTime(time: String): Pair<Int, Int> {
            val parts = time.split(":")
            return if (parts.size == 2) {
                Pair(parts[0].toIntOrNull() ?: 9, parts[1].toIntOrNull() ?: 0)
            } else {
                Pair(9, 0)
            }
        }
        
        private fun calculateInitialDelay(targetHour: Int, targetMinute: Int): Long {
            val now = Calendar.getInstance()
            val target = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, targetHour)
                set(Calendar.MINUTE, targetMinute)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                
                if (before(now)) {
                    add(Calendar.DAY_OF_MONTH, 1)
                }
            }
            
            return target.timeInMillis - now.timeInMillis
        }
    }
    
    override suspend fun doWork(): Result {
        return try {
            val preferences = userPreferencesRepository.getPreferences().first()
            
            if (!preferences.notificationsEnabled) {
                return Result.success()
            }
            
            val habits = habitRepository.getTodayHabitsWithStatus().first()
            val pendingHabits = habits.filter { !it.isCompletedToday }
            
            if (pendingHabits.isNotEmpty()) {
                notificationHelper.showHabitReminderNotification(
                    habitCount = pendingHabits.size,
                    pendingHabits = pendingHabits.map { it.name }
                )
            }
            
            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}

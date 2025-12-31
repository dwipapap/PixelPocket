package com.pixelpocket.app.core.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.pixelpocket.app.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val HABIT_REMINDER_CHANNEL_ID = "habit_reminders"
        const val DAILY_SUMMARY_CHANNEL_ID = "daily_summary"
        const val ACHIEVEMENT_CHANNEL_ID = "achievements"
        
        const val HABIT_REMINDER_NOTIFICATION_ID = 1001
        const val DAILY_SUMMARY_NOTIFICATION_ID = 1002
        const val ACHIEVEMENT_NOTIFICATION_ID = 1003
    }
    
    init {
        createNotificationChannels()
    }
    
    private fun createNotificationChannels() {
        val habitChannel = NotificationChannel(
            HABIT_REMINDER_CHANNEL_ID,
            "Habit Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Reminders to complete your daily habits"
        }
        
        val summaryChannel = NotificationChannel(
            DAILY_SUMMARY_CHANNEL_ID,
            "Daily Summary",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Daily summary of your progress"
        }
        
        val achievementChannel = NotificationChannel(
            ACHIEVEMENT_CHANNEL_ID,
            "Achievements",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Achievement unlock notifications"
        }
        
        val notificationManager = context.getSystemService(NotificationManager::class.java)
        notificationManager?.createNotificationChannels(
            listOf(habitChannel, summaryChannel, achievementChannel)
        )
    }
    
    fun showHabitReminderNotification(
        habitCount: Int,
        pendingHabits: List<String>
    ) {
        if (!hasNotificationPermission()) return
        
        val title = "Time to complete your habits! 🌟"
        val content = if (habitCount == 1) {
            "You have 1 habit waiting: ${pendingHabits.firstOrNull() ?: "Check your habits"}"
        } else {
            "You have $habitCount habits waiting for you"
        }
        
        val expandedContent = pendingHabits.take(5).joinToString("\n") { "• $it" } +
            if (pendingHabits.size > 5) "\n... and ${pendingHabits.size - 5} more" else ""
        
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, HABIT_REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(content)
            .setStyle(NotificationCompat.BigTextStyle().bigText(expandedContent))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        NotificationManagerCompat.from(context).notify(HABIT_REMINDER_NOTIFICATION_ID, notification)
    }
    
    fun showDailySummaryNotification(
        habitsCompleted: Int,
        totalHabits: Int,
        xpEarned: Int,
        coinsEarned: Int
    ) {
        if (!hasNotificationPermission()) return
        
        val emoji = when {
            habitsCompleted == totalHabits -> "🎉"
            habitsCompleted > totalHabits / 2 -> "💪"
            habitsCompleted > 0 -> "👍"
            else -> "💫"
        }
        
        val title = "Daily Summary $emoji"
        val content = buildString {
            append("Habits: $habitsCompleted/$totalHabits completed")
            if (xpEarned > 0) append(" • +$xpEarned XP")
            if (coinsEarned > 0) append(" • +$coinsEarned coins")
        }
        
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, DAILY_SUMMARY_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        NotificationManagerCompat.from(context).notify(DAILY_SUMMARY_NOTIFICATION_ID, notification)
    }
    
    fun showAchievementNotification(
        achievementName: String,
        xpReward: Int
    ) {
        if (!hasNotificationPermission()) return
        
        val title = "Achievement Unlocked! 🏆"
        val content = "$achievementName (+$xpReward XP)"
        
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val notification = NotificationCompat.Builder(context, ACHIEVEMENT_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()
        
        NotificationManagerCompat.from(context).notify(
            ACHIEVEMENT_NOTIFICATION_ID + achievementName.hashCode(),
            notification
        )
    }
    
    private fun hasNotificationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }
}

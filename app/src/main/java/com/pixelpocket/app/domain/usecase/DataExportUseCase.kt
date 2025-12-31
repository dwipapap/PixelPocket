package com.pixelpocket.app.domain.usecase

import android.content.Context
import android.os.Environment
import com.pixelpocket.app.domain.model.Habit
import com.pixelpocket.app.domain.model.Transaction
import com.pixelpocket.app.domain.model.WishlistItem
import com.pixelpocket.app.domain.repository.ExportFormat
import com.pixelpocket.app.domain.repository.HabitRepository
import com.pixelpocket.app.domain.repository.TransactionRepository
import com.pixelpocket.app.domain.repository.WishlistRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File
import javax.inject.Inject

@Serializable
data class ExportData(
    val exportDate: String,
    val transactions: List<TransactionExport>,
    val habits: List<HabitExport>,
    val wishlistItems: List<WishlistExport>
)

@Serializable
data class TransactionExport(
    val id: Long,
    val amount: Long,
    val type: String,
    val categoryName: String,
    val description: String,
    val date: String
)

@Serializable
data class HabitExport(
    val id: Long,
    val name: String,
    val description: String,
    val frequency: String,
    val difficulty: String,
    val currentStreak: Int,
    val longestStreak: Int,
    val xpReward: Int,
    val coinReward: Int,
    val isActive: Boolean
)

@Serializable
data class WishlistExport(
    val id: Long,
    val name: String,
    val targetAmount: Long,
    val savedAmount: Long,
    val priority: String,
    val targetDate: String?,
    val isCompleted: Boolean
)

sealed class ExportResult {
    data class Success(val filePath: String) : ExportResult()
    data class Error(val message: String) : ExportResult()
}

class DataExportUseCase @Inject constructor(
    @ApplicationContext private val context: Context,
    private val transactionRepository: TransactionRepository,
    private val habitRepository: HabitRepository,
    private val wishlistRepository: WishlistRepository
) {
    private val json = Json { prettyPrint = true }
    
    suspend operator fun invoke(format: ExportFormat): ExportResult {
        return try {
            val transactions = transactionRepository.getAllTransactions().first()
            val habits = habitRepository.getAllHabits().first()
            val wishlistItems = wishlistRepository.getAllWishlistItems().first()
            
            val exportData = ExportData(
                exportDate = getCurrentDateString(),
                transactions = transactions.map { it.toExport() },
                habits = habits.map { it.toExport() },
                wishlistItems = wishlistItems.map { it.toExport() }
            )
            
            val fileName = "pixelpocket_export_${System.currentTimeMillis()}"
            val content = when (format) {
                ExportFormat.CSV -> generateCsv(exportData)
                ExportFormat.JSON -> json.encodeToString(exportData)
            }
            
            val extension = when (format) {
                ExportFormat.CSV -> "csv"
                ExportFormat.JSON -> "json"
            }
            
            val file = saveToFile(fileName, extension, content)
            ExportResult.Success(file.absolutePath)
        } catch (e: Exception) {
            ExportResult.Error(e.message ?: "Export failed")
        }
    }
    
    private fun generateCsv(data: ExportData): String {
        val sb = StringBuilder()
        
        sb.appendLine("=== PIXELPOCKET DATA EXPORT ===")
        sb.appendLine("Export Date: ${data.exportDate}")
        sb.appendLine()
        
        sb.appendLine("=== TRANSACTIONS ===")
        sb.appendLine("ID,Amount,Type,Category,Description,Date")
        data.transactions.forEach { t ->
            sb.appendLine("${t.id},${t.amount},${t.type},\"${t.categoryName}\",\"${t.description}\",${t.date}")
        }
        sb.appendLine()
        
        sb.appendLine("=== HABITS ===")
        sb.appendLine("ID,Name,Description,Frequency,Difficulty,CurrentStreak,LongestStreak,XpReward,CoinReward,IsActive")
        data.habits.forEach { h ->
            sb.appendLine("${h.id},\"${h.name}\",\"${h.description}\",${h.frequency},${h.difficulty},${h.currentStreak},${h.longestStreak},${h.xpReward},${h.coinReward},${h.isActive}")
        }
        sb.appendLine()
        
        sb.appendLine("=== WISHLIST ===")
        sb.appendLine("ID,Name,TargetAmount,SavedAmount,Priority,TargetDate,IsCompleted")
        data.wishlistItems.forEach { w ->
            sb.appendLine("${w.id},\"${w.name}\",${w.targetAmount},${w.savedAmount},${w.priority},${w.targetDate ?: ""},${w.isCompleted}")
        }
        
        return sb.toString()
    }
    
    private fun saveToFile(fileName: String, extension: String, content: String): File {
        val downloadsDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
            ?: context.filesDir
        
        val file = File(downloadsDir, "$fileName.$extension")
        file.writeText(content)
        return file
    }
    
    private fun getCurrentDateString(): String {
        val now = Instant.fromEpochMilliseconds(System.currentTimeMillis())
        val localDateTime = now.toLocalDateTime(TimeZone.currentSystemDefault())
        return "${localDateTime.year}-${localDateTime.monthNumber.toString().padStart(2, '0')}-${localDateTime.dayOfMonth.toString().padStart(2, '0')}"
    }
    
    private fun Transaction.toExport(): TransactionExport = TransactionExport(
        id = id,
        amount = amount,
        type = type.name,
        categoryName = category?.name ?: "Unknown",
        description = description,
        date = formatDate(date)
    )
    
    private fun Habit.toExport(): HabitExport = HabitExport(
        id = id,
        name = name,
        description = description ?: "",
        frequency = frequency.name,
        difficulty = difficulty.name,
        currentStreak = currentStreak,
        longestStreak = longestStreak,
        xpReward = xpReward,
        coinReward = coinReward,
        isActive = isActive
    )
    
    private fun WishlistItem.toExport(): WishlistExport = WishlistExport(
        id = id,
        name = name,
        targetAmount = targetAmount,
        savedAmount = savedAmount,
        priority = priority.name,
        targetDate = targetDate?.let { formatDate(it) },
        isCompleted = isCompleted
    )
    
    private fun formatDate(millis: Long): String {
        val instant = Instant.fromEpochMilliseconds(millis)
        val localDateTime = instant.toLocalDateTime(TimeZone.currentSystemDefault())
        return "${localDateTime.year}-${localDateTime.monthNumber.toString().padStart(2, '0')}-${localDateTime.dayOfMonth.toString().padStart(2, '0')}"
    }
}

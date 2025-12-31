package com.pixelpocket.app.presentation.screens.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pixelpocket.app.domain.model.Category
import com.pixelpocket.app.domain.repository.TransactionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject

data class CategorySpending(
    val category: Category,
    val amount: Long,
    val percentage: Float
)

data class DailySpending(
    val date: LocalDate,
    val amount: Long
)

enum class StatisticsPeriod {
    WEEK, MONTH, YEAR
}

data class StatisticsState(
    val selectedPeriod: StatisticsPeriod = StatisticsPeriod.WEEK,
    val totalIncome: Long = 0,
    val totalExpense: Long = 0,
    val netBalance: Long = 0,
    val categorySpending: List<CategorySpending> = emptyList(),
    val dailySpending: List<DailySpending> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

sealed class StatisticsEvent {
    data class SelectPeriod(val period: StatisticsPeriod) : StatisticsEvent()
    object Refresh : StatisticsEvent()
}

@HiltViewModel
class StatisticsViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository
) : ViewModel() {
    
    private val _state = MutableStateFlow(StatisticsState())
    val state: StateFlow<StatisticsState> = _state.asStateFlow()
    
    init {
        loadStatistics()
    }
    
    fun onEvent(event: StatisticsEvent) {
        when (event) {
            is StatisticsEvent.SelectPeriod -> {
                _state.update { it.copy(selectedPeriod = event.period) }
                loadStatistics()
            }
            is StatisticsEvent.Refresh -> loadStatistics()
        }
    }
    
    private fun loadStatistics() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            
            val (startDate, endDate) = getDateRange(_state.value.selectedPeriod)
            val startMillis = startDate.atStartOfDayIn(TimeZone.currentSystemDefault()).toEpochMilliseconds()
            val endMillis = endDate.atStartOfDayIn(TimeZone.currentSystemDefault()).toEpochMilliseconds()
            
            combine(
                transactionRepository.getTotalIncome(startMillis, endMillis),
                transactionRepository.getTotalExpense(startMillis, endMillis),
                transactionRepository.getExpenseByCategory(startMillis, endMillis),
                transactionRepository.getTransactionsByDateRange(startMillis, endMillis)
            ) { income, expense, categoryExpenses, transactions ->
                val totalExpenseAmount = expense ?: 0L
                
                val categorySpendingList = categoryExpenses.map { (category, amount) ->
                    CategorySpending(
                        category = category,
                        amount = amount,
                        percentage = if (totalExpenseAmount > 0) amount.toFloat() / totalExpenseAmount else 0f
                    )
                }.sortedByDescending { it.amount }
                
                val dailySpendingMap = mutableMapOf<LocalDate, Long>()
                transactions.forEach { transaction ->
                    if (transaction.type == com.pixelpocket.app.domain.model.TransactionType.EXPENSE) {
                        val date = kotlinx.datetime.Instant.fromEpochMilliseconds(transaction.date)
                            .toLocalDateTime(TimeZone.currentSystemDefault()).date
                        dailySpendingMap[date] = (dailySpendingMap[date] ?: 0L) + transaction.amount
                    }
                }
                
                val dailySpendingList = generateDateSequence(startDate, endDate).map { date ->
                    DailySpending(date = date, amount = dailySpendingMap[date] ?: 0L)
                }
                
                StatisticsData(
                    totalIncome = income ?: 0L,
                    totalExpense = totalExpenseAmount,
                    categorySpending = categorySpendingList,
                    dailySpending = dailySpendingList
                )
            }.collect { data ->
                _state.update {
                    it.copy(
                        totalIncome = data.totalIncome,
                        totalExpense = data.totalExpense,
                        netBalance = data.totalIncome - data.totalExpense,
                        categorySpending = data.categorySpending,
                        dailySpending = data.dailySpending,
                        isLoading = false
                    )
                }
            }
        }
    }
    
    private fun getDateRange(period: StatisticsPeriod): Pair<LocalDate, LocalDate> {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
        val startDate = when (period) {
            StatisticsPeriod.WEEK -> now.minus(DatePeriod(days = 6))
            StatisticsPeriod.MONTH -> LocalDate(now.year, now.monthNumber, 1)
            StatisticsPeriod.YEAR -> LocalDate(now.year, 1, 1)
        }
        return startDate to now
    }
    
    private fun generateDateSequence(start: LocalDate, end: LocalDate): List<LocalDate> {
        val dates = mutableListOf<LocalDate>()
        var current = start
        while (current <= end) {
            dates.add(current)
            current = current.plus(DatePeriod(days = 1))
        }
        return dates
    }
}

private data class StatisticsData(
    val totalIncome: Long,
    val totalExpense: Long,
    val categorySpending: List<CategorySpending>,
    val dailySpending: List<DailySpending>
)

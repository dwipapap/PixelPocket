package com.pixelpocket.app.domain.model

data class Budget(
    val id: Long = 0,
    val categoryId: Long,
    val category: Category? = null,
    val amount: Long,
    val period: BudgetPeriod,
    val startDate: Long,
    val spent: Long = 0
)

enum class BudgetPeriod {
    WEEKLY, MONTHLY
}

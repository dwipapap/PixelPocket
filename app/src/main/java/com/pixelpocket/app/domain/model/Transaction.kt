package com.pixelpocket.app.domain.model

data class Transaction(
    val id: Long = 0,
    val amount: Long,
    val type: TransactionType,
    val categoryId: Long?,
    val category: Category? = null,
    val description: String,
    val date: Long,
    val createdAt: Long = System.currentTimeMillis()
)

enum class TransactionType {
    INCOME, EXPENSE
}

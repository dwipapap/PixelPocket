package com.pixelpocket.app.domain.model

data class WishlistItem(
    val id: Long = 0,
    val name: String,
    val targetAmount: Long,
    val savedAmount: Long = 0,
    val priority: Priority,
    val imageUrl: String? = null,
    val notes: String? = null,
    val targetDate: Long? = null,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
) {
    val progress: Float
        get() = if (targetAmount > 0) (savedAmount.toFloat() / targetAmount.toFloat()).coerceIn(0f, 1f) else 0f
    
    val remaining: Long
        get() = (targetAmount - savedAmount).coerceAtLeast(0)
}

enum class Priority {
    HIGH, MEDIUM, LOW
}

package com.pixelpocket.app.core.navigation

sealed class Screen(val route: String) {
    data object Dashboard : Screen("dashboard")
    data object Finance : Screen("finance")
    data object AddTransaction : Screen("add_transaction")
    data object EditTransaction : Screen("edit_transaction/{transactionId}") {
        fun createRoute(transactionId: Long) = "edit_transaction/$transactionId"
    }
    data object Budget : Screen("budget")
    data object Statistics : Screen("statistics")
    data object Wishlist : Screen("wishlist")
    data object AddWishlist : Screen("add_wishlist")
    data object EditWishlist : Screen("edit_wishlist/{wishlistId}") {
        fun createRoute(wishlistId: Long) = "edit_wishlist/$wishlistId"
    }
    data object WishlistDetail : Screen("wishlist_detail/{wishlistId}") {
        fun createRoute(wishlistId: Long) = "wishlist_detail/$wishlistId"
    }
    data object Habits : Screen("habits")
    data object AddHabit : Screen("add_habit")
    data object EditHabit : Screen("edit_habit/{habitId}") {
        fun createRoute(habitId: Long) = "edit_habit/$habitId"
    }
    data object Character : Screen("character")
    data object Customization : Screen("customization")
    data object Settings : Screen("settings")
}

object NavArgs {
    const val TRANSACTION_ID = "transactionId"
    const val WISHLIST_ID = "wishlistId"
    const val HABIT_ID = "habitId"
}

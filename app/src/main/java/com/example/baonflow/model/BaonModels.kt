package com.example.baonflow.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import java.time.LocalDate
import java.time.YearMonth

// Brand Colors matching the screenshots
val BgLight = Color(0xFFF4F7FB)
val CardWhite = Color(0xFFFFFFFF)
val PrimaryBlue = Color(0xFF1D61E7)
val PrimaryBlueDark = Color(0xFF1547B3)
val ActiveTabBg = Color(0xFFEAF1FF)
val TextDark = Color(0xFF111827)
val TextMuted = Color(0xFF6B7280)
val OutCardBg = Color(0xFFFEF2F2)
val OutTextRed = Color(0xFFDC2626)
val BudgetCardBg = Color(0xFFECFDF5)
val BudgetTextGreen = Color(0xFF059669)
val ChartSkyBlue = Color(0xFF29B6F6)
val ChartIndigo = Color(0xFF5E35B1)

enum class BudgetCategory(
    val label: String,
    val icon: ImageVector,
    val badgeBg: Color,
    val badgeTint: Color
) {
    FOOD_DRINK("Food & drink", Icons.Outlined.Restaurant, Color(0xFFFEE2E2), Color(0xFFEF4444)),
    GROCERIES("Groceries", Icons.Outlined.ShoppingBasket, Color(0xFFFEF3C7), Color(0xFFF59E0B)),
    TRANSPORT("Transport", Icons.Outlined.DirectionsBus, Color(0xFFE0F2FE), Color(0xFF0284C7)),
    RENT_DORM("Rent & dorm", Icons.Outlined.Home, Color(0xFFEDE9FE), Color(0xFF6366F1)),
    BOOKS_SCHOOL("Books & school", Icons.Outlined.MenuBook, Color(0xFFD1FAE5), Color(0xFF10B981)),
    FUN_SOCIAL("Fun & social", Icons.Outlined.ConfirmationNumber, Color(0xFFFCE7F3), Color(0xFFEC4899)),
    SHOPPING("Shopping", Icons.Outlined.ShoppingBag, Color(0xFFFFE4E6), Color(0xFFF43F5E)),
    HEALTH("Health", Icons.Outlined.FavoriteBorder, Color(0xFFDCFCE7), Color(0xFF16A34A)),
    SUBSCRIPTIONS("Subscriptions", Icons.Outlined.Smartphone, Color(0xFFE0E7FF), Color(0xFF4F46E5)),
    EVERYTHING_ELSE("Everything else", Icons.Outlined.MoreHoriz, Color(0xFFF3F4F6), Color(0xFF4B5563)),
    UNCATEGORIZED("Uncategorized", Icons.Outlined.Label, Color(0xFFF3F4F6), Color(0xFF6B7280));

    companion object {
        val editableCategories = entries.filter { it != UNCATEGORIZED }
    }
}

data class ExpenseItem(
    val id: Int,
    val title: String,
    val category: BudgetCategory,
    val amount: Double,
    val date: LocalDate
)

data class BudgetConfig(
    val totalBudget: Double = 1000.0,
    val categoryLimits: Map<BudgetCategory, Double> = BudgetCategory.editableCategories.associateWith { 0.0 }
)
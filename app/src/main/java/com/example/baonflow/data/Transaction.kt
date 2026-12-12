package com.example.baonflow.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.baonflow.model.BudgetCategory
import com.example.baonflow.model.ExpenseItem
import java.time.LocalDate

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val categoryName: String,
    val amount: Double,
    val dateIso: String
) {
    fun toExpenseItem(): ExpenseItem {
        val category = runCatching { BudgetCategory.valueOf(categoryName) }
            .getOrDefault(BudgetCategory.UNCATEGORIZED)
        return ExpenseItem(
            id = id,
            title = title,
            category = category,
            amount = amount,
            date = LocalDate.parse(dateIso)
        )
    }
}

@Entity(tableName = "budgets")
data class BudgetEntity(
    @PrimaryKey
    val key: String, // "TOTAL" or BudgetCategory.name
    val amount: Double
)
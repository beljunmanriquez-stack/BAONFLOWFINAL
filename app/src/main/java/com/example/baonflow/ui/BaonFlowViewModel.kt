package com.example.baonflow.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.baonflow.data.BudgetEntity
import com.example.baonflow.data.TransactionDao
import com.example.baonflow.data.TransactionEntity
import com.example.baonflow.model.BudgetCategory
import com.example.baonflow.model.BudgetConfig
import com.example.baonflow.model.ExpenseItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter

data class ReminderItem(
    val id: Int,
    val name: String,
    val amount: Double,
    val dueDate: String,
    val isDone: Boolean = false
)

data class BaonAppState(
    val selectedMonth: YearMonth = YearMonth.of(2026, 12),
    val budgetConfig: BudgetConfig = BudgetConfig(totalBudget = 1000.0),
    val allExpenses: List<ExpenseItem> = emptyList(),
    val searchQuery: String = "",
    val selectedWalletFilter: String = "All",
    val userName: String = "Beljun Manriquez",
    val userEmail: String = "manriquezbeljun876@gmail.com",
    val isLoggedIn: Boolean = false,
    val reminders: List<ReminderItem> = emptyList()
) {
    val monthlyExpenses: List<ExpenseItem>
        get() = allExpenses.filter { YearMonth.from(it.date) == selectedMonth }

    val filteredWalletExpenses: List<ExpenseItem>
        get() = monthlyExpenses.filter { item ->
            searchQuery.isBlank() ||
                    item.title.contains(searchQuery, ignoreCase = true) ||
                    item.category.label.contains(searchQuery, ignoreCase = true) ||
                    item.amount.toString().contains(searchQuery)
        }

    val totalSpent: Double
        get() = monthlyExpenses.sumOf { it.amount }

    val budgetLeft: Double
        get() = (budgetConfig.totalBudget - totalSpent).coerceAtLeast(0.0)

    val overBudgetAmount: Double
        get() = (totalSpent - budgetConfig.totalBudget).coerceAtLeast(0.0)

    val isOverBudget: Boolean
        get() = totalSpent > budgetConfig.totalBudget

    val spendingByCategory: List<Pair<BudgetCategory, Double>>
        get() = monthlyExpenses
            .groupBy { it.category }
            .map { (cat, items) -> cat to items.sumOf { it.amount } }
            .sortedByDescending { it.second }
}

private data class UiFilterControls(
    val selectedMonth: YearMonth = YearMonth.of(2026, 12),
    val searchQuery: String = "",
    val selectedWalletFilter: String = "All",
    val isLoggedIn: Boolean = false,
    val userName: String = "Beljun Manriquez",
    val userEmail: String = "manriquezbeljun876@gmail.com",
    val reminders: List<ReminderItem> = emptyList()
)

class BaonFlowViewModel(private val dao: TransactionDao) : ViewModel() {

    private val controls = MutableStateFlow(UiFilterControls())

    val state: StateFlow<BaonAppState> = combine(
        dao.getAllTransactions(),
        dao.getAllBudgets(),
        controls
    ) { transactionEntities, budgetEntities, ctrl ->
        val expenses = transactionEntities.map { it.toExpenseItem() }
        val budgetMap = budgetEntities.associate { it.key to it.amount }
        val totalBudget = budgetMap["TOTAL"] ?: 1000.0
        val categoryLimits = BudgetCategory.editableCategories.associateWith { cat ->
            budgetMap[cat.name] ?: 0.0
        }

        BaonAppState(
            selectedMonth = ctrl.selectedMonth,
            budgetConfig = BudgetConfig(totalBudget = totalBudget, categoryLimits = categoryLimits),
            allExpenses = expenses,
            searchQuery = ctrl.searchQuery,
            selectedWalletFilter = ctrl.selectedWalletFilter,
            userName = ctrl.userName,
            userEmail = ctrl.userEmail,
            isLoggedIn = ctrl.isLoggedIn,
            reminders = ctrl.reminders
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BaonAppState()
    )

    fun addReminder(name: String, amount: Double, dueDate: String) {
        if (name.isBlank() || amount <= 0.0) return
        controls.update { ctrl ->
            val newItem = ReminderItem(
                id = (ctrl.reminders.maxOfOrNull { it.id } ?: 0) + 1,
                name = name.trim(),
                amount = amount,
                dueDate = dueDate.ifBlank { "2026-12-31" }
            )
            ctrl.copy(reminders = ctrl.reminders + newItem)
        }
    }

    fun deleteReminder(id: Int) {
        controls.update { ctrl ->
            ctrl.copy(reminders = ctrl.reminders.filter { id != it.id })
        }
    }

    fun toggleReminderDone(id: Int) {
        controls.update { ctrl ->
            ctrl.copy(
                reminders = ctrl.reminders.map {
                    if (it.id == id) it.copy(isDone = !it.isDone) else it
                }
            )
        }
    }

    fun login(email: String, pass: String) {
        if (email.isNotBlank()) {
            controls.update { it.copy(isLoggedIn = true, userEmail = email) }
        }
    }

    fun signUp(firstName: String, lastName: String, email: String, pass: String) {
        if (email.isNotBlank()) {
            val name = listOf(firstName, lastName).filter { it.isNotBlank() }.joinToString(" ").ifBlank { "Student User" }
            controls.update { it.copy(isLoggedIn = true, userName = name, userEmail = email) }
        }
    }

    fun logout() {
        controls.update { it.copy(isLoggedIn = false) }
    }

    fun previousMonth() {
        controls.update { it.copy(selectedMonth = it.selectedMonth.minusMonths(1)) }
    }

    fun nextMonth() {
        controls.update { it.copy(selectedMonth = it.selectedMonth.plusMonths(1)) }
    }

    fun updateSearchQuery(query: String) {
        controls.update { it.copy(searchQuery = query) }
    }

    fun selectWalletFilter(filter: String) {
        controls.update { it.copy(selectedWalletFilter = filter) }
    }

    fun addExpense(title: String, amount: Double, category: BudgetCategory) {
        if (title.isBlank() || amount <= 0.0) return
        viewModelScope.launch {
            dao.insertTransaction(
                TransactionEntity(
                    title = title.trim(),
                    categoryName = category.name,
                    amount = amount,
                    dateIso = LocalDate.now().toString()
                )
            )
        }
    }

    fun deleteExpense(id: Int) {
        viewModelScope.launch {
            dao.deleteTransactionById(id)
        }
    }

    fun updateExpense(id: Int, title: String, amount: Double, category: BudgetCategory) {
        if (title.isBlank() || amount <= 0.0) return
        viewModelScope.launch {
            dao.insertTransaction(
                TransactionEntity(
                    id = id,
                    title = title.trim(),
                    categoryName = category.name,
                    amount = amount,
                    dateIso = LocalDate.now().toString()
                )
            )
        }
    }

    fun saveBudgets(totalBudget: Double, limits: Map<BudgetCategory, Double>) {
        viewModelScope.launch {
            val entities = buildList {
                add(BudgetEntity("TOTAL", totalBudget.coerceAtLeast(0.0)))
                limits.forEach { (category, amount) ->
                    add(BudgetEntity(category.name, amount.coerceAtLeast(0.0)))
                }
            }
            dao.upsertBudgets(entities)
        }
    }

    fun buildShareSummary(): String {
        val current = state.value
        val monthLabel = current.selectedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
        val rows = current.monthlyExpenses.joinToString("\n") {
            "- ${it.title} (${it.category.label}): ₱${"%.2f".format(it.amount)}"
        }
        return "BaonFlow Report ($monthLabel)\n" +
                "Spent: ₱${"%.2f".format(current.totalSpent)} / ₱${"%.2f".format(current.budgetConfig.totalBudget)}\n" +
                "Budget Left: ₱${"%.2f".format(current.budgetLeft)}\n\n$rows"
    }
}

class BaonFlowViewModelFactory(private val dao: TransactionDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BaonFlowViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BaonFlowViewModel(dao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
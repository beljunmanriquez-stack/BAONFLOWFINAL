package com.example.baonflow.ui

import android.graphics.Paint
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import com.example.baonflow.model.*
import com.example.baonflow.ui.theme.BaonFlowTheme
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

sealed interface ToolScreen {
    data object PaymentReminders : ToolScreen
    data object FinancialAdvice : ToolScreen
}

enum class NavTab(val label: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    WALLET("Wallet", Icons.Outlined.CreditCard),
    INSIGHTS("Insights", Icons.Outlined.BarChart),
    PROFILE("Profile", Icons.Default.Person)
}

@Composable
fun BaonFlowApp(viewModel: BaonFlowViewModel) {
    val state by viewModel.state.collectAsState()
    var currentTab by remember { mutableStateOf(NavTab.HOME) }
    var showAddDialog by remember { mutableStateOf(false) }
    var showMoreToolsSheet by remember { mutableStateOf(false) }
    var activeToolScreen by remember { mutableStateOf<ToolScreen?>(null) }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    if (!state.isLoggedIn) {
        AuthScreen(
            onLogin = viewModel::login,
            onSignUp = viewModel::signUp
        )
    } else {
        if (showMoreToolsSheet) {
            MoreToolsBottomSheet(
                onDismiss = { showMoreToolsSheet = false },
                onSelectTool = { tool ->
                    activeToolScreen = tool
                }
            )
        }

        if (activeToolScreen != null) {
            Box(modifier = Modifier.fillMaxSize().background(BgLight)) {
                when (activeToolScreen) {
                    ToolScreen.PaymentReminders -> PaymentRemindersScreen(
                        state = state,
                        onAddReminder = viewModel::addReminder,
                        onDeleteReminder = viewModel::deleteReminder,
                        onToggleReminder = viewModel::toggleReminderDone,
                        onBack = { activeToolScreen = null }
                    )
                    ToolScreen.FinancialAdvice -> FinancialAdviceScreen(
                        onBack = { activeToolScreen = null }
                    )
                    null -> {}
                }
            }
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = CardWhite
                    ) {
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            BaonFlowLogo(size = 36.dp)
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        NavigationDrawerItem(
                            label = { Text("Home", fontWeight = FontWeight.Medium) },
                            selected = currentTab == NavTab.HOME,
                            onClick = {
                                currentTab = NavTab.HOME
                                scope.launch { drawerState.close() }
                            },
                            icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                        NavigationDrawerItem(
                            label = { Text("Wallet", fontWeight = FontWeight.Medium) },
                            selected = currentTab == NavTab.WALLET,
                            onClick = {
                                currentTab = NavTab.WALLET
                                scope.launch { drawerState.close() }
                            },
                            icon = { Icon(Icons.Outlined.CreditCard, contentDescription = "Wallet") },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                        NavigationDrawerItem(
                            label = { Text("Insights", fontWeight = FontWeight.Medium) },
                            selected = currentTab == NavTab.INSIGHTS,
                            onClick = {
                                currentTab = NavTab.INSIGHTS
                                scope.launch { drawerState.close() }
                            },
                            icon = { Icon(Icons.Outlined.BarChart, contentDescription = "Insights") },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                        NavigationDrawerItem(
                            label = { Text("Profile & Settings", fontWeight = FontWeight.Medium) },
                            selected = currentTab == NavTab.PROFILE,
                            onClick = {
                                currentTab = NavTab.PROFILE
                                scope.launch { drawerState.close() }
                            },
                            icon = { Icon(Icons.Default.Person, contentDescription = "Profile") },
                            modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                        )
                    }
                }
            ) {
                Scaffold(
                    containerColor = BgLight,
                    topBar = {
                        BaonTopHeader(
                            onMenuClick = {
                                showMoreToolsSheet = true
                            }
                        )
                    },
                    bottomBar = {
                        BaonBottomBar(
                            currentTab = currentTab,
                            onSelectTab = { currentTab = it }
                        )
                    },
                    floatingActionButton = {
                        if (currentTab == NavTab.HOME) {
                            FloatingActionButton(
                                onClick = { showAddDialog = true },
                                containerColor = PrimaryBlue,
                                contentColor = Color.White,
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add Expense")
                            }
                        }
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        when (currentTab) {
                            NavTab.HOME -> HomeScreen(
                                state = state,
                                onManageBudget = { currentTab = NavTab.PROFILE },
                                onSeeInsights = { currentTab = NavTab.INSIGHTS },
                                onSeeAllWallet = { currentTab = NavTab.WALLET }
                            )
                            NavTab.WALLET -> WalletScreen(
                                state = state,
                                onPrevMonth = viewModel::previousMonth,
                                onNextMonth = viewModel::nextMonth,
                                onSearchChange = viewModel::updateSearchQuery,
                                onFilterSelect = viewModel::selectWalletFilter,
                                onDeleteExpense = viewModel::deleteExpense,
                                onUpdateExpense = viewModel::updateExpense
                            )
                            NavTab.INSIGHTS -> InsightsScreen(
                                state = state,
                                onPrevMonth = viewModel::previousMonth,
                                onNextMonth = viewModel::nextMonth
                            )
                            NavTab.PROFILE -> ProfileScreen(
                                state = state,
                                onSaveBudgets = viewModel::saveBudgets,
                                onLogout = viewModel::logout
                            )
                        }
                    }

                    if (showAddDialog) {
                        AddExpenseModal(
                            onDismiss = { showAddDialog = false },
                            onSave = { title, amount, category ->
                                viewModel.addExpense(title, amount, category)
                                showAddDialog = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BaonTopHeader(onMenuClick: () -> Unit) {
    Surface(color = CardWhite, shadowElevation = 1.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            BaonFlowLogo(size = 36.dp)

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ActiveTabBg,
                modifier = Modifier
                    .size(38.dp)
                    .clickable { onMenuClick() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Menu, contentDescription = "Menu", tint = PrimaryBlue)
                }
            }
        }
    }
}

@Composable
private fun BaonBottomBar(currentTab: NavTab, onSelectTab: (NavTab) -> Unit) {
    Surface(color = CardWhite, shadowElevation = 8.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            NavTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val bg = if (selected) ActiveTabBg else Color.Transparent
                val tint = if (selected) PrimaryBlue else TextMuted
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(bg)
                        .clickable { onSelectTab(tab) }
                        .padding(horizontal = 18.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(tab.icon, contentDescription = tab.label, tint = tint, modifier = Modifier.size(22.dp))
                    Spacer(Modifier.height(2.dp))
                    Text(tab.label, fontSize = 11.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal, color = tint)
                }
            }
        }
    }
}

@Composable
private fun MonthSwitcher(month: YearMonth, onPrev: () -> Unit, onNext: () -> Unit) {
    val label = month.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPrev, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Month", tint = TextDark)
        }
        Text(label, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
        IconButton(onClick = onNext, modifier = Modifier.size(32.dp)) {
            Icon(Icons.Default.ChevronRight, contentDescription = "Next Month", tint = TextDark)
        }
    }
}

// -------------------- 1. HOME SCREEN --------------------
@Composable
private fun HomeScreen(
    state: BaonAppState,
    onManageBudget: () -> Unit,
    onSeeInsights: () -> Unit,
    onSeeAllWallet: () -> Unit
) {
    val monthLabel = state.selectedMonth.format(DateTimeFormatter.ofPattern("MMMM yyyy"))
    val progress = if (state.budgetConfig.totalBudget > 0) {
        (state.totalSpent / state.budgetConfig.totalBudget).toFloat().coerceIn(0f, 1f)
    } else 0f

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Blue Gradient Hero Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Brush.linearGradient(listOf(PrimaryBlue, PrimaryBlueDark)))
                    .padding(22.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text("MONTHLY BUDGET & SPENDING", color = Color.White.copy(alpha = 0.8f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            Text(monthLabel, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Filled.TrendingUp, contentDescription = null, tint = Color.White)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Budget", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                            Text(formatPeso(state.budgetConfig.totalBudget), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total Spent", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp)
                            Text(formatPeso(state.totalSpent), color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (state.isOverBudget) {
                        Text(
                            "⚠️ Over budget by ${formatPeso(state.overBudgetAmount)}",
                            color = Color(0xFFFCA5A5),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            "Remaining: ${formatPeso(state.budgetLeft)}",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = if (state.isOverBudget) Color(0xFFF87171) else Color.White,
                        trackColor = Color.White.copy(alpha = 0.25f)
                    )

                    Spacer(Modifier.height(2.dp))
                    OutlinedButton(
                        onClick = onManageBudget,
                        shape = CircleShape,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Color.White.copy(alpha = 0.14f),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Manage budget  →", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                    }
                }
            }
        }

        // Two Summary Metric Cards
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MetricMiniCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.PieChart,
                    label = if (state.isOverBudget) "Over budget" else "Budget left",
                    value = if (state.isOverBudget) formatPeso(state.overBudgetAmount) else formatPeso(state.budgetLeft)
                )
                MetricMiniCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.FormatListBulleted,
                    label = "Transactions",
                    value = state.monthlyExpenses.size.toString()
                )
            }
        }

        // "Where it goes" Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Where it goes", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextDark)
                        Text(
                            "Insights →",
                            color = PrimaryBlue,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            modifier = Modifier.clickable { onSeeInsights() }
                        )
                    }

                    val maxCatSpend = state.spendingByCategory.maxOfOrNull { it.second } ?: 1.0
                    state.spendingByCategory.forEach { (category, amount) ->
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(category.label, fontSize = 14.sp, color = TextDark)
                                Text(formatPeso(amount), fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                            }
                            LinearProgressIndicator(
                                progress = { (amount / maxCatSpend).toFloat().coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(CircleShape),
                                color = PrimaryBlue,
                                trackColor = ActiveTabBg
                            )
                        }
                    }
                }
            }
        }

        // Recent Activity
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recent activity", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = TextDark)
                Text(
                    "See all →",
                    color = PrimaryBlue,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    modifier = Modifier.clickable { onSeeAllWallet() }
                )
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    state.monthlyExpenses.take(5).forEachIndexed { index, expense ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = BgLight,
                                    modifier = Modifier.size(42.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(expense.category.icon, contentDescription = null, tint = PrimaryBlue)
                                    }
                                }
                                Column {
                                    Text(expense.title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextDark)
                                    Text(
                                        "${expense.date.format(DateTimeFormatter.ofPattern("MMM d"))} · ${expense.category.label}",
                                        fontSize = 12.sp,
                                        color = TextMuted
                                    )
                                }
                            }
                            Text("-${formatPeso(expense.amount)}", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = OutTextRed)
                        }
                        if (index < state.monthlyExpenses.take(5).lastIndex) {
                            HorizontalDivider(color = BgLight, modifier = Modifier.padding(horizontal = 16.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricMiniCard(modifier: Modifier, icon: ImageVector, label: String, value: String) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = CardWhite),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(shape = RoundedCornerShape(12.dp), color = ActiveTabBg, modifier = Modifier.size(38.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                }
            }
            Column {
                Text(label, fontSize = 12.sp, color = TextMuted)
                Text(value, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = TextDark)
            }
        }
    }
}

// -------------------- 2. WALLET SCREEN --------------------
@Composable
private fun WalletScreen(
    state: BaonAppState,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSearchChange: (String) -> Unit,
    onFilterSelect: (String) -> Unit,
    onDeleteExpense: (Int) -> Unit,
    onUpdateExpense: (Int, String, Double, BudgetCategory) -> Unit
) {
    var editingExpense by remember { mutableStateOf<ExpenseItem?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Wallet", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
                    MonthSwitcher(state.selectedMonth, onPrevMonth, onNextMonth)
                }
            }

            // Search Box
            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search notes, categories, amounts", color = TextMuted, fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CardWhite,
                        unfocusedContainerColor = CardWhite,
                        unfocusedBorderColor = Color(0xFFE5E7EB)
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Filter Chips + Item Count
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("All", "Expenses").forEach { filter ->
                            val active = state.selectedWalletFilter == filter
                            Surface(
                                shape = CircleShape,
                                color = if (active) Color(0xFF111827) else CardWhite,
                                modifier = Modifier.clickable { onFilterSelect(filter) }
                            ) {
                                Text(
                                    text = filter,
                                    color = if (active) Color.White else TextMuted,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                    Text("${state.filteredWalletExpenses.size} items", color = TextMuted, fontSize = 13.sp)
                }
            }

            // OUT & BUDGET LEFT Summary Cards
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = OutCardBg,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("OUT", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = OutTextRed)
                            Spacer(Modifier.height(4.dp))
                            Text(formatPeso(state.totalSpent), fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = OutTextRed)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (state.isOverBudget) Color(0xFFFEE2E2) else BudgetCardBg,
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                if (state.isOverBudget) "OVER BUDGET" else "BUDGET LEFT",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (state.isOverBudget) OutTextRed else BudgetTextGreen
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                if (state.isOverBudget) formatPeso(state.overBudgetAmount) else formatPeso(state.budgetLeft),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TextDark
                            )
                        }
                    }
                }
            }

        // Expense Cards
        items(state.filteredWalletExpenses, key = { it.id }) { item ->
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(item.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                            Surface(shape = CircleShape, color = BgLight) {
                                Text(
                                    item.category.label,
                                    fontSize = 12.sp,
                                    color = TextMuted,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ActiveTabBg,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clickable { editingExpense = item }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit", tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = OutCardBg,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clickable { onDeleteExpense(item.id) }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = OutTextRed, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            item.date.format(DateTimeFormatter.ofPattern("MMM d, yyyy")),
                            fontSize = 12.sp,
                            color = TextMuted
                        )
                        Text(formatPeso(item.amount), fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = OutTextRed)
                    }
                }
            }
        }
    }

        if (editingExpense != null) {
            EditExpenseModal(
                expense = editingExpense!!,
                onDismiss = { editingExpense = null },
                onSave = { id, title, amount, category ->
                    onUpdateExpense(id, title, amount, category)
                    editingExpense = null
                }
            )
        }
    }
}

// -------------------- 3. INSIGHTS SCREEN --------------------
@Composable
private fun InsightsScreen(
    state: BaonAppState,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit
) {
    val breakdown = state.spendingByCategory

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Insights", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
                    Text("How your money moved", fontSize = 13.sp, color = TextMuted)
                }
                MonthSwitcher(state.selectedMonth, onPrevMonth, onNextMonth)
            }
        }

        // Expense Summary Bar Chart Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Expense Summary", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDark)
                    ExpenseBarChart(data = breakdown)
                }
            }
        }

        // Category Summary Pie Chart Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Category Summary", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = TextDark)
                    CategoryPieChart(data = breakdown)
                }
            }
        }
    }
}

@Composable
private fun ExpenseBarChart(data: List<Pair<BudgetCategory, Double>>) {
    if (data.isEmpty()) {
        Text("No expense data for this month.", color = TextMuted, modifier = Modifier.padding(24.dp))
        return
    }
    val maxVal = ((data.maxOf { it.second } / 25.0).toInt() + 1) * 25.0

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .padding(top = 8.dp)
    ) {
        val leftPad = 110f
        val bottomPad = 60f
        val chartWidth = size.width - leftPad - 24f
        val chartHeight = size.height - bottomPad - 20f

        val textPaint = Paint().apply {
            color = android.graphics.Color.DKGRAY
            textSize = 28f
            isAntiAlias = true
        }

        // Horizontal gridlines & Y labels
        val steps = 3
        for (i in 0..steps) {
            val fraction = i.toFloat() / steps
            val y = 20f + chartHeight * (1f - fraction)
            val labelVal = maxVal * fraction
            drawLine(
                color = if (i == 0) Color.DarkGray else Color(0xFFE5E7EB),
                start = Offset(leftPad, y),
                end = Offset(size.width - 16f, y),
                strokeWidth = if (i == 0) 3f else 2f
            )
            drawContext.canvas.nativeCanvas.drawText(
                "₱${"%.0f".format(labelVal)}",
                12f,
                y + 10f,
                textPaint
            )
        }

        // Bars
        val slotWidth = chartWidth / data.size
        val barWidth = (slotWidth * 0.42f).coerceAtMost(95f)
        data.forEachIndexed { idx, (category, amount) ->
            val barHeight = ((amount / maxVal) * chartHeight).toFloat()
            val left = leftPad + slotWidth * idx + (slotWidth - barWidth) / 2f
            val top = 20f + (chartHeight - barHeight)

            drawRoundRect(
                color = PrimaryBlue,
                topLeft = Offset(left, top),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(12f, 12f)
            )

            val labelPaint = Paint(textPaint).apply { textAlign = Paint.Align.CENTER }
            drawContext.canvas.nativeCanvas.drawText(
                category.label,
                left + barWidth / 2f,
                20f + chartHeight + 42f,
                labelPaint
            )
        }
    }
}

@Composable
private fun CategoryPieChart(data: List<Pair<BudgetCategory, Double>>) {
    val total = data.sumOf { it.second }
    if (total <= 0.0) {
        Text("No category breakdown available.", color = TextMuted, modifier = Modifier.padding(24.dp))
        return
    }
    val sliceColors = listOf(ChartSkyBlue, ChartIndigo, PrimaryBlue, BudgetTextGreen, Color(0xFFF59E0B))

    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(230.dp)
    ) {
        val radius = size.minDimension * 0.34f
        val center = Offset(size.width / 2f, size.height / 2f)
        var startAngle = -90f

        val labelPaint = Paint().apply {
            color = android.graphics.Color.BLACK
            textSize = 28f
            isFakeBoldText = true
            isAntiAlias = true
        }

        data.forEachIndexed { idx, (category, amount) ->
            val sweep = ((amount / total) * 360.0).toFloat()
            val sliceColor = sliceColors[idx % sliceColors.size]

            drawArc(
                color = sliceColor,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2)
            )

            // White separator border
            drawArc(
                color = Color.White,
                startAngle = startAngle,
                sweepAngle = sweep,
                useCenter = true,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2, radius * 2),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
            )

            // Callout line & label
            val midRad = Math.toRadians((startAngle + sweep / 2f).toDouble())
            val edgePoint = Offset(
                center.x + (radius * cos(midRad)).toFloat(),
                center.y + (radius * sin(midRad)).toFloat()
            )
            val labelPoint = Offset(
                center.x + ((radius + 36f) * cos(midRad)).toFloat(),
                center.y + ((radius + 36f) * sin(midRad)).toFloat()
            )
            drawLine(color = sliceColor, start = edgePoint, end = labelPoint, strokeWidth = 3f)
            labelPaint.textAlign = if (cos(midRad) >= 0) Paint.Align.LEFT else Paint.Align.RIGHT
            drawContext.canvas.nativeCanvas.drawText(
                category.label,
                labelPoint.x + if (cos(midRad) >= 0) 8f else -8f,
                labelPoint.y + 8f,
                labelPaint
            )

            startAngle += sweep
        }
    }
}

// -------------------- 4. PROFILE SCREEN --------------------
@Composable
private fun ProfileScreen(
    state: BaonAppState,
    onSaveBudgets: (Double, Map<BudgetCategory, Double>) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    var totalBudgetInput by remember(state.budgetConfig.totalBudget) {
        mutableStateOf(state.budgetConfig.totalBudget.toInt().toString())
    }
    val categoryInputs = remember {
        mutableStateMapOf<BudgetCategory, String>().apply {
            BudgetCategory.editableCategories.forEach { cat ->
                put(cat, (state.budgetConfig.categoryLimits[cat]?.toInt() ?: 0).toString())
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Profile", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
                Text("SETTINGS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextMuted)
            }
        }

        // User Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF0F172A),
                        modifier = Modifier.size(54.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("BM", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                    }
                    Column {
                        Text(state.userName, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                        Text(state.userEmail, fontSize = 13.sp, color = TextMuted)
                    }
                }
            }
        }

        // Monthly Budgets Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.CreditCard, contentDescription = null, tint = PrimaryBlue)
                        Text("Monthly budgets", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                    }

                    Text("TOTAL BUDGET", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextMuted)
                    OutlinedTextField(
                        value = totalBudgetInput,
                        onValueChange = { totalBudgetInput = it },
                        prefix = { Text("₱  ", fontWeight = FontWeight.Bold, color = TextMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Text("PER CATEGORY", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = TextMuted)

                    BudgetCategory.editableCategories.forEach { category ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = category.badgeBg,
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(category.icon, contentDescription = null, tint = category.badgeTint, modifier = Modifier.size(20.dp))
                                    }
                                }
                                Text(category.label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = TextDark)
                            }

                            OutlinedTextField(
                                value = categoryInputs[category] ?: "0",
                                onValueChange = { categoryInputs[category] = it },
                                prefix = { Text("₱ ", fontSize = 12.sp, color = TextMuted) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true,
                                modifier = Modifier.width(110.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val total = totalBudgetInput.toDoubleOrNull() ?: 1000.0
                            val parsedLimits = categoryInputs.mapValues { it.value.toDoubleOrNull() ?: 0.0 }
                            onSaveBudgets(total, parsedLimits)
                            Toast.makeText(context, "Budgets saved", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Save budgets", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Currency Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Currency", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
                        color = BgLight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("₱  Philippine Peso (PHP)", fontWeight = FontWeight.Medium, color = TextDark)
                        }
                    }
                    Text(
                        "BaonFlow uses Philippine Peso for budgets and expenses. Existing amounts are not converted.",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }
            }
        }

        // Your Data Privacy Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.Shield, contentDescription = null, tint = BudgetTextGreen)
                        Text("Your data", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextDark)
                    }
                    Text(
                        "Your transactions and budgets are private to your account. They are only visible while you are signed in.",
                        fontSize = 12.sp,
                        color = TextMuted
                    )
                }
            }
        }

        // Sign Out Button
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLogout() }
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, tint = OutTextRed, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Sign out", color = OutTextRed, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// -------------------- EDIT EXPENSE DIALOG --------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditExpenseModal(
    expense: ExpenseItem,
    onDismiss: () -> Unit,
    onSave: (Int, String, Double, BudgetCategory) -> Unit
) {
    var title by remember { mutableStateOf(expense.title) }
    var amount by remember { mutableStateOf(expense.amount.toString()) }
    var selectedCategory by remember { mutableStateOf(expense.category) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Expense", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Note / Description") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (₱)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = selectedCategory.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        BudgetCategory.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.label) },
                                onClick = {
                                    selectedCategory = cat
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(expense.id, title, amount.toDoubleOrNull() ?: 0.0, selectedCategory) },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("Save changes")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// -------------------- ADD EXPENSE DIALOG --------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddExpenseModal(
    onDismiss: () -> Unit,
    onSave: (String, Double, BudgetCategory) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(BudgetCategory.FOOD_DRINK) }
    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Expense", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Note / Description (e.g., COMMUTE)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (₱)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
                    OutlinedTextField(
                        value = selectedCategory.label,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category") },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        BudgetCategory.entries.forEach { cat ->
                            DropdownMenuItem(
                                text = { Text(cat.label) },
                                onClick = {
                                    selectedCategory = cat
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(title, amount.toDoubleOrNull() ?: 0.0, selectedCategory) },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

private fun formatPeso(amount: Double): String {
    return String.format(Locale.US, "₱%,.2f", amount)
}

@Preview(showBackground = true)
@Composable
fun BaonFlowHomeScreenPreview() {
    BaonFlowTheme {
        HomeScreen(
            state = BaonAppState(
                allExpenses = listOf(
                    ExpenseItem(1, "Grocery Run", BudgetCategory.GROCERIES, 1250.0, LocalDate.of(2026, 11, 10)),
                    ExpenseItem(2, "Grab Taxi", BudgetCategory.TRANSPORT, 350.0, LocalDate.of(2026, 11, 12)),
                    ExpenseItem(3, "Electricity Bill", BudgetCategory.SUBSCRIPTIONS, 2400.0, LocalDate.of(2026, 11, 14))
                )
            ),
            onManageBudget = {},
            onSeeInsights = {},
            onSeeAllWallet = {}
        )
    }
}

// -------------------- AUTH SCREEN --------------------
@Composable
fun AuthScreen(
    onLogin: (String, String) -> Unit,
    onSignUp: (String, String, String, String) -> Unit
) {
    var isSignUpMode by remember { mutableStateOf(false) }
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFE2EBF8), Color(0xFFF4F8FD), Color(0xFFEAF1FA))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Logo & Header
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    border = BorderStroke(2.dp, PrimaryBlue),
                    color = CardWhite,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Timer, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(22.dp))
                    }
                }
                Column {
                    Text("BaonFlow", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = PrimaryBlue)
                    Text("STUDENT BUDGET TRACKER", fontSize = 8.sp, color = TextMuted, letterSpacing = 0.5.sp)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                "Know where\nyour money goes.",
                fontSize = 30.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextDark,
                textAlign = TextAlign.Center,
                lineHeight = 36.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                "A calm budget tracker built for student life. Log spending in seconds, set limits, and see what's left before the month runs out.",
                fontSize = 13.sp,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 8.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Card Container
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Tab Switcher
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF1F5F9), RoundedCornerShape(12.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (!isSignUpMode) CardWhite else Color.Transparent)
                                .clickable { isSignUpMode = false }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Sign in",
                                fontWeight = FontWeight.Bold,
                                color = if (!isSignUpMode) TextDark else TextMuted,
                                fontSize = 14.sp
                            )
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSignUpMode) CardWhite else Color.Transparent)
                                .clickable { isSignUpMode = true }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Create account",
                                fontWeight = FontWeight.Bold,
                                color = if (isSignUpMode) TextDark else TextMuted,
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    if (isSignUpMode) {
                        AuthTextField(
                            label = "FIRST NAME",
                            value = firstName,
                            onValueChange = { firstName = it },
                            placeholder = "Enter your first name",
                            leadingIcon = Icons.Default.Person
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        AuthTextField(
                            label = "LAST NAME",
                            value = lastName,
                            onValueChange = { lastName = it },
                            placeholder = "Enter your last name",
                            leadingIcon = Icons.Default.Person
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    AuthTextField(
                        label = "EMAIL",
                        value = email,
                        onValueChange = { email = it },
                        placeholder = "you@student.edu",
                        leadingIcon = Icons.Default.Email,
                        keyboardType = KeyboardType.Email
                    )
                    Spacer(modifier = Modifier.height(14.dp))

                    AuthTextField(
                        label = "PASSWORD",
                        value = password,
                        onValueChange = { password = it },
                        placeholder = if (isSignUpMode) "Create a password" else "Enter your password",
                        leadingIcon = Icons.Default.Lock,
                        keyboardType = KeyboardType.Password,
                        isPassword = true,
                        passwordVisible = passwordVisible,
                        onPasswordToggle = { passwordVisible = !passwordVisible }
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = {
                            if (isSignUpMode) {
                                onSignUp(firstName, lastName, email, password)
                            } else {
                                onLogin(email, password)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Text(
                                if (isSignUpMode) "Create account" else "Sign in",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            if (isSignUpMode) "Already have an account? " else "New here? ",
                            fontSize = 13.sp,
                            color = TextMuted
                        )
                        Text(
                            if (isSignUpMode) "Sign in" else "Create an account",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue,
                            modifier = Modifier.clickable { isSignUpMode = !isSignUpMode }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Every transaction and budget is private to your account. Signing out locks the app until you're back.",
                fontSize = 11.sp,
                color = TextMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
    }
}

@Composable
private fun AuthTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    leadingIcon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onPasswordToggle: () -> Unit = {}
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = TextMuted,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = TextMuted.copy(alpha = 0.6f), fontSize = 14.sp) },
            leadingIcon = { Icon(leadingIcon, contentDescription = null, tint = TextMuted, modifier = Modifier.size(20.dp)) },
            trailingIcon = if (isPassword) {
                {
                    IconButton(onClick = onPasswordToggle) {
                        Icon(
                            if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            } else null,
            visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFFF8FAFC),
                unfocusedContainerColor = Color(0xFFF8FAFC),
                disabledContainerColor = Color(0xFFF8FAFC),
                focusedBorderColor = PrimaryBlue,
                unfocusedBorderColor = Color(0xFFE2E8F0)
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// -------------------- MORE TOOLS BOTTOM SHEET --------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MoreToolsBottomSheet(
    onDismiss: () -> Unit,
    onSelectTool: (ToolScreen) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = CardWhite,
        sheetState = rememberModalBottomSheetState()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text("BAONFLOW", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue, letterSpacing = 1.sp)
                Text("More tools", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = Color(0xFFE2E8F0))
            Spacer(modifier = Modifier.height(16.dp))

            // Payment reminders option
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        onSelectTool(ToolScreen.PaymentReminders)
                        onDismiss()
                    }
                    .padding(vertical = 14.dp, horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ActiveTabBg,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                    }
                }
                Text("Payment reminders", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Financial advice option
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable {
                        onSelectTool(ToolScreen.FinancialAdvice)
                        onDismiss()
                    }
                    .padding(vertical = 14.dp, horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ActiveTabBg,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(20.dp))
                    }
                }
                Text("Financial advice", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

// -------------------- PAYMENT REMINDERS SCREEN --------------------
@Composable
private fun PaymentRemindersScreen(
    state: BaonAppState,
    onAddReminder: (String, Double, String) -> Unit,
    onDeleteReminder: (Int) -> Unit,
    onToggleReminder: (Int) -> Unit,
    onBack: () -> Unit
) {
    var nameInput by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf("") }
    var dateInput by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgLight)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CardWhite,
                shadowElevation = 1.dp,
                modifier = Modifier
                    .size(40.dp)
                    .clickable { onBack() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextDark)
                }
            }
            Text("Payment Reminders", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(modifier = Modifier.size(40.dp))
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("UPCOMING BILLS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue, letterSpacing = 1.sp)
            Text("Payment reminders", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
            Text("Keep the important payments on your radar.", fontSize = 13.sp, color = TextMuted)
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = ActiveTabBg,
            modifier = Modifier.wrapContentWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Notifications, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(16.dp))
                Text("${state.reminders.size} reminders", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue)
            }
        }

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = CardWhite),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ActiveTabBg,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(22.dp))
                        }
                    }
                    Column {
                        Text("Add a reminder", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = TextDark)
                        Text("Save a bill so it is easy to find later.", fontSize = 12.sp, color = TextMuted)
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Payment name", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        placeholder = { Text("e.g. Rent or electricity", color = TextMuted.copy(alpha = 0.6f), fontSize = 14.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color(0xFFF8FAFC),
                            focusedBorderColor = PrimaryBlue,
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Amount", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = { amountInput = it },
                        placeholder = { Text("0.00", color = TextMuted.copy(alpha = 0.6f), fontSize = 14.sp) },
                        leadingIcon = { Text("₱", fontWeight = FontWeight.Bold, color = TextMuted) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color(0xFFF8FAFC),
                            focusedBorderColor = PrimaryBlue,
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Due date", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextDark)
                    OutlinedTextField(
                        value = dateInput,
                        onValueChange = { dateInput = it },
                        placeholder = { Text("mm/dd/yyyy", color = TextMuted.copy(alpha = 0.6f), fontSize = 14.sp) },
                        trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = null, tint = TextMuted) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color(0xFFF8FAFC),
                            focusedBorderColor = PrimaryBlue,
                            unfocusedBorderColor = Color(0xFFE2E8F0)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Button(
                    onClick = {
                        val amt = amountInput.toDoubleOrNull() ?: 0.0
                        if (nameInput.isNotBlank() && amt > 0.0) {
                            onAddReminder(nameInput, amt, dateInput)
                            nameInput = ""
                            amountInput = ""
                            dateInput = ""
                            Toast.makeText(context, "Reminder added successfully", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Please enter valid name and amount", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add reminder", fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Your reminders", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
                Text("Bills you have saved to keep track of.", fontSize = 12.sp, color = TextMuted)
            }
            Surface(
                shape = CircleShape,
                color = ActiveTabBg,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("${state.reminders.size}", fontWeight = FontWeight.Bold, color = PrimaryBlue, fontSize = 13.sp)
                }
            }
        }

        state.reminders.forEach { reminder ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Checkbox(
                            checked = reminder.isDone,
                            onCheckedChange = { onToggleReminder(reminder.id) },
                            colors = CheckboxDefaults.colors(checkedColor = PrimaryBlue)
                        )
                        Column {
                            Text(
                                reminder.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = if (reminder.isDone) TextMuted else TextDark,
                                textDecoration = if (reminder.isDone) TextDecoration.LineThrough else null
                            )
                            Text("₱${"%.2f".format(reminder.amount)} • Due: ${reminder.dueDate}", fontSize = 12.sp, color = TextMuted)
                        }
                    }

                    IconButton(onClick = { onDeleteReminder(reminder.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = OutTextRed, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}

// -------------------- FINANCIAL ADVICE SCREEN --------------------
@Composable
private fun FinancialAdviceScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgLight)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = CardWhite,
                shadowElevation = 1.dp,
                modifier = Modifier
                    .size(40.dp)
                    .clickable { onBack() }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextDark)
                }
            }
            Text("Financial Advice", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(modifier = Modifier.size(40.dp))
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("SMARTER HABITS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PrimaryBlue, letterSpacing = 1.sp)
            Text("Financial advice and money guidance", fontSize = 26.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
        }

        val adviceItems = listOf(
            Triple(
                "Budget Management 101: A Step-by-Step Guide",
                "Article",
                "This comprehensive article walks you through the basics of managing your budget effectively, providing tips to track expenses and save money."
            ),
            Triple(
                "Top 5 Money-Saving Tips You Need to Know",
                "Video",
                "Watch this engaging video to discover practical money-saving strategies that can help you boost your savings without compromising your lifestyle."
            ),
            Triple(
                "Investing for Beginners: Where to Start",
                "Article",
                "If you're new to investing, this article will guide you through the basics and explain how to build a strong financial portfolio from the ground up."
            )
        )

        adviceItems.forEach { (title, type, desc) ->
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(title, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = TextDark)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = ActiveTabBg
                        ) {
                            Text(
                                "Type: $type",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Text(desc, fontSize = 13.sp, color = TextMuted, lineHeight = 18.sp)

                    Button(
                        onClick = {
                            Toast.makeText(context, "Opening $title", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text(if (type == "Video") "Access Video" else "Access Article", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

// -------------------- BAONFLOW LOGO --------------------
@Composable
fun BaonFlowLogo(
    modifier: Modifier = Modifier,
    showText: Boolean = true,
    size: Dp = 38.dp
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = CircleShape,
            border = BorderStroke(2.dp, Color(0xFF3B82F6)),
            color = Color.White,
            modifier = Modifier.size(size)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Default.Timer,
                    contentDescription = null,
                    tint = Color(0xFF3B82F6),
                    modifier = Modifier.size(size * 0.55f)
                )
            }
        }

        if (showText) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Baon", fontWeight = FontWeight.Bold, fontSize = (size.value * 0.45f).sp, color = Color(0xFF0F172A))
                    Text("Flow", fontWeight = FontWeight.Bold, fontSize = (size.value * 0.45f).sp, color = Color(0xFF3B82F6))
                }
                Text("STUDENT BUDGET TRACKER", fontSize = (size.value * 0.18f).sp, color = TextMuted, letterSpacing = 0.5.sp)
            }
        }
    }
}

package com.example.expensetracker

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import kotlinx.coroutines.time.milliseconds
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ExpenseListScreen(
    uiState: ExpenseUiState,
    onAddExpense: () -> Unit,
    onEditExpense: (Expense) -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    onUndoDelete: (Expense) -> Unit,
    onSetDateRange: (Long, Long) -> Unit,
    onSetCategory: (String?) -> Unit
) {
    val categories = listOf(
        "All", "Food", "Transport", "Shopping",
        "Bills", "Health", "Other"
    )

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var deletedExpense by remember { mutableStateOf<Expense?>(null) }

    Scaffold(
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddExpense) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Expense"
                )
            }
        }
    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Personal Expense Tracker",
                style = MaterialTheme.typography.headlineMedium
            )

            Text(
                text = "Manage your spending",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "This Month",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "₦${"%.2f".format(uiState.monthlyTotal)}",
                        style = MaterialTheme.typography.headlineLarge
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = "Filtered: ₦${"%.2f".format(uiState.filteredTotal)}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Categories",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    val selected = if (category == "All") {
                        uiState.selectedCategory == null
                    } else {
                        uiState.selectedCategory == category
                    }

                    FilterChip(
                        selected = selected,
                        onClick = {
                            onSetCategory(
                                if (category == "All") null else category
                            )
                        },
                        label = { Text(category) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val end = System.currentTimeMillis()
                        val calendar = java.util.Calendar.getInstance()
                        calendar.timeInMillis = end
                        calendar.add(java.util.Calendar.MONTH, -2)

                        onSetDateRange(calendar.timeInMillis, end)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("2 Months")
                }

                OutlinedButton(
                    onClick = {
                        val end = System.currentTimeMillis()
                        val start = end - (7L * 24 * 60 * 60 * 1000)
                        onSetDateRange(start, end)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("7 Days")
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Expenses",
                style = MaterialTheme.typography.titleLarge
            )

            Spacer(modifier = Modifier.height(8.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = uiState.filteredExpenses,
                    key = { it.id }
                ) { expense ->

                    ExpenseCard(
                        expense = expense,
                        onEdit = { onEditExpense(expense) },
                        onDelete = {
                            deletedExpense = expense
                            onDeleteExpense(expense)

                            scope.launch {
                                val timeoutJob = launch {
                                    delay(4000.milliseconds)
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                }

                                val result = snackbarHostState.showSnackbar(
                                    message = "Deleted. Undo (4s)",
                                    actionLabel = "Undo",
                                    withDismissAction = true,
                                    duration = SnackbarDuration.Indefinite
                                )

                                timeoutJob.cancel()

                                if (result == SnackbarResult.ActionPerformed) {
                                    deletedExpense?.let { onUndoDelete(it) }
                                }

                                deletedExpense = null
                            }
                        }
                    )
                }

                if (uiState.filteredExpenses.isEmpty()) {
                    item {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "No expenses found.",
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExpenseCard(
    expense: Expense,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text(
                text = "₦${"%.2f".format(expense.amount)}",
                style = MaterialTheme.typography.headlineSmall
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = expense.category,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = SimpleDateFormat(
                    "dd MMM yyyy",
                    Locale.getDefault()
                ).format(Date(expense.dateMillis)),
                style = MaterialTheme.typography.bodySmall
            )

            if (expense.note.isNotBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = expense.note,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row {
                OutlinedButton(onClick = onEdit) {
                    Text("Edit")
                }

                Spacer(modifier = Modifier.width(8.dp))

                OutlinedButton(onClick = onDelete) {
                    Text("Delete")
                }
            }
        }
    }
}

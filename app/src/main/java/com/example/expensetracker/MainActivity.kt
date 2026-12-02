
package com.example.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.collectAsState
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.expensetracker.ui.theme.ExpenseTrackerTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            ExpenseTrackerTheme {
                ExpenseTrackerApp()
            }
        }
    }
}

@Composable
fun ExpenseTrackerApp() {

    val context = LocalContext.current

    val database = remember {
        AppDatabase.get(context)
    }

    val repository = remember {
        ExpenseRepository(database.expenseDao())
    }

    val viewModel: ExpenseViewModel = viewModel(
        factory = ExpenseViewModelFactory(repository)
    )

    val uiState by viewModel.uiState.collectAsState()

    val navController = rememberNavController()

    var selectedExpense by remember {
        mutableStateOf<Expense?>(null)
    }

    NavHost(
        navController = navController,
        startDestination = "expenses",
        modifier = Modifier.fillMaxSize()
    ) {

        composable("expenses") {

            ExpenseListScreen(
                uiState = uiState,

                onAddExpense = {
                    selectedExpense = null
                    navController.navigate("addExpense")
                },

                onEditExpense = { expense ->
                    selectedExpense = expense
                    navController.navigate("addExpense")
                },

                onDeleteExpense = { expense ->
                    viewModel.deleteExpense(expense)
                },

                onUndoDelete = { expense ->
                    viewModel.saveExpense(expense)
                },

                onSetDateRange = { from, to ->
                    viewModel.setDateRange(from, to)
                },

                onSetCategory = { category ->
                    viewModel.setFilter(category)
                }
            )
        }

        composable("addExpense") {

            AddExpenseScreen(
                existingExpense = selectedExpense,

                onSave = { expense ->
                    viewModel.saveExpense(expense)
                    selectedExpense = null
                    navController.popBackStack()
                },

                onCancel = {
                    selectedExpense = null
                    navController.popBackStack()
                }
            )
        }
    }
}

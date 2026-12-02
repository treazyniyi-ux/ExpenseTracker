
package com.example.expensetracker

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import.kotlix.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

data class ExpenseUiState(
    val expenses: List<Expense> = emptyList(),
    val filteredExpenses: List<Expense> = emptyList(),
    val monthlyTotal: Double = 0.0,
    val filteredTotal: Double = 0.0,
    val selectedCategory: String? = null,
    val fromDate: Long = 0L,
    val toDate: Long = 0L
)

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseViewModel(private val repo: ExpenseRepository) : ViewModel() {

    private val fromDate = MutableStateFlow(getDefaultFromDate())
    private val toDate = MutableStateFlow(getTodayEnd())
    private val selectedCategory = MutableStateFlow<String?>(null)

    val uiState: StateFlow<ExpenseUiState> = combine(
        fromDate,
        toDate,
        selectedCategory
    ) { from: Long, to: Long, category: String? ->
        Triple(from, to, category)
    }.flatMapLatest { (from, to, category) ->
        repo.observeBetween(from, to).map { expenses ->
            val filtered = if (category == null) {
                expenses
            } else {
                expenses.filter { it.category == category }
            }

            val monthlyTotal = expenses
                .filter { isInCurrentMonth(it.dateMillis) }
                .sumOf { it.amount }

            ExpenseUiState(
                expenses = expenses,
                filteredExpenses = filtered,
                monthlyTotal = monthlyTotal,
                filteredTotal = filtered.sumOf { it.amount },
                selectedCategory = category,
                fromDate = from,
                toDate = to
            )
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ExpenseUiState()
    )

    fun setDateRange(from: Long, to: Long) {
        fromDate.value = from
        toDate.value = to
    }

    fun setFilter(category: String?) {
        selectedCategory.value = category
    }

    fun saveExpense(expense: Expense) {
        viewModelScope.launch {
            repo.save(expense)
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            repo.delete(expense)
        }
    }

    private fun isInCurrentMonth(dateMillis: Long): Boolean {
        val date = Calendar.getInstance().apply {
            timeInMillis = dateMillis
        }
        val today = Calendar.getInstance()

        return date.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                date.get(Calendar.MONTH) == today.get(Calendar.MONTH)
    }

    private fun getDefaultFromDate(): Long {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.MONTH, -2)
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun getTodayEnd(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 23)
        calendar.set(Calendar.MINUTE, 59)
        calendar.set(Calendar.SECOND, 59)
        calendar.set(Calendar.MILLISECOND, 999)
        return calendar.timeInMillis
    }
}

class ExpenseViewModelFactory(
    private val repository: ExpenseRepository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ExpenseViewModel::class.java)) {
            return ExpenseViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

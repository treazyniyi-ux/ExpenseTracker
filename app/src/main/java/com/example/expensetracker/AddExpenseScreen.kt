
package com.example.expensetracker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun AddExpenseScreen(
    existingExpense: Expense? = null,
    onSave: (Expense) -> Unit,
    onCancel: () -> Unit
) {
    var amount by rememberSaveable {
        mutableStateOf(existingExpense?.amount?.toString() ?: "")
    }

    var category by rememberSaveable {
        mutableStateOf(existingExpense?.category ?: "")
    }

    var note by rememberSaveable {
        mutableStateOf(existingExpense?.note ?: "")
    }

    // Calculate the default date: 24 days before today
    val defaultDate = remember {
        Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -24)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    var dateMillis by rememberSaveable {
        mutableStateOf(existingExpense?.dateMillis ?: defaultDate)
    }

    var showDatePicker by rememberSaveable {
        mutableStateOf(false)
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = dateMillis
    )

    var errorMessage by rememberSaveable {
        mutableStateOf("")
    }

    val dateText = SimpleDateFormat(
        "dd MMMM yyyy",
        Locale.getDefault()
    ).format(Date(dateMillis))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (existingExpense == null) {
                "Add Expense"
            } else {
                "Edit Expense"
            },
            style = MaterialTheme.typography.headlineSmall
        )

        OutlinedTextField(
            value = amount,
            onValueChange = { amount = it },
            label = { Text("Amount (₦)") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            label = { Text("Category") },
            placeholder = { Text("e.g. Food, Transport, Bills") },
            modifier = Modifier.fillMaxWidth()
        )

        // Button that opens the date picker
        OutlinedButton(
            onClick = { showDatePicker = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Expense Date: $dateText")
        }

        // Calendar dialog
        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = {
                    showDatePicker = false
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            datePickerState.selectedDateMillis?.let {
                                dateMillis = it
                            }
                            showDatePicker = false
                        }
                    ) {
                        Text("OK")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showDatePicker = false
                        }
                    ) {
                        Text("Cancel")
                    }
                }
            ) {
                DatePicker(state = datePickerState)
            }
        }

        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Note") },
            placeholder = { Text("What did you spend on?") },
            modifier = Modifier.fillMaxWidth()
        )

        if (errorMessage.isNotBlank()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = {
                val enteredAmount = amount.toDoubleOrNull()

                if (enteredAmount == null || enteredAmount <= 0) {
                    errorMessage = "Enter a valid amount greater than zero."
                } else if (category.isBlank()) {
                    errorMessage = "Please enter a category."
                } else {
                    val expense = Expense(
                        id = existingExpense?.id ?: 0,
                        amount = enteredAmount,
                        category = category.trim(),
                        dateMillis = dateMillis,
                        note = note.trim()
                    )

                    onSave(expense)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Save Expense")
        }

        OutlinedButton(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel")
        }
    }
}

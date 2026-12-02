package com.example.expensetracker

import kotlinx.coroutines.flow.Flow

class ExpenseRepository(private val dao: ExpenseDao) {

    fun observeAll(): Flow<List<Expense>> {
        return dao.observeAll()
    }

    fun observeBetween(from: Long, to: Long): Flow<List<Expense>> {
        return dao.observeBetween(from, to)
    }

    suspend fun save(expense: Expense): Long {
        return dao.upsert(expense)
    }

    suspend fun delete(expense: Expense) {
        dao.delete(expense)
    }

    suspend fun get(id: Long): Expense? {
        return dao.getById(id)
    }
}
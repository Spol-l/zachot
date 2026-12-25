package com.example.zachot

import androidx.compose.runtime.mutableStateListOf

object ExpenseStorage {

    val expenses = mutableStateListOf(
        Expense(1, "Продукты", 40.50, "Продукты", "Супермаркет"),
        Expense(2, "Автобус", 2.00, "Транспорт", "Поездка"),
        Expense(3, "Обед", 12.50, "Еда", "Кафе"),
        Expense(4, "Кино", 15.00, "Развлечения", "Билет")
    )

    private var nextId = 5

    fun addExpense(
        title: String,
        amount: Double,
        category: String,
        comment: String
    ) {
        expenses.add(
            Expense(
                id = nextId++,
                title = title,
                amount = amount,
                category = category,
                comment = comment
            )
        )
    }

    fun deleteExpense(id: Int) {
        expenses.removeAll { it.id == id }
    }

    fun getTotal(): Double {
        return expenses.sumOf { it.amount }
    }

    fun getCount(): Int {
        return expenses.size
    }

    fun getAverage(): Double {
        return if (expenses.isEmpty()) 0.0
        else getTotal() / expenses.size
    }

    fun getLargestExpense(): Expense? {
        return expenses.maxByOrNull { it.amount }
    }

    fun getCategoryTotal(category: String): Double {
        return expenses
            .filter { it.category == category }
            .sumOf { it.amount }
    }
}

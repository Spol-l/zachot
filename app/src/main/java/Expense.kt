package com.example.zachot

data class Expense(
    val id: Int,
    val title: String,
    val amount: Double,
    val category: String,
    val comment: String
)
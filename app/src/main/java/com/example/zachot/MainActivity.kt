
package com.example.zachot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {

    val expenses = ExpenseStorage.expenses

    var selectedCategory by remember {
        mutableStateOf("Все")
    }

    var expenseToDelete by remember {
        mutableStateOf<Expense?>(null)
    }

    var showAddDialog by remember {
        mutableStateOf(false)
    }

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val scope = rememberCoroutineScope()

    val categories = listOf(
        "Все",
        "Продукты",
        "Транспорт",
        "Еда",
        "Развлечения",
        "Другое"
    )

    val filteredExpenses = if (selectedCategory == "Все") {
        expenses.toList()
    } else {
        expenses.filter {
            it.category == selectedCategory
        }
    }

    val total = expenses.sumOf { it.amount }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {

            Text(
                text = "Мои расходы",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))



            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF315DA8)
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {

                    Text(
                        text = "Общая сумма расходов",
                        color = Color.White,
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "%.2f €".format(total),
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Количество операций: ${expenses.size}",
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))



            Button(
                onClick = {
                    showAddDialog = true
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "+ Добавить расход",
                    fontSize = 16.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))



            Button(
                onClick = {

                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Статистика")
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Фильтр по категориям",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.take(3).forEach { category ->

                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = {
                            selectedCategory = category
                        },
                        label = {
                            Text(category)
                        }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                categories.drop(3).forEach { category ->

                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = {
                            selectedCategory = category
                        },
                        label = {
                            Text(category)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Список расходов",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))



            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                items(
                    items = filteredExpenses,
                    key = { it.id }
                ) { expense ->

                    ExpenseItem(
                        expense = expense,
                        onDelete = {
                            expenseToDelete = expense
                        }
                    )
                }

                if (filteredExpenses.isEmpty()) {
                    item {
                        Text(
                            text = "Расходов пока нет",
                            modifier = Modifier.padding(16.dp),
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }



    if (showAddDialog) {
        AddExpenseDialog(
            onDismiss = {
                showAddDialog = false
            },
            onSave = { title, amount, category, comment ->

                ExpenseStorage.addExpense(
                    title = title,
                    amount = amount,
                    category = category,
                    comment = comment
                )

                showAddDialog = false

                selectedCategory = "Все"

                scope.launch {
                    snackbarHostState.showSnackbar(
                        "Расход успешно добавлен!"
                    )
                }
            }
        )
    }



    expenseToDelete?.let { expense ->

        AlertDialog(
            onDismissRequest = {
                expenseToDelete = null
            },
            title = {
                Text("Удаление расхода")
            },
            text = {
                Text(
                    "Вы действительно хотите удалить \"${expense.title}\"?"
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        ExpenseStorage.deleteExpense(expense.id)

                        expenseToDelete = null

                        scope.launch {
                            snackbarHostState.showSnackbar(
                                "Расход удалён"
                            )
                        }
                    }
                ) {
                    Text("Удалить", color = Color.Red)
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {
                        expenseToDelete = null
                    }
                ) {
                    Text("Отмена")
                }
            }
        )
    }
}


@Composable
fun AddExpenseDialog(
    onDismiss: () -> Unit,
    onSave: (String, Double, String, String) -> Unit
) {

    var title by remember {
        mutableStateOf("")
    }

    var amount by remember {
        mutableStateOf("")
    }

    var category by remember {
        mutableStateOf("Продукты")
    }

    var comment by remember {
        mutableStateOf("")
    }

    var categoryExpanded by remember {
        mutableStateOf(false)
    }

    var error by remember {
        mutableStateOf("")
    }

    val categories = listOf(
        "Продукты",
        "Транспорт",
        "Еда",
        "Развлечения",
        "Другое"
    )

    AlertDialog(
        onDismissRequest = onDismiss,

        title = {
            Text(
                text = "Добавить расход",
                fontWeight = FontWeight.Bold
            )
        },

        text = {

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        error = ""
                    },
                    label = {
                        Text("Название расхода")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = amount,
                    onValueChange = {
                        amount = it
                        error = ""
                    },
                    label = {
                        Text("Сумма (€)")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    modifier = Modifier.fillMaxWidth()
                )



                Box(
                    modifier = Modifier.fillMaxWidth()
                ) {

                    OutlinedButton(
                        onClick = {
                            categoryExpanded = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Категория: $category")
                    }

                    DropdownMenu(
                        expanded = categoryExpanded,
                        onDismissRequest = {
                            categoryExpanded = false
                        }
                    ) {

                        categories.forEach { item ->

                            DropdownMenuItem(
                                text = {
                                    Text(item)
                                },
                                onClick = {
                                    category = item
                                    categoryExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = comment,
                    onValueChange = {
                        comment = it
                    },
                    label = {
                        Text("Комментарий")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                if (error.isNotBlank()) {
                    Text(
                        text = error,
                        color = Color.Red,
                        fontSize = 13.sp
                    )
                }
            }
        },

        confirmButton = {

            Button(
                onClick = {

                    val parsedAmount = amount
                        .replace(',', '.')
                        .toDoubleOrNull()

                    when {
                        title.isBlank() -> {
                            error = "Введите название расхода"
                        }

                        parsedAmount == null || !parsedAmount.isFinite() || parsedAmount <= 0.0 -> {
                            error = "Введите правильную сумму"
                        }

                        else -> {
                            onSave(
                                title.trim(),
                                parsedAmount,
                                category,
                                comment.trim()
                            )
                        }
                    }
                }
            ) {
                Text("Сохранить")
            }
        },

        dismissButton = {

            TextButton(
                onClick = onDismiss
            ) {
                Text("Отмена")
            }
        }
    )
}



@Composable
fun ExpenseItem(
    expense: Expense,
    onDelete: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = expense.title,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = expense.category,
                    fontSize = 13.sp,
                    color = Color.Gray
                )

                if (expense.comment.isNotBlank()) {
                    Text(
                        text = expense.comment,
                        fontSize = 12.sp,
                        color = Color.Gray
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {

                Text(
                    text = "%.2f €".format(expense.amount),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )

                TextButton(
                    onClick = onDelete
                ) {
                    Text(
                        "Удалить",
                        color = Color.Red
                    )
                }
            }
        }
    }
}
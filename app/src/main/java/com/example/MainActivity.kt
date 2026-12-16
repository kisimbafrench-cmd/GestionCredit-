package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.TransactionRepository
import com.example.navigation.MonBudgetApp
import com.example.ui.theme.MonBudgetTheme
import com.example.viewmodel.TransactionViewModel

/**
 * Point d'entrée principal de l'application MonBudget.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialisation de la base Room et du Repository
        val database = AppDatabase.getInstance(applicationContext)
        val repository = TransactionRepository(database.transactionDao())
        val viewModelFactory = TransactionViewModel.Factory(repository)

        setContent {
            val transactionViewModel: TransactionViewModel = viewModel(factory = viewModelFactory)
            val isDarkTheme by transactionViewModel.isDarkTheme.collectAsStateWithLifecycle()

            MonBudgetTheme(darkTheme = isDarkTheme) {
                MonBudgetApp(
                    viewModel = transactionViewModel,
                    isDarkTheme = isDarkTheme
                )
            }
        }
    }
}

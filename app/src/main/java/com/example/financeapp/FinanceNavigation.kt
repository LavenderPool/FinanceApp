package com.example.financeapp

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.financeapp.data.DatabaseProvider
import com.example.financeapp.data.RoomTransactionRepository
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.ui.editor.EditorScreen
import com.example.financeapp.ui.editor.EditorStatus
import com.example.financeapp.ui.editor.EditorViewModel
import com.example.financeapp.ui.history.HistoryIntent
import com.example.financeapp.ui.history.HistoryScreen
import com.example.financeapp.ui.history.HistoryViewModel

private const val HISTORY = "history"
private const val EDITOR = "editor"

@Composable
@Suppress("FunctionNaming")
internal fun FinanceNavigation() {
    val context = LocalContext.current.applicationContext
    val repository = remember(context) { RoomTransactionRepository(DatabaseProvider.get(context).transactionDao()) }
    val factory = remember(repository) { financeViewModelFactory(repository) }
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = HISTORY) {
        composable(HISTORY) {
            val viewModel: HistoryViewModel = viewModel(factory = factory)
            val state by viewModel.state.collectAsStateWithLifecycle()
            HistoryScreen(state, onRetry = { viewModel.onIntent(HistoryIntent.Retry) }, onAdd = {
                navController.navigate(EDITOR) { launchSingleTop = true }
            })
        }
        composable(EDITOR) {
            val viewModel: EditorViewModel = viewModel(factory = factory)
            val state by viewModel.state.collectAsStateWithLifecycle()
            LaunchedEffect(state.status) {
                if (state.status == EditorStatus.SAVED) navController.popBackStack()
            }
            EditorScreen(state, viewModel::onIntent, onBack = { navController.popBackStack() })
        }
    }
}

private fun financeViewModelFactory(repository: TransactionRepository): ViewModelProvider.Factory = viewModelFactory {
    initializer { HistoryViewModel(repository) }
    initializer { EditorViewModel(repository) }
}

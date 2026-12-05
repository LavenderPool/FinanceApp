package com.example.financeapp.ui.history

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.financeapp.R

@Composable
@Suppress("FunctionNaming")
internal fun HistoryScreen(state: HistoryState, onRetry: () -> Unit, onAdd: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(stringResource(R.string.history_title), style = MaterialTheme.typography.headlineMedium)
        when (state) {
            HistoryState.Loading -> CircularProgressIndicator()

            HistoryState.LoadFailed -> {
                Text(stringResource(R.string.history_error))
                Button(onClick = onRetry) { Text(stringResource(R.string.retry)) }
            }

            is HistoryState.Ready -> {
                Text(
                    stringResource(R.string.balance_rubles, state.balance),
                    style = MaterialTheme.typography.titleLarge,
                )
                Button(onClick = onAdd) { Text(stringResource(R.string.add_operation)) }
                if (state.transactions.isEmpty()) {
                    Text(stringResource(R.string.history_empty))
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(state.transactions, key = { it.id }) { transaction ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(transaction.description, modifier = Modifier.weight(1f))
                                Text(stringResource(R.string.transaction_rubles, transaction.signedAmount))
                            }
                        }
                    }
                }
            }
        }
    }
}

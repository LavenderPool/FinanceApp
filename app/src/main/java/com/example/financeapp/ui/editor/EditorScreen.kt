package com.example.financeapp.ui.editor

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.financeapp.R
import com.example.financeapp.domain.TransactionType

@Composable
@Suppress("FunctionNaming")
internal fun EditorScreen(state: EditorState, onIntent: (EditorIntent) -> Unit, onBack: () -> Unit) {
    val enabled = state.status != EditorStatus.SAVING && state.status != EditorStatus.SAVED
    Column(
        modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(stringResource(R.string.editor_title), style = MaterialTheme.typography.headlineMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = state.type == TransactionType.INCOME, onClick = {
                onIntent(EditorIntent.TypeChanged(TransactionType.INCOME))
            }, enabled = enabled, label = { Text(stringResource(R.string.income)) })
            FilterChip(selected = state.type == TransactionType.EXPENSE, onClick = {
                onIntent(EditorIntent.TypeChanged(TransactionType.EXPENSE))
            }, enabled = enabled, label = { Text(stringResource(R.string.expense)) })
        }
        OutlinedTextField(
            value = state.amount,
            onValueChange = { onIntent(EditorIntent.AmountChanged(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.amount)) },
            isError = state.amountError,
            supportingText = if (state.amountError) ({ Text(stringResource(R.string.amount_error)) }) else null,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            enabled = enabled,
        )
        OutlinedTextField(
            value = state.description,
            onValueChange = { onIntent(EditorIntent.DescriptionChanged(it)) },
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.description)) },
            isError = state.descriptionError,
            supportingText = if (state.descriptionError) {
                { Text(stringResource(R.string.description_error)) }
            } else {
                null
            },
            singleLine = true,
            enabled = enabled,
        )
        if (state.status == EditorStatus.SAVE_FAILED) Text(stringResource(R.string.save_error))
        Button(onClick = { onIntent(EditorIntent.Save) }, enabled = enabled) { Text(stringResource(R.string.save)) }
        TextButton(onClick = onBack, enabled = enabled) { Text(stringResource(R.string.back)) }
    }
}

package com.example.financeapp.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.domain.TransactionType
import com.example.financeapp.domain.TransactionWriteException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

internal enum class EditorStatus { EDITING, SAVING, SAVED, SAVE_FAILED }

internal data class EditorState(
    val amount: String = "",
    val description: String = "",
    val type: TransactionType = TransactionType.EXPENSE,
    val amountError: Boolean = false,
    val descriptionError: Boolean = false,
    val status: EditorStatus = EditorStatus.EDITING,
)

internal sealed interface EditorIntent {
    data class AmountChanged(val value: String) : EditorIntent
    data class DescriptionChanged(val value: String) : EditorIntent
    data class TypeChanged(val value: TransactionType) : EditorIntent
    data object Save : EditorIntent
}

internal class EditorViewModel(private val repository: TransactionRepository) : ViewModel() {
    private val mutableState = MutableStateFlow(EditorState())
    val state = mutableState.asStateFlow()

    fun onIntent(intent: EditorIntent) {
        if (mutableState.value.status == EditorStatus.SAVING || mutableState.value.status == EditorStatus.SAVED) return
        when (intent) {
            is EditorIntent.AmountChanged -> mutableState.update {
                it.copy(amount = intent.value, amountError = false, status = EditorStatus.EDITING)
            }

            is EditorIntent.DescriptionChanged -> mutableState.update {
                it.copy(description = intent.value, descriptionError = false, status = EditorStatus.EDITING)
            }

            is EditorIntent.TypeChanged -> mutableState.update {
                it.copy(type = intent.value, status = EditorStatus.EDITING)
            }

            EditorIntent.Save -> save()
        }
    }

    private fun save() {
        val draft = mutableState.value
        val amount = draft.amount.trim().toIntOrNull()
        val description = draft.description.trim()
        if (amount == null || amount <= 0 || description.isEmpty()) {
            mutableState.value = draft.copy(
                amountError = amount == null || amount <= 0,
                descriptionError = description.isEmpty(),
            )
            return
        }
        mutableState.value = draft.copy(status = EditorStatus.SAVING, amountError = false, descriptionError = false)
        viewModelScope.launch {
            try {
                repository.add(Transaction(amount = amount, type = draft.type, description = description))
                mutableState.update { it.copy(status = EditorStatus.SAVED) }
            } catch (_: TransactionWriteException) {
                mutableState.update { it.copy(status = EditorStatus.SAVE_FAILED) }
            }
        }
    }
}

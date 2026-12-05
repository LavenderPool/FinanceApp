package com.example.financeapp.ui.editor

import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.domain.TransactionWriteException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class EditorViewModelTest {
    private val dispatcher = StandardTestDispatcher()
    private val repository = FakeRepository()

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun invalidInputDoesNotSaveAndKeepsDraft() = runTest(dispatcher) {
        val viewModel = EditorViewModel(repository)
        viewModel.onIntent(EditorIntent.AmountChanged("0"))
        viewModel.onIntent(EditorIntent.DescriptionChanged("   "))
        viewModel.onIntent(EditorIntent.Save)
        assertEquals(true, viewModel.state.value.amountError)
        assertEquals(true, viewModel.state.value.descriptionError)
        assertEquals("0", viewModel.state.value.amount)
        assertEquals(0, repository.calls)
    }

    @Test
    fun duplicateSaveIsIgnoredAndFailureCanBeRetried() = runTest(dispatcher) {
        val viewModel = EditorViewModel(repository)
        viewModel.onIntent(EditorIntent.AmountChanged(" 250 "))
        viewModel.onIntent(EditorIntent.DescriptionChanged(" Lunch "))
        viewModel.onIntent(EditorIntent.Save)
        viewModel.onIntent(EditorIntent.Save)
        runCurrent()
        assertEquals(1, repository.calls)
        repository.pending.completeExceptionally(TransactionWriteException(IllegalStateException()))
        runCurrent()
        assertEquals(EditorStatus.SAVE_FAILED, viewModel.state.value.status)
        repository.pending = CompletableDeferred()
        viewModel.onIntent(EditorIntent.Save)
        runCurrent()
        assertEquals(2, repository.calls)
        repository.pending.complete(Unit)
        runCurrent()
        assertEquals(EditorStatus.SAVED, viewModel.state.value.status)
        assertEquals("Lunch", repository.last?.description)
        assertEquals(250, repository.last?.amount)
    }

    private class FakeRepository : TransactionRepository {
        var calls = 0
        var last: Transaction? = null
        var pending = CompletableDeferred<Unit>()
        override fun observeTransactions(): Flow<List<Transaction>> = flowOf(emptyList())
        override suspend fun add(transaction: Transaction) {
            calls++
            last = transaction
            pending.await()
        }
    }
}

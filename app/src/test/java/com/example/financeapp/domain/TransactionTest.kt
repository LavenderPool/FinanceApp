package com.example.financeapp.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class TransactionTest {
    @Test
    fun balanceDoesNotOverflowInt() {
        val transactions = listOf(
            Transaction(amount = Int.MAX_VALUE, type = TransactionType.INCOME, description = "A"),
            Transaction(amount = Int.MAX_VALUE, type = TransactionType.INCOME, description = "B"),
            Transaction(amount = 1, type = TransactionType.EXPENSE, description = "C"),
        )
        assertEquals(4_294_967_293L, transactions.sumOf(Transaction::signedAmount))
    }
}

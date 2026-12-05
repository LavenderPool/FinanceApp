package com.example.financeapp.data

import com.example.financeapp.domain.Transaction
import com.example.financeapp.domain.TransactionRepository
import com.example.financeapp.domain.TransactionType
import com.example.financeapp.domain.TransactionWriteException
import android.database.sqlite.SQLiteException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal class RoomTransactionRepository(private val dao: TransactionDao) : TransactionRepository {
    override fun observeTransactions(): Flow<List<Transaction>> = dao.observeAll().map { rows ->
        rows.map { row ->
            Transaction(
                id = row.id,
                amount = Math.toIntExact(row.amountMinor / MINOR_UNITS_PER_RUBLE),
                type = TransactionType.valueOf(row.type),
                description = row.description,
            )
        }
    }

    override suspend fun add(transaction: Transaction) {
        try {
            dao.insert(
                TransactionEntity(
                    description = transaction.description,
                    amountMinor = transaction.amount.toLong() * MINOR_UNITS_PER_RUBLE,
                    type = transaction.type.name,
                    occurredAt = System.currentTimeMillis(),
                    categoryId = null,
                ),
            )
        } catch (error: SQLiteException) {
            throw TransactionWriteException(error)
        }
    }
}

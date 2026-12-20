package com.example.spendmoney.data

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.spendmoney.model.Transaction
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable

@Serializable
private data class NewTransactionRequest(
    val title: String,
    val category: String,
    val amount: Double,
    val date: String,
    val notes: String,
)

class TransactionRepository(
    private val supabase: SupabaseClient = SupabaseClientProvider.client,
) {
    private val _transactions = mutableStateListOf<Transaction>()

    val transactions: List<Transaction>
        get() = _transactions

    val categories: List<String> = TransactionData.categories

    var isLoading: Boolean by mutableStateOf(value = false)
        private set

    var errorMessage: String? by mutableStateOf(value = null)
        private set

    fun getTransactionById(id: String?): Transaction? =
        _transactions.find { it.id == id }

    suspend fun loadTransactions() {
        isLoading = true
        errorMessage = null
        try {
            val remoteTransactions = withContext(Dispatchers.IO) {
                supabase
                    .from(TABLE_NAME)
                    .select {
                        order(column = "created_at", order = Order.DESCENDING)
                    }
                    .decodeList<Transaction>()
            }
            _transactions.clear()
            _transactions.addAll(remoteTransactions)
        } catch (e: Exception) {
            errorMessage = e.localizedMessage ?: "Gagal memuat data dari Supabase"
        } finally {
            isLoading = false
        }
    }

    suspend fun addTransaction(transaction: Transaction): Boolean {
        errorMessage = null
        return try {
            val request = NewTransactionRequest(
                title = transaction.title,
                category = transaction.category,
                amount = transaction.amount,
                date = transaction.date,
                notes = transaction.notes,
            )
            val inserted = withContext(Dispatchers.IO) {
                supabase
                    .from(TABLE_NAME)
                    .insert(request) {
                        select()
                    }
                    .decodeSingle<Transaction>()
            }
            _transactions.add(0, inserted)
            true
        } catch (e: Exception) {
            errorMessage = e.localizedMessage ?: "Gagal menyimpan transaksi ke Supabase"
            false
        }
    }

    suspend fun deleteTransaction(id: String): Boolean {
        errorMessage = null
        return try {
            withContext(Dispatchers.IO) {
                supabase
                    .from(TABLE_NAME)
                    .delete {
                        filter {
                            eq("id", id)
                        }
                    }
            }
            _transactions.removeAll { it.id == id }
            true
        } catch (e: Exception) {
            errorMessage = e.localizedMessage ?: "Gagal menghapus transaksi dari Supabase"
            false
        }
    }

    private companion object {
        const val TABLE_NAME = "transactions"
    }
}

package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.Update
import com.example.model.Transaction
import com.example.model.TransactionType
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

/**
 * Convertisseurs Room pour persister LocalDate et TransactionType.
 */
class TransactionConverters {
    @TypeConverter
    fun fromEpochDay(value: Long?): LocalDate? = value?.let(LocalDate::ofEpochDay)

    @TypeConverter
    fun localDateToEpochDay(date: LocalDate?): Long? = date?.toEpochDay()

    @TypeConverter
    fun fromTransactionType(value: String?): TransactionType? =
        value?.let { TransactionType.valueOf(it) }

    @TypeConverter
    fun transactionTypeToString(type: TransactionType?): String? = type?.name
}

/**
 * DAO Room exposant les requêtes réactives via Flow et les opérations CRUD suspendues.
 */
@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY date DESC, id DESC")
    fun getAllTransactions(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getTransactionById(id: Long): Transaction?

    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun getTransactionCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: Transaction): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(transactions: List<Transaction>)

    @Update
    suspend fun updateTransaction(transaction: Transaction)

    @Delete
    suspend fun deleteTransaction(transaction: Transaction)
}

/**
 * Repository isolant l'accès aux données Room du ViewModel.
 */
class TransactionRepository(private val dao: TransactionDao) {
    val allTransactions: Flow<List<Transaction>> = dao.getAllTransactions()

    suspend fun getById(id: Long): Transaction? = dao.getTransactionById(id)

    suspend fun insert(transaction: Transaction): Long = dao.insertTransaction(transaction)

    suspend fun update(transaction: Transaction) = dao.updateTransaction(transaction)

    suspend fun delete(transaction: Transaction) = dao.deleteTransaction(transaction)

    /**
     * Insère 6 transactions d'exemple réalistes en FCFA au premier lancement si la base est vide.
     */
    suspend fun seedSampleDataIfEmpty() {
        if (dao.getTransactionCount() == 0) {
            val today = LocalDate.now()
            val sampleTransactions = listOf(
                Transaction(
                    amount = 350000.0,
                    type = TransactionType.INCOME,
                    category = "Salaire",
                    date = today.withDayOfMonth(1),
                    description = "Salaire mensuel"
                ),
                Transaction(
                    amount = 85000.0,
                    type = TransactionType.EXPENSE,
                    category = "Logement",
                    date = today.minusDays(2),
                    description = "Loyer et charges"
                ),
                Transaction(
                    amount = 24500.0,
                    type = TransactionType.EXPENSE,
                    category = "Alimentation",
                    date = today.minusDays(1),
                    description = "Courses du marché"
                ),
                Transaction(
                    amount = 120000.0,
                    type = TransactionType.INCOME,
                    category = "Freelance",
                    date = today.minusMonths(1).withDayOfMonth(15),
                    description = "Mission design mobile"
                ),
                Transaction(
                    amount = 15000.0,
                    type = TransactionType.EXPENSE,
                    category = "Transport",
                    date = today.minusMonths(2).withDayOfMonth(10),
                    description = "Carburant et déplacements"
                ),
                Transaction(
                    amount = 18500.0,
                    type = TransactionType.EXPENSE,
                    category = "Santé",
                    date = today.minusMonths(3).withDayOfMonth(5),
                    description = "Pharmacie et bilan"
                )
            )
            dao.insertAll(sampleTransactions)
        }
    }
}

/**
 * Base de données Room principale de l'application.
 */
@Database(entities = [Transaction::class], version = 1, exportSchema = false)
@TypeConverters(TransactionConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "mon_budget_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}

package com.example.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: User): Long

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Query("SELECT * FROM users ORDER BY created_at DESC")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int
}

@Dao
interface ProductDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(product: Product): Long

    @Update
    suspend fun update(product: Product)

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: Int): Product?

    @Query("SELECT * FROM products WHERE barcode = :barcode LIMIT 1")
    suspend fun getProductByBarcode(barcode: String): Product?

    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProductsFlow(): Flow<List<Product>>

    @Query("SELECT * FROM products ORDER BY name ASC")
    suspend fun getAllProducts(): List<Product>

    @Query("UPDATE products SET stock_quantity = :newQuantity WHERE id = :productId")
    suspend fun updateStock(productId: Int, newQuantity: Int)

    @Query("SELECT SUM(stock_quantity * cost_price) FROM products")
    suspend fun getCostValuation(): Double?

    @Query("SELECT SUM(stock_quantity * selling_price) FROM products")
    suspend fun getSellingValuation(): Double?
}

@Dao
interface CustomerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(customer: Customer): Long

    @Update
    suspend fun update(customer: Customer)

    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun getAllCustomers(): Flow<List<Customer>>

    @Query("SELECT * FROM customers WHERE id = :id LIMIT 1")
    suspend fun getCustomerById(id: Int): Customer?

    @Query("UPDATE customers SET current_debt = COALESCE(current_debt, 0.0) + :debtChange WHERE id = :customerId")
    suspend fun updateDebt(customerId: Int, debtChange: Double)
}

@Dao
interface InvoiceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: Invoice): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoiceItem(item: InvoiceItem): Long

    @Query("SELECT * FROM invoices ORDER BY created_at DESC")
    fun getAllInvoices(): Flow<List<Invoice>>

    @Query("SELECT * FROM invoice_items WHERE invoice_id = :invoiceId")
    suspend fun getInvoiceItems(invoiceId: Int): List<InvoiceItem>

    @Query("SELECT COUNT(*) FROM invoices")
    suspend fun getInvoiceCount(): Int

    @Query("SELECT SUM(total_amount) FROM invoices WHERE created_at >= :start AND created_at <= :end AND status = 1")
    suspend fun getRevenueBetween(start: Long, end: Long): Double?

    @Query("SELECT users.name as k, SUM(invoices.total_amount) as v FROM invoices JOIN users ON invoices.user_id = users.id GROUP BY invoices.user_id")
    suspend fun getSalesByCashierRaw(): List<CashierSalesKeyValue>

    @Query("SELECT products.name as k, SUM(invoice_items.quantity) as v FROM invoice_items JOIN products ON invoice_items.product_id = products.id GROUP BY invoice_items.product_id ORDER BY v DESC LIMIT :limit")
    suspend fun getTopProductsRaw(limit: Int): List<ProductSalesKeyValue>
}

data class CashierSalesKeyValue(
    val k: String,
    val v: Double
)

data class ProductSalesKeyValue(
    val k: String,
    val v: Int
)

@Dao
interface StockMovementDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(movement: StockMovement): Long

    @Query("SELECT * FROM stock_movements ORDER BY created_at DESC")
    fun getAllMovements(): Flow<List<StockMovement>>
}

@Dao
interface AuditLogDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(log: AuditLog): Long

    @Query("SELECT * FROM transaction_audit_logs ORDER BY created_at DESC")
    fun getAllLogs(): Flow<List<AuditLog>>
}

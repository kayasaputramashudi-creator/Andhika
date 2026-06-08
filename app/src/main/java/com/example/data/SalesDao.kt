package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface SalesDao {
    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProducts(): Flow<List<Product>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<Product>)

    @Query("SELECT * FROM visits ORDER BY timestamp DESC")
    fun getAllVisits(): Flow<List<Visit>>

    @Query("SELECT * FROM visits WHERE id = :visitId LIMIT 1")
    suspend fun getVisitById(visitId: Int): Visit?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVisit(visit: Visit): Long

    @Query("DELETE FROM visits WHERE id = :visitId")
    suspend fun deleteVisitById(visitId: Int)

    // Items
    @Query("SELECT * FROM visit_items WHERE visitId = :visitId")
    fun getItemsForVisit(visitId: Int): Flow<List<VisitItem>>

    @Query("SELECT * FROM visit_items")
    fun getAllVisitItems(): Flow<List<VisitItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVisitItems(items: List<VisitItem>)

    @Query("DELETE FROM visit_items WHERE visitId = :visitId")
    suspend fun deleteItemsForVisit(visitId: Int)

    @Transaction
    suspend fun deleteVisitWithItems(visitId: Int) {
        deleteItemsForVisit(visitId)
        deleteVisitById(visitId)
    }
}

package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DashboardState(
    val totalVisits: Int = 0,
    val totalSalesRevenue: Double = 0.0,
    val totalQtyOrdered: Int = 0,
    val topProducts: List<Pair<String, Int>> = emptyList(),
    val categorySales: Map<String, Double> = emptyMap()
)

data class VisitDetailState(
    val visit: Visit,
    val items: List<VisitItem>
)

class SalesViewModel(application: Application) : AndroidViewModel(application) {
    private val database = SalesDatabase.getDatabase(application)
    private val repository = SalesRepository(database.salesDao)

    val allProducts: StateFlow<List<Product>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allVisits: StateFlow<List<Visit>> = repository.allVisits
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allVisitItems: StateFlow<List<VisitItem>> = repository.allVisitItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Combined Dashboard state with analytics that recalculates in real-time
    val dashboardState: StateFlow<DashboardState> = combine(
        repository.allVisits,
        repository.allVisitItems,
        repository.allProducts
    ) { visits, items, products ->
        val totalVisits = visits.size
        val orderItems = items.filter { it.type == "ORDER" }
        val totalSalesRevenue = orderItems.sumOf { it.quantity * it.priceAtTime }
        val totalQtyOrdered = orderItems.sumOf { it.quantity }

        // Top selling products by Qty
        val topProducts = orderItems.groupBy { it.productName }
            .mapValues { entry -> entry.value.sumOf { it.quantity } }
            .toList()
            .sortedByDescending { it.second }
            .take(5)

        // Sales by product category
        val productCategoryMap = products.associate { it.name to it.category }
        val categorySales = orderItems.groupBy { item ->
            productCategoryMap[item.productName] ?: "Umum / Konten Lain"
        }.mapValues { entry ->
            entry.value.sumOf { it.quantity * it.priceAtTime }
        }

        DashboardState(
            totalVisits = totalVisits,
            totalSalesRevenue = totalSalesRevenue,
            totalQtyOrdered = totalQtyOrdered,
            topProducts = topProducts,
            categorySales = categorySales
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardState())

    init {
        viewModelScope.launch {
            // Seed the default products to make the selection list available immediately.
            repository.seedDefaultProductsIfEmpty()
        }
    }

    // Get specific visit details with its items
    fun getVisitDetails(visitId: Int): Flow<VisitDetailState?> {
        return repository.getItemsForVisit(visitId).map { items ->
            val visit = repository.getVisitById(visitId)
            if (visit != null) {
                VisitDetailState(visit, items)
            } else {
                null
            }
        }
    }

    // Perform database storage in 1 step: Client Visit details, Histories and Orders
    fun recordVisit(
        clientName: String,
        location: String,
        contact: String,
        histories: List<Pair<Product, Int>>,
        orders: List<Pair<Product, Int>>,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            // 1. Insert Visit Info
            val visit = Visit(
                clientName = clientName,
                location = location,
                contact = contact,
                timestamp = System.currentTimeMillis()
            )
            val visitId = repository.insertVisit(visit).toInt()

            // 2. Prepare items list
            val itemsToInsert = mutableListOf<VisitItem>()

            // Add purchase history items
            for ((product, qty) in histories) {
                if (qty > 0) {
                    itemsToInsert.add(
                        VisitItem(
                            visitId = visitId,
                            productId = product.id,
                            productName = product.name,
                            quantity = qty,
                            priceAtTime = product.price,
                            type = "HISTORY"
                        )
                    )
                }
            }

            // Add new order items
            for ((product, qty) in orders) {
                if (qty > 0) {
                    itemsToInsert.add(
                        VisitItem(
                            visitId = visitId,
                            productId = product.id,
                            productName = product.name,
                            quantity = qty,
                            priceAtTime = product.price,
                            type = "ORDER"
                        )
                    )
                }
            }

            // 3. Save all items
            if (itemsToInsert.isNotEmpty()) {
                repository.insertVisitItems(itemsToInsert)
            }

            onComplete()
        }
    }

    // Add new product item
    fun addNewProduct(name: String, category: String, price: Double, unit: String) {
        viewModelScope.launch {
            repository.insertProduct(
                Product(name = name, category = category, price = price, unit = unit)
            )
        }
    }

    // Delete visit and items
    fun deleteVisit(visitId: Int) {
        viewModelScope.launch {
            repository.deleteVisit(visitId)
        }
    }
}

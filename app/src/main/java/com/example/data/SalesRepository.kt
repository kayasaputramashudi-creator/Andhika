package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class SalesRepository(private val salesDao: SalesDao) {

    val allProducts: Flow<List<Product>> = salesDao.getAllProducts()
    val allVisits: Flow<List<Visit>> = salesDao.getAllVisits()
    val allVisitItems: Flow<List<VisitItem>> = salesDao.getAllVisitItems()

    fun getItemsForVisit(visitId: Int): Flow<List<VisitItem>> = salesDao.getItemsForVisit(visitId)

    suspend fun getVisitById(visitId: Int): Visit? = salesDao.getVisitById(visitId)

    suspend fun insertVisit(visit: Visit): Long {
        return salesDao.insertVisit(visit)
    }

    suspend fun insertVisitItems(items: List<VisitItem>) {
        salesDao.insertVisitItems(items)
    }

    suspend fun insertProduct(product: Product) {
        salesDao.insertProduct(product)
    }

    suspend fun deleteVisit(visitId: Int) {
        salesDao.deleteVisitWithItems(visitId)
    }

    suspend fun seedDefaultProductsIfEmpty() {
        val currentProducts = salesDao.getAllProducts().first()
        if (currentProducts.isEmpty()) {
            val defaultProducts = listOf(
                Product(name = "Kopi Kapal Api 165g", category = "Minuman / Kopi", price = 15500.0, unit = "Bks"),
                Product(name = "Minyak Goreng Bimoli 2L", category = "Sembako", price = 38500.0, unit = "Pcs"),
                Product(name = "Indomie Goreng (Dus)", category = "Sembako", price = 118000.0, unit = "Dus"),
                Product(name = "Teh Botol Sosro Karton", category = "Minuman", price = 74000.0, unit = "Karton"),
                Product(name = "Semen Tiga Roda 50kg", category = "Bahan Bangunan", price = 68000.0, unit = "Sack"),
                Product(name = "Besi Beton 8mm", category = "Bahan Bangunan", price = 49500.0, unit = "Btg"),
                Product(name = "Cat Avian Putih 1kg", category = "Bahan Bangunan", price = 55000.0, unit = "Klg"),
                Product(name = "Baja Ringan C75", category = "Bahan Bangunan", price = 73000.0, unit = "Btg"),
                Product(name = "Paku Kayu 5cm (Per Kg)", category = "Bahan Bangunan", price = 18500.0, unit = "Kg"),
                Product(name = "Susu Kaleng Cap Enak", category = "Sembako", price = 12500.0, unit = "Klg")
            )
            salesDao.insertProducts(defaultProducts)
        }
    }
}

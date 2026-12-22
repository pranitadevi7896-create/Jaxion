package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlin.math.roundToInt

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val brand: String,
    val category: String,
    val sku: String,
    val price: Double,
    val mrp: Double,
    val stock: Int,
    val rating: Float = 4.4f,
    val reviewCount: Int = 128,
    val description: String = "",
    val highlights: String = "",
    val imageResKey: String = "headphones",
    val customImageUri: String? = null,
    val replacementProductId: Long? = null,
    val autoSwitchReplacement: Boolean = false,
    val isFeatured: Boolean = false,
    val isFlashDeal: Boolean = false,
    val isActive: Boolean = true,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val discountPercent: Int
        get() = if (mrp > price && mrp > 0) {
            (((mrp - price) / mrp) * 100.0).roundToInt().coerceIn(1, 95)
        } else 0

    val isOutOfStock: Boolean get() = stock <= 0
    val isLowStock: Boolean get() = stock in 1..5

    val highlightList: List<String>
        get() = highlights.lines().map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val productId: Long,
    val quantity: Int = 1,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wishlist_items")
data class WishlistItemEntity(
    @PrimaryKey val productId: Long,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderNumber: String,
    val customerName: String,
    val deliveryAddress: String,
    val paymentMethod: String,
    val totalAmount: Double,
    val savingsAmount: Double,
    val itemCount: Int,
    val status: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "order_items")
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val productId: Long,
    val productName: String,
    val brand: String,
    val imageResKey: String,
    val customImageUri: String?,
    val unitPrice: Double,
    val quantity: Int,
    val replacedFromName: String? = null
)

data class ResolvedProduct(
    val original: ProductEntity,
    val effective: ProductEntity,
    val isSwitched: Boolean,
    val replacement: ProductEntity?
)

data class CartEntry(
    val cartItem: CartItemEntity,
    val product: ProductEntity,
    val replacement: ProductEntity?
)

enum class AdminStockFilter(val label: String) {
    ALL("All"),
    IN_STOCK("In Stock"),
    LOW_STOCK("Low Stock"),
    OUT_OF_STOCK("Out of Stock"),
    REPLACED("Has Replacement"),
    NEEDS_REPLACEMENT("Needs Swap")
}

enum class SortOption(val label: String) {
    POPULAR("Popular"),
    PRICE_LOW("Price: Low"),
    PRICE_HIGH("Price: High"),
    DISCOUNT("Top Discount"),
    RATING("Top Rated")
}

object JaxionCategories {
    const val ALL = "All"
    const val ELECTRONICS = "Electronics"
    const val MOBILES = "Mobiles"
    const val FASHION = "Fashion"
    const val WATCHES = "Watches"
    const val HOME = "Home"
    const val FITNESS = "Fitness"

    val list = listOf(ALL, ELECTRONICS, MOBILES, FASHION, WATCHES, HOME, FITNESS)
    val editableList = listOf(ELECTRONICS, MOBILES, FASHION, WATCHES, HOME, FITNESS)
}

object ProductImageKeys {
    val options = listOf(
        "headphones" to "Headphones",
        "smartphone" to "Smartphone",
        "sneakers" to "Sneakers",
        "hoodie" to "Hoodie",
        "smartwatch" to "Smartwatch",
        "lamp" to "Desk Lamp",
        "bottle" to "Flask Bottle",
        "electronics_combo" to "Tech Bundle",
        "fashion_combo" to "Style Bundle",
        "home_combo" to "Living Bundle"
    )
}

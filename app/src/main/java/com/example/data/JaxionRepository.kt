package com.example.data

import kotlinx.coroutines.flow.Flow

class JaxionRepository(private val dao: JaxionDao) {

    val products: Flow<List<ProductEntity>> = dao.observeAllProducts()
    val cartItems: Flow<List<CartItemEntity>> = dao.observeCartItems()
    val wishlistItems: Flow<List<WishlistItemEntity>> = dao.observeWishlistItems()
    val orders: Flow<List<OrderEntity>> = dao.observeOrders()
    val orderItems: Flow<List<OrderItemEntity>> = dao.observeAllOrderItems()

    suspend fun ensureSeeded() {
        if (dao.getProductCount() == 0) {
            dao.insertProducts(SeedCatalog.initialProducts())
        }
    }

    suspend fun saveProduct(product: ProductEntity): Long {
        val cleaned = product.copy(updatedAt = System.currentTimeMillis())
        return if (cleaned.id == 0L) {
            dao.insertProduct(cleaned)
        } else {
            dao.updateProduct(cleaned)
            cleaned.id
        }
    }

    suspend fun deleteProduct(product: ProductEntity) {
        dao.clearReplacementReferences(product.id)
        dao.removeCartItem(product.id)
        dao.removeWishlistItem(product.id)
        dao.deleteProduct(product)
    }

    suspend fun updateStock(productId: Long, newStock: Int) {
        dao.updateStock(productId, newStock.coerceAtLeast(0))
    }

    suspend fun setReplacement(
        productId: Long,
        replacementId: Long?,
        autoSwitch: Boolean
    ) {
        val safeReplacement = if (replacementId == productId) null else replacementId
        dao.setReplacement(productId, safeReplacement, if (safeReplacement == null) false else autoSwitch)
    }

    suspend fun toggleActive(productId: Long, active: Boolean) {
        dao.setActive(productId, active)
    }

    suspend fun addToCart(productId: Long, delta: Int = 1) {
        val product = dao.getProductById(productId) ?: return
        if (product.stock <= 0) return
        val existing = dao.getCartItem(productId)
        val newQty = ((existing?.quantity ?: 0) + delta).coerceAtMost(product.stock)
        if (newQty <= 0) {
            dao.removeCartItem(productId)
        } else {
            dao.upsertCartItem(CartItemEntity(productId = productId, quantity = newQty))
        }
    }

    suspend fun setCartQuantity(productId: Long, quantity: Int) {
        if (quantity <= 0) {
            dao.removeCartItem(productId)
            return
        }
        val product = dao.getProductById(productId) ?: return
        val safeQty = quantity.coerceAtMost(product.stock.coerceAtLeast(1))
        dao.upsertCartItem(CartItemEntity(productId = productId, quantity = safeQty))
    }

    suspend fun swapCartItem(oldProductId: Long, newProductId: Long, quantity: Int) {
        dao.removeCartItem(oldProductId)
        val newProd = dao.getProductById(newProductId) ?: return
        if (newProd.stock > 0) {
            dao.upsertCartItem(
                CartItemEntity(
                    productId = newProductId,
                    quantity = quantity.coerceIn(1, newProd.stock)
                )
            )
        }
    }

    suspend fun removeFromCart(productId: Long) {
        dao.removeCartItem(productId)
    }

    suspend fun toggleWishlist(productId: Long, currentlySaved: Boolean) {
        if (currentlySaved) {
            dao.removeWishlistItem(productId)
        } else {
            dao.insertWishlistItem(WishlistItemEntity(productId = productId))
        }
    }

    suspend fun placeOrder(
        customerName: String,
        deliveryAddress: String,
        paymentMethod: String,
        entries: List<CartEntry>
    ): OrderEntity? {
        val buyable = entries.filter { !it.product.isOutOfStock }
        if (buyable.isEmpty()) return null

        val total = buyable.sumOf { it.product.price * it.cartItem.quantity }
        val mrpTotal = buyable.sumOf { maxOf(it.product.mrp, it.product.price) * it.cartItem.quantity }
        val savings = (mrpTotal - total).coerceAtLeast(0.0)
        val count = buyable.sumOf { it.cartItem.quantity }
        val code = "JX${(100000..999999).random()}"

        val order = OrderEntity(
            orderNumber = code,
            customerName = customerName.ifBlank { "Jaxion Customer" },
            deliveryAddress = deliveryAddress.ifBlank { "24 MG Road, Connaught Place, New Delhi 110001" },
            paymentMethod = paymentMethod,
            totalAmount = total,
            savingsAmount = savings,
            itemCount = count,
            status = "Confirmed"
        )
        val orderId = dao.insertOrder(order)
        val items = buyable.map { entry ->
            OrderItemEntity(
                orderId = orderId,
                productId = entry.product.id,
                productName = entry.product.name,
                brand = entry.product.brand,
                imageResKey = entry.product.imageResKey,
                customImageUri = entry.product.customImageUri,
                unitPrice = entry.product.price,
                quantity = entry.cartItem.quantity
            )
        }
        dao.insertOrderItems(items)

        // Decrement stock automatically so admin immediately sees inventory update!
        buyable.forEach { entry ->
            val updatedStock = (entry.product.stock - entry.cartItem.quantity).coerceAtLeast(0)
            dao.updateStock(entry.product.id, updatedStock)
        }
        dao.clearCart()
        return order.copy(id = orderId)
    }

    suspend fun advanceOrderStatus(order: OrderEntity) {
        val next = when (order.status) {
            "Confirmed" -> "Shipped"
            "Shipped" -> "Out for Delivery"
            "Out for Delivery" -> "Delivered"
            else -> "Delivered"
        }
        dao.updateOrderStatus(order.id, next)
    }
}

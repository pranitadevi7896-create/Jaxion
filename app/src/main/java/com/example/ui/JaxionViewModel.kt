package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AdminStockFilter
import com.example.data.CartEntry
import com.example.data.JaxionCategories
import com.example.data.JaxionRepository
import com.example.data.OrderEntity
import com.example.data.OrderItemEntity
import com.example.data.OwnerAuthManager
import com.example.data.ProductEntity
import com.example.data.ResolvedProduct
import com.example.data.SortOption
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class JaxionTab(val label: String) {
    HOME("Home"),
    CATEGORIES("Categories"),
    CART("Cart"),
    ORDERS("Orders"),
    ADMIN("Admin")
}

data class AdminMetrics(
    val totalProducts: Int = 0,
    val activeProducts: Int = 0,
    val inStockCount: Int = 0,
    val lowStockCount: Int = 0,
    val outOfStockCount: Int = 0,
    val replacedOosCount: Int = 0,
    val needsReplacementCount: Int = 0,
    val totalInventoryValue: Double = 0.0
)

class JaxionViewModel(
    private val repository: JaxionRepository,
    private val ownerAuthManager: OwnerAuthManager
) : ViewModel() {

    private val _isOwnerMode = MutableStateFlow(false)
    val isOwnerMode: StateFlow<Boolean> = _isOwnerMode.asStateFlow()

    private val _isOwnerPinConfigured = MutableStateFlow(ownerAuthManager.isPinConfigured())
    val isOwnerPinConfigured: StateFlow<Boolean> = _isOwnerPinConfigured.asStateFlow()

    private val _ownerName = MutableStateFlow(ownerAuthManager.getOwnerName())
    val ownerName: StateFlow<String> = _ownerName.asStateFlow()

    private val _showOwnerAuthDialog = MutableStateFlow(false)
    val showOwnerAuthDialog: StateFlow<Boolean> = _showOwnerAuthDialog.asStateFlow()

    private val _showChangePinDialog = MutableStateFlow(false)
    val showChangePinDialog: StateFlow<Boolean> = _showChangePinDialog.asStateFlow()

    private val _ownerAuthError = MutableStateFlow<String?>(null)
    val ownerAuthError: StateFlow<String?> = _ownerAuthError.asStateFlow()

    private val _lockoutSeconds = MutableStateFlow(0)
    val lockoutSeconds: StateFlow<Int> = _lockoutSeconds.asStateFlow()

    private val _selectedTab = MutableStateFlow(JaxionTab.HOME)
    val selectedTab: StateFlow<JaxionTab> = _selectedTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow(JaxionCategories.ALL)
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.POPULAR)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    private val _adminSearch = MutableStateFlow("")
    val adminSearch: StateFlow<String> = _adminSearch.asStateFlow()

    private val _adminFilter = MutableStateFlow(AdminStockFilter.ALL)
    val adminFilter: StateFlow<AdminStockFilter> = _adminFilter.asStateFlow()

    private val _selectedProductId = MutableStateFlow<Long?>(null)
    val selectedProductId: StateFlow<Long?> = _selectedProductId.asStateFlow()

    private val _darkMode = MutableStateFlow(false)
    val darkMode: StateFlow<Boolean> = _darkMode.asStateFlow()

    private val _lastPlacedOrder = MutableStateFlow<OrderEntity?>(null)
    val lastPlacedOrder: StateFlow<OrderEntity?> = _lastPlacedOrder.asStateFlow()

    private val _snackbarMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessage: SharedFlow<String> = _snackbarMessage.asSharedFlow()

    val allProducts: StateFlow<List<ProductEntity>> = repository.products
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val productsById: StateFlow<Map<Long, ProductEntity>> = allProducts
        .map { list -> list.associateBy { it.id } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val resolvedStoreProducts: StateFlow<List<ResolvedProduct>> = allProducts
        .map { list ->
            val byId = list.associateBy { it.id }
            list.filter { it.isActive }.map { original ->
                val replacement = original.replacementProductId
                    ?.let { byId[it] }
                    ?.takeIf { it.isActive && it.id != original.id }
                val shouldSwitch = original.isOutOfStock &&
                    original.autoSwitchReplacement &&
                    replacement != null &&
                    !replacement.isOutOfStock
                ResolvedProduct(
                    original = original,
                    effective = if (shouldSwitch) replacement else original,
                    isSwitched = shouldSwitch,
                    replacement = replacement
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val filteredStoreProducts: StateFlow<List<ResolvedProduct>> = combine(
        resolvedStoreProducts,
        _selectedCategory,
        _searchQuery,
        _sortOption
    ) { items, category, query, sort ->
        val q = query.trim().lowercase()
        val filtered = items.filter { resolved ->
            val p = resolved.effective
            val o = resolved.original
            val catOk = category == JaxionCategories.ALL || p.category == category || o.category == category
            val queryOk = q.isEmpty() ||
                p.name.lowercase().contains(q) ||
                p.brand.lowercase().contains(q) ||
                p.category.lowercase().contains(q) ||
                o.name.lowercase().contains(q) ||
                o.brand.lowercase().contains(q)
            catOk && queryOk
        }
        when (sort) {
            SortOption.POPULAR -> filtered.sortedWith(
                compareByDescending<ResolvedProduct> { !it.effective.isOutOfStock }
                    .thenByDescending { it.effective.isFeatured }
                    .thenByDescending { it.effective.reviewCount }
            )
            SortOption.PRICE_LOW -> filtered.sortedBy { it.effective.price }
            SortOption.PRICE_HIGH -> filtered.sortedByDescending { it.effective.price }
            SortOption.DISCOUNT -> filtered.sortedByDescending { it.effective.discountPercent }
            SortOption.RATING -> filtered.sortedByDescending { it.effective.rating }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminFilteredProducts: StateFlow<List<ProductEntity>> = combine(
        allProducts,
        _adminSearch,
        _adminFilter
    ) { list, query, filter ->
        val q = query.trim().lowercase()
        list.filter { p ->
            val matchQuery = q.isEmpty() ||
                p.name.lowercase().contains(q) ||
                p.brand.lowercase().contains(q) ||
                p.sku.lowercase().contains(q) ||
                p.category.lowercase().contains(q)
            val matchFilter = when (filter) {
                AdminStockFilter.ALL -> true
                AdminStockFilter.IN_STOCK -> p.stock > 5
                AdminStockFilter.LOW_STOCK -> p.isLowStock
                AdminStockFilter.OUT_OF_STOCK -> p.isOutOfStock
                AdminStockFilter.REPLACED -> p.replacementProductId != null
                AdminStockFilter.NEEDS_REPLACEMENT -> p.isOutOfStock && p.replacementProductId == null
            }
            matchQuery && matchFilter
        }.sortedWith(
            compareByDescending<ProductEntity> { it.isOutOfStock && it.replacementProductId == null }
                .thenByDescending { it.isOutOfStock }
                .thenByDescending { it.updatedAt }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminMetrics: StateFlow<AdminMetrics> = allProducts
        .map { list ->
            AdminMetrics(
                totalProducts = list.size,
                activeProducts = list.count { it.isActive },
                inStockCount = list.count { it.stock > 5 },
                lowStockCount = list.count { it.isLowStock },
                outOfStockCount = list.count { it.isOutOfStock },
                replacedOosCount = list.count { it.isOutOfStock && it.replacementProductId != null },
                needsReplacementCount = list.count { it.isOutOfStock && it.replacementProductId == null },
                totalInventoryValue = list.sumOf { it.price * it.stock.coerceAtLeast(0) }
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AdminMetrics())

    val cartEntries: StateFlow<List<CartEntry>> = combine(
        repository.cartItems,
        productsById
    ) { cartItems, byId ->
        cartItems.mapNotNull { item ->
            val product = byId[item.productId] ?: return@mapNotNull null
            val replacement = product.replacementProductId
                ?.let { byId[it] }
                ?.takeIf { !it.isOutOfStock && it.isActive && it.id != product.id }
            CartEntry(cartItem = item, product = product, replacement = replacement)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val cartBadgeCount: StateFlow<Int> = cartEntries
        .map { list -> list.sumOf { it.cartItem.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val wishlistIds: StateFlow<Set<Long>> = repository.wishlistItems
        .map { items -> items.map { it.productId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val orders: StateFlow<List<OrderEntity>> = repository.orders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val orderItemsByOrder: StateFlow<Map<Long, List<OrderItemEntity>>> = repository.orderItems
        .map { items -> items.groupBy { it.orderId } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: JaxionTab) {
        if (tab == JaxionTab.ADMIN && !_isOwnerMode.value) {
            openOwnerAuth()
            return
        }
        _selectedTab.value = tab
    }

    fun openOwnerAuth() {
        _ownerAuthError.value = null
        _isOwnerPinConfigured.value = ownerAuthManager.isPinConfigured()
        _lockoutSeconds.value = ownerAuthManager.getLockoutRemainingSeconds()
        _showOwnerAuthDialog.value = true
    }

    fun dismissOwnerAuth() {
        _showOwnerAuthDialog.value = false
        _ownerAuthError.value = null
    }

    fun setupOwnerPin(name: String, pin: String, confirmPin: String) {
        when {
            pin.length !in 4..6 -> _ownerAuthError.value = "PIN must be 4 to 6 digits."
            pin != confirmPin -> _ownerAuthError.value = "PINs do not match."
            else -> {
                ownerAuthManager.setupOwner(name, pin)
                _isOwnerPinConfigured.value = true
                _ownerName.value = ownerAuthManager.getOwnerName()
                _isOwnerMode.value = true
                _showOwnerAuthDialog.value = false
                _ownerAuthError.value = null
                _selectedTab.value = JaxionTab.ADMIN
                emitToast("Owner Mode unlocked for ${_ownerName.value}")
            }
        }
    }

    fun unlockOwner(pin: String) {
        when (val result = ownerAuthManager.verifyPin(pin)) {
            is OwnerAuthManager.VerifyResult.Success -> {
                _isOwnerMode.value = true
                _ownerName.value = ownerAuthManager.getOwnerName()
                _showOwnerAuthDialog.value = false
                _ownerAuthError.value = null
                _lockoutSeconds.value = 0
                _selectedTab.value = JaxionTab.ADMIN
                emitToast("Welcome back, ${_ownerName.value}")
            }
            is OwnerAuthManager.VerifyResult.Invalid -> {
                _ownerAuthError.value = "Incorrect PIN. ${result.remainingAttempts} attempt(s) left."
            }
            is OwnerAuthManager.VerifyResult.LockedOut -> {
                _ownerAuthError.value = null
                _lockoutSeconds.value = result.secondsRemaining
            }
        }
    }

    fun openChangePinDialog() {
        if (!requireOwnerAccess()) return
        _ownerAuthError.value = null
        _showChangePinDialog.value = true
    }

    fun dismissChangePinDialog() {
        _showChangePinDialog.value = false
        _ownerAuthError.value = null
    }

    fun changeOwnerPin(currentPin: String, newPin: String, confirmPin: String) {
        if (!requireOwnerAccess()) return
        when {
            newPin.length !in 4..6 -> _ownerAuthError.value = "New PIN must be 4 to 6 digits."
            newPin != confirmPin -> _ownerAuthError.value = "New PINs do not match."
            else -> {
                when (val result = ownerAuthManager.changePin(currentPin, newPin)) {
                    is OwnerAuthManager.VerifyResult.Success -> {
                        _showChangePinDialog.value = false
                        _ownerAuthError.value = null
                        emitToast("Owner PIN updated")
                    }
                    is OwnerAuthManager.VerifyResult.Invalid -> {
                        _ownerAuthError.value = "Current PIN is incorrect (${result.remainingAttempts} left)."
                    }
                    is OwnerAuthManager.VerifyResult.LockedOut -> {
                        _ownerAuthError.value = "Too many attempts. Locked for ${result.secondsRemaining}s."
                    }
                }
            }
        }
    }

    fun lockOwnerMode() {
        _isOwnerMode.value = false
        _showChangePinDialog.value = false
        if (_selectedTab.value == JaxionTab.ADMIN) {
            _selectedTab.value = JaxionTab.HOME
        }
        emitToast("Owner Mode locked — showing customer view")
    }

    private fun requireOwnerAccess(): Boolean {
        if (!_isOwnerMode.value) {
            emitToast("Owner verification required")
            openOwnerAuth()
            return false
        }
        return true
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSortOption(option: SortOption) {
        _sortOption.value = option
    }

    fun setAdminSearch(query: String) {
        _adminSearch.value = query
    }

    fun setAdminFilter(filter: AdminStockFilter) {
        _adminFilter.value = filter
    }

    fun openProduct(productId: Long) {
        _selectedProductId.value = productId
    }

    fun closeProductDetail() {
        _selectedProductId.value = null
    }

    fun toggleDarkMode() {
        _darkMode.value = !_darkMode.value
    }

    fun dismissOrderConfirmation() {
        _lastPlacedOrder.value = null
    }

    fun addToCart(productId: Long, showFeedback: Boolean = true) {
        viewModelScope.launch {
            val product = productsById.value[productId] ?: return@launch
            if (product.isOutOfStock) {
                emitToast("${product.name} is out of stock")
                return@launch
            }
            repository.addToCart(productId, 1)
            if (showFeedback) {
                emitToast("Added ${product.name} to cart")
            }
        }
    }

    fun buyNow(productId: Long) {
        viewModelScope.launch {
            val product = productsById.value[productId] ?: return@launch
            if (product.isOutOfStock) {
                emitToast("Product is out of stock")
                return@launch
            }
            repository.addToCart(productId, 1)
            _selectedProductId.value = null
            _selectedTab.value = JaxionTab.CART
        }
    }

    fun updateCartQuantity(productId: Long, quantity: Int) {
        viewModelScope.launch {
            repository.setCartQuantity(productId, quantity)
        }
    }

    fun swapCartItem(oldProductId: Long, newProductId: Long, quantity: Int) {
        viewModelScope.launch {
            val newProduct = productsById.value[newProductId] ?: return@launch
            repository.swapCartItem(oldProductId, newProductId, quantity)
            emitToast("Swapped to ${newProduct.name}")
        }
    }

    fun removeFromCart(productId: Long) {
        viewModelScope.launch {
            repository.removeFromCart(productId)
            emitToast("Removed from cart")
        }
    }

    fun toggleWishlist(productId: Long) {
        viewModelScope.launch {
            val saved = wishlistIds.value.contains(productId)
            repository.toggleWishlist(productId, saved)
            emitToast(if (saved) "Removed from saved" else "Saved to wishlist")
        }
    }

    fun placeOrder(
        customerName: String,
        deliveryAddress: String,
        paymentMethod: String
    ) {
        viewModelScope.launch {
            val order = repository.placeOrder(
                customerName = customerName,
                deliveryAddress = deliveryAddress,
                paymentMethod = paymentMethod,
                entries = cartEntries.value
            )
            if (order != null) {
                _lastPlacedOrder.value = order
            } else {
                emitToast("No in-stock items in cart")
            }
        }
    }

    fun advanceOrderStatus(order: OrderEntity) {
        if (!requireOwnerAccess()) return
        viewModelScope.launch {
            repository.advanceOrderStatus(order)
            emitToast("Order ${order.orderNumber} status updated")
        }
    }

    // Admin actions (strictly owner-gated)
    fun saveProduct(product: ProductEntity) {
        if (!requireOwnerAccess()) return
        viewModelScope.launch {
            repository.saveProduct(product)
            emitToast(if (product.id == 0L) "Added ${product.name}" else "Updated ${product.name}")
        }
    }

    fun deleteProduct(product: ProductEntity) {
        if (!requireOwnerAccess()) return
        viewModelScope.launch {
            repository.deleteProduct(product)
            if (_selectedProductId.value == product.id) {
                _selectedProductId.value = null
            }
            emitToast("Deleted ${product.name}")
        }
    }

    fun updateStock(productId: Long, newStock: Int) {
        if (!requireOwnerAccess()) return
        viewModelScope.launch {
            val product = productsById.value[productId]
            repository.updateStock(productId, newStock)
            if (newStock <= 0 && product != null) {
                if (product.replacementProductId != null) {
                    val mode = if (product.autoSwitchReplacement) "auto-switched" else "alternative active"
                    emitToast("${product.name} marked Out of Stock ($mode)")
                } else {
                    emitToast("${product.name} Out of Stock — assign a replacement!")
                }
            }
        }
    }

    fun setReplacement(productId: Long, replacementId: Long?, autoSwitch: Boolean) {
        if (!requireOwnerAccess()) return
        viewModelScope.launch {
            repository.setReplacement(productId, replacementId, autoSwitch)
            if (replacementId == null) {
                emitToast("Replacement removed")
            } else {
                val repName = productsById.value[replacementId]?.name ?: "product"
                val suffix = if (autoSwitch) " (Auto-Switch ON)" else ""
                emitToast("Replacement set to $repName$suffix")
            }
        }
    }

    fun toggleProductActive(productId: Long, active: Boolean) {
        if (!requireOwnerAccess()) return
        viewModelScope.launch {
            repository.toggleActive(productId, active)
            emitToast(if (active) "Product published to store" else "Product hidden from store")
        }
    }

    private fun emitToast(msg: String) {
        _snackbarMessage.tryEmit(msg)
    }

    companion object {
        fun factory(
            repository: JaxionRepository,
            ownerAuthManager: OwnerAuthManager
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return JaxionViewModel(repository, ownerAuthManager) as T
                }
            }
    }
}

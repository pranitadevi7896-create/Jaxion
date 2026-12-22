package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ProductEntity
import com.example.ui.components.ChangeOwnerPinDialog
import com.example.ui.components.JaxionWordmark
import com.example.ui.components.OwnerAuthDialog
import com.example.ui.screens.AddEditProductSheet
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrdersAndWishlistScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.SetReplacementSheet

@Composable
fun JaxionApp(viewModel: JaxionViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()
    val allProducts by viewModel.allProducts.collectAsStateWithLifecycle()
    val productsById by viewModel.productsById.collectAsStateWithLifecycle()
    val resolvedStoreProducts by viewModel.resolvedStoreProducts.collectAsStateWithLifecycle()
    val filteredStoreProducts by viewModel.filteredStoreProducts.collectAsStateWithLifecycle()
    val adminSearch by viewModel.adminSearch.collectAsStateWithLifecycle()
    val adminFilter by viewModel.adminFilter.collectAsStateWithLifecycle()
    val adminFilteredProducts by viewModel.adminFilteredProducts.collectAsStateWithLifecycle()
    val adminMetrics by viewModel.adminMetrics.collectAsStateWithLifecycle()
    val cartEntries by viewModel.cartEntries.collectAsStateWithLifecycle()
    val cartBadgeCount by viewModel.cartBadgeCount.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistIds.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()
    val orderItemsByOrder by viewModel.orderItemsByOrder.collectAsStateWithLifecycle()
    val selectedProductId by viewModel.selectedProductId.collectAsStateWithLifecycle()
    val darkMode by viewModel.darkMode.collectAsStateWithLifecycle()
    val lastPlacedOrder by viewModel.lastPlacedOrder.collectAsStateWithLifecycle()
    val isOwnerMode by viewModel.isOwnerMode.collectAsStateWithLifecycle()
    val isOwnerPinConfigured by viewModel.isOwnerPinConfigured.collectAsStateWithLifecycle()
    val ownerName by viewModel.ownerName.collectAsStateWithLifecycle()
    val showOwnerAuthDialog by viewModel.showOwnerAuthDialog.collectAsStateWithLifecycle()
    val showChangePinDialog by viewModel.showChangePinDialog.collectAsStateWithLifecycle()
    val ownerAuthError by viewModel.ownerAuthError.collectAsStateWithLifecycle()
    val lockoutSeconds by viewModel.lockoutSeconds.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    val visibleTabs = remember(isOwnerMode) {
        if (isOwnerMode) JaxionTab.entries else JaxionTab.entries.filter { it != JaxionTab.ADMIN }
    }

    // Admin sheets (accessible from Admin tab OR directly from Product Detail!)
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var showAddProductSheet by remember { mutableStateOf(false) }
    var replacementTargetProduct by remember { mutableStateOf<ProductEntity?>(null) }

    LaunchedEffect(Unit) {
        viewModel.snackbarMessage.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val selectedProduct = selectedProductId?.let { productsById[it] }
    val wishlistProducts = remember(allProducts, wishlistIds) {
        allProducts.filter { wishlistIds.contains(it.id) }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        if (selectedProduct != null) {
            val replacement = selectedProduct.replacementProductId
                ?.let { productsById[it] }
                ?.takeIf { it.id != selectedProduct.id }

            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) }
            ) { _ ->
                ProductDetailScreen(
                    product = selectedProduct,
                    replacement = replacement,
                    isWishlisted = wishlistIds.contains(selectedProduct.id),
                    isOwnerMode = isOwnerMode,
                    onBack = { viewModel.closeProductDetail() },
                    onWishlistToggle = { viewModel.toggleWishlist(it) },
                    onAddToCart = { viewModel.addToCart(it) },
                    onBuyNow = { viewModel.buyNow(it) },
                    onSwitchToProduct = { viewModel.openProduct(it) },
                    onAdminEdit = { product ->
                        if (isOwnerMode) {
                            editingProduct = product
                            showAddProductSheet = true
                        }
                    },
                    onAdminSetReplacement = { product ->
                        if (isOwnerMode) {
                            replacementTargetProduct = product
                        }
                    }
                )
            }
        } else {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp
                        ) {
                            visibleTabs.forEach { tab ->
                                val selected = tab == selectedTab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                                    icon = {
                                        TabIconWithBadge(
                                            tab = tab,
                                            selected = selected,
                                            cartCount = cartBadgeCount,
                                            adminAlertCount = if (isOwnerMode) adminMetrics.needsReplacementCount else 0
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) }
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                ) {
                    if (useRail) {
                        NavigationRail(
                            modifier = Modifier.fillMaxHeight(),
                            containerColor = MaterialTheme.colorScheme.surface,
                            header = {
                                JaxionWordmark(
                                    onDark = false,
                                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp)
                                )
                            }
                        ) {
                            visibleTabs.forEach { tab ->
                                val selected = tab == selectedTab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    icon = {
                                        TabIconWithBadge(
                                            tab = tab,
                                            selected = selected,
                                            cartCount = cartBadgeCount,
                                            adminAlertCount = if (isOwnerMode) adminMetrics.needsReplacementCount else 0
                                        )
                                    },
                                    label = { Text(tab.label) }
                                )
                            }
                            Spacer(Modifier.weight(1f))
                        }
                    }

                    Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        when (selectedTab) {
                            JaxionTab.HOME -> HomeScreen(
                                allResolved = resolvedStoreProducts,
                                filteredProducts = filteredStoreProducts,
                                searchQuery = searchQuery,
                                selectedCategory = selectedCategory,
                                sortOption = sortOption,
                                wishlistIds = wishlistIds,
                                isOwnerMode = isOwnerMode,
                                needsReplacementCount = adminMetrics.needsReplacementCount,
                                darkMode = darkMode,
                                onSearchChange = viewModel::setSearchQuery,
                                onCategorySelect = viewModel::selectCategory,
                                onSortChange = viewModel::setSortOption,
                                onProductClick = viewModel::openProduct,
                                onWishlistToggle = viewModel::toggleWishlist,
                                onAddToCart = { viewModel.addToCart(it) },
                                onOpenAdmin = { viewModel.selectTab(JaxionTab.ADMIN) },
                                onOwnerTrigger = { viewModel.openOwnerAuth() },
                                onToggleDarkMode = viewModel::toggleDarkMode
                            )

                            JaxionTab.CATEGORIES -> CategoriesScreen(
                                allResolved = resolvedStoreProducts,
                                selectedCategory = selectedCategory,
                                wishlistIds = wishlistIds,
                                onCategorySelect = viewModel::selectCategory,
                                onProductClick = viewModel::openProduct,
                                onWishlistToggle = viewModel::toggleWishlist,
                                onAddToCart = { viewModel.addToCart(it) }
                            )

                            JaxionTab.CART -> CartScreen(
                                entries = cartEntries,
                                lastPlacedOrder = lastPlacedOrder,
                                onQuantityChange = viewModel::updateCartQuantity,
                                onRemove = viewModel::removeFromCart,
                                onSwapItem = viewModel::swapCartItem,
                                onProductClick = viewModel::openProduct,
                                onContinueShopping = { viewModel.selectTab(JaxionTab.HOME) },
                                onPlaceOrder = viewModel::placeOrder,
                                onDismissOrderConfirmation = viewModel::dismissOrderConfirmation,
                                onGoToOrders = { viewModel.selectTab(JaxionTab.ORDERS) }
                            )

                            JaxionTab.ORDERS -> OrdersAndWishlistScreen(
                                orders = orders,
                                orderItemsByOrder = orderItemsByOrder,
                                wishlistProducts = wishlistProducts,
                                isOwnerMode = isOwnerMode,
                                ownerName = ownerName,
                                onAdvanceOrderStatus = viewModel::advanceOrderStatus,
                                onProductClick = viewModel::openProduct,
                                onAddToCart = { viewModel.addToCart(it) },
                                onRemoveWishlist = viewModel::toggleWishlist,
                                onOpenAdmin = { viewModel.selectTab(JaxionTab.ADMIN) },
                                onOwnerUnlockClick = { viewModel.openOwnerAuth() },
                                onLockOwnerClick = { viewModel.lockOwnerMode() },
                                onStartShopping = { viewModel.selectTab(JaxionTab.HOME) }
                            )

                            JaxionTab.ADMIN -> if (isOwnerMode) {
                                AdminPanelScreen(
                                    ownerName = ownerName,
                                    allProducts = allProducts,
                                    filteredProducts = adminFilteredProducts,
                                    productsById = productsById,
                                    metrics = adminMetrics,
                                    searchQuery = adminSearch,
                                    activeFilter = adminFilter,
                                    onSearchChange = viewModel::setAdminSearch,
                                    onFilterChange = viewModel::setAdminFilter,
                                    onAddProductClick = {
                                        editingProduct = null
                                        showAddProductSheet = true
                                    },
                                    onEditProductClick = { product ->
                                        editingProduct = product
                                        showAddProductSheet = true
                                    },
                                    onSetReplacementClick = { product ->
                                        replacementTargetProduct = product
                                    },
                                    onDeleteProduct = viewModel::deleteProduct,
                                    onUpdateStock = viewModel::updateStock,
                                    onToggleActive = viewModel::toggleProductActive,
                                    onViewInStore = viewModel::openProduct,
                                    onChangePinClick = viewModel::openChangePinDialog,
                                    onLockOwnerClick = viewModel::lockOwnerMode
                                )
                            } else {
                                HomeScreen(
                                    allResolved = resolvedStoreProducts,
                                    filteredProducts = filteredStoreProducts,
                                    searchQuery = searchQuery,
                                    selectedCategory = selectedCategory,
                                    sortOption = sortOption,
                                    wishlistIds = wishlistIds,
                                    isOwnerMode = false,
                                    needsReplacementCount = 0,
                                    darkMode = darkMode,
                                    onSearchChange = viewModel::setSearchQuery,
                                    onCategorySelect = viewModel::selectCategory,
                                    onSortChange = viewModel::setSortOption,
                                    onProductClick = viewModel::openProduct,
                                    onWishlistToggle = viewModel::toggleWishlist,
                                    onAddToCart = { viewModel.addToCart(it) },
                                    onOpenAdmin = { viewModel.openOwnerAuth() },
                                    onOwnerTrigger = { viewModel.openOwnerAuth() },
                                    onToggleDarkMode = viewModel::toggleDarkMode
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (isOwnerMode && showAddProductSheet) {
        AddEditProductSheet(
            existing = editingProduct,
            allProducts = allProducts,
            onDismiss = {
                showAddProductSheet = false
                editingProduct = null
            },
            onSave = { product ->
                viewModel.saveProduct(product)
                showAddProductSheet = false
                editingProduct = null
            }
        )
    }

    if (isOwnerMode) {
        replacementTargetProduct?.let { target ->
            SetReplacementSheet(
                targetProduct = target,
                allProducts = allProducts,
                onDismiss = { replacementTargetProduct = null },
                onConfirm = { replacementId, autoSwitch ->
                    viewModel.setReplacement(target.id, replacementId, autoSwitch)
                    replacementTargetProduct = null
                }
            )
        }
    }

    if (showOwnerAuthDialog) {
        OwnerAuthDialog(
            isPinConfigured = isOwnerPinConfigured,
            errorMessage = ownerAuthError,
            lockoutSeconds = lockoutSeconds,
            onDismiss = viewModel::dismissOwnerAuth,
            onSetupPin = viewModel::setupOwnerPin,
            onUnlock = viewModel::unlockOwner
        )
    }

    if (isOwnerMode && showChangePinDialog) {
        ChangeOwnerPinDialog(
            errorMessage = ownerAuthError,
            onDismiss = viewModel::dismissChangePinDialog,
            onChangePin = viewModel::changeOwnerPin
        )
    }
}

@Composable
private fun TabIconWithBadge(
    tab: JaxionTab,
    selected: Boolean,
    cartCount: Int,
    adminAlertCount: Int
) {
    val icon: ImageVector = when (tab) {
        JaxionTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
        JaxionTab.CATEGORIES -> if (selected) Icons.Rounded.GridView else Icons.Outlined.GridView
        JaxionTab.CART -> if (selected) Icons.Rounded.ShoppingCart else Icons.Outlined.ShoppingCart
        JaxionTab.ORDERS -> if (selected) Icons.Rounded.ReceiptLong else Icons.Outlined.ReceiptLong
        JaxionTab.ADMIN -> if (selected) Icons.Rounded.AdminPanelSettings else Icons.Outlined.AdminPanelSettings
    }

    val badgeValue = when (tab) {
        JaxionTab.CART -> cartCount
        JaxionTab.ADMIN -> adminAlertCount
        else -> 0
    }

    if (badgeValue > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = if (tab == JaxionTab.ADMIN) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary
                ) {
                    Text(if (badgeValue > 99) "99+" else badgeValue.toString())
                }
            }
        ) {
            Icon(imageVector = icon, contentDescription = tab.label)
        }
    } else {
        Icon(imageVector = icon, contentDescription = tab.label)
    }
}

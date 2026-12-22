package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AdminStockFilter
import com.example.data.ProductEntity
import com.example.ui.AdminMetrics
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PriceRow
import com.example.ui.components.ProductImage
import com.example.ui.components.StockStatusChip
import com.example.ui.components.formatInr
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.JaxionTheme

@Composable
fun AdminPanelScreen(
    ownerName: String,
    allProducts: List<ProductEntity>,
    filteredProducts: List<ProductEntity>,
    productsById: Map<Long, ProductEntity>,
    metrics: AdminMetrics,
    searchQuery: String,
    activeFilter: AdminStockFilter,
    onSearchChange: (String) -> Unit,
    onFilterChange: (AdminStockFilter) -> Unit,
    onAddProductClick: () -> Unit,
    onEditProductClick: (ProductEntity) -> Unit,
    onSetReplacementClick: (ProductEntity) -> Unit,
    onDeleteProduct: (ProductEntity) -> Unit,
    onUpdateStock: (Long, Int) -> Unit,
    onToggleActive: (Long, Boolean) -> Unit,
    onViewInStore: (Long) -> Unit,
    onChangePinClick: () -> Unit,
    onLockOwnerClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = JaxionTheme.extended
    var stockDialogProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var deleteConfirmProduct by remember { mutableStateOf<ProductEntity?>(null) }

    val urgentOosItem = remember(allProducts) {
        allProducts.firstOrNull { it.isOutOfStock && it.replacementProductId == null }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddProductClick,
                icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                text = { Text("Add Product", style = MaterialTheme.typography.labelLarge) },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White,
                modifier = Modifier.testTag("admin_add_product_fab")
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding()),
            contentPadding = PaddingValues(bottom = 88.dp)
        ) {
            // Executive Cobalt Header
            item(key = "admin_header") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(ext.headerStart, ext.headerEnd)))
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AmberAccent),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AdminPanelSettings,
                                    contentDescription = null,
                                    tint = Color(0xFF0F172A),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Jaxion Admin",
                                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = Color.White
                                )
                                Text(
                                    text = "$ownerName • Stock: ${formatInr(metrics.totalInventoryValue)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onChangePinClick,
                                modifier = Modifier.testTag("admin_change_pin_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Key,
                                    contentDescription = "Change Owner PIN",
                                    tint = Color.White
                                )
                            }
                            Surface(
                                onClick = onLockOwnerClick,
                                color = Color.White.copy(alpha = 0.18f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                                modifier = Modifier.testTag("admin_lock_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Lock Owner Mode",
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Lock",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }

                    // 4 Interactive KPI Cards
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        AdminKpiCard(
                            label = "Total",
                            value = metrics.totalProducts.toString(),
                            accent = Color.White,
                            selected = activeFilter == AdminStockFilter.ALL,
                            onClick = { onFilterChange(AdminStockFilter.ALL) },
                            modifier = Modifier.weight(1f)
                        )
                        AdminKpiCard(
                            label = "In Stock",
                            value = metrics.inStockCount.toString(),
                            accent = Color(0xFF86EFAC),
                            selected = activeFilter == AdminStockFilter.IN_STOCK,
                            onClick = { onFilterChange(AdminStockFilter.IN_STOCK) },
                            modifier = Modifier.weight(1f)
                        )
                        AdminKpiCard(
                            label = "Low",
                            value = metrics.lowStockCount.toString(),
                            accent = Color(0xFFFDE68A),
                            selected = activeFilter == AdminStockFilter.LOW_STOCK,
                            onClick = { onFilterChange(AdminStockFilter.LOW_STOCK) },
                            modifier = Modifier.weight(1f)
                        )
                        AdminKpiCard(
                            label = "Out",
                            value = metrics.outOfStockCount.toString(),
                            accent = Color(0xFFFCA5A5),
                            selected = activeFilter == AdminStockFilter.OUT_OF_STOCK,
                            onClick = { onFilterChange(AdminStockFilter.OUT_OF_STOCK) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Urgent Banner when OOS product has no replacement assigned
            if (urgentOosItem != null) {
                item(key = "urgent_swap_banner") {
                    Surface(
                        color = ext.warningContainer,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, ext.warning.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = ext.onWarningContainer,
                                modifier = Modifier.size(24.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${metrics.needsReplacementCount} out-of-stock item needs a swap",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = ext.onWarningContainer
                                )
                                Text(
                                    text = "${urgentOosItem.name} has no replacement set yet.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ext.onWarningContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Button(
                                onClick = { onSetReplacementClick(urgentOosItem) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ext.warning,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .height(36.dp)
                                    .testTag("admin_urgent_assign_btn")
                            ) {
                                Text("Assign", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            // Search + Filter Chips
            item(key = "search_filters") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = if (urgentOosItem == null) 12.dp else 2.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = onSearchChange,
                        placeholder = { Text("Search name, brand, or SKU…") },
                        leadingIcon = { Icon(Icons.Rounded.Search, null) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchChange("") }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                            focusedContainerColor = MaterialTheme.colorScheme.surface
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_search_input")
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AdminStockFilter.entries) { filter ->
                            val selected = activeFilter == filter
                            FilterChip(
                                selected = selected,
                                onClick = { onFilterChange(filter) },
                                label = { Text(filter.label, style = MaterialTheme.typography.labelMedium) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            )
                        }
                    }
                }
            }

            if (filteredProducts.isEmpty()) {
                item(key = "empty") {
                    EmptyStateView(
                        icon = Icons.Rounded.Inventory2,
                        title = "No products in this filter",
                        subtitle = "Adjust the filter chip or tap Add Product to expand your Jaxion catalog.",
                        actionLabel = "Show All",
                        onAction = {
                            onSearchChange("")
                            onFilterChange(AdminStockFilter.ALL)
                        },
                        modifier = Modifier.height(280.dp)
                    )
                }
            } else {
                items(filteredProducts, key = { it.id }) { product ->
                    val replacement = product.replacementProductId?.let { productsById[it] }
                    AdminProductCard(
                        product = product,
                        replacement = replacement,
                        onOpenInStore = { onViewInStore(product.id) },
                        onDecrementStock = { onUpdateStock(product.id, (product.stock - 1).coerceAtLeast(0)) },
                        onIncrementStock = { onUpdateStock(product.id, product.stock + 1) },
                        onMarkOos = { onUpdateStock(product.id, 0) },
                        onCustomStock = { stockDialogProduct = product },
                        onSetReplacement = { onSetReplacementClick(product) },
                        onEdit = { onEditProductClick(product) },
                        onDelete = { deleteConfirmProduct = product },
                        onToggleActive = { active -> onToggleActive(product.id, active) },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }

    stockDialogProduct?.let { product ->
        QuickStockDialog(
            product = product,
            onDismiss = { stockDialogProduct = null },
            onConfirm = { newStock ->
                onUpdateStock(product.id, newStock)
                stockDialogProduct = null
            }
        )
    }

    deleteConfirmProduct?.let { product ->
        AlertDialog(
            onDismissRequest = { deleteConfirmProduct = null },
            title = { Text("Delete product?") },
            text = { Text("Remove \"${product.name}\" from Jaxion catalog? Any linked replacements will also be cleared.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProduct(product)
                        deleteConfirmProduct = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmProduct = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun AdminKpiCard(
    label: String,
    value: String,
    accent: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        color = if (selected) Color.White.copy(alpha = 0.24f) else Color.White.copy(alpha = 0.12f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) AmberAccent else Color.White.copy(alpha = 0.2f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.9f),
                maxLines = 1
            )
        }
    }
}

@Composable
private fun AdminProductCard(
    product: ProductEntity,
    replacement: ProductEntity?,
    onOpenInStore: () -> Unit,
    onDecrementStock: () -> Unit,
    onIncrementStock: () -> Unit,
    onMarkOos: () -> Unit,
    onCustomStock: () -> Unit,
    onSetReplacement: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onToggleActive: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = JaxionTheme.extended
    val needsSwap = product.isOutOfStock && replacement == null

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("admin_product_card_${product.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (needsSwap) 1.5.dp else 1.dp,
            color = when {
                needsSwap -> ext.alert
                product.isOutOfStock -> ext.warning
                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top Info Row
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
                modifier = Modifier.clickable(onClick = onOpenInStore)
            ) {
                ProductImage(
                    imageResKey = product.imageResKey,
                    customImageUri = product.customImageUri,
                    contentDescription = product.name,
                    modifier = Modifier
                        .size(66.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${product.sku} • ${product.category}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        StockStatusChip(product = product)
                    }
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    PriceRow(
                        price = product.price,
                        mrp = product.mrp,
                        discountPercent = product.discountPercent,
                        compact = true
                    )
                }
            }

            // Quick Stock Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Stepper - / qty / +
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(34.dp)
                            .clickable(enabled = product.stock > 0, onClick = onDecrementStock)
                            .testTag("admin_stock_minus_${product.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Remove,
                            contentDescription = "Decrease stock",
                            tint = if (product.stock > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.outlineVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "${product.stock}",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier
                            .clickable(onClick = onCustomStock)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .size(34.dp)
                            .clickable(onClick = onIncrementStock)
                            .testTag("admin_stock_plus_${product.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Increase stock",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                if (!product.isOutOfStock) {
                    OutlinedButton(
                        onClick = onMarkOos,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ext.alert.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .height(34.dp)
                            .testTag("admin_mark_oos_${product.id}")
                    ) {
                        Text(
                            text = "Set OOS",
                            style = MaterialTheme.typography.labelSmall,
                            color = ext.alert
                        )
                    }
                } else {
                    OutlinedButton(
                        onClick = onCustomStock,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.height(34.dp)
                    ) {
                        Text("Restock", style = MaterialTheme.typography.labelSmall)
                    }
                }

                Spacer(Modifier.weight(1f))
                Text(
                    text = if (product.isActive) "Live" else "Hidden",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (product.isActive) ext.success else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Switch(
                    checked = product.isActive,
                    onCheckedChange = onToggleActive
                )
            }

            // Smart Out-of-Stock Replacement Linkage Strip
            Surface(
                color = when {
                    replacement != null -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    needsSwap -> ext.alertContainer.copy(alpha = 0.65f)
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onSetReplacement)
                    .testTag("admin_replacement_strip_${product.id}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (replacement != null && product.autoSwitchReplacement)
                            Icons.Rounded.AutoAwesome else Icons.Rounded.SwapHoriz,
                        contentDescription = null,
                        tint = if (needsSwap) ext.onAlertContainer else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        if (replacement != null) {
                            Text(
                                text = "Swap: ${replacement.name}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (product.autoSwitchReplacement) "Auto-Switch ON • In-stock backup"
                                else "Manual alternative shown when OOS",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        } else {
                            Text(
                                text = if (needsSwap) "No replacement set (Required)"
                                else "Set fallback replacement product",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (needsSwap) ext.onAlertContainer else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = if (replacement != null) "Change" else "Set Swap",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = if (needsSwap) ext.alert else MaterialTheme.colorScheme.primary
                    )
                }
            }

            HorizontalDivider()

            // Edit / Delete Footer
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onEdit,
                    modifier = Modifier.testTag("admin_edit_btn_${product.id}")
                ) {
                    Icon(Icons.Rounded.Edit, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Edit")
                }
                TextButton(
                    onClick = onDelete,
                    modifier = Modifier.testTag("admin_delete_btn_${product.id}")
                ) {
                    Icon(
                        Icons.Rounded.DeleteOutline,
                        null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

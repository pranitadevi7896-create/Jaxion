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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CartEntry
import com.example.data.OrderEntity
import com.example.ui.components.EmptyStateView
import com.example.ui.components.PriceRow
import com.example.ui.components.ProductImage
import com.example.ui.components.QuantityStepper
import com.example.ui.components.formatInr
import com.example.ui.theme.AmberAccent
import com.example.ui.theme.JaxionTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CartScreen(
    entries: List<CartEntry>,
    lastPlacedOrder: OrderEntity?,
    onQuantityChange: (Long, Int) -> Unit,
    onRemove: (Long) -> Unit,
    onSwapItem: (Long, Long, Int) -> Unit,
    onProductClick: (Long) -> Unit,
    onContinueShopping: () -> Unit,
    onPlaceOrder: (String, String, String) -> Unit,
    onDismissOrderConfirmation: () -> Unit,
    onGoToOrders: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = JaxionTheme.extended
    val buyableEntries = entries.filter { !it.product.isOutOfStock }
    val oosCount = entries.count { it.product.isOutOfStock }

    val totalPrice = buyableEntries.sumOf { it.product.price * it.cartItem.quantity }
    val totalMrp = buyableEntries.sumOf { maxOf(it.product.mrp, it.product.price) * it.cartItem.quantity }
    val totalSavings = (totalMrp - totalPrice).coerceAtLeast(0.0)
    val totalItems = buyableEntries.sumOf { it.cartItem.quantity }

    var showCheckoutSheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(color = MaterialTheme.colorScheme.surface, shadowElevation = 1.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .windowInsetsPadding(WindowInsets.statusBars)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "My Cart",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${entries.sumOf { it.cartItem.quantity }} item(s) • Express Delivery",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (totalSavings > 0) {
                        Surface(
                            color = ext.successContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = "Saving ${formatInr(totalSavings)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = ext.onSuccessContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        },
        bottomBar = {
            if (entries.isNotEmpty()) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = formatInr(totalPrice),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (oosCount > 0) "$oosCount out-of-stock excluded" else "Free delivery included",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (oosCount > 0) ext.alert else ext.success
                            )
                        }
                        Button(
                            onClick = { showCheckoutSheet = true },
                            enabled = buyableEntries.isNotEmpty(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AmberAccent,
                                contentColor = Color(0xFF0F172A)
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("cart_place_order_btn")
                        ) {
                            Text(
                                text = "Place Order",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        if (entries.isEmpty()) {
            EmptyStateView(
                icon = Icons.Rounded.ShoppingBag,
                title = "Your Jaxion cart is empty",
                subtitle = "Discover trending gadgets, fashion, and deals with guaranteed in-stock alternatives.",
                actionLabel = "Start Shopping",
                onAction = onContinueShopping,
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(entries, key = { it.product.id }) { entry ->
                    CartEntryCard(
                        entry = entry,
                        onClick = { onProductClick(entry.product.id) },
                        onQuantityChange = { q -> onQuantityChange(entry.product.id, q) },
                        onRemove = { onRemove(entry.product.id) },
                        onSwap = { newId -> onSwapItem(entry.product.id, newId, entry.cartItem.quantity) }
                    )
                }

                // Price Breakdown Card
                item(key = "price_details") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Price Details ($totalItems item${if (totalItems == 1) "" else "s"})",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            HorizontalDivider()
                            BreakdownRow("Total MRP", formatInr(totalMrp))
                            BreakdownRow("Discount on MRP", "-${formatInr(totalSavings)}", valueColor = ext.success)
                            BreakdownRow("Delivery Charges", "FREE", valueColor = ext.success)
                            HorizontalDivider()
                            BreakdownRow(
                                "Total Amount",
                                formatInr(totalPrice),
                                bold = true
                            )
                            if (totalSavings > 0) {
                                Surface(
                                    color = ext.successContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocalShipping,
                                            contentDescription = null,
                                            tint = ext.onSuccessContainer,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "You will save ${formatInr(totalSavings)} on this order!",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ext.onSuccessContainer
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCheckoutSheet) {
        CheckoutSheet(
            totalAmount = totalPrice,
            itemCount = totalItems,
            onDismiss = { showCheckoutSheet = false },
            onConfirm = { name, address, payment ->
                showCheckoutSheet = false
                onPlaceOrder(name, address, payment)
            }
        )
    }

    if (lastPlacedOrder != null) {
        AlertDialog(
            onDismissRequest = onDismissOrderConfirmation,
            icon = {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = ext.success,
                    modifier = Modifier.size(44.dp)
                )
            },
            title = { Text("Order Confirmed!", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Order #${lastPlacedOrder.orderNumber} placed successfully.")
                    Text(
                        "Total: ${formatInr(lastPlacedOrder.totalAmount)} • ${lastPlacedOrder.paymentMethod}",
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Thank you for shopping with Jaxion! You can track your delivery in the Orders tab.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onDismissOrderConfirmation()
                    onGoToOrders()
                }) {
                    Text("View Orders")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissOrderConfirmation) {
                    Text("Done")
                }
            }
        )
    }
}

@Composable
private fun CartEntryCard(
    entry: CartEntry,
    onClick: () -> Unit,
    onQuantityChange: (Int) -> Unit,
    onRemove: () -> Unit,
    onSwap: (Long) -> Unit
) {
    val ext = JaxionTheme.extended
    val p = entry.product
    val isOos = p.isOutOfStock

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (isOos) 1.5.dp else 1.dp,
            color = if (isOos) ext.alert else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ProductImage(
                    imageResKey = p.imageResKey,
                    customImageUri = p.customImageUri,
                    contentDescription = p.name,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .alpha(if (isOos) 0.5f else 1f)
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = p.brand.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = p.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = onRemove,
                            modifier = Modifier.testTag("cart_remove_${p.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Remove item",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    PriceRow(
                        price = p.price,
                        mrp = p.mrp,
                        discountPercent = p.discountPercent,
                        compact = true
                    )

                    if (!isOos) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            QuantityStepper(
                                quantity = entry.cartItem.quantity,
                                maxQuantity = p.stock,
                                onDecrement = { onQuantityChange(entry.cartItem.quantity - 1) },
                                onIncrement = { onQuantityChange(entry.cartItem.quantity + 1) }
                            )
                            Text(
                                text = "${p.stock} left",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (p.isLowStock) ext.warning else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Out of Stock Replacement Prompt directly inside Cart!
            if (isOos) {
                Surface(
                    color = ext.alertContainer.copy(alpha = 0.7f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = ext.onAlertContainer,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (entry.replacement != null) "Just went out of stock! Swap to seller's pick:"
                                else "Currently out of stock. Remove to continue.",
                                style = MaterialTheme.typography.labelMedium,
                                color = ext.onAlertContainer
                            )
                        }
                        if (entry.replacement != null) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ProductImage(
                                    imageResKey = entry.replacement.imageResKey,
                                    customImageUri = entry.replacement.customImageUri,
                                    contentDescription = entry.replacement.name,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.replacement.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${formatInr(entry.replacement.price)} • In Stock (${entry.replacement.stock})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.success
                                    )
                                }
                                Button(
                                    onClick = { onSwap(entry.replacement.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                                    modifier = Modifier.height(36.dp)
                                ) {
                                    Icon(Icons.Rounded.SwapHoriz, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Swap", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BreakdownRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
            else MaterialTheme.typography.bodyMedium,
            color = if (bold) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
            else MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = valueColor
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CheckoutSheet(
    totalAmount: Double,
    itemCount: Int,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("Jaxion Customer") }
    var address by remember { mutableStateOf("24 MG Road, Connaught Place, New Delhi 110001") }
    var payment by remember { mutableStateOf("Cash on Delivery") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Checkout ($itemCount item${if (itemCount == 1) "" else "s"})",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Delivery Address") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "Payment Method",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Cash on Delivery", "UPI", "Card").forEach { method ->
                    FilterChip(
                        selected = payment == method,
                        onClick = { payment = method },
                        label = { Text(method, style = MaterialTheme.typography.labelMedium) }
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = { onConfirm(name, address, payment) },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .testTag("confirm_checkout_btn"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AmberAccent,
                        contentColor = Color(0xFF0F172A)
                    )
                ) {
                    Text(
                        text = "Pay ${formatInr(totalAmount)}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold)
                    )
                }
            }
        }
    }
}

package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.JaxionCategories
import com.example.data.ProductEntity
import com.example.data.ProductImageKeys
import com.example.ui.components.ProductImage
import com.example.ui.components.StockStatusChip
import com.example.ui.components.formatInr
import com.example.ui.theme.JaxionTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditProductSheet(
    existing: ProductEntity?,
    allProducts: List<ProductEntity>,
    onDismiss: () -> Unit,
    onSave: (ProductEntity) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember(existing?.id) { mutableStateOf(existing?.name ?: "") }
    var brand by remember(existing?.id) { mutableStateOf(existing?.brand ?: "") }
    var category by remember(existing?.id) { mutableStateOf(existing?.category ?: JaxionCategories.ELECTRONICS) }
    var sku by remember(existing?.id) {
        mutableStateOf(existing?.sku ?: "JX-${(100..999).random()}")
    }
    var priceText by remember(existing?.id) {
        mutableStateOf(if (existing != null) existing.price.toLong().toString() else "")
    }
    var mrpText by remember(existing?.id) {
        mutableStateOf(if (existing != null) existing.mrp.toLong().toString() else "")
    }
    var stockText by remember(existing?.id) {
        mutableStateOf(existing?.stock?.toString() ?: "10")
    }
    var description by remember(existing?.id) { mutableStateOf(existing?.description ?: "") }
    var highlights by remember(existing?.id) { mutableStateOf(existing?.highlights ?: "") }
    var imageResKey by remember(existing?.id) { mutableStateOf(existing?.imageResKey ?: "headphones") }
    var customImageUri by remember(existing?.id) { mutableStateOf(existing?.customImageUri) }
    var replacementId by remember(existing?.id) { mutableStateOf(existing?.replacementProductId) }
    var autoSwitch by remember(existing?.id) { mutableStateOf(existing?.autoSwitchReplacement ?: false) }
    var isFlashDeal by remember(existing?.id) { mutableStateOf(existing?.isFlashDeal ?: false) }
    var isFeatured by remember(existing?.id) { mutableStateOf(existing?.isFeatured ?: false) }
    var isActive by remember(existing?.id) { mutableStateOf(existing?.isActive ?: true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val candidateReplacements = remember(allProducts, existing?.id) {
        allProducts
            .filter { it.id != existing?.id }
            .sortedWith(compareByDescending<ProductEntity> { !it.isOutOfStock }.thenBy { it.name })
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Non-persistable picker URI still works for the session
            }
            customImageUri = uri.toString()
        }
    }

    val priceVal = priceText.toDoubleOrNull() ?: 0.0
    val mrpVal = mrpText.toDoubleOrNull() ?: priceVal
    val discountPreview = if (mrpVal > priceVal && mrpVal > 0) {
        (((mrpVal - priceVal) / mrpVal) * 100.0).toInt().coerceIn(0, 95)
    } else 0

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (existing == null) "Add New Product" else "Edit Product",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            // Image Preview & Photo Picker
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                ProductImage(
                    imageResKey = imageResKey,
                    customImageUri = customImageUri,
                    contentDescription = "Selected product photo",
                    modifier = Modifier
                        .size(76.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("pick_product_photo_btn")
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Pick from Gallery")
                    }
                    if (!customImageUri.isNullOrBlank()) {
                        Text(
                            text = "Use built-in studio photo instead",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.clickable { customImageUri = null }
                        )
                    } else {
                        Text(
                            text = "Or tap a studio photo below:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ProductImageKeys.options) { (key, label) ->
                    val selected = customImageUri == null && imageResKey == key
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                imageResKey = key
                                customImageUri = null
                            }
                            .padding(2.dp)
                    ) {
                        ProductImage(
                            imageResKey = key,
                            customImageUri = null,
                            contentDescription = label,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outline,
                                    shape = RoundedCornerShape(10.dp)
                                )
                        )
                        Text(
                            text = label.substringBefore(" "),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; errorMsg = null },
                label = { Text("Product Name *") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_product_name_input")
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = brand,
                    onValueChange = { brand = it },
                    label = { Text("Brand") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = sku,
                    onValueChange = { sku = it },
                    label = { Text("SKU") },
                    singleLine = true,
                    modifier = Modifier.weight(0.8f)
                )
            }

            Text("Category", style = MaterialTheme.typography.labelLarge)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(JaxionCategories.editableList) { cat ->
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(cat) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it.filter { c -> c.isDigit() || c == '.' }; errorMsg = null },
                    label = { Text("Price (₹) *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("admin_product_price_input")
                )
                OutlinedTextField(
                    value = mrpText,
                    onValueChange = { mrpText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("MRP (₹)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = stockText,
                    onValueChange = { stockText = it.filter { c -> c.isDigit() } },
                    label = { Text("Stock") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier
                        .weight(0.75f)
                        .testTag("admin_product_stock_input")
                )
            }

            if (discountPreview > 0) {
                Text(
                    text = "Live Discount: $discountPreview% OFF",
                    style = MaterialTheme.typography.labelMedium,
                    color = JaxionTheme.extended.success
                )
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = highlights,
                onValueChange = { highlights = it },
                label = { Text("Key Highlights (one per line)") },
                minLines = 2,
                modifier = Modifier.fillMaxWidth()
            )

            // Out-of-Stock Replacement Section
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Rounded.SwapHoriz, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Out-of-Stock Replacement Product",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            FilterChip(
                                selected = replacementId == null,
                                onClick = {
                                    replacementId = null
                                    autoSwitch = false
                                },
                                label = { Text("None") }
                            )
                        }
                        items(candidateReplacements, key = { it.id }) { candidate ->
                            FilterChip(
                                selected = replacementId == candidate.id,
                                onClick = { replacementId = candidate.id },
                                label = {
                                    Text(
                                        text = if (candidate.isOutOfStock) "${candidate.name} (OOS)" else candidate.name,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                        }
                    }
                    if (replacementId != null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Auto-Switch When Out of Stock", style = MaterialTheme.typography.labelLarge)
                                Text(
                                    "Automatically display the replacement to shoppers when stock hits 0.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = autoSwitch,
                                onCheckedChange = { autoSwitch = it }
                            )
                        }
                    }
                }
            }

            // Visibility & Merchandising Toggles
            HorizontalDivider()
            ToggleRow("Active on Storefront", isActive) { isActive = it }
            ToggleRow("Flash Deal Badge", isFlashDeal) { isFlashDeal = it }
            ToggleRow("Featured Product", isFeatured) { isFeatured = it }

            if (errorMsg != null) {
                Text(
                    text = errorMsg.orEmpty(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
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
                    onClick = {
                        val trimmedName = name.trim()
                        val price = priceText.toDoubleOrNull()
                        val stock = stockText.toIntOrNull() ?: 0
                        when {
                            trimmedName.isEmpty() -> errorMsg = "Please enter a product name."
                            price == null || price <= 0.0 -> errorMsg = "Please enter a valid price."
                            else -> {
                                val safeMrp = (mrpText.toDoubleOrNull() ?: price).coerceAtLeast(price)
                                val model = ProductEntity(
                                    id = existing?.id ?: 0L,
                                    name = trimmedName,
                                    brand = brand.trim().ifEmpty { "Jaxion" },
                                    category = category,
                                    sku = sku.trim().ifEmpty { "JX-${(100..999).random()}" },
                                    price = price,
                                    mrp = safeMrp,
                                    stock = stock.coerceAtLeast(0),
                                    rating = existing?.rating ?: 4.5f,
                                    reviewCount = existing?.reviewCount ?: 24,
                                    description = description.trim(),
                                    highlights = highlights.trim(),
                                    imageResKey = imageResKey,
                                    customImageUri = customImageUri,
                                    replacementProductId = replacementId,
                                    autoSwitchReplacement = if (replacementId == null) false else autoSwitch,
                                    isFeatured = isFeatured,
                                    isFlashDeal = isFlashDeal,
                                    isActive = isActive
                                )
                                onSave(model)
                            }
                        }
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .testTag("admin_save_product_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(if (existing == null) "Save Product" else "Update Product")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SetReplacementSheet(
    targetProduct: ProductEntity,
    allProducts: List<ProductEntity>,
    onDismiss: () -> Unit,
    onConfirm: (replacementId: Long?, autoSwitch: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedId by remember(targetProduct.id) { mutableStateOf(targetProduct.replacementProductId) }
    var autoSwitch by remember(targetProduct.id) { mutableStateOf(targetProduct.autoSwitchReplacement) }
    var query by remember { mutableStateOf("") }

    val candidates = remember(allProducts, targetProduct.id, query) {
        val q = query.trim().lowercase()
        allProducts
            .filter { it.id != targetProduct.id }
            .filter {
                q.isEmpty() ||
                    it.name.lowercase().contains(q) ||
                    it.brand.lowercase().contains(q) ||
                    it.category.lowercase().contains(q)
            }
            .sortedWith(
                compareByDescending<ProductEntity> { !it.isOutOfStock }
                    .thenByDescending { it.category == targetProduct.category }
                    .thenBy { it.name }
            )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Set Replacement Product",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "For: ${targetProduct.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            // Auto-switch toggle card
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Auto-Switch on Out of Stock",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "ON = storefront switches automatically. OFF = shows 'See Alternative' card.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Switch(
                        checked = autoSwitch,
                        onCheckedChange = { autoSwitch = it },
                        modifier = Modifier.testTag("replacement_autoswitch_toggle")
                    )
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search replacement product…") },
                leadingIcon = { Icon(Icons.Rounded.Search, null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 300.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp)
            ) {
                items(candidates, key = { it.id }) { candidate ->
                    val isSelected = selectedId == candidate.id
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedId = candidate.id },
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                        else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            RadioButton(
                                selected = isSelected,
                                onClick = { selectedId = candidate.id }
                            )
                            ProductImage(
                                imageResKey = candidate.imageResKey,
                                customImageUri = candidate.customImageUri,
                                contentDescription = candidate.name,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = candidate.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = formatInr(candidate.price),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (candidate.category == targetProduct.category) {
                                        Text(
                                            text = "Same category",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = JaxionTheme.extended.success
                                        )
                                    }
                                }
                            }
                            StockStatusChip(product = candidate)
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                if (targetProduct.replacementProductId != null) {
                    TextButton(
                        onClick = { onConfirm(null, false) },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Remove", color = MaterialTheme.colorScheme.error)
                    }
                }
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = { onConfirm(selectedId, autoSwitch) },
                    enabled = selectedId != null,
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                        .testTag("confirm_replacement_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Rounded.CheckCircle, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Save Swap")
                }
            }
        }
    }
}

@Composable
fun QuickStockDialog(
    product: ProductEntity,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var text by remember(product.id) { mutableStateOf(product.stock.toString()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Stock") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it.filter { c -> c.isDigit() } },
                    label = { Text("Quantity in stock") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 5, 15, 30).forEach { preset ->
                        FilterChip(
                            selected = text == preset.toString(),
                            onClick = { text = preset.toString() },
                            label = { Text(if (preset == 0) "OOS (0)" else preset.toString()) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(text.toIntOrNull() ?: 0) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun ToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

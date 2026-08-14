package com.example.pos.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.pos.data.entity.Category
import com.example.pos.data.entity.Product
import com.example.pos.data.importing.ProductCsvExporter
import com.example.pos.ui.PosViewModel
import com.example.pos.ui.components.BarcodeScannerDialog
import com.example.pos.ui.components.PaginationControls
import com.example.pos.util.AppLanguage
import com.example.pos.util.CurrencyFormatter
import com.example.pos.util.Strings
import java.io.File

enum class ProductSortOption {
    NAME_ASC, NAME_DESC, PRICE_ASC, PRICE_DESC, STOCK_ASC, STOCK_DESC, COST_ASC, COST_DESC, PROFIT_DESC, PROFIT_ASC
}

@Composable
fun ProductsScreen(
    viewModel: PosViewModel
) {
    val context = LocalContext.current
    val appLanguage by viewModel.appLanguage.collectAsState()
    val isLockEnabled by viewModel.isInventoryLockEnabled.collectAsState()
    val isUnlocked by viewModel.isInventoryUnlocked.collectAsState()
    val defaultPageSize by viewModel.defaultPageSize.collectAsState()

    // Automatically lock inventory when switching away from this tab
    DisposableEffect(Unit) {
        onDispose {
            viewModel.lockInventory()
        }
    }

    // If password protection is enabled and not unlocked, display Password Lock Screen Gate
    if (isLockEnabled && !isUnlocked) {
        InventoryLockGateScreen(
            viewModel = viewModel,
            appLanguage = appLanguage
        )
        return
    }

    val rawProducts by viewModel.rawProducts.collectAsState()
    val products by viewModel.products.collectAsState()
    val categories by viewModel.categories.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val selectedCategory by viewModel.selectedCategoryId.collectAsState()
    val importResult by viewModel.importResult.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var productToDelete by remember { mutableStateOf<Product?>(null) }
    var showBarcodeScanner by remember { mutableStateOf(false) }
    var exportStatusMessage by remember { mutableStateOf<String?>(null) }
    var isFabSpeedDialOpen by remember { mutableStateOf(false) }

    var sortOption by remember { mutableStateOf(ProductSortOption.NAME_ASC) }
    var sortMenuExpanded by remember { mutableStateOf(false) }

    // Pagination State
    var currentPage by remember { mutableIntStateOf(1) }
    var pageSize by remember(defaultPageSize) { mutableIntStateOf(defaultPageSize) }

    // Sorted products
    val sortedProducts = remember(products, sortOption) {
        when (sortOption) {
            ProductSortOption.NAME_ASC -> products.sortedBy { it.name.lowercase() }
            ProductSortOption.NAME_DESC -> products.sortedByDescending { it.name.lowercase() }
            ProductSortOption.PRICE_ASC -> products.sortedBy { it.sellPrice }
            ProductSortOption.PRICE_DESC -> products.sortedByDescending { it.sellPrice }
            ProductSortOption.STOCK_ASC -> products.sortedBy { it.stockQuantity }
            ProductSortOption.STOCK_DESC -> products.sortedByDescending { it.stockQuantity }
            ProductSortOption.COST_ASC -> products.sortedBy { it.costPrice }
            ProductSortOption.COST_DESC -> products.sortedByDescending { it.costPrice }
            ProductSortOption.PROFIT_DESC -> products.sortedByDescending { it.sellPrice - it.costPrice }
            ProductSortOption.PROFIT_ASC -> products.sortedBy { it.sellPrice - it.costPrice }
        }
    }

    val totalPages = remember(sortedProducts.size, pageSize) {
        if (sortedProducts.isEmpty()) 1 else (sortedProducts.size + pageSize - 1) / pageSize
    }

    val pagedProducts = remember(sortedProducts, currentPage, pageSize) {
        val startIndex = (currentPage - 1) * pageSize
        sortedProducts.drop(startIndex).take(pageSize)
    }

    // Adjust currentPage if totalPages shrinks
    if (currentPage > totalPages && totalPages > 0) {
        currentPage = totalPages
    }

    // CSV File Picker
    val csvPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            viewModel.importFileFromUri(context, it)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // Top Inventory KPI Summary Banner
            ElevatedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Title Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = Strings.getInventory(appLanguage),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${rawProducts.size} items in catalog",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        // Lock indicator badge
                        if (isLockEnabled) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.LockOpen,
                                        contentDescription = null,
                                        modifier = Modifier.size(14.dp),
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Unlocked",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    val totalUnits = rawProducts.sumOf { it.stockQuantity }
                    val totalCostValue = rawProducts.sumOf { it.costPrice * it.stockQuantity }
                    val totalPotentialProfit = rawProducts.sumOf { (it.sellPrice - it.costPrice) * it.stockQuantity }
                    val lowStockCount = rawProducts.count { it.stockQuantity <= it.minStockLevel }
                    val avgMargin = if (totalCostValue > 0) ((totalPotentialProfit / totalCostValue) * 100).toInt() else 0

                    // Row 1: Products, Total Units, Low Stock
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Total Items
                        KpiSummaryCard(
                            title = if (appLanguage == AppLanguage.MYANMAR) "ပစ္စည်း စုစုပေါင်း" else "Total Products",
                            value = "${rawProducts.size}",
                            icon = Icons.Default.Inventory2,
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            iconColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )

                        // Total Stock Units
                        KpiSummaryCard(
                            title = if (appLanguage == AppLanguage.MYANMAR) "လက်ကျန် အရေအတွက်" else "Total Stock Units",
                            value = "$totalUnits",
                            icon = Icons.Default.Category,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
                            iconColor = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1.1f)
                        )

                        // Low Stock Warning
                        KpiSummaryCard(
                            title = if (appLanguage == AppLanguage.MYANMAR) "လက်ကျန်နည်း" else "Low Stock",
                            value = "$lowStockCount",
                            icon = Icons.Default.Warning,
                            containerColor = if (lowStockCount > 0) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surfaceVariant,
                            iconColor = if (lowStockCount > 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(0.9f)
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Row 2: Stock Cost Value & Potential Profit
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Stock Cost Value
                        KpiSummaryCard(
                            title = if (appLanguage == AppLanguage.MYANMAR) "လက်ကျန် အရင်းတန်ဖိုး" else "Total Stock Cost",
                            value = CurrencyFormatter.format(totalCostValue),
                            icon = Icons.Default.MonetizationOn,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f),
                            iconColor = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1f)
                        )

                        // Potential Profit
                        KpiSummaryCard(
                            title = if (appLanguage == AppLanguage.MYANMAR) "ခန့်မှန်း စုစုပေါင်း အမြတ်" else "Potential Total Profit",
                            value = "${if (totalPotentialProfit >= 0) "+" else ""}${CurrencyFormatter.format(totalPotentialProfit)} ($avgMargin%)",
                            icon = Icons.Default.TrendingUp,
                            containerColor = Color(0xFFE8F5E9),
                            iconColor = Color(0xFF2E7D32),
                            modifier = Modifier.weight(1.2f)
                        )
                    }
                }
            }

            // Search Bar & Filter Row
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            viewModel.setSearchQuery(it)
                            currentPage = 1
                        },
                        placeholder = { Text(Strings.getSearch(appLanguage)) },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.setSearchQuery("") }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("inventory_search_input")
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // Sort Button & Dropdown Menu
                    Box {
                        FilledTonalIconButton(
                            onClick = { sortMenuExpanded = true },
                            modifier = Modifier
                                .size(50.dp)
                                .testTag("sort_products_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(Icons.Default.Sort, contentDescription = "Sort Products")
                        }

                        DropdownMenu(
                            expanded = sortMenuExpanded,
                            onDismissRequest = { sortMenuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Name (A - Z)") },
                                onClick = {
                                    sortOption = ProductSortOption.NAME_ASC
                                    sortMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Name (Z - A)") },
                                onClick = {
                                    sortOption = ProductSortOption.NAME_DESC
                                    sortMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Price (Low to High)") },
                                onClick = {
                                    sortOption = ProductSortOption.PRICE_ASC
                                    sortMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Price (High to Low)") },
                                onClick = {
                                    sortOption = ProductSortOption.PRICE_DESC
                                    sortMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Stock (Low to High)") },
                                onClick = {
                                    sortOption = ProductSortOption.STOCK_ASC
                                    sortMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Stock (High to Low)") },
                                onClick = {
                                    sortOption = ProductSortOption.STOCK_DESC
                                    sortMenuExpanded = false
                                }
                            )
                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("Profit (High to Low)") },
                                onClick = {
                                    sortOption = ProductSortOption.PROFIT_DESC
                                    sortMenuExpanded = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Profit (Low to High)") },
                                onClick = {
                                    sortOption = ProductSortOption.PROFIT_ASC
                                    sortMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Category Chips Scroll Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = {
                            viewModel.selectCategory(null)
                            currentPage = 1
                        },
                        label = { Text(Strings.getAll(appLanguage)) },
                        shape = RoundedCornerShape(10.dp)
                    )

                    categories.forEach { category ->
                        FilterChip(
                            selected = selectedCategory == category.id,
                            onClick = {
                                viewModel.selectCategory(category.id)
                                currentPage = 1
                            },
                            label = { Text(category.name) },
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Inventory List Table
            if (sortedProducts.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Inventory2,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.outline
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No products found",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "Use the + button at bottom right to add items",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(pagedProducts, key = { it.id }) { product ->
                        val categoryName = categories.firstOrNull { it.id == product.categoryId }?.name ?: "General"
                        val isLowStock = product.stockQuantity <= product.minStockLevel
                        val unitProfit = product.sellPrice - product.costPrice
                        val profitMarginPercent = if (product.costPrice > 0) ((unitProfit / product.costPrice) * 100).toInt() else if (product.sellPrice > 0) 100 else 0
                        val totalProductProfit = unitProfit * product.stockQuantity
                        val isProfitable = unitProfit >= 0

                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("product_row_${product.id}"),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.elevatedCardColors(
                                containerColor = if (isLowStock) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                            ),
                            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Product info
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            text = product.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        if (isLowStock) {
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = MaterialTheme.colorScheme.error
                                            ) {
                                                Text(
                                                    text = "LOW STOCK",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onError,
                                                    fontSize = 9.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant
                                        ) {
                                            Text(
                                                text = categoryName,
                                                style = MaterialTheme.typography.labelSmall,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }

                                        if (product.barcode.isNotBlank()) {
                                            Text(
                                                text = "Barcode: ${product.barcode}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${if (appLanguage == AppLanguage.MYANMAR) "အရင်း" else "Cost"}: ${CurrencyFormatter.format(product.costPrice)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "${if (appLanguage == AppLanguage.MYANMAR) "ရောင်း" else "Sell"}: ${CurrencyFormatter.format(product.sellPrice)}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    // Profit in Card
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (isProfitable) Color(0xFFE8F5E9) else Color(0xFFFFEBEE)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.TrendingUp,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(12.dp),
                                                    tint = if (isProfitable) Color(0xFF2E7D32) else Color(0xFFC62828)
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = "${if (appLanguage == AppLanguage.MYANMAR) "အမြတ်/ခု" else "Profit/unit"}: ${if (isProfitable) "+" else ""}${CurrencyFormatter.format(unitProfit)} ($profitMarginPercent%)",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isProfitable) Color(0xFF2E7D32) else Color(0xFFC62828),
                                                    fontSize = 11.sp
                                                )
                                            }
                                        }

                                        if (product.stockQuantity > 0) {
                                            Text(
                                                text = "${if (appLanguage == AppLanguage.MYANMAR) "စုစုပေါင်းအမြတ်" else "Total Profit"}: ${if (totalProductProfit >= 0) "+" else ""}${CurrencyFormatter.format(totalProductProfit)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }

                                // Stock badge & Action buttons
                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (isLowStock) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = "${product.stockQuantity} ${product.unit}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isLowStock) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        FilledTonalIconButton(
                                            onClick = {
                                                editingProduct = product
                                                showAddDialog = true
                                            },
                                            modifier = Modifier
                                                .size(34.dp)
                                                .testTag("edit_product_${product.id}"),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Edit,
                                                contentDescription = "Edit",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }

                                        FilledTonalIconButton(
                                            onClick = { productToDelete = product },
                                            modifier = Modifier
                                                .size(34.dp)
                                                .testTag("delete_product_${product.id}"),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = androidx.compose.material3.IconButtonDefaults.filledTonalIconButtonColors(
                                                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                                                contentColor = MaterialTheme.colorScheme.error
                                            )
                                        ) {
                                            Icon(
                                                Icons.Default.Delete,
                                                contentDescription = "Delete",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Pagination Controls at Bottom
            if (sortedProducts.isNotEmpty()) {
                PaginationControls(
                    currentPage = currentPage,
                    totalPages = totalPages,
                    pageSize = pageSize,
                    totalItems = sortedProducts.size,
                    onPageChange = { currentPage = it },
                    onPageSizeChange = {
                        pageSize = it
                        currentPage = 1
                    },
                    appLanguage = appLanguage
                )
            }
        }

        // Speed Dial Floating Action Button at Bottom Right
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 64.dp, end = 16.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Speed dial sub-buttons
            AnimatedVisibility(
                visible = isFabSpeedDialOpen,
                enter = fadeIn() + slideInVertically(initialOffsetY = { it / 2 }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { it / 2 })
            ) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Add Product Item
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp
                        ) {
                            Text(
                                text = Strings.getAddProduct(appLanguage),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        SmallFloatingActionButton(
                            onClick = {
                                isFabSpeedDialOpen = false
                                editingProduct = null
                                showAddDialog = true
                            },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("fab_speed_dial_add_product")
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Add Item")
                        }
                    }

                    // Barcode Scanner
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp
                        ) {
                            Text(
                                text = "Scan Barcode",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        SmallFloatingActionButton(
                            onClick = {
                                isFabSpeedDialOpen = false
                                showBarcodeScanner = true
                            },
                            containerColor = MaterialTheme.colorScheme.secondary,
                            contentColor = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.testTag("fab_speed_dial_barcode")
                        ) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = "Barcode Scanner")
                        }
                    }

                    // Export CSV
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp
                        ) {
                            Text(
                                text = Strings.getExportCsv(appLanguage),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        SmallFloatingActionButton(
                            onClick = {
                                isFabSpeedDialOpen = false
                                val exported = ProductCsvExporter.exportProductsToCsv(context, rawProducts)
                                if (exported != null) {
                                    exportStatusMessage = Strings.getExportCsvSuccess(appLanguage, exported.name)
                                    ProductCsvExporter.shareOrOpenFile(context, exported)
                                } else {
                                    exportStatusMessage = Strings.getExportCsvError(appLanguage)
                                }
                            },
                            containerColor = MaterialTheme.colorScheme.tertiary,
                            contentColor = MaterialTheme.colorScheme.onTertiary,
                            modifier = Modifier.testTag("fab_speed_dial_export_csv")
                        ) {
                            Icon(Icons.Default.FileDownload, contentDescription = "Export CSV")
                        }
                    }

                    // Import CSV
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 3.dp
                        ) {
                            Text(
                                text = Strings.getImportCsv(appLanguage),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        SmallFloatingActionButton(
                            onClick = {
                                isFabSpeedDialOpen = false
                                csvPickerLauncher.launch("text/*")
                            },
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.testTag("fab_speed_dial_import_csv")
                        ) {
                            Icon(Icons.Default.FileUpload, contentDescription = "Import CSV")
                        }
                    }
                }
            }

            // Main FAB toggle
            FloatingActionButton(
                onClick = { isFabSpeedDialOpen = !isFabSpeedDialOpen },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                modifier = Modifier
                    .size(56.dp)
                    .testTag("speed_dial_main_fab")
            ) {
                Icon(
                    imageVector = if (isFabSpeedDialOpen) Icons.Default.Close else Icons.Default.Add,
                    contentDescription = "Actions Menu",
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }

    // Add / Edit Product Dialog
    if (showAddDialog) {
        ProductFormDialog(
            product = editingProduct,
            categories = categories,
            appLanguage = appLanguage,
            onDismiss = { showAddDialog = false },
            onSave = { updatedProduct ->
                viewModel.saveProduct(updatedProduct)
                showAddDialog = false
                Toast.makeText(context, "Product saved successfully! ✨", Toast.LENGTH_SHORT).show()
            }
        )
    }

    // Delete confirmation dialog
    if (productToDelete != null) {
        AlertDialog(
            onDismissRequest = { productToDelete = null },
            title = { Text(Strings.getDelete(appLanguage)) },
            text = { Text("Are you sure you want to delete '${productToDelete?.name}' from inventory?") },
            confirmButton = {
                Button(
                    onClick = {
                        productToDelete?.let { viewModel.deleteProduct(it) }
                        productToDelete = null
                        Toast.makeText(context, "Product deleted", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(Strings.getConfirm(appLanguage))
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { productToDelete = null }) {
                    Text(Strings.getCancel(appLanguage))
                }
            }
        )
    }

    // Barcode Scanner Dialog
    if (showBarcodeScanner) {
        BarcodeScannerDialog(
            onDismissRequest = { showBarcodeScanner = false },
            onBarcodeScanned = { scannedCode ->
                showBarcodeScanner = false
                viewModel.setSearchQuery(scannedCode)
            }
        )
    }

    // Export status message dialog
    if (exportStatusMessage != null) {
        AlertDialog(
            onDismissRequest = { exportStatusMessage = null },
            title = { Text("CSV Export") },
            text = { Text(exportStatusMessage!!) },
            confirmButton = {
                Button(onClick = { exportStatusMessage = null }) {
                    Text("OK")
                }
            }
        )
    }

    // Import result dialog
    if (importResult != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearImportResult() },
            title = { Text("CSV Import Summary") },
            text = {
                Column {
                    Text("Total Processed: ${importResult?.totalProcessed}")
                    Text("Successfully Imported: ${importResult?.successCount}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                    if ((importResult?.failureCount ?: 0) > 0) {
                        Text("Failed Lines: ${importResult?.failureCount}", color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.clearImportResult() }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun KpiSummaryCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = containerColor
    ) {
        Column(
            modifier = Modifier.padding(10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun InventoryLockGateScreen(
    viewModel: PosViewModel,
    appLanguage: AppLanguage
) {
    var passwordInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Text(
                    text = Strings.getPasswordProtected(appLanguage),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = Strings.getInventoryLockedMsg(appLanguage),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = {
                        passwordInput = it
                        errorMessage = null
                    },
                    label = { Text(Strings.getEnterPassword(appLanguage)) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("inventory_lock_password_input")
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium
                    )
                }

                Button(
                    onClick = {
                        val unlocked = viewModel.unlockInventory(passwordInput.trim())
                        if (!unlocked) {
                            errorMessage = Strings.getIncorrectPassword(appLanguage)
                        } else {
                            Toast.makeText(context, "Inventory unlocked 🔓", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("inventory_unlock_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = Strings.getUnlock(appLanguage),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
fun ProductFormDialog(
    product: Product?,
    categories: List<Category>,
    appLanguage: AppLanguage,
    onDismiss: () -> Unit,
    onSave: (Product) -> Unit
) {
    var name by remember { mutableStateOf(product?.name ?: "") }
    var barcode by remember { mutableStateOf(product?.barcode ?: "") }
    var selectedCatId by remember { mutableStateOf(product?.categoryId ?: categories.firstOrNull()?.id ?: 1L) }
    var costPrice by remember { mutableStateOf(product?.costPrice?.let { if (it > 0) it.toLong().toString() else "" } ?: "") }
    var sellPrice by remember { mutableStateOf(product?.sellPrice?.let { if (it > 0) it.toLong().toString() else "" } ?: "") }
    var stockQuantity by remember { mutableStateOf(product?.stockQuantity?.toString() ?: "10") }
    var minStockLevel by remember { mutableStateOf(product?.minStockLevel?.toString() ?: "5") }
    var unit by remember { mutableStateOf(product?.unit ?: "pcs") }
    var description by remember { mutableStateOf(product?.description ?: "") }

    var showScannerInDialog by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Title
                Text(
                    text = if (product == null) Strings.getAddProduct(appLanguage) else Strings.getEditProduct(appLanguage),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                HorizontalDivider()

                // Product Name
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = false
                    },
                    label = { Text("Product Name *") },
                    isError = nameError,
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("product_form_name_input")
                )

                // Barcode with Scanner Icon Button
                OutlinedTextField(
                    value = barcode,
                    onValueChange = { barcode = it },
                    label = { Text("Barcode / SKU") },
                    trailingIcon = {
                        IconButton(onClick = { showScannerInDialog = true }) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan")
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("product_form_barcode_input")
                )

                // Category Selection
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    categories.forEach { cat ->
                        FilterChip(
                            selected = selectedCatId == cat.id,
                            onClick = { selectedCatId = cat.id },
                            label = { Text(cat.name) },
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                // Prices Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = costPrice,
                        onValueChange = { costPrice = it },
                        label = { Text("Cost Price (Ks)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("product_form_cost_input")
                    )

                    OutlinedTextField(
                        value = sellPrice,
                        onValueChange = { sellPrice = it },
                        label = { Text("Sell Price (Ks) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("product_form_sell_input")
                    )
                }

                // Dynamic Live Profit Preview
                val parsedCost = costPrice.toDoubleOrNull() ?: 0.0
                val parsedSell = sellPrice.toDoubleOrNull() ?: 0.0
                val parsedQty = stockQuantity.toIntOrNull() ?: 0
                if (parsedSell > 0 || parsedCost > 0) {
                    val liveProfit = parsedSell - parsedCost
                    val liveMargin = if (parsedCost > 0) ((liveProfit / parsedCost) * 100).toInt() else if (parsedSell > 0) 100 else 0
                    val liveBatchProfit = liveProfit * parsedQty
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (liveProfit >= 0) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.TrendingUp,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = if (liveProfit >= 0) Color(0xFF2E7D32) else Color(0xFFC62828)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${if (appLanguage == AppLanguage.MYANMAR) "အမြတ်/ခု" else "Profit/unit"}: ${if (liveProfit >= 0) "+" else ""}${CurrencyFormatter.format(liveProfit)} ($liveMargin%)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (liveProfit >= 0) Color(0xFF2E7D32) else Color(0xFFC62828)
                                )
                            }
                            if (parsedQty > 0) {
                                Text(
                                    text = "${if (appLanguage == AppLanguage.MYANMAR) "စုစုပေါင်းအမြတ်" else "Total Est. Profit"}: ${if (liveBatchProfit >= 0) "+" else ""}${CurrencyFormatter.format(liveBatchProfit)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (liveProfit >= 0) Color(0xFF2E7D32) else Color(0xFFC62828)
                                )
                            }
                        }
                    }
                }

                // Stock Quantity & Min Alert Level Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = stockQuantity,
                        onValueChange = { stockQuantity = it },
                        label = { Text("Stock Qty") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("product_form_stock_input")
                    )

                    OutlinedTextField(
                        value = minStockLevel,
                        onValueChange = { minStockLevel = it },
                        label = { Text("Min Stock Alert") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("product_form_min_stock_input")
                    )
                }

                // Unit selection
                OutlinedTextField(
                    value = unit,
                    onValueChange = { unit = it },
                    label = { Text("Unit (e.g. pcs, unit, box)") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(Strings.getCancel(appLanguage))
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Button(
                        onClick = {
                            if (name.isBlank()) {
                                nameError = true
                            } else {
                                val cost = costPrice.toDoubleOrNull() ?: 0.0
                                val sell = sellPrice.toDoubleOrNull() ?: 0.0
                                val stock = stockQuantity.toIntOrNull() ?: 0
                                val minStock = minStockLevel.toIntOrNull() ?: 5

                                val p = (product ?: Product(name = "")).copy(
                                    name = name.trim(),
                                    barcode = barcode.trim(),
                                    categoryId = selectedCatId,
                                    costPrice = cost,
                                    sellPrice = sell,
                                    stockQuantity = stock,
                                    minStockLevel = minStock,
                                    unit = unit.trim().ifBlank { "pcs" },
                                    description = description.trim(),
                                    updatedAt = System.currentTimeMillis()
                                )
                                onSave(p)
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("save_product_button")
                    ) {
                        Text(Strings.getSave(appLanguage))
                    }
                }
            }
        }
    }

    if (showScannerInDialog) {
        BarcodeScannerDialog(
            onDismissRequest = { showScannerInDialog = false },
            onBarcodeScanned = { scanned ->
                showScannerInDialog = false
                barcode = scanned
            }
        )
    }
}

package com.example.pos.ui.screens

import android.widget.Toast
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pos.data.entity.Sale
import com.example.pos.data.entity.SaleItem
import com.example.pos.ui.PosViewModel
import com.example.pos.ui.ReportPeriod
import com.example.pos.ui.components.PaginationControls
import com.example.pos.ui.components.SalesBarChart
import com.example.pos.util.AppLanguage
import com.example.pos.util.CurrencyFormatter
import com.example.pos.util.ReceiptPdfPrinter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ReportsScreen(
    viewModel: PosViewModel
) {
    val context = LocalContext.current
    val appLanguage by viewModel.appLanguage.collectAsState()
    val reportPeriod by viewModel.reportPeriod.collectAsState()
    val reportSummary by viewModel.reportSummary.collectAsState()
    val allSales by viewModel.sales.collectAsState()
    val allSaleItems by viewModel.allSaleItems.collectAsState()
    val storeName by viewModel.storeName.collectAsState()
    val storePhone by viewModel.storePhone.collectAsState()
    val receiptFooter by viewModel.receiptFooter.collectAsState()
    val defaultPageSize by viewModel.defaultPageSize.collectAsState()

    var selectedSaleForVoucher by remember { mutableStateOf<Sale?>(null) }

    // Pagination for Reports Sales History
    var currentPage by remember { mutableIntStateOf(1) }
    var pageSize by remember(defaultPageSize) { mutableIntStateOf(defaultPageSize) }

    val salesList = reportSummary.filteredSales
    val totalPages = remember(salesList.size, pageSize) {
        if (salesList.isEmpty()) 1 else (salesList.size + pageSize - 1) / pageSize
    }

    val pagedSales = remember(salesList, currentPage, pageSize) {
        val startIndex = (currentPage - 1) * pageSize
        salesList.drop(startIndex).take(pageSize)
    }

    if (currentPage > totalPages && totalPages > 0) {
        currentPage = totalPages
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Period Filter Chips
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ReportPeriod.values().forEach { period ->
                        val label = when (period) {
                            ReportPeriod.TODAY -> if (appLanguage == AppLanguage.MYANMAR) "ယနေ့" else "Today"
                            ReportPeriod.YESTERDAY -> if (appLanguage == AppLanguage.MYANMAR) "မနေ့က" else "Yesterday"
                            ReportPeriod.THIS_WEEK -> if (appLanguage == AppLanguage.MYANMAR) "ဒီအပတ်" else "This Week"
                            ReportPeriod.THIS_MONTH -> if (appLanguage == AppLanguage.MYANMAR) "ဒီလ" else "This Month"
                            ReportPeriod.ALL_TIME -> if (appLanguage == AppLanguage.MYANMAR) "အားလုံး" else "All Time"
                        }
                        FilterChip(
                            selected = reportPeriod == period,
                            onClick = {
                                viewModel.setReportPeriod(period)
                                currentPage = 1
                            },
                            label = { Text(label, fontWeight = if (reportPeriod == period) FontWeight.Bold else FontWeight.Normal) },
                            shape = RoundedCornerShape(10.dp)
                        )
                    }
                }
            }

            // 4 Metric Summary Cards Grid
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Total Revenue
                        ReportMetricCard(
                            title = if (appLanguage == AppLanguage.MYANMAR) "စုစုပေါင်း ဝင်ငွေ" else "Total Revenue",
                            value = CurrencyFormatter.format(reportSummary.totalRevenue),
                            icon = Icons.Default.MonetizationOn,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            iconColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )

                        // Estimated Profit
                        ReportMetricCard(
                            title = if (appLanguage == AppLanguage.MYANMAR) "ခန့်မှန်း အမြတ်" else "Est. Gross Profit",
                            value = CurrencyFormatter.format(reportSummary.totalProfit),
                            icon = Icons.Default.TrendingUp,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            iconColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Orders count
                        ReportMetricCard(
                            title = if (appLanguage == AppLanguage.MYANMAR) "ပြီးစီးသော ဘောက်ချာ" else "Orders Completed",
                            value = "${reportSummary.totalSalesCount}",
                            icon = Icons.Default.ShoppingCart,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            iconColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )

                        // Average order value
                        ReportMetricCard(
                            title = if (appLanguage == AppLanguage.MYANMAR) "ပျမ်းမျှ တန်ဖိုး" else "Avg Order Value",
                            value = CurrencyFormatter.format(reportSummary.averageOrderValue),
                            icon = Icons.Default.ReceiptLong,
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                            iconColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Sales Revenue Bar Chart Component
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SalesBarChart(
                        sales = allSales,
                        appLanguage = appLanguage
                    )
                }
            }

            // Sales History Title & Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (appLanguage == AppLanguage.MYANMAR) "အရောင်းမှတ်တမ်းနှင့် ဘောက်ချာများ" else "Sales History & Vouchers",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${salesList.size} ${if (appLanguage == AppLanguage.MYANMAR) "စောင်" else "receipts"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Sales History List
            if (salesList.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                Icons.Default.Assessment,
                                contentDescription = null,
                                modifier = Modifier.size(52.dp),
                                tint = MaterialTheme.colorScheme.outline
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (appLanguage == AppLanguage.MYANMAR) "ယခုကာလအတွင်း အရောင်းမှတ်တမ်း မရှိပါ" else "No sales recorded in this period",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(pagedSales, key = { it.id }) { sale ->
                    val dateFormatted = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(sale.timestamp))
                    val itemsForSale = allSaleItems.filter { it.saleId == sale.id }

                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clickable {
                                selectedSaleForVoucher = sale
                            }
                            .testTag("sale_item_card_${sale.id}"),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.elevatedCardColors(containerColor = Color.White),
                        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.5.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = sale.invoiceNumber,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = sale.paymentMethod,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = dateFormatted,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 12.sp
                                )

                                if (sale.customerName.isNotBlank()) {
                                    Text(
                                        text = "${if (appLanguage == AppLanguage.MYANMAR) "ဝယ်သူ" else "Customer"}: ${sale.customerName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = CurrencyFormatter.format(sale.grandTotal),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "View Voucher",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontSize = 10.sp
                                    )
                                }

                                FilledTonalIconButton(
                                    onClick = {
                                        val itemsList = if (itemsForSale.isNotEmpty()) itemsForSale else listOf(
                                            SaleItem(
                                                saleId = sale.id,
                                                productId = 0,
                                                productName = "Items Total",
                                                quantity = 1,
                                                unitPrice = sale.subtotal,
                                                costPrice = 0.0,
                                                subtotal = sale.subtotal
                                            )
                                        )
                                        ReceiptPdfPrinter.printReceipt(
                                            context = context,
                                            sale = sale,
                                            items = itemsList,
                                            storeName = storeName,
                                            storePhone = storePhone,
                                            storeFooter = receiptFooter
                                        )
                                    },
                                    modifier = Modifier.size(36.dp),
                                    shape = RoundedCornerShape(8.dp),
                                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                                        containerColor = MaterialTheme.colorScheme.primaryContainer
                                    )
                                ) {
                                    Icon(
                                        Icons.Default.Print,
                                        contentDescription = "Print PDF Voucher",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Pagination Controls pinned at the bottom
        if (salesList.isNotEmpty()) {
            PaginationControls(
                currentPage = currentPage,
                totalPages = totalPages,
                pageSize = pageSize,
                totalItems = salesList.size,
                onPageChange = { currentPage = it },
                onPageSizeChange = {
                    pageSize = it
                    currentPage = 1
                },
                appLanguage = appLanguage
            )
        }
    }

    // Modal Voucher & PDF Dialog for selected historical sale
    if (selectedSaleForVoucher != null) {
        val sale = selectedSaleForVoucher!!
        val saleItems = remember(sale.id, allSaleItems) {
            val matching = allSaleItems.filter { it.saleId == sale.id }
            if (matching.isNotEmpty()) matching else listOf(
                SaleItem(
                    saleId = sale.id,
                    productId = 0,
                    productName = "Items Total",
                    quantity = 1,
                    unitPrice = sale.subtotal,
                    costPrice = 0.0,
                    subtotal = sale.subtotal
                )
            )
        }

        VoucherReceiptDialog(
            sale = sale,
            items = saleItems,
            storeName = storeName,
            storePhone = storePhone,
            receiptFooter = receiptFooter,
            appLanguage = appLanguage,
            onDismiss = { selectedSaleForVoucher = null }
        )
    }
}

@Composable
fun ReportMetricCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = containerColor),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

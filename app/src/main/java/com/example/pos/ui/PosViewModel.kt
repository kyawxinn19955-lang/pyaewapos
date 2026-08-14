package com.example.pos.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pos.data.database.PosDatabase
import com.example.pos.data.entity.Category
import com.example.pos.data.entity.Product
import com.example.pos.data.entity.Sale
import com.example.pos.data.importing.ExcelCsvParser
import com.example.pos.data.importing.ImportResult
import com.example.pos.data.repository.CartItem
import com.example.pos.data.repository.PosRepository
import com.example.pos.util.AppLanguage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class CartSummary(
    val totalItems: Int = 0,
    val subtotal: Double = 0.0,
    val tax: Double = 0.0,
    val discount: Double = 0.0,
    val grandTotal: Double = 0.0
)

enum class ReportPeriod {
    TODAY, YESTERDAY, THIS_WEEK, THIS_MONTH, ALL_TIME
}

data class ReportSummary(
    val totalSalesCount: Int = 0,
    val totalRevenue: Double = 0.0,
    val totalProfit: Double = 0.0,
    val averageOrderValue: Double = 0.0,
    val filteredSales: List<Sale> = emptyList()
)

class PosViewModel(application: Application) : AndroidViewModel(application) {
    private val database = PosDatabase.getDatabase(application, viewModelScope)
    private val repository = PosRepository(database.productDao(), database.categoryDao(), database.saleDao(), database)
    private val prefs = application.getSharedPreferences("pos_settings", Context.MODE_PRIVATE)

    // Language
    private val _appLanguage = MutableStateFlow(
        if (prefs.getString("language", "my") == "en") AppLanguage.ENGLISH else AppLanguage.MYANMAR
    )
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    // Backup & Restore state
    private val _localBackups = MutableStateFlow<List<com.example.pos.data.backup.BackupFileInfo>>(emptyList())
    val localBackups: StateFlow<List<com.example.pos.data.backup.BackupFileInfo>> = _localBackups.asStateFlow()

    private val _isBackupProcessing = MutableStateFlow(false)
    val isBackupProcessing: StateFlow<Boolean> = _isBackupProcessing.asStateFlow()

    init {
        refreshLocalBackups(application)
    }

    // Theme Customization
    private val _themePreset = MutableStateFlow(
        com.example.ui.theme.AppThemePreset.fromId(prefs.getString("theme_preset", "purple"))
    )
    val themePreset: StateFlow<com.example.ui.theme.AppThemePreset> = _themePreset.asStateFlow()

    private val _darkModePreference = MutableStateFlow(
        com.example.ui.theme.DarkModePreference.fromId(prefs.getString("dark_mode_pref", "light"))
    )
    val darkModePreference: StateFlow<com.example.ui.theme.DarkModePreference> = _darkModePreference.asStateFlow()

    // Store Settings
    private val _storeName = MutableStateFlow(prefs.getString("store_name", "PyaeWaMobile") ?: "PyaeWaMobile")
    val storeName: StateFlow<String> = _storeName.asStateFlow()

    private val _storePhone = MutableStateFlow(prefs.getString("store_phone", "09-123456789") ?: "09-123456789")
    val storePhone: StateFlow<String> = _storePhone.asStateFlow()

    private val _receiptFooter = MutableStateFlow(prefs.getString("receipt_footer", "Thank you for shopping with us! Please come again.") ?: "Thank you for shopping with us! Please come again.")
    val receiptFooter: StateFlow<String> = _receiptFooter.asStateFlow()

    // Pagination
    private val _defaultPageSize = MutableStateFlow(prefs.getInt("default_page_size", 10))
    val defaultPageSize: StateFlow<Int> = _defaultPageSize.asStateFlow()

    // Inventory Password Lock
    private val _isInventoryLockEnabled = MutableStateFlow(prefs.getBoolean("inventory_lock_enabled", true))
    val isInventoryLockEnabled: StateFlow<Boolean> = _isInventoryLockEnabled.asStateFlow()

    private val _inventoryPassword = MutableStateFlow(prefs.getString("inventory_password", "1234") ?: "1234")
    val inventoryPassword: StateFlow<String> = _inventoryPassword.asStateFlow()

    private val _isInventoryUnlocked = MutableStateFlow(false)
    val isInventoryUnlocked: StateFlow<Boolean> = _isInventoryUnlocked.asStateFlow()

    // Data from Room
    val rawProducts: StateFlow<List<Product>> = repository.allProducts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val categories: StateFlow<List<Category>> = repository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val sales: StateFlow<List<Sale>> = repository.allSales
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSaleItems: StateFlow<List<com.example.pos.data.entity.SaleItem>> = repository.allSaleItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Search and Filter State
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategoryId = MutableStateFlow<Long?>(null)
    val selectedCategoryId: StateFlow<Long?> = _selectedCategoryId.asStateFlow()

    // Filtered Products
    val products: StateFlow<List<Product>> = combine(
        rawProducts,
        _searchQuery,
        _selectedCategoryId
    ) { allProducts, query, catId ->
        allProducts.filter { product ->
            val matchesQuery = query.isBlank() ||
                    product.name.contains(query, ignoreCase = true) ||
                    product.barcode.contains(query, ignoreCase = true)
            val matchesCat = catId == null || product.categoryId == catId
            matchesQuery && matchesCat
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Cart State
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _discountPercent = MutableStateFlow(0.0)
    val discountPercent: StateFlow<Double> = _discountPercent.asStateFlow()

    private val _taxPercent = MutableStateFlow(0.0)
    val taxPercent: StateFlow<Double> = _taxPercent.asStateFlow()

    val cartSummary: StateFlow<CartSummary> = combine(
        _cartItems,
        _discountPercent,
        _taxPercent
    ) { items, discount, tax ->
        val totalCount = items.sumOf { it.quantity }
        val subtotal = items.sumOf { it.subtotal }
        val discountVal = subtotal * (discount / 100.0)
        val afterDiscount = subtotal - discountVal
        val taxVal = afterDiscount * (tax / 100.0)
        val grandTotal = afterDiscount + taxVal
        CartSummary(
            totalItems = totalCount,
            subtotal = subtotal,
            tax = taxVal,
            discount = discountVal,
            grandTotal = grandTotal
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CartSummary())

    // Last completed sale for receipt dialog
    private val _lastCompletedSale = MutableStateFlow<Pair<Sale, List<CartItem>>?>(null)
    val lastCompletedSale: StateFlow<Pair<Sale, List<CartItem>>?> = _lastCompletedSale.asStateFlow()

    // Import CSV state
    private val _importResult = MutableStateFlow<ImportResult?>(null)
    val importResult: StateFlow<ImportResult?> = _importResult.asStateFlow()

    // Report Period Filter
    private val _reportPeriod = MutableStateFlow(ReportPeriod.TODAY)
    val reportPeriod: StateFlow<ReportPeriod> = _reportPeriod.asStateFlow()

    val reportSummary: StateFlow<ReportSummary> = combine(
        sales,
        _reportPeriod
    ) { allSales, period ->
        val filtered = filterSalesByPeriod(allSales, period)
        val totalRev = filtered.sumOf { it.grandTotal }
        val count = filtered.size
        val avg = if (count > 0) totalRev / count else 0.0
        // Estimated profit based on standard margin
        val estimatedProfit = filtered.sumOf { it.grandTotal - (it.subtotal * 0.75) }

        ReportSummary(
            totalSalesCount = count,
            totalRevenue = totalRev,
            totalProfit = estimatedProfit,
            averageOrderValue = avg,
            filteredSales = filtered
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReportSummary())

    // Settings actions
    fun setLanguage(language: AppLanguage) {
        _appLanguage.value = language
        prefs.edit().putString("language", language.code).apply()
    }

    fun setThemePreset(preset: com.example.ui.theme.AppThemePreset) {
        _themePreset.value = preset
        prefs.edit().putString("theme_preset", preset.id).apply()
    }

    fun setDarkModePreference(pref: com.example.ui.theme.DarkModePreference) {
        _darkModePreference.value = pref
        prefs.edit().putString("dark_mode_pref", pref.id).apply()
    }

    fun setDefaultPageSize(size: Int) {
        _defaultPageSize.value = size
        prefs.edit().putInt("default_page_size", size).apply()
    }

    fun updateStoreSettings(name: String, phone: String, footer: String) {
        _storeName.value = name
        _storePhone.value = phone
        _receiptFooter.value = footer
        prefs.edit()
            .putString("store_name", name)
            .putString("store_phone", phone)
            .putString("receipt_footer", footer)
            .apply()
    }

    // Password & Lock Management
    fun setInventoryLockEnabled(enabled: Boolean) {
        _isInventoryLockEnabled.value = enabled
        prefs.edit().putBoolean("inventory_lock_enabled", enabled).apply()
        if (!enabled) {
            _isInventoryUnlocked.value = true
        } else {
            _isInventoryUnlocked.value = false
        }
    }

    fun updateInventoryPassword(newPass: String) {
        _inventoryPassword.value = newPass
        prefs.edit().putString("inventory_password", newPass).apply()
    }

    fun unlockInventory(password: String): Boolean {
        if (!_isInventoryLockEnabled.value || password == _inventoryPassword.value) {
            _isInventoryUnlocked.value = true
            return true
        }
        return false
    }

    fun lockInventory() {
        if (_isInventoryLockEnabled.value) {
            _isInventoryUnlocked.value = false
        }
    }

    // Search and Filter
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(categoryId: Long?) {
        _selectedCategoryId.value = categoryId
    }

    // Cart Operations
    fun addToCart(product: Product) {
        val current = _cartItems.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == product.id }
        if (index != -1) {
            val existing = current[index]
            current[index] = existing.copy(quantity = existing.quantity + 1)
        } else {
            current.add(CartItem(product = product, quantity = 1))
        }
        _cartItems.value = current
    }

    fun updateCartQuantity(productId: Long, newQuantity: Int) {
        if (newQuantity <= 0) {
            removeFromCart(productId)
            return
        }
        val current = _cartItems.value.toMutableList()
        val index = current.indexOfFirst { it.product.id == productId }
        if (index != -1) {
            current[index] = current[index].copy(quantity = newQuantity)
            _cartItems.value = current
        }
    }

    fun removeFromCart(productId: Long) {
        _cartItems.value = _cartItems.value.filter { it.product.id != productId }
    }

    fun clearCart() {
        _cartItems.value = emptyList()
        _discountPercent.value = 0.0
        _taxPercent.value = 0.0
    }

    fun setDiscountPercent(percent: Double) {
        _discountPercent.value = percent
    }

    fun setTaxPercent(percent: Double) {
        _taxPercent.value = percent
    }

    fun processCheckout(
        paymentMethod: String,
        customerName: String = "",
        notes: String = "",
        onSuccess: (Sale) -> Unit
    ) {
        val currentCart = _cartItems.value
        if (currentCart.isEmpty()) return

        val summary = cartSummary.value
        val invoiceNo = "INV-" + SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())

        val sale = Sale(
            invoiceNumber = invoiceNo,
            timestamp = System.currentTimeMillis(),
            subtotal = summary.subtotal,
            taxAmount = summary.tax,
            discountAmount = summary.discount,
            grandTotal = summary.grandTotal,
            paymentMethod = paymentMethod,
            customerName = customerName,
            notes = notes
        )

        viewModelScope.launch {
            repository.completeSale(sale, currentCart)
            _lastCompletedSale.value = Pair(sale, currentCart)
            clearCart()
            onSuccess(sale)
        }
    }

    fun dismissReceipt() {
        _lastCompletedSale.value = null
    }

    // Product CRUD
    fun saveProduct(product: Product, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            if (product.id == 0L) {
                repository.insertProduct(product)
            } else {
                repository.updateProduct(product)
            }
            onComplete()
        }
    }

    fun deleteProduct(product: Product) {
        viewModelScope.launch {
            repository.deleteProduct(product)
        }
    }

    // Category CRUD
    fun saveCategory(category: Category) {
        viewModelScope.launch {
            if (category.id == 0L) {
                repository.insertCategory(category)
            } else {
                repository.updateCategory(category)
            }
        }
    }

    fun deleteCategory(category: Category) {
        viewModelScope.launch {
            repository.deleteCategory(category)
        }
    }

    // Reports
    fun setReportPeriod(period: ReportPeriod) {
        _reportPeriod.value = period
    }

    private fun filterSalesByPeriod(salesList: List<Sale>, period: ReportPeriod): List<Sale> {
        val calendar = Calendar.getInstance()
        val now = System.currentTimeMillis()

        return when (period) {
            ReportPeriod.TODAY -> {
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val startOfDay = calendar.timeInMillis
                salesList.filter { it.timestamp >= startOfDay }
            }
            ReportPeriod.YESTERDAY -> {
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                calendar.set(Calendar.MILLISECOND, 0)
                val startOfToday = calendar.timeInMillis
                calendar.add(Calendar.DAY_OF_YEAR, -1)
                val startOfYesterday = calendar.timeInMillis
                salesList.filter { it.timestamp in startOfYesterday until startOfToday }
            }
            ReportPeriod.THIS_WEEK -> {
                calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                val startOfWeek = calendar.timeInMillis
                salesList.filter { it.timestamp >= startOfWeek }
            }
            ReportPeriod.THIS_MONTH -> {
                calendar.set(Calendar.DAY_OF_MONTH, 1)
                calendar.set(Calendar.HOUR_OF_DAY, 0)
                calendar.set(Calendar.MINUTE, 0)
                calendar.set(Calendar.SECOND, 0)
                val startOfMonth = calendar.timeInMillis
                salesList.filter { it.timestamp >= startOfMonth }
            }
            ReportPeriod.ALL_TIME -> salesList
        }
    }

    // CSV Import
    fun importFileFromUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            val result = ExcelCsvParser.parseCsvFromUri(context, uri, categories.value)
            if (result.importedProducts.isNotEmpty()) {
                repository.insertProducts(result.importedProducts)
            }
            _importResult.value = result
        }
    }

    fun clearImportResult() {
        _importResult.value = null
    }
}

package com.example.pos.util

object Strings {
    fun getAppName(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "PyaeWa Mobile POS"
        AppLanguage.MYANMAR -> "ပြည်ဝ မိုဘိုင်း POS"
    }

    fun getPos(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "POS"
        AppLanguage.MYANMAR -> "အရောင်း"
    }

    fun getInventory(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Inventory"
        AppLanguage.MYANMAR -> "ကုန်ပစ္စည်းစာရင်း"
    }

    fun getCategories(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Categories"
        AppLanguage.MYANMAR -> "အမျိုးအစားများ"
    }

    fun getReports(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Reports"
        AppLanguage.MYANMAR -> "အစီရင်ခံစာ"
    }

    fun getRepairs(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Repairs"
        AppLanguage.MYANMAR -> "ပြင်ဆင်မှုများ"
    }

    fun getSettings(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Settings"
        AppLanguage.MYANMAR -> "ဆက်တင်များ"
    }

    fun getSearch(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Search..."
        AppLanguage.MYANMAR -> "ရှာဖွေရန်..."
    }

    fun getAll(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "All"
        AppLanguage.MYANMAR -> "အားလုံး"
    }

    fun getAddToCart(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Add to Cart"
        AppLanguage.MYANMAR -> "ခြင်းထဲထည့်ရန်"
    }

    fun getCart(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Cart"
        AppLanguage.MYANMAR -> "ဈေးခြင်း"
    }

    fun getCheckout(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Checkout"
        AppLanguage.MYANMAR -> "ငွေရှင်းရန်"
    }

    fun getTotal(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Total"
        AppLanguage.MYANMAR -> "စုစုပေါင်း"
    }

    fun getSubtotal(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Subtotal"
        AppLanguage.MYANMAR -> "ကျသင့်ငွေ"
    }

    fun getAddProduct(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Add Item"
        AppLanguage.MYANMAR -> "ပစ္စည်းအသစ်ထည့်ရန်"
    }

    fun getEditProduct(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Edit Item"
        AppLanguage.MYANMAR -> "ပစ္စည်းပြင်ဆင်ရန်"
    }

    fun getDelete(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Delete"
        AppLanguage.MYANMAR -> "ဖျက်မည်"
    }

    fun getSave(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Save"
        AppLanguage.MYANMAR -> "သိမ်းမည်"
    }

    fun getCancel(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Cancel"
        AppLanguage.MYANMAR -> "မလုပ်တော့ပါ"
    }

    fun getConfirm(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Confirm"
        AppLanguage.MYANMAR -> "အတည်ပြုသည်"
    }

    fun getExportCsv(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Export CSV"
        AppLanguage.MYANMAR -> "CSV ထုတ်ယူရန်"
    }

    fun getImportCsv(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Import CSV"
        AppLanguage.MYANMAR -> "CSV သွင်းရန်"
    }

    fun getExportCsvSuccess(lang: AppLanguage, filename: String) = when (lang) {
        AppLanguage.ENGLISH -> "Exported successfully: $filename"
        AppLanguage.MYANMAR -> "အောင်မြင်စွာ ထုတ်ယူပြီးပါပြီ: $filename"
    }

    fun getExportCsvError(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Failed to export CSV file"
        AppLanguage.MYANMAR -> "CSV ထုတ်ယူရာတွင် အမှားဖြစ်ပေါ်ခဲ့သည်"
    }

    fun getPasswordProtected(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Password Protected"
        AppLanguage.MYANMAR -> "စကားဝှက်ဖြင့် ကာကွယ်ထားပါသည်"
    }

    fun getEnterPassword(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Enter Password"
        AppLanguage.MYANMAR -> "စကားဝှက် ရိုက်ထည့်ပါ"
    }

    fun getUnlock(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Unlock"
        AppLanguage.MYANMAR -> "ဖွင့်မည်"
    }

    fun getIncorrectPassword(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Incorrect password. Try again."
        AppLanguage.MYANMAR -> "စကားဝှက် မှားယွင်းနေပါသည်။ ထပ်မံကြိုးစားပါ။"
    }

    fun getLockInventory(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Lock Inventory"
        AppLanguage.MYANMAR -> "စာရင်းကို သော့ခတ်မည်"
    }

    fun getInventoryLockedMsg(lang: AppLanguage) = when (lang) {
        AppLanguage.ENGLISH -> "Inventory is locked. Please enter your password to access."
        AppLanguage.MYANMAR -> "ကုန်ပစ္စည်းစာရင်းကို သော့ခတ်ထားပါသည်။ ဝင်ရောက်ရန် စကားဝှက် ရိုက်ထည့်ပါ။"
    }
}

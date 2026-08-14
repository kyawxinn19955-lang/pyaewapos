package com.example.pos.util

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.pos.data.entity.Sale
import com.example.pos.data.entity.SaleItem
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReceiptPdfPrinter {

    /**
     * Prints the receipt using Android's native PrintManager.
     * This opens the system print dialogue where users can print directly to thermal printers,
     * WiFi/Bluetooth printers, or "Save as PDF".
     */
    fun printReceipt(
        context: Context,
        sale: Sale,
        items: List<SaleItem>,
        storeName: String,
        storePhone: String,
        storeFooter: String
    ) {
        try {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            if (printManager == null) {
                Toast.makeText(context, "Print service is not available on this device", Toast.LENGTH_LONG).show()
                return
            }

            val jobName = "Voucher_${sale.invoiceNumber}"
            val printAdapter = object : PrintDocumentAdapter() {
                private var mPdfDocument: PdfDocument? = null

                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes?,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback?,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback?.onLayoutCancelled()
                        return
                    }

                    val info = PrintDocumentInfo.Builder("${sale.invoiceNumber}.pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(1)
                        .build()

                    callback?.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor?,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback?.onWriteCancelled()
                        return
                    }

                    val pdfDoc = createPdfDocument(sale, items, storeName, storePhone, storeFooter)
                    try {
                        FileOutputStream(destination?.fileDescriptor).use { output ->
                            pdfDoc.writeTo(output)
                        }
                        callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback?.onWriteFailed(e.message)
                    } finally {
                        pdfDoc.close()
                    }
                }
            }

            val printAttributes = PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A5)
                .setColorMode(PrintAttributes.COLOR_MODE_MONOCHROME)
                .build()

            printManager.print(jobName, printAdapter, printAttributes)
        } catch (e: Exception) {
            Toast.makeText(context, "Print error: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Generates a PDF file in the app cache and opens the system Share Sheet.
     */
    fun shareReceiptPdf(
        context: Context,
        sale: Sale,
        items: List<SaleItem>,
        storeName: String,
        storePhone: String,
        storeFooter: String
    ) {
        val pdfFile = generatePdfFile(context, sale, items, storeName, storePhone, storeFooter)
        if (pdfFile == null || !pdfFile.exists()) {
            Toast.makeText(context, "Could not generate PDF", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )

            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "Voucher ${sale.invoiceNumber} - $storeName")
                putExtra(Intent.EXTRA_TEXT, "Sales Voucher: ${sale.invoiceNumber}\nTotal: ${CurrencyFormatter.format(sale.grandTotal)}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }

            context.startActivity(Intent.createChooser(shareIntent, "Share Voucher PDF"))
        } catch (e: Exception) {
            Toast.makeText(context, "Failed to share PDF: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Generates and writes the PDF file to internal storage / cache.
     */
    fun generatePdfFile(
        context: Context,
        sale: Sale,
        items: List<SaleItem>,
        storeName: String,
        storePhone: String,
        storeFooter: String
    ): File? {
        val pdfDoc = createPdfDocument(sale, items, storeName, storePhone, storeFooter)
        val file = File(context.cacheDir, "Voucher_${sale.invoiceNumber}.pdf")

        return try {
            FileOutputStream(file).use { out ->
                pdfDoc.writeTo(out)
            }
            pdfDoc.close()
            file
        } catch (e: Exception) {
            pdfDoc.close()
            null
        }
    }

    private fun createPdfDocument(
        sale: Sale,
        items: List<SaleItem>,
        storeName: String,
        storePhone: String,
        storeFooter: String
    ): PdfDocument {
        val pdfDocument = PdfDocument()

        val pageWidth = 400
        val baseHeight = 440
        val itemsHeight = items.size * 36
        val pageHeight = (baseHeight + itemsHeight).coerceAtLeast(600)

        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = pdfDocument.startPage(pageInfo)
        val canvas: Canvas = page.canvas

        // Paint configurations
        val titlePaint = Paint().apply {
            color = Color.BLACK
            textSize = 18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val subTitlePaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 11f
            textAlign = Paint.Align.CENTER
        }

        val headerPaint = Paint().apply {
            color = Color.BLACK
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val bodyPaint = Paint().apply {
            color = Color.BLACK
            textSize = 11f
            typeface = Typeface.DEFAULT
        }

        val boldBodyPaint = Paint().apply {
            color = Color.BLACK
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val totalTitlePaint = Paint().apply {
            color = Color.BLACK
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }

        val totalValuePaint = Paint().apply {
            color = Color.BLACK
            textSize = 15f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }

        val linePaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 1f
        }

        val dashedLinePaint = Paint().apply {
            color = Color.GRAY
            strokeWidth = 1.2f
        }

        var y = 36f
        val centerX = pageWidth / 2f
        val leftMargin = 24f
        val rightMargin = pageWidth - 24f

        // 1. Store Header
        canvas.drawText(storeName, centerX, y, titlePaint)
        y += 18f

        if (storePhone.isNotBlank()) {
            canvas.drawText("Phone: $storePhone", centerX, y, subTitlePaint)
            y += 16f
        }

        canvas.drawText("SALES VOUCHER", centerX, y, boldBodyPaint.apply { textAlign = Paint.Align.CENTER })
        boldBodyPaint.textAlign = Paint.Align.LEFT
        y += 16f

        // Divider
        canvas.drawLine(leftMargin, y, rightMargin, y, linePaint)
        y += 18f

        // 2. Invoice Meta Info
        val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date(sale.timestamp))
        canvas.drawText("Invoice: ${sale.invoiceNumber}", leftMargin, y, boldBodyPaint)
        y += 16f
        canvas.drawText("Date: $dateStr", leftMargin, y, bodyPaint)
        y += 16f

        if (sale.customerName.isNotBlank()) {
            canvas.drawText("Customer: ${sale.customerName}", leftMargin, y, bodyPaint)
            y += 16f
        }

        canvas.drawText("Payment: ${sale.paymentMethod}", leftMargin, y, bodyPaint)
        y += 18f

        // Divider before item list
        canvas.drawLine(leftMargin, y, rightMargin, y, dashedLinePaint)
        y += 16f

        // 3. Table Column Headers
        canvas.drawText("ITEM / DESCRIPTION", leftMargin, y, headerPaint)
        val rightHeaderPaint = Paint(headerPaint).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("AMOUNT", rightMargin, y, rightHeaderPaint)
        y += 12f
        canvas.drawLine(leftMargin, y, rightMargin, y, linePaint)
        y += 16f

        // 4. Items List
        val rightAlignBody = Paint(bodyPaint).apply { textAlign = Paint.Align.RIGHT }
        val rightAlignBold = Paint(boldBodyPaint).apply { textAlign = Paint.Align.RIGHT }

        items.forEach { item ->
            // Item Name
            val displayName = if (item.productName.length > 28) item.productName.take(26) + "..." else item.productName
            canvas.drawText(displayName, leftMargin, y, boldBodyPaint)
            // Subtotal
            canvas.drawText(CurrencyFormatter.format(item.subtotal), rightMargin, y, rightAlignBold)
            y += 14f

            // Qty x Unit price
            val qtyDetails = "${item.quantity} x ${CurrencyFormatter.format(item.unitPrice)}"
            canvas.drawText(qtyDetails, leftMargin + 8f, y, bodyPaint)
            y += 18f
        }

        // Divider before totals
        canvas.drawLine(leftMargin, y, rightMargin, y, dashedLinePaint)
        y += 18f

        // 5. Totals
        if (sale.discountAmount > 0 || sale.taxAmount > 0) {
            canvas.drawText("Subtotal", leftMargin, y, bodyPaint)
            canvas.drawText(CurrencyFormatter.format(sale.subtotal), rightMargin, y, rightAlignBody)
            y += 16f

            if (sale.discountAmount > 0) {
                canvas.drawText("Discount", leftMargin, y, bodyPaint)
                canvas.drawText("-${CurrencyFormatter.format(sale.discountAmount)}", rightMargin, y, rightAlignBody)
                y += 16f
            }

            if (sale.taxAmount > 0) {
                canvas.drawText("Tax", leftMargin, y, bodyPaint)
                canvas.drawText("+${CurrencyFormatter.format(sale.taxAmount)}", rightMargin, y, rightAlignBody)
                y += 16f
            }

            canvas.drawLine(leftMargin, y, rightMargin, y, linePaint)
            y += 16f
        }

        // Grand Total
        canvas.drawText("TOTAL AMOUNT", leftMargin, y, totalTitlePaint)
        canvas.drawText(CurrencyFormatter.format(sale.grandTotal), rightMargin, y, totalValuePaint)
        y += 24f

        canvas.drawLine(leftMargin, y, rightMargin, y, dashedLinePaint)
        y += 20f

        // 6. Notes if present
        if (sale.notes.isNotBlank()) {
            canvas.drawText("Remarks: ${sale.notes}", leftMargin, y, bodyPaint)
            y += 18f
        }

        // 7. Footer message
        if (storeFooter.isNotBlank()) {
            val footerPaint = Paint().apply {
                color = Color.DKGRAY
                textSize = 10f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(storeFooter, centerX, y, footerPaint)
            y += 16f
        }

        canvas.drawText("Powered by PyaeWa POS", centerX, y, Paint().apply {
            color = Color.GRAY
            textSize = 9f
            textAlign = Paint.Align.CENTER
        })

        pdfDocument.finishPage(page)
        return pdfDocument
    }
}

package com.example.util.pdf

import android.content.Context
import android.content.Intent
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import com.example.data.ProposalEntity
import com.example.data.SchemeType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream

object ExGratiaPdfGenerator {

    suspend fun generateBundledPdf(
        context: Context,
        proposal: ProposalEntity
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val helper = PdfCanvasHelper(context)
            val pdf = PdfDocument()
            try {
                when (proposal.scheme) {
                    SchemeType.SHEEP_GOAT -> SheepGoatPdfRenderer.render(helper, pdf, proposal)
                    SchemeType.CATTLE -> CattlePdfRenderer.render(helper, pdf, proposal)
                }

                val outDir = File(context.filesDir, "pdfs").apply { if (!exists()) mkdirs() }
                val safeName = proposal.beneficiaryName
                    .replace(Regex("[^a-zA-Z0-9\\u0C80-\\u0CFF]+"), "_")
                    .trim('_')
                    .take(24)
                    .ifBlank { "claim" }
                val schemeTag = if (proposal.scheme == SchemeType.CATTLE) "Cattle" else "SheepGoat"
                val outFile = File(outDir, "ExGratia_${schemeTag}_${safeName}_${proposal.localId.take(6)}.pdf")

                FileOutputStream(outFile).use { stream ->
                    pdf.writeTo(stream)
                }
                outFile
            } finally {
                pdf.close()
            }
        }
    }

    fun getShareUri(context: Context, file: File): Uri =
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    fun openPdf(context: Context, file: File) {
        val uri = getShareUri(context, file)
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Open Ex-Gratia PDF"))
        }.onFailure {
            sharePdf(context, file)
        }
    }

    fun sharePdf(context: Context, file: File) {
        val uri = getShareUri(context, file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, file.nameWithoutExtension)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(Intent.createChooser(intent, "Share Ex-Gratia Proposal PDF"))
    }

    fun printPdf(context: Context, file: File) {
        val printManager = context.getSystemService(PrintManager::class.java) ?: return
        val adapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                val info = PrintDocumentInfo.Builder(file.name)
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>?,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                runCatching {
                    FileInputStream(file).use { input ->
                        FileOutputStream(destination.fileDescriptor).use { output ->
                            input.copyTo(output)
                        }
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                }.onFailure { e ->
                    callback.onWriteFailed(e.message)
                }
            }
        }
        val attrs = PrintAttributes.Builder()
            .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
            .build()
        printManager.print(file.nameWithoutExtension, adapter, attrs)
    }
}

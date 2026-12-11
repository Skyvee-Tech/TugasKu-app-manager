package com.tugasku.app.data.krs

import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import java.io.InputStream

// Ekstraksi teks lokal. Tidak ada file sementara atau unggahan ke server.
object KrsPdfReader {
    fun readText(input: InputStream): String = PDDocument.load(input).use { document ->
        PDFTextStripper().apply { sortByPosition = true }.getText(document)
    }
}

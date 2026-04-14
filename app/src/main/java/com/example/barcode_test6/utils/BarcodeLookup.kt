package com.example.barcode_test6.utils

import android.content.Context
import com.example.barcode_test6.R
import java.io.BufferedReader
import java.io.InputStreamReader


// checks if a barcode is part of the csv file
fun getFoodNameFromCsv(context: Context, barcode: String): String? {
    try {
        val inputStream = context.resources.openRawResource(R.raw.barcodes)
        val reader = BufferedReader(InputStreamReader(inputStream))
        reader.useLines { lines ->
            for (line in lines) {
                val parts = line.split(",", limit = 2)
                if (parts.size == 2 && parts[0].trim() == barcode) {
                    return parts[1].trim()
                }
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
    return null
}

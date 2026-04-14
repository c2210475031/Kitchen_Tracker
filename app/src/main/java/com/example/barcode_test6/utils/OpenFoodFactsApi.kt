package com.example.barcode_test6.utils

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL


// with context allows the app to interupt the call
// calls the openfoodfacts webservice to get the product name based on the barcode
suspend fun fetchProductNameFromAPI(barcode: String): String? {
    return withContext(Dispatchers.IO) {
        try {
            val url = "https://world.openfoodfacts.org/api/v0/product/$barcode.json"
            val response = URL(url).readText()
            val json = JSONObject(response)
            if (json.optInt("status") == 1) {
                val product = json.getJSONObject("product")
                return@withContext product.optString("product_name").takeIf { it.isNotBlank() }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        null
    }
}

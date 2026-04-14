package com.example.barcode_test6.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.barcode_test6.model.BarcodePair
import com.example.barcode_test6.utils.fetchProductNameFromAPI
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import kotlinx.coroutines.launch

@Composable
fun BarcodeTab(
    barcodePairs: List<BarcodePair>,
    onAddBarcodePair: (String, String) -> Unit,
    onDeleteBarcodePair: (BarcodePair) -> Unit
) {
    var newBarcode by remember { mutableStateOf("") }
    var newFoodName by remember { mutableStateOf("") }
    val context = LocalContext.current
    val scanner = remember { GmsBarcodeScanning.getClient(context) }
    val coroutineScope = rememberCoroutineScope()
    var isSearching by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = newBarcode,
                onValueChange = { newBarcode = it },
                label = { Text("Barcode") },
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    // run the scanner
                    // first try to find the corresponding food name in the csv file
                    // second try to find the corresponding food name in the API

                    scanner.startScan().addOnSuccessListener { barcode ->
                        barcode.rawValue?.let { scannedValue ->
                            newBarcode = scannedValue
                            val csvName = com.example.barcode_test6.utils.getFoodNameFromCsv(context, scannedValue)
                            if (csvName != null) {
                                newFoodName = csvName
                                android.widget.Toast.makeText(context, "Data retrieved from .csv.", android.widget.Toast.LENGTH_LONG).show()
                            } else {
                                coroutineScope.launch {
                                    isSearching = true
                                    val apiName = fetchProductNameFromAPI(scannedValue)
                                    if (apiName != null) {
                                        newFoodName = apiName
                                        android.widget.Toast.makeText(context, "Data retrieved from API.", android.widget.Toast.LENGTH_LONG).show()
                                    }
                                    isSearching = false
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text("Scan")
            }
        }

        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = newFoodName,
                onValueChange = { newFoodName = it },

                label = { Text(if (isSearching) "Retriving..." else "Food Name") },
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    // store the pair
                    // numeric item names are blocked
                    if (newBarcode.isNotBlank() && newFoodName.isNotBlank()) {
                        val trimmedFoodName = newFoodName.trim()
                        if (trimmedFoodName.all { it.isDigit() }) {
                            android.widget.Toast.makeText(context, "Food names cannot consist purely of numbers.", android.widget.Toast.LENGTH_LONG).show()
                        } else {
                            onAddBarcodePair(newBarcode.trim(), trimmedFoodName)
                            newBarcode = ""
                            newFoodName = ""
                            android.widget.Toast.makeText(context, "Pair added to barcodes.", android.widget.Toast.LENGTH_LONG).show()
                        }
                    }
                },
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text("Add")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn {
            items(barcodePairs) { pair ->
                Row(
                    modifier= Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "Barcode: ${pair.barcode} -> " +
                            "${pair.foodName}", modifier = Modifier.weight(1f))
                    Button(onClick = { onDeleteBarcodePair(pair)})  {
                        Text("Delete")
                    }
                }
            }
        }
    }
}

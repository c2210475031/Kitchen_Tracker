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
import com.example.barcode_test6.model.FoodItem
import com.example.barcode_test6.utils.fetchProductNameFromAPI
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import kotlinx.coroutines.launch

@Composable
fun InventoryTab(
    foodItems: List<FoodItem>,
    barcodePairs: List<BarcodePair>,
    onAddFoodItem: (String, Int) -> Unit,
    onRemoveFoodItem: (String, Int) -> Unit,
    onDeleteFoodItem: (FoodItem) -> Unit,
    onAddBarcodePair: (String, String) -> Unit
) {
    var newName by remember { mutableStateOf("") }
    var newQuantity by remember { mutableStateOf("") }
    val context = LocalContext.current
    val scanner = remember { GmsBarcodeScanning.getClient(context) }
    val coroutineScope = rememberCoroutineScope()
    var isSearching by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = newName,
                onValueChange = { newName = it },
                label = { Text(if (isSearching) "Searching API..." else "Name or Barcode") },
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    // run the scanner
                    // first test if the result is part of the barcodes + item pairs
                    // second try to find the corresponding food name in the csv file and if so add it the barcode + item pairs
                    // third try to find the corresponding food name in the API and if so add it the barcode + item pairs
                    scanner.startScan().addOnSuccessListener { barcode ->
                        barcode.rawValue?.let { scannedValue ->
                            val mapped = barcodePairs.find { it.barcode == scannedValue }
                            if (mapped != null) {
                                newName = mapped.foodName
                            } else {
                                val csvName = com.example.barcode_test6.utils.getFoodNameFromCsv(context, scannedValue)
                                if (csvName != null) {
                                    newName = csvName
                                    onAddBarcodePair(scannedValue, csvName)
                                    android.widget.Toast.makeText(context, "Pair from .csv added to barcodes.", android.widget.Toast.LENGTH_LONG).show()
                                } else {
                                    newName = scannedValue
                                    coroutineScope.launch {
                                        isSearching = true
                                        val apiName = fetchProductNameFromAPI(scannedValue)
                                        if (apiName != null) {
                                            newName = apiName
                                            onAddBarcodePair(scannedValue, apiName)
                                            android.widget.Toast.makeText(context, "Pair from API added to barcodes.", android.widget.Toast.LENGTH_LONG).show()
                                        }
                                        isSearching = false
                                    }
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
                value = newQuantity,
                onValueChange = { newQuantity = it },
                label = { Text("Qty") },
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    val qty = newQuantity.toIntOrNull() ?: 1
                    if (newName.isNotBlank()) {
                        val input = newName.trim()

                        // if the input is a barcode, try to find the corresponding food name in the csv file and if so add it to the inventory of items and the barcode + item pairs
                        // if the input is purely numerical and not in the pairs or the .csv numeric names are blocked
                        // if it is a pure text name just add it to the inventory
                        val mappedName = barcodePairs.find { it.barcode == input }?.foodName 
                            ?: com.example.barcode_test6.utils.getFoodNameFromCsv(context, input)?.also {
                                onAddBarcodePair(input, it)
                                //android.widget.Toast.makeText(context, "Pair from .csv added to barcodes.", android.widget.Toast.LENGTH_LONG).show()
                            }
                            ?: input
                        if (mappedName.all { it.isDigit() }) {
                            android.widget.Toast.makeText(context, "Food names cannot consist purely of numbers.", android.widget.Toast.LENGTH_LONG).show()
                        } else {
                            onAddFoodItem(mappedName, qty)
                            newName = ""
                            newQuantity = ""
                            android.widget.Toast.makeText(context, "Item added to inventory.", android.widget.Toast.LENGTH_LONG).show()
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
            items(foodItems) { item ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(text = "${item.name} (Qty: ${item.quantity})", modifier = Modifier.weight(1f))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Button(onClick = { onAddFoodItem(item.name, 1) }) {
                            Text("+")
                        }
                        Button(onClick = { onRemoveFoodItem(item.name, 1) }) {
                            Text("-")
                        }
                        Button(onClick = { onDeleteFoodItem(item) }) {
                            Text("Delete")
                        }
                    }
                }
            }
        }
    }
}

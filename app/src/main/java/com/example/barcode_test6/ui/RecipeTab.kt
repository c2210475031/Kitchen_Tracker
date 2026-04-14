package com.example.barcode_test6.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.barcode_test6.model.BarcodePair
import com.example.barcode_test6.model.FoodItem
import com.example.barcode_test6.model.Recipe

import androidx.compose.ui.platform.LocalContext
import com.example.barcode_test6.utils.fetchProductNameFromAPI
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import kotlinx.coroutines.launch

@Composable
fun RecipeTab(
    foodItems: List<FoodItem>,
    barcodePairs: List<BarcodePair>,
    recipes: List<Recipe>,
    onAddRecipe: (Recipe) -> Unit,
    onDeleteRecipe: (Recipe) -> Unit,
    onAddBarcodePair: (String, String) -> Unit
) {
    var recipeName by remember { mutableStateOf("") }
    var draftIngredients by remember { mutableStateOf(listOf<FoodItem>()) }
    
    var newIngredientName by remember { mutableStateOf("") }
    var newIngredientQty by remember { mutableStateOf("") }

    val knownFoods = remember(foodItems, barcodePairs) {
        (foodItems.map { it.name } + barcodePairs.map { it.foodName }).distinct().sorted()
    }
    var expanded by remember { mutableStateOf(false) }
    val filteredFoods = knownFoods.filter { 
        it.contains(newIngredientName, ignoreCase = true) && !it.equals(newIngredientName, ignoreCase = true) 
    }
    
    val context = LocalContext.current
    val scanner = remember { GmsBarcodeScanning.getClient(context) }
    val coroutineScope = rememberCoroutineScope()
    var isSearching by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Create Recipe", style = MaterialTheme.typography.titleMedium)
        OutlinedTextField(
            value = recipeName,
            onValueChange = { recipeName = it },
            label = { Text("Recipe Name") },
            modifier = Modifier.fillMaxWidth()
        )
        
        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(modifier = Modifier.weight(1f)) {
                OutlinedTextField(
                    value = newIngredientName,
                    onValueChange = { 
                        newIngredientName = it
                        expanded = true
                    },
                    label = { Text(if (isSearching) "Searching API..." else "Ingredient or Barcode") },
                    modifier = Modifier.fillMaxWidth()
                )
                DropdownMenu(
                    expanded = expanded && filteredFoods.isNotEmpty() && newIngredientName.isNotBlank(),
                    onDismissRequest = { expanded = false },
                    properties = androidx.compose.ui.window.PopupProperties(focusable = false)
                ) {
                    filteredFoods.forEach { foodName ->
                        DropdownMenuItem(
                            text = { Text(foodName) },
                            onClick = {
                                newIngredientName = foodName
                                expanded = false
                            }
                        )
                    }
                }
            }
            Button(
                onClick = {
                    scanner.startScan().addOnSuccessListener { barcode ->
                        barcode.rawValue?.let { scannedValue ->
                            val mapped = barcodePairs.find { it.barcode == scannedValue }
                            if (mapped != null) {
                                newIngredientName = mapped.foodName
                            } else {
                                val csvName = com.example.barcode_test6.utils.getFoodNameFromCsv(context, scannedValue)
                                if (csvName != null) {
                                    newIngredientName = csvName
                                    onAddBarcodePair(scannedValue, csvName)
                                } else {
                                    newIngredientName = scannedValue
                                    coroutineScope.launch {
                                        isSearching = true
                                        val apiName = fetchProductNameFromAPI(scannedValue)
                                        if (apiName != null) {
                                            newIngredientName = apiName
                                            onAddBarcodePair(scannedValue, apiName)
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
                value = newIngredientQty,
                onValueChange = { newIngredientQty = it },
                label = { Text("Qty") },
                modifier = Modifier.weight(1f)
            )
            Button(
                onClick = {
                    val qty = newIngredientQty.toIntOrNull() ?: 1
                    if (newIngredientName.isNotBlank()) {
                        val input = newIngredientName.trim()
                        val mappedName = barcodePairs.find { it.barcode == input }?.foodName 
                            ?: com.example.barcode_test6.utils.getFoodNameFromCsv(context, input)?.also {
                                onAddBarcodePair(input, it)
                            }
                            ?: input
                        if (mappedName.all { it.isDigit() }) {
                            android.widget.Toast.makeText(context, "Food names cannot consist purely of numbers.", android.widget.Toast.LENGTH_SHORT).show()
                        } else {
                            val updated = draftIngredients.toMutableList()
                            updated.add(FoodItem(mappedName, qty))
                            draftIngredients = updated
                            newIngredientName = ""
                            newIngredientQty = ""
                        }
                    }
                },
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text("Add")
            }
        }
        
        if (draftIngredients.isNotEmpty()) {
            Text(
                "Ingredients: ${draftIngredients.joinToString { "${it.quantity}x ${it.name}" }}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 8.dp)
            )
            Button(
                onClick = {
                    if (recipeName.isNotBlank()) {
                        onAddRecipe(Recipe(recipeName, draftIngredients))
                        recipeName = ""
                        draftIngredients = emptyList()
                    }
                },
                modifier = Modifier.padding(top = 8.dp).fillMaxWidth()
            ) {
                Text("Save Recipe")
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))
        
        Text("Saved Recipes", style = MaterialTheme.typography.titleMedium)
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(recipes) { recipe ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text(recipe.name, style = MaterialTheme.typography.titleMedium)
                            Button(onClick = { onDeleteRecipe(recipe) }) {
                                Text("Delete")
                            }
                        }
                        
                        Text("Ingredients:", style = MaterialTheme.typography.bodySmall)
                        recipe.ingredients.forEach { ing ->
                            val availableQty = foodItems.find { it.name.equals(ing.name, ignoreCase = true) }?.quantity ?: 0
                            val hasEnough = availableQty >= ing.quantity
                            val color = if (hasEnough) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                            Text("- ${ing.quantity}x ${ing.name} (Have: $availableQty)", style = MaterialTheme.typography.bodySmall, color = color)
                        }
                        
                        val canMake = recipe.ingredients.all { ing -> 
                            val availableQty = foodItems.find { it.name.equals(ing.name, ignoreCase = true) }?.quantity ?: 0
                            availableQty >= ing.quantity
                        }
                        
                        Text(
                            text = if (canMake) "Status: Ready to make!" else "Status: Missing ingredients",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (canMake) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }
    }
}

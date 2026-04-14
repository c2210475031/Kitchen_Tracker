package com.example.barcode_test6.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.example.barcode_test6.model.BarcodePair
import com.example.barcode_test6.model.FoodItem
import com.example.barcode_test6.model.Recipe

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KitchenTrackerApp(
    foodItems: List<FoodItem>,
    barcodePairs: List<BarcodePair>,
    recipes: List<Recipe>,
    onAddFoodItem: (String, Int) -> Unit,
    onRemoveFoodItem: (String, Int) -> Unit,
    onDeleteFoodItem: (FoodItem) -> Unit,
    onAddBarcodePair: (String, String) -> Unit,
    onDeleteBarcodePair: (BarcodePair) -> Unit,
    onAddRecipe: (Recipe) -> Unit,
    onDeleteRecipe: (Recipe) -> Unit
) {

    var selectedTab by remember { mutableStateOf(0)} //Variable for tracking open tab

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Kitchen Tracker") })
        },
        bottomBar = {
            Column {
                TabRow(selectedTabIndex = selectedTab) {
                    Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Inventory") })
                    Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Barcodes") })
                    Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Recipes") })
                }
                Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
            }
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues)) {
            when (selectedTab) {
                0 -> InventoryTab(foodItems, barcodePairs, onAddFoodItem, onRemoveFoodItem, onDeleteFoodItem, onAddBarcodePair)
                1 -> BarcodeTab(barcodePairs, onAddBarcodePair, onDeleteBarcodePair)
                2 -> RecipeTab(foodItems, barcodePairs, recipes, onAddRecipe, onDeleteRecipe, onAddBarcodePair)
            }
        }
    }
}

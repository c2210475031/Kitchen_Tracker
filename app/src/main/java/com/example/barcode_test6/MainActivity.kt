package com.example.barcode_test6

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.barcode_test6.model.BarcodePair
import com.example.barcode_test6.model.FoodItem
import com.example.barcode_test6.model.Recipe
import com.example.barcode_test6.ui.KitchenTrackerApp
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("kitchen_tracker", Context.MODE_PRIVATE)
        val gson = Gson()
        
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var foodItems by remember { 
                        mutableStateOf(loadFoodItems(prefs,  gson))
                    }
                    var barcodePairs by remember { 
                        mutableStateOf( loadBarcodePairs(prefs, gson))
                    }
                    var recipes by remember { 
                        mutableStateOf(loadRecipes (prefs, gson))
                    }

                    fun saveFoodItems(items: List<FoodItem>) {
                        prefs.edit().putString("foodItems", gson.toJson(items)).apply() //store the list of food items in shared preferences
                        foodItems = items   // update the list in current working memory
                    }

                    fun saveBarcodePairs(pairs: List<BarcodePair>) {
                        prefs.edit().putString("barcodePairs", gson.toJson(pairs)).apply() //store the list of food items in shared preferences
                        barcodePairs = pairs // update the list in current working memory
                    }

                    fun saveRecipes(items:  List<Recipe>) {
                        prefs.edit().putString("recipes",  gson.toJson(items)).apply()  //store the list of recipies items in shared preferences
                        recipes =  items  // update the list in current working memory
                    }

                    KitchenTrackerApp(
                        foodItems = foodItems,
                        barcodePairs = barcodePairs,
                        recipes = recipes,
                        // checks if the item already exists; if increase the number of the item if not add the item to the list of items
                        onAddFoodItem = { name, quantity ->
                            val updated = foodItems.toMutableList()
                            val existingIndex = updated.indexOfFirst { it.name == name }
                            if (existingIndex != -1) {
                                val current = updated[existingIndex]
                                updated[existingIndex] = current.copy(quantity = current.quantity + quantity)
                            } else {
                                updated.add(FoodItem(name, quantity))
                            }
                            saveFoodItems(updated)
                        },

                        // checks if the item already exists; if decrease the number of the item if not remove the item from the list of items
                        onRemoveFoodItem = { name, quantity ->
                            val updated = foodItems.toMutableList()
                            val existingIndex = updated.indexOfFirst { it.name == name }
                            if (existingIndex != -1) {
                                val current = updated[existingIndex]
                                val newQty = current.quantity - quantity
                                if (newQty > 0) {
                                    updated[existingIndex] = current.copy(quantity = newQty)
                                } else {
                                    updated.removeAt(existingIndex)
                                }
                                saveFoodItems(updated)
                            }
                        },
                        // removes the item from the list of items
                        onDeleteFoodItem = { item ->
                            saveFoodItems(foodItems.filter { it != item })
                        },
                        // adds the pair to the list of barcode + items pairs or updates the item half if the barcode is already stored
                        onAddBarcodePair = { barcode, foodName ->
                            val updated = barcodePairs.toMutableList()
                            val existingIndex = updated.indexOfFirst { it.barcode == barcode }
                            if (existingIndex != -1) {
                                updated[existingIndex] = BarcodePair(barcode, foodName)
                            } else {
                                updated.add(BarcodePair(barcode, foodName))
                            }
                            saveBarcodePairs(updated)
                        },
                        // removes the pair from the list of barcode + items pairs
                        onDeleteBarcodePair = { pair ->
                            saveBarcodePairs(barcodePairs.filter { it != pair })
                        },
                        // adds the recipe to the list of recipes or updates the recipe if it already exists
                        onAddRecipe = { recipe ->
                            val updated = recipes.toMutableList()
                            updated.add(recipe)
                            saveRecipes(updated)
                        },
                        // removes the recipe from the list of recipes
                        onDeleteRecipe = { recipe ->
                            saveRecipes(recipes.filter { it != recipe })
                        }
                    )
                }
            }
        }
    }

    private fun loadFoodItems(prefs: android.content.SharedPreferences, gson: Gson): List<FoodItem> {
        val json = prefs.getString("foodItems", "[]")
        val type = object : TypeToken<List<FoodItem>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()

    }

    private fun loadBarcodePairs(prefs: android.content.SharedPreferences, gson: Gson): List<BarcodePair> {
        val json = prefs.getString("barcodePairs", "[]")
        val type = object : TypeToken<List<BarcodePair>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()

    }

    private fun loadRecipes(prefs: android.content.SharedPreferences, gson: Gson): List<Recipe> {
        val json = prefs.getString("recipes", "[]")
        val type = object : TypeToken<List<Recipe>>() {}.type
        return gson.fromJson(json, type) ?: emptyList()
    }
}

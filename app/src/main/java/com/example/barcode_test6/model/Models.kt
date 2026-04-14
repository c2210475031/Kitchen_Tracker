package com.example.barcode_test6.model

data class FoodItem(val name: String, val quantity: Int)
data class BarcodePair(val barcode: String, val foodName: String)
data class Recipe(val name: String, val ingredients: List<FoodItem>)

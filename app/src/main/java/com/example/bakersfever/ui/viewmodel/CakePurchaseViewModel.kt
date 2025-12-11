package com.example.bakersfever.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bakersfever.data.product.Product
import com.example.bakersfever.data.product.ProductRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CakePurchaseViewModel(private val productRepository: ProductRepository) : ViewModel() {

    // Get all the Product in Product Database
    private val _cakeDetailsList = MutableStateFlow<List<Product>>(emptyList())
    val cakeDetailsList: StateFlow<List<Product>> = _cakeDetailsList.asStateFlow()

    // Handle to store item choose from PreOrderScreen
    var detailsOfSelectedCake: Product = Product(
        productId = 0,
        categoryName = "",
        productName = "",
        productDetails = "",
        isItemDetailsVisible = false
    )

    init {
        // Initialize the view model by loading cake details
        viewModelScope.launch {
            productRepository.getAllProductsStream().collect { productList ->
                _cakeDetailsList.update {
                    productList
                }
            }
        }
    }

    // Let the CakeDetailsScreen know what product is selected in PreOrderScreen
    fun cakeIdForTag(cakeID: Int) {
        // Update detailsOfSelectedCake using the result of findCakeDetails
        detailsOfSelectedCake = findCakeDetails(cakeID)
    }

    private fun findCakeDetails(cakeID: Int): Product {
        // Find the cake with the given ID in the list of cakes
        val cakes = _cakeDetailsList.value
        for (cake in cakes) {
            if (cake.productId == cakeID) {
                return cake
            }
        }
        return Product(
            productId = 0, // Or handle null accordingly
            categoryName = "No Such Cake",
            productName = "No Such Cake",
            productDetails = "No Such Cake",
            priceGeneral = 0.0,
            priceLarge = 0.0,
            imageUri = null,
            isItemDetailsVisible = false
        )
    }

    fun minusQty(qtyCake: Int): Int {
        return if (qtyCake < 1 || qtyCake == 1) {
            qtyCake
        } else {
            qtyCake - 1
        }
    }

    fun addQty(qtyCake: Int): Int {
        return qtyCake + 1
    }

    // Convert integer to String for storing into Cart
    fun convertStringOfCakeSize(selectedSize: Int): String {
        return if (selectedSize == 0) {
            "8\" inch"
        } else {
            "10\" inch"
        }
    }
}
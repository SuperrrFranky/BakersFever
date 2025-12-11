package com.example.bakersfever.ui.admin

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bakersfever.BakersFeverScreens
import com.example.bakersfever.data.product.ProductRepository
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch


/**
 * ViewModel to retrieve and update an item from the [ItemsRepository]'s data source.
 */
class ProductEditViewModel(
    private val productRepository: ProductRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    var productUiState by mutableStateOf(ProductUiState())
        private set

    // Check if arguments are not null and contain the productId
    private val productId: Int = checkNotNull(savedStateHandle["productId"])

    //private val productid: Int = checkNotNull(savedStateHandle[BakersFeverScreens.ADMIN_EDIT_CATEGORY.])

    init {
        viewModelScope.launch {
            productUiState = productRepository.getProductsStream(productId)
                .filterNotNull()
                .first()
                .toProductUiState()
        }
    }

    suspend fun updateProduct() {
        if (validateInput(productUiState.productDetails)) {
            productRepository.updateItem(productUiState.productDetails.toProduct())
        }
    }

    fun updateCategory(productDetails: ProductDetails) {
        viewModelScope.launch {
            productRepository.updateItem(productDetails.toProduct())
        }
    }

    fun updateUiState(productDetails: ProductDetails) {
        productUiState =
            ProductUiState(productDetails = productDetails,
                isEntryValid = validateInput(productDetails),
                isCategoryValid = validateCategory(productDetails))
    }

    private fun validateCategory(uiState: ProductDetails = productUiState.productDetails): Boolean {
        return with(uiState) {
            categoryName.isNotBlank()
        }
    }

    private fun validateInput(uiState: ProductDetails = productUiState.productDetails): Boolean {
        return with(uiState) {
            imageUri != null && productName.isNotBlank() && productDetails.isNotBlank() && priceLarge.isNotBlank()
                    && priceGeneral.isNotBlank()
        }
    }
}

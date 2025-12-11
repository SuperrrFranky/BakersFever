package com.example.bakersfever.ui.admin

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.bakersfever.data.product.ProductRepository


/**
 * ViewModel to retrieve, update and delete an item from the [ItemsRepository]'s data source.
 */
class ProductDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val productRepository: ProductRepository
) : ViewModel() {

    //private val productName : String = checkNotNull(savedStateHandle[ProductDetailsDestination.routeWithArgs])

    /**
     * Holds the item details ui state. The data is retrieved from [ItemsRepository] and mapped to
     * the UI state.
     */
//    val uiState: StateFlow<ProductDetailsUiState> =
//        productRepository.getProductsStream(productName = productName)
//            .filterNotNull()
//            .map {
//                ProductDetailsUiState(productDetails = it.toProductDetails())
//            }.stateIn(
//                scope = viewModelScope,
//                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
//                initialValue = ProductDetailsUiState()
//            )

//    suspend fun deleteItem() {
//        productRepository.deleteItem(uiState.value.productDetails.toProduct())
//    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}


/**
 * UI state for ItemDetailsScreen
 */
//data class ProductDetailsUiState(
//    val outOfStock: Boolean = true,
//    val productDetails: ProductDetails = ProductDetails()
//)
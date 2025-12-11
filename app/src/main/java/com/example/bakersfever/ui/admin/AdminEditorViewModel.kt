package com.example.bakersfever.ui.admin

import android.content.ContentResolver
import android.net.Uri
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bakersfever.data.product.Product
import com.example.bakersfever.data.product.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel to retrieve all items in the Room database.
 */
class AdminEditorViewModel(private val productRepository: ProductRepository) : ViewModel() {

    val listOfCategoryNames: Flow<List<String>> = productRepository.getCategoryStream("")
    val listOfProductNames: Flow<List<String>> = productRepository.getProductNameStream("")

    private val _selectedCategoryProductId = MutableStateFlow<Int?>(null)
    val selectedCategoryProductId: StateFlow<Int?> = _selectedCategoryProductId.asStateFlow()

    private val _selectedItemProductId = MutableStateFlow<Int?>(null)
    val selectedItemProductId: StateFlow<Int?> = _selectedItemProductId.asStateFlow()

    private val _selectedProduct = MutableStateFlow<Product?>(null)
    val selectedProduct: StateFlow<Product?> = _selectedProduct.asStateFlow()

    var store: String = ""

    private val selectedCategory = mutableStateOf<String?>(null)
    val distinctCategoryNames: Flow<List<String>> = productRepository.getCategoryStream("")

    var productUiState by mutableStateOf(ProductUiState())
        private set

    fun setSelectedCategoryProductId(productId: Int) {
        _selectedCategoryProductId.update { productId }
    }

    fun setSelectedItemProductId(productId: Int) {
        _selectedItemProductId.update { productId }
    }


    fun updateItemDetailsVisibility(productId: Int, isVisible: Boolean) {
        viewModelScope.launch {
            productRepository.updateItemDetailsVisibility(productId, isVisible)
        }
    }

    fun setSelectedCategory(category: String) {
        selectedCategory.value = category
        val updatedProductDetails = productUiState.productDetails.copy(categoryName = category)
        updateUiState(updatedProductDetails)
    }

    fun getProductById(id: Int) {
        viewModelScope.launch {
            productUiState = productRepository.getProductsStream(id)
                .filterNotNull()
                .first()
                .toProductUiState()
            Log.i("Test Product Stream: ", productRepository.getProductsStream(id).first().toString())
        }.invokeOnCompletion { store = productUiState.productDetails.categoryName }
    }

    fun getItemById(id: Int) {
        viewModelScope.launch {
            productUiState = productRepository.getProductsStream(id)
                .filterNotNull()
                .first()
                .toProductUiState()
            Log.i("Test Product Stream: ", productRepository.getProductsStream(id).first().toString())
        }
    }

    suspend fun updateCategory() {
        if (validateEditCategory(productUiState.productDetails)) {
            var tempProduct = productRepository.getAllProductsStream()
                .first()
                .filter { it.categoryName == store }
            tempProduct.forEach { product ->
                val updatedProduct = product.copy(categoryName = productUiState.productDetails.categoryName)
                productRepository.updateItem(updatedProduct)
            }
        }
    }


    suspend fun updateProduct(imageUri: Uri?, contentResolver: ContentResolver) {
        if (validateEditInput(productUiState.productDetails) && imageUri != null) {
            // Read the bytes of the image
            val imageBytes = contentResolver.openInputStream(imageUri)?.readBytes()
            imageBytes?.let { bytes ->
                val product = productUiState.productDetails.toProduct().copy(
                    imageUri = bytes,
                    categoryName = selectedCategory.value?: "")
                // Insert the product with the image into the database
                productRepository.updateItem(product)
            }
        }
    }

    fun updateImage(bytes: ByteArray) {
        val updatedProductDetails = productUiState.productDetails.copy(imageUri = bytes)
        updateUiState(updatedProductDetails)
    }


    fun updateUiState(productDetails: ProductDetails) {
        productUiState =
            ProductUiState(
                productDetails = productDetails,
                isEntryValid = validateEditInput(productDetails),
                isCategoryValid = validateEditCategory(productDetails)
            )
    }

    private fun validateEditCategory(uiState: ProductDetails): Boolean {
        return with(uiState) {
            categoryName.isNotBlank()
        }
    }

    private fun validateEditInput(uiState: ProductDetails = productUiState.productDetails): Boolean {
        return with(uiState) {
            imageUri != null && productName.isNotBlank() && productDetails.isNotBlank() && priceLarge.isNotBlank()
                    && priceGeneral.isNotBlank() && categoryName.isNotBlank()
        }
    }

    suspend fun deleteProduct() {
        productRepository.deleteItem(productUiState.productDetails.toProduct())
    }

    /**
     * Holds home ui state. The list of items are retrieved from [ItemsRepository] and mapped to
     * [HomeUiState]
     */
    val EditorUiState: StateFlow<EditorUiState> =
        productRepository.getAllProductsStream().map { EditorUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = EditorUiState()
            )

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}

/**
 * Ui State for HomeScreen
 */
data class EditorUiState(
    val itemList: List<Product> = listOf()
)
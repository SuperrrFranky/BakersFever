package com.example.bakersfever.ui.admin

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.bakersfever.data.product.Product
import com.example.bakersfever.data.product.ProductRepository
import kotlinx.coroutines.flow.Flow


class ProductEntryViewModel (private val productRepository: ProductRepository) : ViewModel() {
    /**
     * Holds current item ui state
     */
    val distinctCategoryNames: Flow<List<String>> = productRepository.getCategoryStream("")
//    private val _selectedProduct = MutableStateFlow<Product?>(null)
//    val selectedProduct: StateFlow<Product?> = _selectedProduct.asStateFlow()
    var productUiState by mutableStateOf(ProductUiState())
        private set

    private val selectedCategory = mutableStateOf<String?>(null)
    /**
     * Updates the [productUiState] with the value provided in the argument. This method also triggers
     * a validation for input values.
     */
    fun updateUiState(productDetails: ProductDetails) {
        productUiState =
            ProductUiState(productDetails = productDetails,
                isEntryValid = validateInput(productDetails),
                isCategoryValid = validateCategoryInput(productDetails))
    }

    fun updateImage(bytes: ByteArray) {
        val updatedProductDetails = productUiState.productDetails.copy(imageUri = bytes)
        updateUiState(updatedProductDetails)
    }

    fun setSelectedCategory(category: String) {
        selectedCategory.value = category
        val updatedProductDetails = productUiState.productDetails.copy(categoryName = category)
        updateUiState(updatedProductDetails)
    }


    fun setItemVisibility(itemVisibility: Boolean) {
        val updatedProductDetails = productUiState.productDetails.copy(isItemDetailsVisible = itemVisibility)
        updateUiState((updatedProductDetails))
    }

    suspend fun saveItem(imageUri: Uri?, contentResolver: ContentResolver) {
        if (validateInput() && imageUri != null) {
            // Read the bytes of the image
            val imageBytes = contentResolver.openInputStream(imageUri)?.readBytes()
            imageBytes?.let { bytes ->
                val product = productUiState.productDetails.toProduct().copy(
                    imageUri = bytes,
                    categoryName = selectedCategory.value?: "")
                // Insert the product with the image into the database
                productRepository.insertItem(product)
            }
        }
    }

    suspend fun saveCategory() {
        if (validateCategoryInput()) {
            productRepository.insertItem(productUiState.productDetails.toProduct())
        }
    }

//    private suspend fun newImageUpload(product: Product, imageUri: Uri, contentResolver: ContentResolver) {
//        withContext(Dispatchers.IO) {
//            try {
//                val imageBytes = contentResolver.openInputStream(imageUri)?.readBytes()
//                imageBytes?.let {
//                    // Update the product with the image bytes
//                    val productWithImage = product.copy(imageUri = it)
//                    // Save the product with the image bytes
//                    productRepository.insertItem(productWithImage)
//                }
//            } catch (e: Exception) {
//                e.printStackTrace()
//            }
//        }
//    }


    private fun validateInput(uiState: ProductDetails = productUiState.productDetails): Boolean {
        return with(uiState) {
            imageUri != null && productName.isNotBlank() && productDetails.isNotBlank() && priceLarge.isNotBlank()
                    && priceGeneral.isNotBlank() && categoryName.isNotBlank()
        }
    }

    private fun validateCategoryInput(uiState: ProductDetails = productUiState.productDetails): Boolean {
        return with(uiState) {
            categoryName.isNotBlank()
        }
    }
}

/**
 * Represents Ui State for an Item.
 */
data class ProductUiState(
    val productDetails: ProductDetails = ProductDetails(),
    val isEntryValid: Boolean = false,
    val isCategoryValid: Boolean = false
)

data class ProductDetails(
    val productId : Int = 0,
    val categoryName: String = "",
    val productName: String = "",
    val productDetails: String = "",
    val priceGeneral: String = "",
    val priceLarge: String = "",
    val imageUri: ByteArray ?= null,
    var isItemDetailsVisible: Boolean = false
)

/**
 * Extension function to convert [ItemDetails] to [Item]. If the value of [ItemDetails.price] is
 * not a valid [Double], then the price will be set to 0.0. Similarly if the value of
 * [ItemDetails.quantity] is not a valid [Int], then the quantity will be set to 0
 */
fun ProductDetails.toProduct(): Product = Product(
    productId = productId,
    categoryName = categoryName,
    productName = productName,
    productDetails = productDetails,
    priceGeneral = priceGeneral.toDoubleOrNull() ?: 0.0,
    priceLarge = priceLarge.toDoubleOrNull() ?: 0.0,
    imageUri = imageUri,
    isItemDetailsVisible = isItemDetailsVisible
)

//fun Product.formatedPrice(): String {
//    return NumberFormat.getCurrencyInstance().format(productPrice)
//}

/**
 * Extension function to convert [Item] to [ItemUiState]
 */
fun Product.toProductUiState(isEntryValid: Boolean = false, isCategoryValid: Boolean = false): ProductUiState = ProductUiState(
    productDetails = this.toProductDetails(),
    isEntryValid = isEntryValid,
    isCategoryValid = isCategoryValid
)

/**
 * Extension function to convert [Item] to [ItemDetails]
 */
fun Product.toProductDetails(): ProductDetails = ProductDetails(
    productId = productId,
    categoryName = categoryName,
    productName = productName,
    productDetails = productDetails,
    priceGeneral = priceGeneral.toString(),
    priceLarge = priceLarge.toString(),
    imageUri = imageUri,
    isItemDetailsVisible = isItemDetailsVisible
)

fun Product.getImageBitmap(): Bitmap? {
    return imageUri?.let { BitmapFactory.decodeByteArray(imageUri, 0, it.size) }
}

package com.example.bakersfever.ui.viewmodel

import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bakersfever.data.cart.Cart
import com.example.bakersfever.data.cart.CartRepository
import com.example.bakersfever.data.cart.SelectedCake
import com.example.bakersfever.data.voucher.Voucher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class CartAndPaymentViewModel(private val cartRepository: CartRepository) : ViewModel() {

    private val _cartDetailsList = MutableStateFlow<List<Cart>>(emptyList())
    val cartDetailsList: StateFlow<List<Cart>> = _cartDetailsList

    var detailsOfVoucher: Voucher = Voucher("", "Select Here >", 0, 0)
    private val _cakeDetailsUiState = MutableStateFlow(CakeDetailsUiState(false))

    val _buyOneItem = MutableStateFlow<SelectedCake?>(null)
    val buyOneItem: StateFlow<SelectedCake?> = _buyOneItem
    var totalPaid = mutableStateOf(0.0)

    // Function to retrieve initial cart details
    init {
        viewModelScope.launch {
            cartRepository.getAllCarts().collect {
                _cartDetailsList.value = it
            }
        }
    }

    // Used in Cart //
    fun addItemToCart(
        cakeID: Int,
        cakeName: String,
        cakeImage: ByteArray,
        price: Double,
        cakeQty: Int,
        cakeSize: String
    ) {
        viewModelScope.launch {
            val newItem = SelectedCake(cakeID, cakeName, cakeImage, price, cakeQty, cakeSize)
            val currentCarts = _cartDetailsList.value.toMutableList()

            val existingCart = currentCarts.find { cart ->
                cart.selectedCakeList.any { it.cakeID == cakeID && it.cakeSize == cakeSize }
            }

            if (existingCart != null) {
                val updatedSelectedCakes = existingCart.selectedCakeList.map { selectedCake ->
                    if (selectedCake.cakeID == cakeID && selectedCake.cakeSize == cakeSize) {
                        selectedCake.copy(qty = selectedCake.qty + cakeQty)
                    } else {
                        selectedCake
                    }
                }
                existingCart.selectedCakeList = updatedSelectedCakes
                cartRepository.updateCart(listOf(existingCart))
            } else {
                val newCart = Cart(selectedCakeList = listOf(newItem))
                currentCarts.add(newCart)
                cartRepository.insertCart(listOf(newCart))
            }

            // Update the local state with the new cart list
            _cartDetailsList.value = currentCarts.toList()
        }
    }

    fun minusQty(cakeID: Int, cakeSize: String) {
        viewModelScope.launch {
            val updatedList = _cartDetailsList.value.map { cart ->
                val updatedSelectedCakes = cart.selectedCakeList.map { selectedCake ->
                    if (selectedCake.cakeID == cakeID && selectedCake.cakeSize == cakeSize && selectedCake.qty > 1) {
                        selectedCake.copy(qty = selectedCake.qty - 1)
                    } else {
                        selectedCake
                    }
                }
                cart.copy(selectedCakeList = updatedSelectedCakes)
            }
            _cartDetailsList.value = updatedList

            // Find the updated cart and update in database
            val existingCart = updatedList.find { cart ->
                cart.selectedCakeList.any { it.cakeID == cakeID && it.cakeSize == cakeSize }
            }
            existingCart?.let {
                cartRepository.updateCart(listOf(it))
            }
        }
    }

    fun addQty(cakeID: Int, cakeSize: String) {
        viewModelScope.launch {
            val updatedList = _cartDetailsList.value.map { cart ->
                val updatedSelectedCakes = cart.selectedCakeList.map { selectedCake ->
                    if (selectedCake.cakeID == cakeID && selectedCake.cakeSize == cakeSize) {
                        selectedCake.copy(qty = selectedCake.qty + 1)
                    } else {
                        selectedCake
                    }
                }
                cart.copy(selectedCakeList = updatedSelectedCakes)
            }
            _cartDetailsList.value = updatedList

            // Find the updated cart and update in database
            val existingCart = updatedList.find { cart ->
                cart.selectedCakeList.any { it.cakeID == cakeID && it.cakeSize == cakeSize }
            }
            existingCart?.let {
                cartRepository.updateCart(listOf(it))
            }
        }
    }

    fun deleteCake(cakeID: Int, cakeSize: String) {
        viewModelScope.launch {
            val updatedList = _cartDetailsList.value.mapNotNull { cart ->
                val updatedSelectedCakes = cart.selectedCakeList.filterNot { selectedCake ->
                    selectedCake.cakeID == cakeID && selectedCake.cakeSize == cakeSize
                }
                if (updatedSelectedCakes.isEmpty()) {
                    cartRepository.deleteCart(listOf(cart))
                    null
                } else {
                    cart.copy(selectedCakeList = updatedSelectedCakes)
                }
            }
            _cartDetailsList.value = updatedList
            updatedList.forEach { updatedCart ->
                cartRepository.updateCart(listOf(updatedCart))
            }
        }
    }

    // Used in Payment //
    fun resetVoucherDetails() {
        detailsOfVoucher = Voucher("", "Select Here >", 0, 0)
    }

    fun clearCart() {
        viewModelScope.launch {
            cartRepository.clearCart()
            _cartDetailsList.value = emptyList() // Clear the local cart details list
        }
    }

    fun getClaimedVoucher(voucher: Voucher) {
        detailsOfVoucher = voucher
    }

    fun navigateToBuy(
        clickedCart: () -> Unit,
        cakeID: Int,
        cakeName: String,
        cakeImage: ByteArray,
        price: Double,
        cakeQty: Int,
        cakeSize: String
    ) {
        clickedCart()
        _buyOneItem.value = SelectedCake(cakeID, cakeName, cakeImage, price, cakeQty, cakeSize)
        isFromDetails(true)
    }

    fun clearBuyOneItem() {
        _buyOneItem.value = null
        isFromDetails(false)
    }

    // This logic is handle for BuyOneItem from CakeDetails (Implement in Pop Back TopNavigateBar)
    fun detectIsBackFromPayment() {
        if (_cakeDetailsUiState.value.isFromCakeDetails && _buyOneItem.value != null) {
            isFromDetails(false)
        } else if (!_cakeDetailsUiState.value.isFromCakeDetails && _buyOneItem.value != null) {
            clearBuyOneItem()
        } else {
            return
        }
    }

    // Used in Cart & Payment //
    fun subTotalPrice(): Double {
        val buyOneItemValue = _buyOneItem.value
        return if (buyOneItemValue == null) {
            _cartDetailsList.value.flatMap { cart ->
                cart.selectedCakeList.map { selectedCake ->
                    selectedCake.price * selectedCake.qty
                }
            }.sum()
        } else {
            return buyOneItemValue.price * buyOneItemValue.qty
        }
    }

    fun finalTotalPrice(subTotal: Double, discountAmount: Double): Double {
        totalPaid.value = subTotal - discountAmount
        return if (subTotal - discountAmount < 0) {
            0.0
        } else {
            subTotal - discountAmount
        }
    }

    fun isFromDetails(boolean: Boolean) {
        _cakeDetailsUiState.update { state ->
            state.copy(isFromCakeDetails = boolean)
        }
    }
}

data class CakeDetailsUiState(
    val isFromCakeDetails: Boolean
)
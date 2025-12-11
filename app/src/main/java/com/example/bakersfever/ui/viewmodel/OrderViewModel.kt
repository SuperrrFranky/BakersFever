package com.example.bakersfever.ui.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bakersfever.constants.actionButtonList
import com.example.bakersfever.data.cart.Cart
import com.example.bakersfever.data.order.OrderDetails
import com.example.bakersfever.data.order.OrderIdentification
import com.example.bakersfever.data.order.OrderItem
import com.example.bakersfever.data.order.OrderRepository
import com.example.bakersfever.data.order.OrderWithItems
import com.example.bakersfever.data.user.PreferencesManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OrderViewModel(private val orderRepository: OrderRepository) : ViewModel() {
    private val _orderDetailsList = MutableStateFlow(OrderListsUiState(emptyList()))
    val orderDetailsList: StateFlow<OrderListsUiState> = _orderDetailsList.asStateFlow()

    private val _orderUiState = MutableStateFlow(OrderUiState())
    val orderUiState: StateFlow<OrderUiState> = _orderUiState.asStateFlow()

    private val _bottomSheetState = MutableStateFlow(BottomSheetState())
    val bottomSheetState: StateFlow<BottomSheetState> = _bottomSheetState.asStateFlow()

    private val _orderIdentificationNum = MutableStateFlow(OrderIdentification())

    var statusSelected = mutableStateOf("All")
    var isFiltered = mutableStateOf(false)

    init {
        _fetchLatestOrderID()
    }

    private fun _fetchLatestOrderID() {
        viewModelScope.launch {
            _orderIdentificationNum.update {
                orderRepository.getLatestOrderID()
            }
        }
    }

    fun fetchOrderDetails(phoneNum: String) {
        viewModelScope.launch {
            if (phoneNum == "0000") {
                orderRepository.getAllOrderWithItemsStream().collect { orderWithItemList ->
                    _orderDetailsList.update {
                        OrderListsUiState(orderWithItemList)
                    }
                }
            } else {
                orderRepository.getOrderWithItemsByuserPhoneNumber(phoneNum)
                    .collect { orderWithItemList ->
                        _orderDetailsList.update {
                            OrderListsUiState(orderWithItemList)
                        }
                    }
            }
        }

    }

    fun insertLatestOrderID() {
        viewModelScope.launch {
            orderRepository.insertLatestOrderID(OrderIdentification(latestOrderID = 999))
        }
    }
    fun returnFilteredList(): List<OrderWithItems> {
        var filteredList: List<OrderWithItems> = listOf()
        _orderDetailsList.value.ordersList.forEach {
            if (it.orderDetails.orderStatus == statusSelected.value) {
                filteredList = filteredList.plus(it)
            }
        }
        return filteredList
    }

    fun getDetailsList(): List<String> {
        val temp = _orderUiState.value.order.copy()
        return listOf(
            temp.orderDetails.orderID.toString(),
            temp.orderDetails.orderStatus,
            "",
            formatDate(temp.orderDetails.orderDate),
            formatDate(temp.orderDetails.pickupDate),
            temp.orderDetails.totalPaid.toString(),
            temp.orderDetails.paymentMethod
        )
    }

    fun getOrderWithItemList(): List<OrderItem> {
        return _orderUiState.value.order.copy().orderItems
    }

    fun formatDate(date: Date): String {
        val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return dateFormat.format(date)
    }

    fun onOrderIDClicked(orderID: Int) {
        _orderUiState.update { orderUiState ->
            val matchedOrder = matchOrderID(orderID)
            val isPending = matchedOrder.orderDetails.orderStatus == "Pending"
            val isCompleted = matchedOrder.orderDetails.orderStatus == "Completed"
            val isCancelled = matchedOrder.orderDetails.orderStatus == "Cancelled"

            orderUiState.copy(
                order = matchOrderID(orderID),
                isPending = isPending,
                isCompleted = isCompleted,
                isCancelled = isCancelled
            )
        }
    }

    private fun updateOrderDetailsList(order: OrderWithItems) {
        _orderDetailsList.update { currentState ->
            val updatedOrders = currentState.ordersList.map { existingOrder ->
                if (existingOrder.orderDetails.orderID == order.orderDetails.orderID) {
                    order
                } else {
                    existingOrder
                }
            }
            OrderListsUiState(updatedOrders)
        }
        viewModelScope.launch {
            orderRepository.updateOrder(orderDetails = order.orderDetails)
        }
    }

    private fun matchOrderID(orderID: Int): OrderWithItems {
        for (order in _orderDetailsList.value.ordersList) {
            if (order.orderDetails.orderID == orderID) {
                return order
            }
        }
        return OrderWithItems()
    }

    fun onDatePicked(millis: Long) {
        _orderUiState.update { orderUiState ->
            orderUiState.copy(
                selectedPickUpDate = millis
            )
        }
    }

    fun onDatePickerClicked() {
        _bottomSheetState.update { bottomSheetState ->
            bottomSheetState.copy(showDatePicker = true)
        }
    }

    fun onDatePickerDismissed() {
        _bottomSheetState.update { bottomSheetState ->
            bottomSheetState.copy(showDatePicker = false)
        }
    }

    fun onBottomSheetDismissed() {
        _bottomSheetState.update { bottomSheetState ->
            bottomSheetState.copy(
                showBottomSheet = false,
                showAcceptOrder = false,
                showCancel = false,
                showUpdateStatus = false
            )
        }
    }

    fun onStatusSelected(boolean: Boolean) {
        _bottomSheetState.update { bottomSheetState ->
            bottomSheetState.copy(statusSelected = boolean)
        }
    }

    fun onActionButtonClicked(action: String) {
        _bottomSheetState.update { bottomSheetState ->
            val newState = when (action) {
                actionButtonList[0] -> bottomSheetState.copy(showAcceptOrder = true)
                actionButtonList[1] -> bottomSheetState.copy(showCancel = true)
                actionButtonList[2] -> bottomSheetState.copy(showUpdateStatus = true)
                else -> {
                    Log.e("INVALID ARGUMENT", "INVALID ARGUMENT PASSED FOR onActionButtonClicked")
                    bottomSheetState.copy(showBottomSheet = true)
                }
            }
            newState.copy(showBottomSheet = true)
        }

    }

    fun onAcceptOrderConfirmed() {
        val orderDetails = _orderUiState.value.order.orderDetails
        val pickUpDate = _orderUiState.value.selectedPickUpDate
        val newOrderDetails = _orderUiState.value.order.copy(
            orderDetails = orderDetails.copy(
                orderStatus = "In Progress",
                pickupDate = Date(pickUpDate)
            ),
        )
        _orderUiState.update { orderUiState ->
            orderUiState.copy(
                order = newOrderDetails,
                selectedPickUpDate = orderUiState.selectedPickUpDate,
                isPending = false
            )
        }
        updateOrderDetailsList(newOrderDetails)
    }

    fun onCancelOrderConfirmed() {
        val orderDetails = _orderUiState.value.order.orderDetails
        val newOrder =
            _orderUiState.value.order.copy(orderDetails = orderDetails.copy(orderStatus = "Cancelled"))
        _orderUiState.update { orderUiState ->
            orderUiState.copy(order = newOrder, isCancelled = true)
        }
        updateOrderDetailsList(newOrder)
    }

    fun onUpdateStatusConfirmed() {
        val orderDetails = _orderUiState.value.order.orderDetails
        val newOrderState = if (_bottomSheetState.value.statusSelected) "Ready" else "Completed"
        _orderUiState.update { orderUiState ->
            orderUiState.copy(
                order = orderUiState.order.copy(
                    orderDetails = orderDetails.copy(
                        orderStatus = newOrderState
                    )
                )
            )
        }
        if (newOrderState == "Completed") {
            _orderUiState.update { orderUiState ->
                orderUiState.copy(isCancelled = true)
            }
        }
        val newOrder = _orderUiState.value.order
        updateOrderDetailsList(newOrder)

    }
    fun updateLatestOrderID(orderID: Int) {
        _orderIdentificationNum.update {
            OrderIdentification(latestOrderID = orderID)
        }
        viewModelScope.launch {
            orderRepository.updateLatestOrderID(OrderIdentification(latestOrderID = orderID))
        }
    }

    fun createOrderAfterPayment(
        cart: List<Cart>,
        preferencesManager: PreferencesManager,
        paymentMethod: String,
        totalPaid: Double
    ) {
        val orderId = _orderIdentificationNum.value.latestOrderID + 1
        val phoneNum = preferencesManager.getData("phone", "") ?: ""
        var orderItems: List<OrderItem> = listOf()
        cart.forEach {
            it.selectedCakeList.forEach { cake ->
                orderItems = orderItems.plus(
                    OrderItem(
                        orderId = orderId,
                        cakeName = cake.cakeName + " - " + cake.cakeSize,
                        qty = cake.qty
                    )
                )
            }
        }

        val order = OrderWithItems(
            orderDetails = OrderDetails(
                orderID = orderId,
                totalPaid = totalPaid.toFloat(),
                paymentMethod = paymentMethod,
                userPhoneNumber = phoneNum
            ),
            orderItems = orderItems
        )

        viewModelScope.launch {
            orderRepository.insertOrder(order.orderDetails)
            orderRepository.insertOrderItem(order.orderItems)
            updateLatestOrderID(orderId)
        }
    }

}

data class BottomSheetState(
    var showBottomSheet: Boolean = false,
    var statusSelected: Boolean = false,
    var showAcceptOrder: Boolean = false,
    var showUpdateStatus: Boolean = false,
    var showCancel: Boolean = false,
    var showDatePicker: Boolean = false,
)

data class OrderUiState(
    val order: OrderWithItems = OrderWithItems(),
    val isPending: Boolean = false,
    val isCompleted: Boolean = false,
    val isCancelled: Boolean = false,
    val selectedPickUpDate: Long = System.currentTimeMillis(),
)

data class OrderListsUiState(
    val ordersList: List<OrderWithItems>
) {
    operator fun iterator(): Iterator<OrderWithItems> {
        return ordersList.iterator()
    }
}

package com.example.bakersfever.ui.admin

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.List
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bakersfever.ui.order.OrderFilterDialog
import com.example.bakersfever.ui.theme.CardColor
import com.example.bakersfever.ui.viewmodel.OrderViewModel

@Composable
fun AdminOrderScreen(
    orderViewModel: OrderViewModel,
    onOrderClick: () -> Unit,
) {
    val config = LocalConfiguration.current
    val orderListsUiState = orderViewModel.orderDetailsList.collectAsState()
    val showDialog = remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 16.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
        ) {
            Text(text = orderViewModel.statusSelected.value, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = Color.Black)
            IconButton(onClick = { showDialog.value = true }) {
                Icon(Icons.Outlined.List, "Sort", tint = Color.Black)
            }
        }

        LazyColumn {
            items(if (orderViewModel.isFiltered.value) orderViewModel.returnFilteredList() else orderListsUiState.value.ordersList) { order ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardColor),
                    elevation = CardDefaults.cardElevation(8.dp),
                    modifier = Modifier
                        .height((config.screenHeightDp * 0.1).dp)
                        .width((config.screenWidthDp * 0.9).dp)
                        .padding(8.dp)
                        .clickable(enabled = true) {
                            orderViewModel.onOrderIDClicked(order.orderDetails.orderID)
                            onOrderClick()
                        }
                ) {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(all = 16.dp)
                    ) {
                        Text(
                            text = order.orderDetails.orderID.toString(),
                            fontWeight = FontWeight.Black,
                            color = Color.Black
                        )
                        Text(text = order.orderDetails.orderStatus, color = Color.Black)
                    }
                }
            }
        }
    }

    if (showDialog.value) {
        OrderFilterDialog(
            onDismiss = { showDialog.value = false },
            onStatusSelected = { status ->
                orderViewModel.isFiltered = if(status != "All") mutableStateOf(true) else mutableStateOf(false)
                orderViewModel.statusSelected = mutableStateOf(status)
                showDialog.value = false
            }
        )
    }
}

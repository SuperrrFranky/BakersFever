@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3Api::class)

package com.example.bakersfever.ui.admin

import android.util.Log
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bakersfever.constants.actionButtonList
import com.example.bakersfever.ui.order.OrderDetailCard
import com.example.bakersfever.ui.theme.GreenButton
import com.example.bakersfever.ui.viewmodel.BottomSheetState
import com.example.bakersfever.ui.viewmodel.OrderUiState
import com.example.bakersfever.ui.viewmodel.OrderViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import java.util.Date

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminOrderDetailScreen(
    orderViewModel: OrderViewModel
) {
    val config = LocalConfiguration.current
    val orderUiState = orderViewModel.orderUiState.collectAsState()
    val bottomSheetState = orderViewModel.bottomSheetState.collectAsState()
    val sheetState = rememberModalBottomSheetState()
    val coroutineScope = rememberCoroutineScope()
    val scrollState = rememberScrollState()
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
    ) {
        OrderDetailCard(config = config, orderViewModel = orderViewModel)
        Spacer(modifier = Modifier.height(16.dp))
        if (!orderUiState.value.isCompleted) {
            Row(modifier = Modifier.padding(8.dp)) {
                if (orderUiState.value.isPending) {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = GreenButton),
                        onClick = {
                            orderViewModel.onActionButtonClicked(actionButtonList[0])
                        }) {
                        Text(text = "Accept Order")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                } else if (!orderUiState.value.isCancelled) {
                    Button(onClick = { orderViewModel.onActionButtonClicked(actionButtonList[2]) }) {
                        Text(text = "Update Status")
                    }
                }
                if(!orderUiState.value.isCancelled){
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        colors = ButtonDefaults.buttonColors(Color.Red),
                        onClick = { orderViewModel.onActionButtonClicked(actionButtonList[1]) }) {
                        Text(text = "Cancel")
                    }
                }
            }
        }
    }
    if (bottomSheetState.value.showBottomSheet) {
        ModalBottomSheet(
            sheetState = sheetState,
            onDismissRequest = {
                coroutineScope.launch { sheetState.hide() }
                    .invokeOnCompletion { orderViewModel.onBottomSheetDismissed() }
            },
            containerColor = Color.White
        ) {
            if (bottomSheetState.value.showAcceptOrder) {
                ShowAcceptOrderDialog(
                    bottomSheetState = bottomSheetState,
                    orderUiState = orderUiState,
                    orderViewModel = orderViewModel,
                    sheetState,
                    coroutineScope
                )
            } else if (bottomSheetState.value.showUpdateStatus) {
                ShowStatusPicker(
                    bottomSheetState = bottomSheetState,
                    orderViewModel = orderViewModel,
                    sheetState,
                    coroutineScope
                )
            } else if (bottomSheetState.value.showCancel) {
                ShowCancel(orderViewModel = orderViewModel, sheetState, coroutineScope)
            }
        }
    }
}

@Composable
fun ShowStatusPicker(
    bottomSheetState: State<BottomSheetState>,
    orderViewModel: OrderViewModel,
    sheetState: SheetState,
    coroutineScope: CoroutineScope
) {
    Column(modifier = Modifier.padding(all = 16.dp)) {
        Text(text = "Update Status", fontWeight = FontWeight.Bold, fontSize = 25.sp)
        Spacer(modifier = Modifier.height(32.dp))
        Text(text = "Selected an option :", fontWeight = FontWeight.Light)
        Row {
            Button(
                onClick = { orderViewModel.onStatusSelected(true) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (bottomSheetState.value.statusSelected) GreenButton else Color.Gray
                )
            ) {
                Text(text = "Ready for Pick-Up")
            }
            Spacer(modifier = Modifier.width(16.dp))
            Button(
                onClick = { orderViewModel.onStatusSelected(false) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (bottomSheetState.value.statusSelected) Color.Gray else GreenButton
                )
            ) {
                Text(text = "Completed")
            }
        }
        Spacer(modifier = Modifier.height(32.dp))

        Button(onClick = {
            coroutineScope.launch { sheetState.hide() }
                .invokeOnCompletion {
                    orderViewModel.onUpdateStatusConfirmed()
                    orderViewModel.onBottomSheetDismissed()
                }
        }) {
            Text(text = "Confirm Selection")
        }
    }
}


@Composable
fun ShowAcceptOrderDialog(
    bottomSheetState: State<BottomSheetState>,
    orderUiState: State<OrderUiState>,
    orderViewModel: OrderViewModel,
    sheetState: SheetState,
    coroutineScope: CoroutineScope
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Text(text = "Select Pick-Up Date", fontWeight = FontWeight.Bold, fontSize = 25.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Row {
            TextField(
                value = orderViewModel.formatDate(Date(orderUiState.value.selectedPickUpDate)),
                onValueChange = {},
                readOnly = true
            )
            Spacer(modifier = Modifier.width(16.dp))
            IconButton(onClick = { orderViewModel.onDatePickerClicked() }) {
                Icon(Icons.Outlined.DateRange, "Date Picker")
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
        Button(onClick = {
            coroutineScope.launch { sheetState.hide() }
                .invokeOnCompletion {
                    orderViewModel.onAcceptOrderConfirmed()
                    orderViewModel.onBottomSheetDismissed()
                }
        }) {
            Text(text = "Confirm")
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
    if (bottomSheetState.value.showDatePicker) {
        OrderDatePicker(orderViewModel = orderViewModel)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrderDatePicker(orderViewModel: OrderViewModel) {
    val dateState = rememberDatePickerState()
    val dateInMillis = dateState.selectedDateMillis
    DatePickerDialog(
        onDismissRequest = { orderViewModel.onDatePickerDismissed() },
        confirmButton = {
            Button(onClick = {
                if (dateInMillis != null) {
                    orderViewModel.onDatePicked(dateInMillis)
                }
                orderViewModel.onDatePickerDismissed()
            }) {
                Text(text = "OK")
            }
        }) {
        DatePicker(state = dateState, dateValidator = {
            !Date(it).before(Date())
        })
    }
}

@Composable
fun ShowCancel(
    orderViewModel: OrderViewModel,
    sheetState: SheetState,
    coroutineScope: CoroutineScope
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(all = 16.dp)
            .fillMaxWidth()
    ) {
        Text(text = "Confirm Order Cancellation", fontWeight = FontWeight.Bold, fontSize = 25.sp)
        Spacer(modifier = Modifier.height(16.dp))
        Button(
            colors = ButtonDefaults.buttonColors(Color.Red),
            onClick = {
                coroutineScope.launch { sheetState.hide() }
                    .invokeOnCompletion {
                        orderViewModel.onCancelOrderConfirmed()
                        orderViewModel.onBottomSheetDismissed() }
            }) {
            Text(text = "Confirm")
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
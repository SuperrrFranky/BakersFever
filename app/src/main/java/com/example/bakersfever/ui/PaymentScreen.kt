package com.example.bakersfever.ui

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bakersfever.R
import com.example.bakersfever.data.cart.Cart
import com.example.bakersfever.data.cart.SelectedCake
import com.example.bakersfever.data.cart.getBitMap
import com.example.bakersfever.data.user.PreferencesManager
import com.example.bakersfever.ui.theme.CardColor
import com.example.bakersfever.ui.theme.CartCardColor
import com.example.bakersfever.ui.theme.GreenButton
import com.example.bakersfever.ui.viewmodel.CartAndPaymentViewModel
import com.example.bakersfever.ui.viewmodel.OrderViewModel
import com.example.bakersfever.ui.viewmodel.UserViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    cartViewModel: CartAndPaymentViewModel,
    orderViewModel: OrderViewModel,
    userViewModel: UserViewModel,
    preferencesManager: PreferencesManager,
    onVoucherClicked: () -> Unit,
    onPaymentClicked: () -> Unit
) {
    val context = LocalContext.current

    // Handle BottomSheet
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()

    // Handle Payment Method
    var showPaymentMethod by remember { mutableStateOf(false) }         // false = payment method popup will not be shown/close
    var selectedBank by remember { mutableStateOf("MayBank") }          // default OnlineBanking is MayBank
    var isOnlineBankingExpanded by remember { mutableStateOf(false) }   // false = will not expand content of OnlineBanking/close
    var selectedPaymentMethod by remember { mutableStateOf("Select Here >") }  // Show default string when no choose Voucher

    // Handle Details when user buy only one item instead of cart
    val buyOneItem by cartViewModel.buyOneItem.collectAsState()

    // Handle Details when user make payment for Cart
    val cartDetailsList by cartViewModel.cartDetailsList.collectAsState()

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            // Show Total Final Payment Amount
            BottomAppBar(
                modifier = Modifier
                    .height(56.dp)
                    .background(Color.White)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(color = CardColor),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total: ",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge,
                        fontSize = 20.sp,
                        color = Color.Black
                    )
                    Text(
                        text = "RM" + String.format(
                            "%.2f",
                            cartViewModel.finalTotalPrice(
                                cartViewModel.subTotalPrice(),
                                cartViewModel.detailsOfVoucher.discount.toDouble()
                            )
                        ),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge,
                        fontSize = 25.sp,
                        color = Color.Black,
                        modifier = Modifier.padding(start = 2.dp)
                    )
                    Button(
                        onClick = {
                            if (selectedPaymentMethod == "Select Here >") {
                                Toast.makeText(
                                    context,
                                    "Please select a \"Payment Method\"",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                // Must Navigate to Order Screen After Payment//
                                onPaymentClicked()
                                // If buyOneItem is not null then which mean buying buyOneItem
                                if (buyOneItem != null) {
                                    cartViewModel.clearBuyOneItem()
                                    orderViewModel.createOrderAfterPayment(
                                        listOf(
                                            Cart(
                                                selectedCakeList = listOf(
                                                    buyOneItem ?: SelectedCake(
                                                        cakeName = "",
                                                        imageResource = byteArrayOf(0)
                                                    )
                                                )
                                            )
                                        ),
                                        preferencesManager,
                                        selectedPaymentMethod,
                                        cartViewModel.totalPaid.value
                                    )

                                } else {
                                    // If buying Cart Items
                                    cartViewModel.clearCart()
                                    orderViewModel.createOrderAfterPayment(
                                        cartDetailsList,
                                        preferencesManager,
                                        selectedPaymentMethod,
                                        cartViewModel.totalPaid.value
                                    )

                                }
                                // Ensure After Each Payment AddPoint, Clear and Delete Voucher
                                userViewModel.addUserPoints(cartViewModel.subTotalPrice().toInt())
                                userViewModel.deleteVoucher(cartViewModel.detailsOfVoucher)
                                cartViewModel.resetVoucherDetails()

                                Toast.makeText(
                                    context,
                                    "Payment successful",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(GreenButton),
                        modifier = Modifier.padding(start = 10.dp, end = 10.dp)
                    ) {
                        Text(
                            text = "Pay",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 20.sp,
                            color = Color.Black,
                            modifier = Modifier.padding()
                        )
                    }
                }
            }
        }
    ) { innerPadding ->

        // Payment Method
        if (showPaymentMethod) {
            ModalBottomSheet(
                onDismissRequest = {
                    showPaymentMethod = false
                },
                sheetState = sheetState,
                containerColor = Color.White,
                modifier = Modifier.height(500.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Payment Method",
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 25.sp,
                            color = Color.Black
                        )
                        Image(
                            painter = painterResource(R.drawable.close_icon),
                            contentDescription = "Close",
                            modifier = Modifier
                                .size(30.dp)
                                .clickable(onClick = {
                                    scope
                                        .launch { sheetState.hide() }
                                        .invokeOnCompletion {
                                            if (!sheetState.isVisible) {
                                                showPaymentMethod = false
                                            }
                                        }
                                })
                        )
                    }
                    // Handle Payment: TnG Method
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(
                            start = 12.dp,
                            top = 10.dp,
                            bottom = 10.dp,
                            end = 10.dp
                        )
                    ) {
                        Image(
                            painter = painterResource(R.drawable.tng_icon),
                            contentDescription = "TnG",
                            Modifier.size(30.dp)
                        )
                        PaymentMethodOption(
                            text = "Touch and Go",
                            isSelected = selectedPaymentMethod == "Touch and Go",
                            onClick = {
                                selectedPaymentMethod = "Touch and Go"
                                isOnlineBankingExpanded = false
                            }
                        )
                    }
                    // Handle Payment: OnlineBanking Method
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(
                            start = 12.dp,
                            top = 10.dp,
                            bottom = 10.dp,
                            end = 10.dp
                        )
                    ) {
                        Image(
                            painter = painterResource(R.drawable.onlinebanking_icon),
                            contentDescription = "Online Banking",
                            Modifier.size(30.dp)
                        )
                        PaymentMethodOption(
                            text = "Online Banking",
                            isSelected = selectedPaymentMethod == "Online Banking",
                            onClick = {
                                selectedPaymentMethod = "Online Banking (MayBank)"
                                isOnlineBankingExpanded = !isOnlineBankingExpanded
                            }
                        )
                    }
                    AnimatedVisibility(visible = isOnlineBankingExpanded) {
                        OnlineBankingOptions(
                            selectedBank,
                            onBankSelected = { bank ->
                                selectedBank = bank
                                selectedPaymentMethod =
                                    "Online Banking ($bank)" // Update selectedPaymentMethod when a bank is selected
                            }
                        )
                    }
                    Button(
                        onClick = {
                            scope
                                .launch { sheetState.hide() }
                                .invokeOnCompletion {
                                    if (!sheetState.isVisible) {
                                        showPaymentMethod = false
                                    }
                                }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        colors = ButtonDefaults.run { buttonColors(Color.Red) }
                    ) {
                        Text(
                            text = "Confirm",
                            color = Color.White
                        )
                    }
                }
            }
        }
        // Show Details in Modified Cart/Buy One item from CakeDetails
        Column(
            modifier = Modifier.padding(innerPadding)
        ) {
            LazyColumn {
                item { DrawLineFun() }
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(R.drawable.logo),
                            contentDescription = "Logo",
                            modifier = Modifier
                                .padding(top = 5.dp, bottom = 5.dp, end = 5.dp, start = 10.dp)
                                .size(40.dp)
                        )
                        Text(
                            text = "Baker's Fever",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 20.sp,
                            color = Color.Black,
                            modifier = Modifier.padding(5.dp)
                        )
                    }
                }
                item { DrawLineFun() }
                if (buyOneItem != null) {
                    item {
                        // Display only the single item to buy
                        DisplayCompletedCart(buyOneItem!!)
                        DrawLineFun()
                    }
                } else {
                    // Display the entire cart list
                    item {
                        cartDetailsList.forEach { cart ->
                            cart.selectedCakeList.forEach { selectedCake ->
                                DisplayCompletedCart(selectedCake)
                                DrawLineFun()
                            }
                        }
                    }
                }
                // Show Subtotal (without discount by using Voucher)
                item {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(CartCardColor)
                    ) {
                        Text(
                            text = "Total Amount:",
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 15.sp,
                            color = Color.Black,
                            modifier = Modifier.padding(10.dp)
                        )
                        Text(
                            text = "RM" + String.format("%.2f", cartViewModel.subTotalPrice()),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 25.sp,
                            color = Color.Red,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                item { DrawLineFun() }
                // Handle for choose Voucher in MyVoucherScreen
                // And return value to payment to calculate finalTotalAmount of Payment (viewModel)
                item {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = { onVoucherClicked() })
                    ) {
                        PaymentComponent(icon = R.drawable.voucher_icon, text = "Voucher")
                        Text(
                            text = cartViewModel.detailsOfVoucher.name,
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 15.sp,
                            color = Color.LightGray,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
                item { DrawLineFun() }
                item {
                    Row(
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = {
                                showPaymentMethod = true
                            })
                    ) {
                        PaymentComponent(icon = R.drawable.payment_icon, text = "Payment Method")
                        Text(
                            text = selectedPaymentMethod,
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 15.sp,
                            color = Color.LightGray,
                            modifier = Modifier
                                .padding(10.dp)
                        )
                    }
                }
                // Show finalAmount and Details
                item { DrawLineFun() }
                item { Spacer(modifier = Modifier.height(5.dp)) }
                item { DrawLineFun() }
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        PaymentComponent(icon = R.drawable.details_icon, text = "Order Details")
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                        ) {
                            Text(
                                text = "Product Subtotal",
                                style = MaterialTheme.typography.bodyLarge,
                                fontSize = 15.sp,
                                color = Color.Black,
                                modifier = Modifier.padding(10.dp)
                            )
                            Text(
                                text = "RM" + String.format("%.2f", cartViewModel.subTotalPrice()),
                                style = MaterialTheme.typography.bodyLarge,
                                fontSize = 15.sp,
                                color = Color.Black,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                        ) {
                            Text(
                                text = "Voucher",
                                style = MaterialTheme.typography.bodyLarge,
                                fontSize = 15.sp,
                                color = Color.Black,
                                modifier = Modifier.padding(10.dp)
                            )
                            Text(
                                text = "-RM" + String.format(
                                    "%.2f",
                                    cartViewModel.detailsOfVoucher.discount.toDouble()
                                ),
                                style = MaterialTheme.typography.bodyLarge,
                                fontSize = 15.sp,
                                color = Color.Black,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Total Payment",
                                style = MaterialTheme.typography.bodyLarge,
                                fontSize = 20.sp,
                                color = Color.Black,
                                modifier = Modifier.padding(10.dp)
                            )
                            Text(
                                text = "RM" + String.format(
                                    "%.2f",
                                    cartViewModel.finalTotalPrice(
                                        cartViewModel.subTotalPrice(),
                                        cartViewModel.detailsOfVoucher.discount.toDouble()
                                    )
                                ),
                                style = MaterialTheme.typography.bodyLarge,
                                fontSize = 20.sp,
                                color = Color.Red,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }
                item { DrawLineFun() }
                item { Spacer(modifier = Modifier.height(5.dp)) }
                item { DrawLineFun() }
                item { Spacer(modifier = Modifier.height(10.dp)) }
            }
        }
    }
}

@Composable
fun PaymentComponent(icon: Int, text: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(icon),
            contentDescription = "Logo",
            modifier = Modifier
                .padding(top = 5.dp, bottom = 5.dp, end = 5.dp, start = 10.dp)
                .size(30.dp)
        )
        Text(
            text = text,
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.bodyLarge,
            fontSize = 15.sp,
            color = Color.Black,
            modifier = Modifier.padding(5.dp)
        )
    }
}

@Composable
fun DisplayCompletedCart(selectedCake: SelectedCake) {

    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        selectedCake.getBitMap()?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = selectedCake.cakeName,
                Modifier.size(120.dp)
            )
        }
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = selectedCake.cakeName,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyLarge,
                        fontSize = 16.sp,
                        color = Color.Black,
                        modifier = Modifier
                            .width(170.dp)
                            .padding(start = 5.dp, top = 10.dp)
                    )
                    Text(
                        text = selectedCake.cakeSize,
                        style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                        fontSize = 14.sp,
                        color = Color.Black,
                        modifier = Modifier.padding(start = 5.dp, bottom = 10.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RM" + String.format("%.2f", selectedCake.price),
                    fontSize = 16.sp,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.Red,
                    modifier = Modifier.padding(start = 5.dp)
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(15.dp)
                ) {
                    Text(
                        text = "×" + selectedCake.qty.toString(),
                        color = Color.Black
                    )
                }
            }
        }
    }
}

@Composable
fun PaymentMethodOption(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(10.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            fontSize = 18.sp,
            modifier = Modifier.weight(1f)
        )
        if (isSelected && text != "Online Banking") {
            Icon(
                painter = painterResource(R.drawable.tick_icon),
                contentDescription = "Selected",
                tint = CardColor,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

@Composable
fun OnlineBankingOptions(
    selectedBank: String,
    onBankSelected: (String) -> Unit
) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 32.dp, top = 10.dp, bottom = 10.dp, end = 10.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.maybank_icon),
                contentDescription = "May Bank",
                Modifier.size(30.dp)
            )
            BankOption(
                text = "MayBank",
                isSelected = selectedBank == "MayBank",
                onClick = { onBankSelected("MayBank") }
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(start = 32.dp, top = 10.dp, bottom = 10.dp, end = 10.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.pb_icon),
                contentDescription = "Public Bank",
                Modifier.size(30.dp)
            )
            BankOption(
                text = "Public Bank",
                isSelected = selectedBank == "Public Bank",
                onClick = { onBankSelected("Public Bank") }
            )
        }
    }
}

@Composable
fun BankOption(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 10.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            fontSize = 16.sp,
            modifier = Modifier.weight(1f)
        )
        if (isSelected) {
            Icon(
                painter = painterResource(R.drawable.tick_icon),
                contentDescription = "Selected",
                tint = CardColor,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}
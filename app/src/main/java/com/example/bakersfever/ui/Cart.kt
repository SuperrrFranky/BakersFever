package com.example.bakersfever.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bakersfever.R
import com.example.bakersfever.data.cart.SelectedCake
import com.example.bakersfever.data.cart.getBitMap
import com.example.bakersfever.ui.theme.CardColor
import com.example.bakersfever.ui.theme.GreenButton
import com.example.bakersfever.ui.viewmodel.CartAndPaymentViewModel

@Composable
fun Cart(
    clickForShop: () -> Unit,
    clickPayment: () -> Unit,
    cartViewModel: CartAndPaymentViewModel
) {
    // Get the Items in Cart
    val listOfCart by cartViewModel.cartDetailsList.collectAsState()

    // If empty cart
    if (listOfCart.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.align(Alignment.Center)
            ) {
                Image(
                    painter = painterResource(R.drawable.cart_empty),
                    contentDescription = "Empty Cart"
                )
                Spacer(modifier = Modifier.height(15.dp))
                Text(
                    text = "No items in the cart",
                    fontSize = 16.sp,
                    color = Color.Black,
                    modifier = Modifier.padding(start = 10.dp)
                )
                Spacer(modifier = Modifier.height(15.dp))
                Box(
                    modifier = Modifier
                        .border(1.dp, Color.Red)
                        .background(Color.Transparent)
                        .clickable(onClick = {
                            clickForShop()
                        })
                ) {
                    Text(
                        text = "Go Shopping Now",
                        color = Color.Black,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    } else {
        Scaffold(
            containerColor = Color.White,
            bottomBar = {
                // Show the Total Amount in Cart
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
                            text = "RM" + String.format("%.2f", cartViewModel.subTotalPrice()),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 25.sp,
                            color = Color.Black,
                            modifier = Modifier.padding(start = 2.dp)
                        )
                        Button(
                            onClick = { clickPayment() },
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

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                LazyColumn(
                    modifier = Modifier.padding(start = 10.dp, end = 10.dp)
                ) {
                    item { DrawLineFun() }
                    item {
                        listOfCart.forEach { cart ->
                            cart.selectedCakeList.forEach { selectedCake ->
                                // List all item in Cart
                                DisplayCartContent(selectedCake, cartViewModel)
                                DrawLineFun()
                            }
                        }
                    }
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "End of This Cart",
                                fontSize = 10.sp,
                                color = Color.Gray,
                                style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic),
                            )
                        }
                    }
                    item { DrawLineFun() }
                }
            }
        }
    }
}

@Composable
fun DisplayCartContent(selectedCake: SelectedCake, cartViewModel: CartAndPaymentViewModel) {

    var showDialog by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            bitmap = (selectedCake.getBitMap()?.asImageBitmap()!!),
            contentDescription = selectedCake.cakeName,
            Modifier.size(110.dp),
            contentScale = ContentScale.Crop
        )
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
                Image(
                    painter = painterResource(R.drawable.delete_icon),
                    contentDescription = "Delete",
                    Modifier
                        .size(45.dp)
                        .padding(top = 15.dp)
                        .clickable {
                            showDialog = true
                        }
                )
                // Confirmation for delete item
                if (showDialog) {
                    DeleteConfirmationDialog(
                        onConfirm = {
                            cartViewModel.deleteCake(selectedCake.cakeID, selectedCake.cakeSize)
                            showDialog = false
                        },
                        onDismiss = {
                            showDialog = false
                        }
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

                // Handle quantity modifications for each item
                Row(
                    horizontalArrangement = Arrangement.spacedBy(0.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(15.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .border(1.dp, Color.LightGray)
                            .padding(5.dp)
                            .background(Color.Transparent)
                            .clickable(onClick = {
                                cartViewModel.minusQty(selectedCake.cakeID, selectedCake.cakeSize)
                            })
                    ) {
                        Text(
                            text = "−",
                            color = Color.Black
                        )
                    }
                    Box(
                        modifier = Modifier
                            .border(1.dp, Color.LightGray)
                            .padding(5.dp)
                            .background(Color.Transparent)
                    ) {
                        Text(
                            text = selectedCake.qty.toString(),
                            color = Color.Red
                        )
                    }
                    Box(
                        modifier = Modifier
                            .border(1.dp, Color.LightGray)
                            .padding(5.dp)
                            .background(Color.Transparent)
                            .clickable(onClick = {
                                cartViewModel.addQty(selectedCake.cakeID, selectedCake.cakeSize)
                            })
                    ) {
                        Text(
                            text = "+",
                            color = Color.Black
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DeleteConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Confirm Deletion") },
        text = { Text(text = "Are you sure you want to delete this cake?") },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("Yes")
            }
        },
        dismissButton = {
            Button(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun DrawLineFun() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color.Gray.copy(alpha = 0.3f))
            .padding(vertical = 12.dp)
    )
}
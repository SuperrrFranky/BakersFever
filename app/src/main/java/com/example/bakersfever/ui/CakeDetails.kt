package com.example.bakersfever.ui


import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bakersfever.R
import com.example.bakersfever.data.product.Product
import com.example.bakersfever.ui.admin.getImageBitmap
import com.example.bakersfever.ui.viewmodel.CakePurchaseViewModel
import com.example.bakersfever.ui.viewmodel.CartAndPaymentViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CakeDetails(
    clickPayment: () -> Unit,
    cakeViewModel: CakePurchaseViewModel,
    cartViewModel: CartAndPaymentViewModel
) {
    // Get the cakeDetails selected from PreOrder
    val selectedCake = cakeViewModel.detailsOfSelectedCake

    // Variable handle Bottom Sheet
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scope = rememberCoroutineScope()
    var showBottomSheet by remember { mutableStateOf(false) } // false = closeBottomSheet
    val context = LocalContext.current

    // Handling the passing of parameters into the Cart/Payment functionality
    var formattedPrice by remember {
        mutableStateOf(String.format("%.2f", cakeViewModel.detailsOfSelectedCake.priceGeneral))
    }
    var qtyCake by remember { mutableIntStateOf(1) }        // Ensure default qty = 1
    var selectedSize by remember { mutableIntStateOf(-1) }  // -1 = Reinitialize the size selection box (Unselect)
    var buttonName by remember { mutableStateOf("") }       // After use for pass "add to cart" / "payment"

    Scaffold(
        containerColor = Color.White,
        bottomBar = {
            BottomAppBar(
                modifier = Modifier
                    .height(56.dp)
                    .background(Color.White)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ContactUsBox(context = context)
                    AddToCartBox {
                        // When true open BottomSheetContent
                        showBottomSheet = true
                        buttonName = "Add to Cart"
                    }
                    BuyNowBox {
                        showBottomSheet = true
                        buttonName = "Buy Now"
                    }
                }
            }
        }
    ) { innerPadding ->

        if (showBottomSheet) {
            ModalBottomSheet(
                onDismissRequest = {
                    showBottomSheet = false
                    formattedPrice = String.format("%.2f", selectedCake.priceGeneral)
                    qtyCake = 1
                    selectedSize = -1
                },
                sheetState = sheetState,
                containerColor = Color.White
            ) {
                // Handle BottomSheetContent of "Add to Cart" & "Payment"
                BottomSheetContent(
                    selectedCake = selectedCake,
                    formattedPrice = formattedPrice,
                    qtyCake = qtyCake,
                    selectedSize = selectedSize,
                    // Handle close BottomSheet & reset selection
                    onClose = {
                        scope.launch { sheetState.hide() }
                            .invokeOnCompletion {
                                showBottomSheet = false
                                formattedPrice = String.format("%.2f", selectedCake.priceGeneral)
                                qtyCake = 1
                                selectedSize = -1
                            }
                    },
                    onSizeSelected = { size, price ->
                        formattedPrice = price
                        selectedSize = size
                    },
                    onQtyMinus = { qtyCake = cakeViewModel.minusQty(qtyCake) },
                    onQtyAdd = { qtyCake = cakeViewModel.addQty(qtyCake) },
                    // When click Button Add toCart / Payment
                    onButtonClicked = { button ->
                        handleBottomSheetButtonClicked(
                            context = context,
                            cakeViewModel = cakeViewModel,
                            cartViewModel = cartViewModel,
                            clickPayment = clickPayment,
                            buttonName = button,
                            selectedCake = selectedCake,
                            formattedPrice = formattedPrice,
                            qtyCake = qtyCake,
                            selectedSize = selectedSize
                        )
                        // Handle close BottomSheet & reset selection
                        scope.launch { sheetState.hide() }
                            .invokeOnCompletion {
                                showBottomSheet = false
                                formattedPrice = String.format("%.2f", selectedCake.priceGeneral)
                                qtyCake = 1
                                selectedSize = -1
                            }
                    },
                    buttonName = buttonName
                )
            }
        }
        CakeDetailsContent(
            innerPadding = innerPadding,
            selectedCake = selectedCake
        )
    }
}

@Composable
fun ContactUsBox(context: Context) {
    Box(
        modifier = Modifier
            .background(Color.LightGray)
            .clickable {
                val phoneNumber = "017-2326844"
                val emailAddress = "shekjunyi@gmail.com"

                val callIntent = Uri.parse("tel:$phoneNumber")
                val phoneIntent = Intent(Intent.ACTION_DIAL, callIntent)

                val emailIntent = Intent(Intent.ACTION_SENDTO).apply {
                    data = Uri.parse("mailto:")
                    putExtra(Intent.EXTRA_EMAIL, arrayOf(emailAddress))
                }

                val chooserIntent = Intent
                    .createChooser(
                        emailIntent,
                        "Contact Us"
                    )
                    .apply {
                        putExtra(Intent.EXTRA_INITIAL_INTENTS, arrayOf(phoneIntent))
                    }
                context.startActivity(chooserIntent)
            }
    ) {
        Text(
            text = "Contact Us",
            color = Color.White,
            modifier = Modifier.padding(
                bottom = 14.dp,
                start = 17.dp,
                end = 14.dp,
                top = 17.dp
            )
        )
    }
}

@Composable
fun AddToCartBox(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(Color.LightGray)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = "Add to Cart",
            color = Color.White,
            modifier = Modifier.padding(
                bottom = 14.dp,
                start = 14.dp,
                end = 14.dp,
                top = 17.dp
            )
        )
    }
}

@Composable
fun BuyNowBox(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(Color.Red)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = "Buy Now",
            color = Color.White,
            modifier = Modifier.padding(
                bottom = 14.dp,
                start = 16.dp,
                end = 18.dp,
                top = 17.dp
            )
        )
    }
}

@Composable
fun BottomSheetContent(
    selectedCake: Product,
    formattedPrice: String,
    qtyCake: Int,
    selectedSize: Int,
    onClose: () -> Unit,
    onSizeSelected: (Int, String) -> Unit,
    onQtyMinus: () -> Unit,
    onQtyAdd: () -> Unit,
    onButtonClicked: (String) -> Unit,
    buttonName: String
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            val imageBitmap = selectedCake.getImageBitmap()
            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap.asImageBitmap(),
                    contentDescription = selectedCake.productName,
                    modifier = Modifier
                        .size(100.dp)
                        .shadow(1.dp)
                        .padding(10.dp),
                    contentScale = ContentScale.FillWidth
                )
            }
            Column {
                Text(
                    text = selectedCake.productName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = 15.sp,
                    color = Color.Black,
                    modifier = Modifier.padding(top = 55.dp)
                )
                Text(
                    text = "RM$formattedPrice",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    fontSize = 20.sp,
                    color = Color.Red,
                )
            }
            Image(
                painter = painterResource(R.drawable.close_icon),
                contentDescription = "Close",
                modifier = Modifier
                    .size(30.dp)
                    .clickable(onClick = onClose)
            )
        }
        Spacer(modifier = Modifier.height(15.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color.Gray.copy(alpha = 0.3f))
                .padding(vertical = 8.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "Size",
            style = MaterialTheme.typography.bodyLarge,
            fontSize = 25.sp,
            color = Color.Black,
            modifier = Modifier.padding(start = 20.dp)
        )
        Row {
            SizeSelectionBox(
                text = "8\" inch",
                isSelected = selectedSize == 0,
                onClick = {
                    onSizeSelected(0, String.format("%.2f", selectedCake.priceGeneral))
                }
            )
            SizeSelectionBox(
                text = "10\" inch",
                isSelected = selectedSize == 1,
                onClick = {
                    onSizeSelected(1, String.format("%.2f", selectedCake.priceLarge))
                }
            )
        }
        Spacer(modifier = Modifier.height(15.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color.Gray.copy(alpha = 0.3f))
                .padding(vertical = 8.dp)
        )
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quantity",
                style = MaterialTheme.typography.bodyLarge,
                fontSize = 25.sp,
                color = Color.Black,
                modifier = Modifier.padding(start = 20.dp)
            )
            QuantitySelector(
                qtyCake = qtyCake,
                onQtyMinus = onQtyMinus,
                onQtyAdd = onQtyAdd
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = { onButtonClicked(buttonName) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            colors = ButtonDefaults.run { buttonColors(Color.Red) }
        ) {
            Text(
                text = buttonName,
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun SizeSelectionBox(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .padding(bottom = 10.dp, end = 10.dp, start = 20.dp, top = 10.dp)
            .background(Color.LightGray)
            .border(
                width = if (isSelected) 2.dp else 0.dp,
                color = if (isSelected) Color.Red else Color.LightGray
            )
            .clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(10.dp),
            color = Color.Black
        )
    }
}

@Composable
fun QuantitySelector(
    qtyCake: Int,
    onQtyMinus: () -> Unit,
    onQtyAdd: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(0.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(end = 20.dp)
    ) {
        Box(
            modifier = Modifier
                .border(1.dp, Color.LightGray)
                .padding(10.dp)
                .background(Color.Transparent)
                .clickable(onClick = onQtyMinus)
        ) {
            Text(
                text = "−",
                color = Color.Black
            )
        }
        Box(
            modifier = Modifier
                .border(1.dp, Color.LightGray)
                .padding(10.dp)
                .background(Color.Transparent)
        ) {
            Text(
                text = qtyCake.toString(),
                color = Color.Red
            )
        }
        Box(
            modifier = Modifier
                .border(1.dp, Color.LightGray)
                .padding(10.dp)
                .background(Color.Transparent)
                .clickable(onClick = onQtyAdd)
        ) {
            Text(
                text = "+",
                color = Color.Black
            )
        }
    }
}

@Composable
fun CakeDetailsContent(
    innerPadding: PaddingValues,
    selectedCake: Product
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
        LazyColumn {
            item {
                val imageBitmap = selectedCake.getImageBitmap()
                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap.asImageBitmap(),
                        contentDescription = selectedCake.productName,
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(1.dp),
                        contentScale = ContentScale.FillWidth
                    )
                }
            }
            item { Spacer(modifier = Modifier.height(8.dp)) }

            item {
                Text(
                    text = buildAnnotatedString {
                        pushStyle(
                            style = SpanStyle(
                                fontSize = 20.sp
                            )
                        )
                        append("RM ")

                        pushStyle(
                            style = SpanStyle(
                                fontSize = 30.sp
                            )
                        )
                        append(String.format("%.2f", selectedCake.priceGeneral))
                    },
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    color = Color.Red,
                    modifier = Modifier.padding(start = 10.dp)
                )
            }
            item { Spacer(modifier = Modifier.height(13.dp)) }

            item {
                Text(
                    text = selectedCake.productName,
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = 20.sp,
                    color = Color.Black,
                    modifier = Modifier.padding(start = 10.dp)
                )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(Color.Gray.copy(alpha = 0.3f))
                        .padding(vertical = 8.dp)
                )
            }
            item { Spacer(modifier = Modifier.height(16.dp)) }

            item {
                Text(
                    text = "Description",
                    fontSize = 15.sp,
                    color = Color.LightGray,
                    modifier = Modifier.padding(start = 20.dp)
                )
            }
            item {
                Text(
                    text = selectedCake.productDetails,
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.Black,
                    fontSize = 20.sp,
                    modifier = Modifier.padding(20.dp)
                )
            }
        }
    }
}


fun handleBottomSheetButtonClicked(
    context: Context,
    cakeViewModel: CakePurchaseViewModel,
    cartViewModel: CartAndPaymentViewModel,
    clickPayment: () -> Unit,
    buttonName: String,
    selectedCake: Product,
    formattedPrice: String,
    qtyCake: Int,
    selectedSize: Int
) {
    if (selectedSize == -1) {
        Toast.makeText(
            context,
            "Please select a \"Size\"",
            Toast.LENGTH_SHORT
        ).show()
    } else {
        if (buttonName == "Buy Now") {
            selectedCake.imageUri?.let {
                cartViewModel.navigateToBuy(
                    { clickPayment() },
                    selectedCake.productId,
                    selectedCake.productName,
                    it,
                    formattedPrice.toDouble(),
                    qtyCake,
                    cakeViewModel.convertStringOfCakeSize(selectedSize)
                )
            }
        } else {
            Toast.makeText(
                context,
                "Successfully added to cart",
                Toast.LENGTH_SHORT
            ).show()
            selectedCake.imageUri?.let {
                cartViewModel.addItemToCart(
                    selectedCake.productId,
                    selectedCake.productName,
                    it,
                    formattedPrice.toDouble(),
                    qtyCake,
                    cakeViewModel.convertStringOfCakeSize(selectedSize)
                )
            }
        }
    }
}

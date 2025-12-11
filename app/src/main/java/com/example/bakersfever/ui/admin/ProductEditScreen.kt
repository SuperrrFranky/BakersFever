package com.example.bakersfever.ui.admin

import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.toSize
import com.example.bakersfever.ui.theme.DarkGreen
import com.example.bakersfever.ui.theme.Pink
import kotlinx.coroutines.launch
import java.util.Currency
import java.util.Locale

@Composable
fun ProductEditScreen (
    navigateBack : ()-> Unit,
    sharedViewModel: AdminEditorViewModel
) {
    val coroutineScope = rememberCoroutineScope()
    val (imageUri, setImageUri) = remember { mutableStateOf<Uri?>(null) }
    val contentResolver = LocalContext.current.contentResolver // Access contentResolver here
    val selectedProductId by sharedViewModel.selectedItemProductId.collectAsState()
    val selectedProduct = sharedViewModel.selectedProduct.collectAsState()

    LaunchedEffect(selectedProductId) {
        sharedViewModel.getItemById(sharedViewModel.selectedItemProductId.value?:0)
    }

    selectedProduct.let {
        ProductEditBody(
            productUiState = sharedViewModel.productUiState,
            onProductValueChange = sharedViewModel::updateUiState,
            onSaveClick = {
                coroutineScope.launch {
                    sharedViewModel.updateProduct(imageUri = imageUri, contentResolver = contentResolver)
                    navigateBack()
                }
            },
            imageUri = imageUri,
            setImageUri = setImageUri,
            sharedViewModel = sharedViewModel,
            onDeleteClick = {
                coroutineScope.launch {
                    sharedViewModel.deleteProduct()
                }
                navigateBack()
            }
        )
    }
    LaunchedEffect(imageUri) {
        imageUri?.let { uri ->
            val imageBytes = contentResolver.openInputStream(uri)?.readBytes()
            imageBytes?.let { bytes ->
                sharedViewModel.updateImage(bytes)
            }
        }
    }
}

@Composable
fun ProductEditBody(
    productUiState: ProductUiState,
    onProductValueChange: (ProductDetails) -> Unit,
    onSaveClick: () -> Unit,
    imageUri: Uri?,
    setImageUri: (Uri?) -> Unit,
    sharedViewModel: AdminEditorViewModel,
    onDeleteClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var confirmDelete by remember { mutableStateOf(false) }
    Column(
        verticalArrangement = Arrangement.Center,
        modifier = modifier.padding(10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    ProductEditForm(
                        productDetails = productUiState.productDetails,
                        onValueChange = onProductValueChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Transparent),
                        imageUri = imageUri,
                        setImageUri = setImageUri,
                        sharedViewModel = sharedViewModel
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                }
                item {
                    Button(
                        onClick = { confirmDelete = true },
                        modifier = Modifier
                            .fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Pink, // Background color of the button
                            contentColor = Color.Black // Text color of the button
                        )
                    ) {
                        Text(text = "Delete Item", color = Color.Black)
                    }
                    if (confirmDelete) {
                        DeleteDialog(
                            onDeleteClick = {
                                confirmDelete = false
                                onDeleteClick()
                            },
                            onCancelClick = { confirmDelete = false })
                    }
                    Button(
                        onClick = onSaveClick,
                        enabled = productUiState.isEntryValid,
                        modifier = Modifier
                            .fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Pink, // Background color of the button
                            contentColor = Color.Black // Text color of the button
                        )
                    ) {
                        Text(text = "Save Changes")
                    }
                }
            }
        }
    }
}

@Composable
fun ProductEditForm(
    productDetails: ProductDetails,
    modifier: Modifier = Modifier,
    onValueChange: (ProductDetails) -> Unit = {},
    enabled: Boolean = true,
    imageUri: Uri?,
    setImageUri: (Uri?) -> Unit,
    sharedViewModel: AdminEditorViewModel
) {
    val config = LocalConfiguration.current
    val context = LocalContext.current
    val bitmap = remember { mutableStateOf<Bitmap?>(null) }
    val launcher = rememberLauncherForActivityResult(contract = ActivityResultContracts.GetContent()) { uri: Uri? ->
        setImageUri(uri) // Update imageUri using the callback function
    }
//    val requestPermissionLauncher = rememberLauncherForActivityResult(
//        ActivityResultContracts.RequestPermission()
//    ) { isGranted: Boolean ->
//        if (isGranted) {
//            // Permission is granted, launch the image picker
//            launcher.launch("image/**")
//        } else {
//            // Permission is not granted, handle accordingly (e.g., show a message)
//            // You can display a Snackbar or Toast informing the user that permission is required to add an image
//        }
//    }
    val distinctCategoryNamesState: State<List<String>> = sharedViewModel.distinctCategoryNames.collectAsState(initial = emptyList())
    var displayCategory by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    var textFieldSize by remember { mutableStateOf(Size.Zero) }
    var textFieldPosition by remember { mutableStateOf(Offset.Zero) }

    val icon = if (expanded) {
        Icons.Filled.KeyboardArrowUp
    } else {
        Icons.Filled.KeyboardArrowDown
    }

    Row(horizontalArrangement = Arrangement.Start) {
        Text(
            text = "Edit Item",
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 10.dp))
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Image",
            modifier = Modifier
                .padding(10.dp),  // Add padding to separate text from icon
            fontWeight = FontWeight.ExtraBold
        )

        Spacer(modifier = Modifier.weight(1f)) // Pushes the IconButton to the end

        imageUri?.let {
            if (Build.VERSION.SDK_INT < 28) {
                bitmap.value = MediaStore.Images
                    .Media.getBitmap(context.contentResolver, it)
            } else {
                val source = ImageDecoder
                    .createSource(context.contentResolver, it)
                bitmap.value = ImageDecoder.decodeBitmap(source)
            }
        }
        IconButton(
            onClick =  {
                launcher.launch("image/**")
            } ) {
            Icon(imageVector = Icons.Outlined.AddCircle,
                contentDescription = null,
                tint = DarkGreen
            )
        }
    }


    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color.White,
            contentColor = Color.Black,
            disabledContainerColor = Color.White,
        ),
        elevation = CardDefaults.cardElevation(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height((config.screenHeightDp * 0.15).dp)
            .width((config.screenWidthDp * 0.9).dp),

        ) {
        // Display the selected image if available
        bitmap.value?.let { btm ->
            Image(
                bitmap = btm.asImageBitmap(),
                contentDescription = null,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

    Text(text = "Product Name **", fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.padding(10.dp))
    TextField(
        value = productDetails.productName,
        onValueChange = { onValueChange(productDetails.copy(productName = it)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
        singleLine = true,
        enabled = enabled,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Pink,
            unfocusedContainerColor = Pink,
            disabledContainerColor = Pink,
            focusedIndicatorColor = Pink,
            unfocusedIndicatorColor = Pink,
        )
    )

    Text(text = "Product Description **", fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.padding(10.dp))
    Box(
        modifier = Modifier.fillMaxWidth()
    ) {

        Card(
            colors = CardDefaults.cardColors(),
            content = {
                TextField(
                    value = productDetails.productDetails,
                    onValueChange = { onValueChange(productDetails.copy(productDetails = it)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxSize(),
                    enabled = enabled,
                    maxLines = 7,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Pink,
                        unfocusedContainerColor = Pink,
                        disabledContainerColor = Pink,
                        focusedIndicatorColor = Pink,
                        unfocusedIndicatorColor = Pink,
                    )
                )
            },
            elevation = CardDefaults.cardElevation(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height((config.screenHeightDp * 0.2).dp)
                .width((config.screenWidthDp * 0.9).dp),

            )
    }

    Text(text = "General Price **", fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.padding(10.dp))
    TextField(
        value = productDetails.priceGeneral,
        onValueChange = { onValueChange(productDetails.copy(priceGeneral = it)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        leadingIcon = { Text(Currency.getInstance(Locale.getDefault()).symbol) },
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
        singleLine = true,
        enabled = enabled,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Pink,
            unfocusedContainerColor = Pink,
            disabledContainerColor = Pink,
            focusedIndicatorColor = Pink,
            unfocusedIndicatorColor = Pink,
        )
    )

    Text(text = "Large price **", fontWeight = FontWeight.ExtraBold,
        modifier = Modifier.padding(10.dp))
    TextField(
        value = productDetails.priceLarge,
        onValueChange = { onValueChange(productDetails.copy(priceLarge = it)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        leadingIcon = { Text(Currency.getInstance(Locale.getDefault()).symbol) },
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
        singleLine = true,
        enabled = enabled,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Pink,
            unfocusedContainerColor = Pink,
            disabledContainerColor = Pink,
            focusedIndicatorColor = Pink,
            unfocusedIndicatorColor = Pink,
        )
    )

    Box {
        TextField(
            value = displayCategory,
            onValueChange = { onValueChange(productDetails.copy(categoryName = displayCategory))},
            label = { Text(text = "Category **", fontWeight = FontWeight.ExtraBold, color = Color.Black) },
            modifier = Modifier
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .onGloballyPositioned { layoutCoordinates ->
                    textFieldSize = layoutCoordinates.size.toSize()
                    textFieldPosition = layoutCoordinates.positionInWindow()
                }
                .align(Alignment.BottomStart)
                .padding(vertical = 20.dp),
            enabled = false,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Pink,
                focusedTextColor = Color.Black,
                unfocusedContainerColor = Pink,
                disabledContainerColor = Pink,
                focusedIndicatorColor = Pink,
                unfocusedIndicatorColor = Pink,
            ),
            trailingIcon = {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier
                        .clickable { expanded = !expanded },
                    tint = Color.Black
                )
            }
        )

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            distinctCategoryNamesState.value.forEach { categoryName ->
                DropdownMenuItem(
                    onClick = {
                        // Handle category selection
                        sharedViewModel.setSelectedCategory(categoryName)
                        displayCategory = categoryName
                        expanded = false
                    },
                    text = { Text(text = categoryName, color = Color.Black) }
                )
            }
        }
    }

    if (enabled) {
        Text(
            text = "**REQUIRED FIELDS",
            modifier = Modifier.padding(10.dp),
            color = Color.Red
        )
    }
}
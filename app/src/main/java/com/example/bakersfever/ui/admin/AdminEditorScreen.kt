package com.example.bakersfever.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absolutePadding
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bakersfever.data.product.Product
import com.example.bakersfever.ui.theme.DarkGreen
import com.example.bakersfever.ui.theme.Pink


@Composable
fun AdminEditorScreen(
    viewModel: AdminEditorViewModel ,
    navigateToAddCategory: () -> Unit,
    navigateToAddItem: () -> Unit,
    onNavigateToItemEdit: () -> Unit,
    onNavigateToCategoryEdit: () -> Unit // Add navigation to edit category
) {
    val editorUiState by viewModel.EditorUiState.collectAsState()
    var alertDialogVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.padding(10.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.Top
        ) {
            Spacer(modifier = Modifier.weight(1f))
            IconButton(
                onClick = {
                    alertDialogVisible = true
                },
            ) {
                Icon(
                    imageVector = Icons.Outlined.AddCircle,
                    contentDescription = null,
                    tint = DarkGreen
                )
            }
        }

        if (alertDialogVisible) {
            AlertDialog(
                onDismissRequest = { alertDialogVisible = false },
                text = {
                    Column(
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        TextButton(onClick = {
                            navigateToAddCategory()
                        },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Add Category",
                                fontSize = 20.sp)
                        }

                        Divider(
                            thickness = 1.dp,
                            color = Color.Black,
                        )
                        TextButton(
                            onClick = {
                                navigateToAddItem()
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Add Item",
                                fontSize = 20.sp)
                        }
                    }
                },
                confirmButton = { },
            )
        }
        EditorBody(
            itemList = editorUiState.itemList,
            onNavigateToItemEdit = onNavigateToItemEdit,
            viewModel = viewModel,
            onNavigateToCategoryEdit = onNavigateToCategoryEdit // Pass the category edit function,
        )
    }
}

@Composable
fun EditorBody(
    itemList: List<Product>,
    onNavigateToItemEdit: () -> Unit,
    viewModel: AdminEditorViewModel,
    onNavigateToCategoryEdit: () -> Unit, // Add navigation to edit category
    modifier: Modifier = Modifier
) {
    val categoryNamesState by viewModel.listOfCategoryNames.collectAsState(initial = emptyList())

    LazyColumn (
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxSize(),
    ){
        item {
            if (categoryNamesState.isEmpty()) {
                Text(
                    text = "THERE ARE NO CATEGORIES! PLEASE ADD CATEGORIES FIRST.",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleLarge,
                )
            } else {
                categoryNamesState.forEach { categoryName ->
                    val productsInCategory = itemList.filter { it.categoryName == categoryName}
                    ProductsCategory(
                        categoryName = categoryName,
                        products = productsInCategory,
                        onNavigateToItemEdit = onNavigateToItemEdit,
                        onNavigateToCategoryEdit = onNavigateToCategoryEdit,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
fun ProductsCategory(
    categoryName: String,
    viewModel: AdminEditorViewModel,
    products: List<Product>,
    onNavigateToItemEdit: () -> Unit,
    onNavigateToCategoryEdit: () -> Unit
) {
    var isItemDetailsVisible by remember { mutableStateOf(false) }
    val productsNamesState by viewModel.listOfProductNames.collectAsState(initial = emptyList())
    fun toggleItemDetailsVisibility() {
        if (products.isNotEmpty()) {
            isItemDetailsVisible = !isItemDetailsVisible
        }
    }

    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = categoryName,
                fontSize = 20.sp
            )
            Spacer(modifier = Modifier.weight(1f))
            // Assuming that the productId for the category is taken from the first product in the list.
            val categoryProductId = products.firstOrNull()?.productId ?: 0

            IconButton(onClick = { onNavigateToCategoryEdit()
                viewModel.setSelectedCategoryProductId(categoryProductId)}) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = null)
            }
            IconButton(onClick = { toggleItemDetailsVisibility() }) {
                val icon = if (isItemDetailsVisible) {
                    Icons.Filled.KeyboardArrowUp
                } else {
                    Icons.Filled.KeyboardArrowDown
                }
                Icon(imageVector = icon, contentDescription = null, tint = DarkGreen)
            }
        }

        if (isItemDetailsVisible && products.isNotEmpty()) {
            val filteredProducts = products.filter { it.categoryName == categoryName && it.productName.isNotEmpty() }
            if (filteredProducts.isNotEmpty()) {
                productsNamesState.forEach { productName ->
                    val productsInCategory = filteredProducts.filter { it.productName == productName }
                    if (productsInCategory.isNotEmpty()) {
                        ProductItems(
                            productName = productName,
                            product = productsInCategory,
                            onNavigateToItemEdit = onNavigateToItemEdit,
                            viewModel = viewModel
                        )
                    }
                }
            }
        }
        Divider(
            thickness = 2.dp,
            color = Color.Black,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
        )
    }
}


@Composable
fun ProductItems(
    productName: String,
    product: List<Product>,
    onNavigateToItemEdit: () -> Unit,
    viewModel: AdminEditorViewModel
) {
    Column(
        modifier = Modifier.padding(20.dp),
        verticalArrangement = Arrangement.SpaceEvenly,
    ) {
        var displayItem by remember { mutableStateOf(product.firstOrNull()?.isItemDetailsVisible) }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = productName,
                fontSize = 20.sp,
                modifier = Modifier.padding(horizontal = 10.dp)
            )
            Spacer(modifier = Modifier.weight(1f))
            val itemProductId = product.firstOrNull()?.productId ?: 0
            IconButton(onClick = { onNavigateToItemEdit()
            viewModel.setSelectedItemProductId(itemProductId)}) {
                Icon(
                    imageVector = Icons.Outlined.Edit,
                    contentDescription = null,
                )
            }
            displayItem?.let {
                Switch(
                    checked = it,
                    onCheckedChange = {
                        displayItem = it
                        viewModel.updateItemDetailsVisibility(itemProductId, it) // Call ViewModel function to update visibility
                    },
                    modifier = Modifier.absolutePadding(left = 10.dp),
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Pink,
                        uncheckedThumbColor = Color.White,
                        uncheckedTrackColor = Color.LightGray,
                    )
                )
            }
        }
    }
}






//@Preview(showBackground = true)
//@Composable
//fun ProductsCategoryPreview() {
//    ProductsCategory(
//        Product (
//1,"Sponge Cake", "Testing", "",15.00
//        ),
//    )
//}
//
//@Preview(showBackground = true)
//@Composable
//fun ProductItemsPreview() {
//    ProductItems(
//        Product (
//1,"Cake #1", "Cake #1","" , 15.00
//        ),
//    )
//}
//
//@Preview(showBackground = true)
//@Composable
//fun EditorBodyPreview () {
//    EditorBody(
//        listOf(
//            Product(1, "Sponge Cake", "Cake #1", "", 15.00),)
//        )
//}


package com.example.bakersfever.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bakersfever.ui.theme.Pink
import kotlinx.coroutines.launch


@Composable
fun CategoryEditScreen(
    navigateBack: () -> Unit,
    viewModel : AdminEditorViewModel
) {
    val coroutineScope = rememberCoroutineScope()
    val selectedCategoryId by viewModel.selectedCategoryProductId.collectAsState()
    val selectedCategory = viewModel.selectedProduct.collectAsState()

    LaunchedEffect(selectedCategoryId) {
        viewModel.getProductById(viewModel.selectedCategoryProductId.value?:0)
    }

    selectedCategory.let {
        CategoryEditBody(
            productUiState = viewModel.productUiState,
            onCategoryValueChange = viewModel::updateUiState,
            onSaveClick = {
                coroutineScope.launch {
                    viewModel.updateCategory()
                }
                navigateBack()
            },
            onDeleteClick = {
                coroutineScope.launch {
                    viewModel.deleteProduct()
                }
                navigateBack()
            },
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        )
    }
}

@Composable
fun CategoryEditBody(
    productUiState: ProductUiState,
    onCategoryValueChange: (ProductDetails) -> Unit,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var confirmDelete by remember { mutableStateOf(false) }
    CategoryEditInput(
        productDetails = productUiState.productDetails,
        onValueChange = onCategoryValueChange,
        modifier = modifier.fillMaxWidth()
    )

    Column (
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.Bottom,
        ){

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { confirmDelete = true },
            modifier = Modifier
                .fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Pink, // Background color of the button
                contentColor = Color.Black // Text color of the button
            )

        ) {
            Text(text = "Delete Category", color = Color.Black)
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
            enabled = productUiState.isCategoryValid,
            modifier = Modifier
                .fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Pink, // Background color of the button
                contentColor = Color.Black // Text color of the button
            )

        ) {
            Text(text = "Save Changes", color = Color.Black)
        }
    }
}

@Composable
fun CategoryEditInput(
    productDetails: ProductDetails,
    modifier: Modifier = Modifier,
    onValueChange: (ProductDetails) -> Unit = {},
    enabled: Boolean = true
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(10.dp),
        verticalArrangement = Arrangement.SpaceEvenly
    ) {
        Text(
            text = "Edit Category",
            fontSize = 30.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(horizontal = 10.dp)
        )

        Text(
            text = "Category Name",
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.padding(10.dp)
        )

        TextField(
            value = productDetails.categoryName,
            onValueChange = { onValueChange(productDetails.copy(categoryName = it)) },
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
    }
}

@Composable
fun DeleteDialog(
    onDeleteClick: () -> Unit,
    onCancelClick: () -> Unit,
) {
    AlertDialog(
        title = { Text(text = "Delete Confirmation") },
        text = { Text(text = "Are you sure you want to delete this product?") },
        onDismissRequest = { /*TODO*/ },
        dismissButton = {
            TextButton(onClick = onCancelClick) {
                Text(text = "No")
            }
        },
        confirmButton = {
            TextButton(onClick = onDeleteClick) {
                Text(text = "Yes")
            }
        }
    )
}


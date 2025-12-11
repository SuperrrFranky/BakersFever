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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bakersfever.ui.theme.BakersFeverTheme
import com.example.bakersfever.ui.theme.Pink
import kotlinx.coroutines.launch


@Composable
fun CategoryEntryScreen(
    navigateBack: () -> Unit,
    viewModel: ProductEntryViewModel,
) {
    val coroutineScope = rememberCoroutineScope()

    CategoryEntryBody(
        productUiState = viewModel.productUiState,
        onCategoryValueChange = viewModel::updateUiState,
        onSaveClick = {
            coroutineScope.launch {
                viewModel.saveCategory()
                navigateBack()
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    )

}

@Composable
fun CategoryEntryBody(
    productUiState: ProductUiState,
    onCategoryValueChange: (ProductDetails) -> Unit,
    onSaveClick : () -> Unit,
    modifier: Modifier = Modifier

) {
    CategoryEntryInput(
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
fun CategoryEntryInput(
    //product:Product,
    productDetails: ProductDetails,
    modifier: Modifier = Modifier,
    onValueChange: (ProductDetails) -> Unit = {},
    enabled : Boolean = true
) {
    Column (
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceEvenly
    ){
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxSize()
                .padding(10.dp)
        ) {
            Text(text = "Add Category", fontSize = 30.sp, fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(horizontal = 10.dp))
            
            Text(text = "Category Name", fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.padding(10.dp))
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
}

@Preview(showBackground = true)
@Composable
fun PreviewCategoryScreen() {
    BakersFeverTheme {
        CategoryEntryBody(
            productUiState = ProductUiState(
            ),
            onCategoryValueChange = {},
            onSaveClick = { /*TODO*/ })

    }
}
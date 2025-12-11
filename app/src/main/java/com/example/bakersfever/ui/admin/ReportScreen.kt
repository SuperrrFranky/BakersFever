package com.example.bakersfever.ui.admin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.List
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bakersfever.ui.viewmodel.CakePurchaseViewModel

@Composable
fun ReportScreen (viewModel: CakePurchaseViewModel) {
    LazyColumn (
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize(),
    ) {
        item {
            ReportBody(viewModel = viewModel)
        }
    }
}

@Composable
fun ReportBody(viewModel: CakePurchaseViewModel) {
    // Collect the cakeDetailsList state from the ViewModel
    val cakeDetailsList by viewModel.cakeDetailsList.collectAsState()
    var alertDialogVisible by remember { mutableStateOf(false) }
    var sortByPrice by remember { mutableStateOf(false) }

    // Sorting logic based on user selection
    val sortedProducts = if (sortByPrice)
    { cakeDetailsList.filter { it.productName.isNotBlank() }
        .sortedByDescending { it.priceGeneral }
    } else {
        cakeDetailsList.filter { it.productName.isNotBlank() }
            .sortedBy { it.productName }
    }

    if (alertDialogVisible) {
        ShowSortingOptionsDialog(
            onDismiss = { alertDialogVisible = false },
            onSortByPrice = { sortByPrice = true },
            onSortByName = { sortByPrice = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.weight(1f))

            IconButton(onClick = {
                alertDialogVisible = true
            }) {
                Icon(
                    imageVector = Icons.Outlined.List,
                    contentDescription = null,
                    tint = Color.Black // Use appropriate color
                )
            }
        }

        Box(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Products",
                color = Color.Black,
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Display sorted products
        Column(
            modifier = Modifier
                .padding(horizontal = 30.dp)
                .padding(vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            sortedProducts.forEach { product ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = product.productName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "RM ${product.priceGeneral}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.End
                    )
                }
            }

            Divider(
                thickness = 2.dp,
                color = Color.Black,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp)
                    .clip(RoundedCornerShape(16.dp))
            )
        }
    }
}


// Function to show the sorting options dialog
@Composable
fun ShowSortingOptionsDialog(
    onDismiss: () -> Unit,
    onSortByPrice: () -> Unit,
    onSortByName: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { onDismiss () },
        text = {
            Column(
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                TextButton(onClick = {
                    onSortByPrice()
                    onDismiss()
                },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sort by Price (High to Low)",
                        fontSize = 20.sp)
                }

                Divider(
                    thickness = 1.dp,
                    color = Color.Black,
                )
                TextButton(
                    onClick = {
                        onSortByName()
                        onDismiss()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Sort by Name (Ascending)",
                        fontSize = 20.sp)
                }
            }
        },
        confirmButton = { },
    )
}


//@Preview(showBackground = true)
//@Composable
//fun PreviewReportBody() {
//    ReportBody(viewModel = CakePurchaseViewModel())
//}
package com.example.bakersfever.ui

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bakersfever.R
import com.example.bakersfever.data.product.Product
import com.example.bakersfever.ui.admin.getImageBitmap
import com.example.bakersfever.ui.viewmodel.CakePurchaseViewModel

@Composable
fun PreOrderScreen(
    onItemClick: () -> Unit,
    cakeViewModel: CakePurchaseViewModel
) {
    val listOfCake by cakeViewModel.cakeDetailsList.collectAsState()
    val selectedTopCakes = listOfNotNull(
        listOfCake.getOrNull(0),
        listOfCake.getOrNull(5),
        listOfCake.getOrNull(4)
    ).filter { it.priceGeneral.toFloat() != 0f } // Ensure the RM 0 product are not shown

    var showDialog by remember { mutableStateOf(false) }
    var priceRange by remember { mutableStateOf(10f..120f) }
    var categoryList by remember { mutableStateOf(emptyList<String>()) }
    var selectedCategory by remember { mutableStateOf("All") }

    // Get all category name into categoryList
    LaunchedEffect(listOfCake) {
        categoryList = listOfCake.map { it.categoryName }.distinct()
    }

    var filteredCakes by remember { mutableStateOf(listOfCake) }

    LaunchedEffect(listOfCake, priceRange, selectedCategory) {
        filteredCakes = listOfCake.filter { cake ->
            cake.priceGeneral in priceRange && (selectedCategory == "All" || cake.categoryName == selectedCategory) && cake.isItemDetailsVisible
        }
    }
    LazyColumn(
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.Start,
        modifier = Modifier.fillMaxSize()
    ) {
        // Section: Top Sell
        item {
            SectionHeader(text = "Top Sell")
        }
        item {
            TopCakeList(
                cakeViewModel = cakeViewModel,
                topCakeList = selectedTopCakes,
                onItemClick = onItemClick
            )
        }
        item { Spacer(modifier = Modifier.height(5.dp)) }

        // Section: All
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SectionHeader(text = "All")
                Icon(
                    painter = painterResource(R.drawable.filter_icon),
                    contentDescription = "Filter",
                    modifier = Modifier
                        .size(50.dp)
                        .padding(end = 20.dp)
                        .clickable(onClick = { showDialog = true })
                )
            }
        }
        if (filteredCakes.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 106.dp, start = 16.dp, end = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No Such Cake",
                        fontSize = 40.sp,
                        color = Color.Red,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Italic
                        )
                    )
                }
            }
        } else {
            // Display filtered cakes
            filteredCakes.forEachIndexed { _, cake ->
                item {
                    CakeCard(
                        cakeViewModel = cakeViewModel,
                        cake = cake,
                        modifier = Modifier.padding(10.dp)
                    ) {
                        onItemClick()
                    }
                }
            }
        }
    }
    if (showDialog) {
        FilterDialog(
            priceRange = priceRange,
            categories = categoryList,
            selectedCategory = selectedCategory,
            onDismiss = { showDialog = false },
            onApplyFilters = { newPriceRange, newSelectedCategory ->
                priceRange = newPriceRange
                selectedCategory = newSelectedCategory
                showDialog = false
            }
        )
    }
}

@Composable
fun FilterDialog(
    priceRange: ClosedFloatingPointRange<Float>,
    categories: List<String>,
    selectedCategory: String,
    onDismiss: () -> Unit,
    onApplyFilters: (ClosedFloatingPointRange<Float>, String) -> Unit
) {
    var sliderRange by remember { mutableStateOf(priceRange) }
    var tempSelectedCategory by remember { mutableStateOf(selectedCategory) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Sort") },
        text = {
            Column {
                Text(
                    text = "Price Range",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    fontSize = 20.sp,
                    color = Color.Black
                )
                val steps = listOf(10f, 20f, 30f, 40f, 50f, 60f, 70f, 80f, 90f, 100f, 110f, 120f)
                RangeSlider(
                    value = sliderRange,
                    onValueChange = { sliderRange = it },
                    valueRange = 10f..120f,
                    steps = steps.size - 2,  // number of discrete steps
                    onValueChangeFinished = {}
                )
                Text(
                    text = "Selected Price Range: RM${sliderRange.start.toInt()} - RM${sliderRange.endInclusive.toInt()}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontSize = 15.sp,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Category",
                    style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold),
                    fontSize = 20.sp,
                    color = Color.Black
                )
                Column {
                    Row(
                        modifier = Modifier
                            .clickable {
                                tempSelectedCategory = "All"
                            }
                            .padding(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = tempSelectedCategory == "All",
                            onClick = {
                                tempSelectedCategory = "All"
                            }
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = "All",
                            style = MaterialTheme.typography.bodyLarge,
                            fontSize = 15.sp,
                            color = Color.Black
                        )
                    }
                    categories.forEach { category ->
                        Row(
                            modifier = Modifier
                                .clickable {
                                    tempSelectedCategory = category
                                }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = tempSelectedCategory == category,
                                onClick = {
                                    tempSelectedCategory = category
                                }
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = category,
                                style = MaterialTheme.typography.bodyLarge,
                                fontSize = 15.sp,
                                color = Color.Black
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onApplyFilters(sliderRange, tempSelectedCategory)
            }) {
                Text("Apply")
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
fun SectionHeader(text: String) {
    Text(
        text = text,
        fontSize = 30.sp,
        lineHeight = 100.sp,
        color = Color.Black,
        modifier = Modifier.padding(start = 20.dp),
        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
    )
}

@Composable
fun TopCakeList(
    cakeViewModel: CakePurchaseViewModel,
    topCakeList: List<Product>,
    onItemClick: () -> Unit
) {
    LazyRow(modifier = Modifier.background(Color.White)) {
        items(topCakeList) { cake ->
            Box(
                modifier = Modifier
                    .padding(5.dp)
                    .clickable(onClick = {
                        cakeViewModel.cakeIdForTag(cake.productId)
                        onItemClick()
                    })
            ) {
                CakeCard(
                    cakeViewModel = cakeViewModel,
                    cake = cake,
                    modifier = Modifier.padding(5.dp),
                    onItemClick = onItemClick
                )
            }
        }
    }
}

@Composable
fun CakeCard(
    cakeViewModel: CakePurchaseViewModel,
    cake: Product,
    modifier: Modifier = Modifier,
    onItemClick: () -> Unit
) {
    val priceText = String.format("%.2f", cake.priceGeneral)

    Card(
        modifier = modifier
            .clickable(onClick = {
                cakeViewModel.cakeIdForTag(cake.productId)
                onItemClick()
            })
            .shadow(25.dp)
            .padding(bottom = 5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.LightGray)
                    .width(230.dp)
                    .height(150.dp)
            ) {
                val imageBitmap = cake.getImageBitmap()
                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap.asImageBitmap(),
                        contentDescription = cake.productName,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.FillWidth
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = cake.productName,
                    fontSize = 15.sp,
                    color = Color.Black,
                    modifier = Modifier.width(134.dp),
                    lineHeight = 10.sp,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = ("RM$priceText"),
                    fontSize = 18.sp,
                    color = Color.Red,
                    modifier = Modifier,
                    lineHeight = 10.sp,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold)
                )
            }
        }
    }
}
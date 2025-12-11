package com.example.bakersfever.ui.order

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bakersfever.ui.theme.CardColor
import com.example.bakersfever.ui.viewmodel.OrderViewModel

@Composable
fun OrderDetailCard(
    config: Configuration,
    orderViewModel: OrderViewModel,
) {
    val titles: List<String> = listOf(
        "Order ID",
        "Status",
        "Product Name",
        "Order Date",
        "Pick-up Date",
        "Total Paid (RM)",
        "Payment Method"
    )
    val contentList = orderViewModel.getDetailsList()
    val orderItems = orderViewModel.getOrderWithItemList()
    Column(
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "Order Details",
            fontSize = 32.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(16.dp))
        Card(
            colors = CardDefaults.cardColors(containerColor = CardColor),
            elevation = CardDefaults.cardElevation(8.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                titles.forEachIndexed { index, title ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = title, color = Color.Black, fontWeight = FontWeight.Bold)
                        Text(
                            text = ":",
                            modifier = Modifier.padding(start = 16.dp),
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if(title == "Pick-up Date" && contentList[1] == "Pending") "-" else contentList[index],
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 16.dp), color = Color.Black
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    if (title == "Product Name") {
                        Card(
                            modifier = Modifier.padding(all = 8.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(all = 8.dp)
                            ) {
                                val length = orderItems.size
                                orderItems.forEachIndexed { index, item ->
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 8.dp, end = 8.dp)
                                    ) {
                                        Text(text = item.cakeName, color = Color.Black)
                                        Text(text = "x ${item.qty}", color = Color.Black)
                                    }
                                    if (index != length - 1) {
                                        Divider(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 8.dp, bottom = 8.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }

    }
}
///test commit
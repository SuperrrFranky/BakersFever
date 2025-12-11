package com.example.bakersfever.ui.MemberShip

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bakersfever.R
import com.example.bakersfever.data.voucher.Voucher
import com.example.bakersfever.data.voucher.voucher1
import com.example.bakersfever.data.voucher.voucher2
import com.example.bakersfever.ui.theme.BrightPink
import com.example.bakersfever.ui.viewmodel.UserViewModel

@Composable
fun MemberShipPage(onMyVoucher: () -> Unit, onVoucher:()->Unit,viewModel: UserViewModel) {
    Column(modifier = Modifier.fillMaxSize().padding(40.dp).verticalScroll(rememberScrollState())) {
        Column(
            Modifier
                .fillMaxWidth()
        ) {
            MemberCard(viewModel.getPoint())
            Row(
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(12.dp)
            ) {
                ClickableText(
                    text = AnnotatedString("My vouchers "),
                    onClick = {onMyVoucher()},
                    style = TextStyle(
                        color = Color.Black,
                        fontSize = 16.sp
                    )
                )
                IconButton(onClick = {onMyVoucher()}, modifier = Modifier.size(24.dp)) {
                    Icon(
                        painter = painterResource(id = R.drawable.arrow_forward),
                        contentDescription = null,
                        Modifier.size(24.dp)
                    )
                }
            }
        }
        Column(
            Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = "Rewards",
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.robotocondensedblack_font)),
                color = Color.Black,
            )
        }
        Vouchers(voucher1,onVoucher,viewModel)
        Vouchers(voucher2,onVoucher,viewModel)
    }
}

@Composable
fun MemberCard(point : Int) {
    var snackbarVisible by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier.shadow(12.dp)
    ) {
        Box(
            modifier = Modifier
                .background(BrightPink, RoundedCornerShape(12.dp))
                .fillMaxWidth()
                .height(132.dp)
        ) {
            Text(
                text = "Member\nCard",
                fontFamily = FontFamily(Font(R.font.robotocondensed_font)),
                fontWeight = FontWeight.Bold,
                lineHeight = 32.sp,
                fontSize = 32.sp,
                color = Color.Black,
                modifier = Modifier
                    .padding(12.dp)
                    .align(Alignment.TopStart)
            )
            Row(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
            ) {
                Text(
                    text = "point",
                    fontFamily = FontFamily(Font(R.font.robotocondensed_font)),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Thin,
                    color = Color.Black,
                    modifier = Modifier
                        .align(Alignment.Bottom)
                        .padding(bottom = 6.dp)
                )
                Text(
                    text = point.toString(),
                    fontFamily = FontFamily(Font(R.font.robotocondensed_font)),
                    fontSize = 42.sp,
                    color = Color.Black,
                    modifier = Modifier.align(Alignment.Bottom)
                )
            }
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(8.dp)
            ) {
                IconButton(
                    onClick = { snackbarVisible = true },
                    modifier = Modifier
                        .size(24.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.info),
                        contentDescription = null
                    )
                }
            }
            if (snackbarVisible) {
                Snackbar(
                    modifier = Modifier.padding(16.dp),
                    action = {
                        TextButton(onClick = { snackbarVisible = false }) {
                            Text(text = "Dismiss", color = Color.Gray)
                        }
                    }
                ) {
                    Text(text = "message")
                }
            }
        }
    }
}



@Composable
fun Vouchers(voucher: Voucher,onVoucher: () -> Unit,viewModel: UserViewModel) {
    Column(modifier = Modifier.padding(bottom = 24.dp)) {
        Column(
            modifier = Modifier
                .shadow(12.dp)
                .fillMaxWidth(),
        ) {
            Button(
                onClick = {
                    viewModel.setThisVoucher(voucher)
                    onVoucher()
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .height(132.dp)
                    .fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    contentColor = Color.Black,
                    containerColor = BrightPink
                ),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                ) {
                    Text(
                        text = voucher.name,
                        fontFamily = FontFamily(Font(R.font.robotocondensed_font)),
                        fontWeight = FontWeight.Bold,
                        lineHeight = 32.sp,
                        fontSize = 32.sp,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                    )
                    Row(
                        Modifier
                            .align(Alignment.BottomEnd)

                    ) {
                        Text(
                            text = "Points",
                            fontFamily = FontFamily(Font(R.font.robotocondensed_font)),
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Thin,
                            modifier = Modifier
                                .align(Alignment.Bottom)
                                .padding(bottom = 6.dp)
                        )
                        Text(
                            text = voucher.point.toString(),
                            fontFamily = FontFamily(Font(R.font.robotocondensed_font)),
                            fontSize = 42.sp,
                            modifier = Modifier.align(Alignment.Bottom)
                        )
                    }
                }
            }
        }
    }
}



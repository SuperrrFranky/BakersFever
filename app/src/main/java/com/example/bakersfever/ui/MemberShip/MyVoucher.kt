package com.example.bakersfever.ui.MemberShip

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bakersfever.R
import com.example.bakersfever.data.voucher.Voucher
import com.example.bakersfever.ui.theme.BrightPink
import com.example.bakersfever.ui.theme.GreenButton
import com.example.bakersfever.ui.viewmodel.CartAndPaymentViewModel
import com.example.bakersfever.ui.viewmodel.UserViewModel

@Composable
fun MyVoucherPage(viewModel: UserViewModel, cartViewModel: CartAndPaymentViewModel, onClickAction:()->Unit, onClickBackPayment:() -> Unit) {
    Column(modifier = Modifier
        .padding(40.dp)
        .verticalScroll(rememberScrollState())) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = "Voucher Active",
                fontSize = 32.sp,
                fontFamily = FontFamily(Font(R.font.robotocondensedblack_font)),
                color = Color.Black,
            )
        }
        if ( viewModel.getUserVouchers().isNotEmpty()) {
            for (voucher in viewModel.getUserVouchers()) {
                UseAbleVouchers(viewModel = viewModel, cartViewModel, voucher = viewModel.generateVoucher(voucher), onClickAction, onClickBackPayment)
            }
        }else{
            Text(
                text = "GO GET VOUCHER AT MEMBERSHIP PAGE!!!",
                fontSize = 40.sp,
                color = Color.Gray,
                lineHeight = 60.sp,
                fontFamily = FontFamily(Font(R.font.robotocondensedblack_font)),
                modifier = Modifier.padding(top = 20.dp)
            )
        }
    }
}
@Composable
fun UseAbleVouchers(viewModel: UserViewModel, cartViewModel: CartAndPaymentViewModel, voucher: Voucher, onClickAction: ()->Unit, onClickBackPayment: ()-> Unit) {
    Column(modifier = Modifier.padding(bottom = 24.dp)) {
        Column(
            modifier = Modifier
                .shadow(12.dp)
                .fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .height(132.dp)
                    .fillMaxWidth()
                    .background(BrightPink, RoundedCornerShape(16.dp))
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
                        color = Color.Black,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(12.dp)
                    )
                    Button(
                        onClick = { viewModel.detectNavigate(onClickAction, onClickBackPayment); cartViewModel.getClaimedVoucher(voucher) },
                        colors = ButtonDefaults.buttonColors(GreenButton),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(12.dp)
                            .shadow(12.dp)
                    ) {
                        Text(
                            text = "Use Now",
                            color = Color.Black,
                            fontSize = 20.sp,
                            fontFamily = FontFamily(Font(R.font.robotocondensedblack_font))
                        )
                    }
                }
            }
        }
    }
}

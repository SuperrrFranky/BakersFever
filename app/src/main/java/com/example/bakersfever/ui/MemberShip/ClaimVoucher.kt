package com.example.bakersfever.ui.MemberShip

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.TopEnd
import androidx.compose.ui.Alignment.Companion.TopStart
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bakersfever.R
import com.example.bakersfever.ui.theme.BrightPink
import com.example.bakersfever.ui.theme.GreenButton
import com.example.bakersfever.ui.viewmodel.UserViewModel

@Composable
fun ClaimVoucherPage(viewModel: UserViewModel, onClickActivity:() -> Unit) {
    val voucher = viewModel.getThisVoucher()
    val context = LocalContext.current
    Column(
        modifier = Modifier
            .padding(20.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = viewModel.getThisVoucher().name,
            fontFamily = FontFamily(Font(R.font.robotocondensedblack_font)),
            fontSize = 42.sp,
            color = Color.Black,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        Column (modifier = Modifier.shadow(12.dp)){
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BrightPink, RoundedCornerShape(16.dp))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Text(
                        text = "Points :",
                        fontSize = 16.sp,
                        color = Color.Black,
                        fontFamily = FontFamily(Font(R.font.robotocondensed_font)),
                        modifier = Modifier.align(TopStart)
                    )
                    Text(
                        text = viewModel.getThisVoucher().point.toString(),
                        fontSize = 16.sp,
                        color = Color.Black,
                        fontFamily = FontFamily(Font(R.font.robotocondensed_font)),
                        modifier = Modifier.align(TopEnd)
                    )
                }
                Column(Modifier.padding(8.dp)) {
                    Text(
                        text = "Confirm\nand\nClaim Now?",
                        fontFamily = FontFamily(Font(R.font.robotocondensedblack_font)),
                        color = Color.Black,
                        lineHeight = 44.sp,
                        fontSize = 40.sp
                    )
                }
                Button(
                    onClick = {
                        viewModel.onClickClaimVoucher(context,onClickActivity,voucher)
                    },
                    colors = ButtonDefaults.buttonColors(GreenButton),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(bottom = 32.dp, top = 12.dp, end = 24.dp)
                        .shadow(12.dp)
                    ) {
                    Text(
                        text = "Claim",
                        color = Color.Black,
                        fontSize = 42.sp,
                        fontFamily = FontFamily(Font(R.font.robotocondensedblack_font)))
                }
            }
        }
        Text(text = "*Once claimed, no refunds will be entertained",
            fontSize = 12.sp,
            color = Color.Red,
            modifier = Modifier.padding(top = 12.dp))
    }
}


package com.example.bakersfever.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bakersfever.R
import com.example.bakersfever.ui.theme.BrightPink

@Composable
fun AboutUsPage(){

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(40.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "About Us",
            fontSize = 32.sp,
            fontStyle = FontStyle.Normal,
            color = Color.Black,
            fontFamily = FontFamily(Font(R.font.robotocondensedblack_font)),
            modifier = Modifier
                .align(alignment = Alignment.Start)
        )
        Image(
            painter = painterResource(id = R.drawable.logo),
            contentDescription = null,
            modifier = Modifier
                .size(200.dp)
                .padding(top = 40.dp)
        )
        Column(modifier = Modifier
            .padding(20.dp)
            .fillMaxWidth()
            .background(BrightPink, RoundedCornerShape(16.dp))) {
            Text(
                text = stringResource(id = R.string.about_us),
                fontSize = 20.sp,
                color = Color.Black,
                fontFamily = FontFamily(Font(R.font.robotocondensed_font)),
                textAlign = TextAlign.Justify,
                modifier = Modifier.padding(20.dp)
                )
        }
    }
}
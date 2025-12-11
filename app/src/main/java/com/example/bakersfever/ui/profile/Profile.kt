package com.example.bakersfever.ui.profile


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.bakersfever.R
import com.example.bakersfever.data.user.PreferencesManager
import com.example.bakersfever.ui.theme.BrightPink
import com.example.bakersfever.ui.theme.DarkPink
import com.example.bakersfever.ui.theme.Pink
import com.example.bakersfever.ui.theme.RedPink
import com.example.bakersfever.ui.viewmodel.AppViewModelProvider
import com.example.bakersfever.ui.viewmodel.UserViewModel

@Composable
fun ProfilePage(onClickAboutUs:()->Unit, onLogout:()-> Unit, viewModel: UserViewModel = viewModel(factory = AppViewModelProvider.Factory),preferencesManager : PreferencesManager) {


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(40.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 24.dp)
        ) {
            Column (Modifier.padding(top = 16.dp, bottom = 16.dp, start = 88.dp).shadow(12.dp,
                RoundedCornerShape(24.dp))){
                Column(
                    modifier = Modifier
                        .fillMaxWidth()

                        .background(BrightPink, shape = RoundedCornerShape(16.dp))
                ) {
                    Text(
                        text = viewModel.getUserName(),
                        fontFamily = FontFamily(Font(R.font.robotocondensed_font)),
                        fontSize = 32.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .fillMaxWidth(),
                    )
                    Text(
                        text = viewModel.getPhoneNum(),
                        fontFamily = FontFamily(Font(R.font.robotocondensed_font)),
                        fontSize = 24.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .padding(top = 4.dp, bottom = 8.dp)
                            .fillMaxWidth(),
                    )
                }
            }
            //profile icon
            Box(modifier = Modifier
                .size(120.dp)
                .align(Alignment.CenterStart)
                .background(RedPink, CircleShape)){
                Box(modifier = Modifier
                    .size(92.dp)
                    .background(DarkPink, CircleShape)
                    .align(Alignment.Center)){
                    Column(
                        Modifier
                            .padding(12.dp)
                            .align(Alignment.TopCenter)){
                        Box(modifier = Modifier
                            .size(36.dp)
                            .background(RedPink, CircleShape)
                        ){
                            Box(modifier = Modifier
                                .align(Alignment.Center)
                                .size(16.dp)
                                .background(Pink, CircleShape))
                        }
                    }

                }
                Column (modifier = Modifier
                    .align(Alignment.BottomCenter)
                ){
                    Box(modifier = Modifier
                        .size(52.dp)
                        .background(RedPink, CircleShape)){
                        Box(modifier = Modifier
                            .size(28.dp)
                            .background(Pink, RoundedCornerShape(8.dp))
                            .align(Alignment.Center))
                    }
                }
            }
        }
        Text(
            text = "Settings",
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily(Font(R.font.robotocondensed_font)),
            fontSize = 32.sp,
            color = Color.Black,
            modifier = Modifier
                .align(Alignment.Start)
                .padding(top = 42.dp)
        )
        Column(Modifier.fillMaxWidth()) {
            Button(
                onClick = onClickAboutUs,
                Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp)
                    .shadow(12.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    contentColor = Color.Black,
                    containerColor = BrightPink
                ),
            ) {
                Text(
                    text = "About Us",
                    fontFamily = FontFamily(Font(R.font.robotocondensed_font)),
                    fontSize = 20.sp,


                    )
            }
            Button(
                onClick = { viewModel.logoutUser(onLogout, preferencesManager ) },
                Modifier
                    .fillMaxWidth()
                    .padding(top = 20.dp)
                    .shadow(12.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    contentColor = Color.Black,
                    containerColor = BrightPink
                ),
            ) {
                Text(
                    text = "Logout",
                    fontFamily = FontFamily(Font(R.font.robotocondensed_font)),
                    fontSize = 20.sp,

                    )

            }
        }
    }
}

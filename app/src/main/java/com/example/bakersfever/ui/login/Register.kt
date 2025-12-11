package com.example.bakersfever.ui.login

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bakersfever.R
import com.example.bakersfever.data.user.PreferencesManager
import com.example.bakersfever.ui.theme.Pink
import com.example.bakersfever.ui.viewmodel.UserViewModel

@Composable
fun RegisterPage(onLoginClick: () -> Unit,onRegisterClick: () -> Unit,viewModel: UserViewModel,preferencesManager: PreferencesManager) {
    val rochesterFont = FontFamily(Font(R.font.rocherster_font))
    var userName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val phonePattern = Regex("^01(?!5)\\d{1}\\d{7,8}$")
    var isValid by remember { mutableStateOf(true) }
    val context = LocalContext.current
    Column (modifier = Modifier
        .fillMaxSize()
        .background(Pink)
        .verticalScroll(rememberScrollState())
    ){
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(60.dp),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo),
                contentDescription = null,
                modifier = Modifier
                    .size(200.dp)
                    .padding(top = 40.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Register",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = rochesterFont,
                color = Color.White,
                modifier = Modifier
                    .align(alignment = Alignment.Start)
                    .padding(start = 16.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Column(modifier = Modifier,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                TextField(
                    value = userName,
                    onValueChange = { userName = it },
                    label = { Text(text = "Username", color = Color.White) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(unfocusedContainerColor = Pink, focusedContainerColor = Pink),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                )
                TextField(
                    value = phone,
                    onValueChange = {
                        phone = it
                        isValid = phonePattern.matches(it)
                                     },
                    label = { Text(text = "Phone Number",color = Color.White) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(unfocusedContainerColor = Pink, focusedContainerColor = Pink),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                )
                TextField(
                    value = password,
                    onValueChange = {  password = it },
                    label = { Text(text = "Password",color = Color.White) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(unfocusedContainerColor = Pink, focusedContainerColor = Pink),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )
            }
            Row (modifier = Modifier.padding(top = 8.dp )){
                Text(
                    text = "Already have an account? ",
                    fontSize = 12.sp,
                    color = Color.White
                )
                ClickableText(
                    text = AnnotatedString("Sign In Now"),
                    onClick = {onLoginClick()},
                    style = TextStyle(
                        textDecoration = TextDecoration.Underline,
                        fontStyle = FontStyle.Italic,
                        color = Color.Red,
                        fontSize = 12.sp
                    )
                )
            }
            Button(
                onClick = {
                    if (isValid) {
                        viewModel.registerValidate(
                            phone = phone,
                            userName = userName,
                            password = password,
                            onRegisterClick = onRegisterClick,
                            context = context,
                            preferencesManager = preferencesManager
                        )
                    } else
            Toast.makeText(context, "invalid Malaysia phone number", Toast.LENGTH_SHORT).show()
                          },
                colors = ButtonDefaults.buttonColors(contentColor = Color.Red, containerColor = Color.White),
                modifier = Modifier
                    .align(alignment = Alignment.End)
                    .padding(top = 12.dp)
            ) {
                Text(text = "Sign Up", color = Pink, fontSize = 16.sp)
            }

        }
    }
}


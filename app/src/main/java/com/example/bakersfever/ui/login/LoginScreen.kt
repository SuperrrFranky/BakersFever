 package com.example.bakersfever.ui.login


import android.util.Log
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
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.bakersfever.R
import com.example.bakersfever.data.user.PreferencesManager
import com.example.bakersfever.ui.theme.Pink
import com.example.bakersfever.ui.viewmodel.UserViewModel

 @Composable
fun Login(onRegisterClick :()-> Unit, viewModel: UserViewModel,onLoginClick:()->Unit,preferencesManager: PreferencesManager) {
    val rochesterFont = FontFamily(Font(R.font.rocherster_font))
     var phoneNum by remember { mutableStateOf("") }
     var password by remember { mutableStateOf("") }
     var showPassword by remember { mutableStateOf(value = false) }
     val phonePattern = Regex("^01(?!5)\\d{1}\\d{7,8}|0000$")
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
                text = "Login",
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
                    value = phoneNum,
                    onValueChange = {
                        phoneNum = it
                        isValid = phonePattern.matches(it)
                    },
                    label = { Text(text = "Phone Number", color = Color.White) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(unfocusedContainerColor = Pink, focusedContainerColor = Pink),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    )
                TextField(
                    value = password,
                    onValueChange = {  password = it },
                    visualTransformation = if (showPassword) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    label = { Text(text = "Password",color = Color.White) },
                    singleLine = true,
                    colors = TextFieldDefaults.colors(unfocusedContainerColor = Pink, focusedContainerColor = Pink),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        if (showPassword) {
                            IconButton(onClick = { showPassword = false }) {
                                Image(painter = painterResource(id = R.drawable.visibility_icon), contentDescription = null )
                            }
                        } else {
                            IconButton(
                                onClick = { showPassword = true }) {
                                Image(painter = painterResource(id = R.drawable.visibility_off_icon), contentDescription = null )
                            }
                        }
                    }
                )
            }
            Row (modifier = Modifier.padding(top = 8.dp )){
                Text(
                    text = "Don't have an account? ",
                    fontSize = 12.sp,
                    color = Color.White
                )
                ClickableText(
                    text = AnnotatedString("Sign Up Now"),
                    onClick = {onRegisterClick()},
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
                        viewModel.loginUser(
                            phone = phoneNum,
                            password = password,
                            context = context,
                            onLoginClick = onLoginClick,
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
                Text(text = "Login", color = Pink, fontSize = 16.sp)
            }
        }
    }
}




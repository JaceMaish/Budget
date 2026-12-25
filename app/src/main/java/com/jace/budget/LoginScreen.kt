package com.jace.budget

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LoginScreen(
    isSettingUp: Boolean,
    onSuccess: (String) -> Unit,
    onReset: (() -> Unit)? = null,
    onBiometric: (() -> Unit)? = null
) {
    var passcodeText by remember { mutableStateOf("") }
    var confirmPasscodeText by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var authError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BgDark
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = LightGreen,
                modifier = Modifier.size(72.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = Green,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Text(
                text = if (isSettingUp) "Set Up Passcode" else "Unlock MyBudget",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = if (isSettingUp) "Create a 4+ digit PIN to protect your financials." else "Enter your passcode to view your balance and spendings.",
                color = SubtextGray,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(32.dp))

            OutlinedTextField(
                value = passcodeText,
                onValueChange = {
                    passcodeText = it
                    authError = false
                    if (!isSettingUp && it.length >= 4) {
                        onSuccess(it)
                    }
                },
                label = { Text(if (isSettingUp) "Enter Passcode" else "Passcode (e.g. 1234)") },
                textStyle = LocalTextStyle.current.copy(color = Color.White),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (passwordVisible) "Hide passcode" else "Show passcode",
                            tint = SubtextGray
                        )
                    }
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Green,
                    unfocusedBorderColor = SubtextGray,
                    focusedLabelColor = Green,
                    unfocusedLabelColor = SubtextGray,
                    cursorColor = Green
                ),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (isSettingUp) {
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = confirmPasscodeText,
                    onValueChange = {
                        confirmPasscodeText = it
                        authError = false
                    },
                    label = { Text("Confirm Passcode") },
                    textStyle = LocalTextStyle.current.copy(color = Color.White),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = Green,
                        unfocusedBorderColor = SubtextGray,
                        focusedLabelColor = Green,
                        unfocusedLabelColor = SubtextGray,
                        cursorColor = Green
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (authError) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = errorMessage,
                    color = Red,
                    fontSize = 12.sp
                )
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = {
                    if (isSettingUp) {
                        if (passcodeText.length >= 4 && passcodeText == confirmPasscodeText) {
                            onSuccess(passcodeText)
                        } else {
                            authError = true
                            errorMessage = "Passcodes do not match or are too short (min 4 digits)."
                        }
                    } else {
                        if (passcodeText.isNotEmpty()) {
                            onSuccess(passcodeText)
                        } else {
                            authError = true
                            errorMessage = "Please enter your passcode."
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Green),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = if (isSettingUp) "Save & Unlock" else "Unlock",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            if (!isSettingUp && onBiometric != null) {
                Spacer(Modifier.height(12.dp))
                OutlinedButton(
                    onClick = onBiometric,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Green)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock, // or fingerprint/lock icon
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Unlock with Biometrics", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (!isSettingUp && onReset != null) {
                Spacer(Modifier.height(12.dp))
                TextButton(onClick = onReset) {
                    Text("Reset Passcode", color = SubtextGray)
                }
            }
        }
    }
}

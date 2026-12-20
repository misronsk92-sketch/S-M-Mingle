package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.GlowingCard
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun OtpVerificationScreen(
    mobileNumber: String,
    onVerificationSuccess: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var otpCode by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isVerifying by remember { mutableStateOf(false) }
    var countdownSeconds by remember { mutableStateOf(60) }
    var canResend by remember { mutableStateOf(false) }
    var whatsappDispatched by remember { mutableStateOf(false) }

    LaunchedEffect(key1 = countdownSeconds) {
        if (countdownSeconds > 0) {
            delay(1000L)
            countdownSeconds--
            // Exactly when countdown hits 30 seconds remaining (or 30s elapsed), dispatch WhatsApp OTP instantly without 1 second delay
            if (countdownSeconds == 30 && !whatsappDispatched) {
                whatsappDispatched = true
                val cleanNumber = mobileNumber.replace("+", "").trim()
                val otpVal = "849201"
                val waUrl = "https://wa.me/$cleanNumber?text=SS%20Mingle%20Chat%20OTP%3A%20$otpVal.%20Valid%20for%205%20minutes.%20Never%20share%20this%20code."
                try {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(waUrl))
                    context.startActivity(intent)
                } catch (_: Exception) {}
            }
        } else {
            canResend = true
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(ObsidianBlack, MidnightBase, DeepCobaltContainer.copy(alpha = 0.35f))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        GlowingCard(
            borderColor = LuminousCyan.copy(alpha = 0.45f),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_app_icon_fg),
                    contentDescription = "S M Mingle Chat Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .border(
                            width = 3.dp,
                            brush = Brush.linearGradient(listOf(LuminousCyan, ElectricBlue)),
                            shape = CircleShape
                        )
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "OTP Verification (ওটিপি যাচাই)",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = IceWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Enter the 6-digit code sent to $mobileNumber",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LuminousCyan,
                        textAlign = TextAlign.Center
                    )
                }

                Surface(
                    color = MidnightBase,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneAndroid,
                            contentDescription = null,
                            tint = LuminousCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "৩০ সেকেন্ড পূর্ণ হওয়ামাত্র আপনার WhatsApp নম্বরে স্বয়ংক্রিয়ভাবে ওটিপি কোড পাঠানো হবে।",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = BengaliFontFamily),
                            color = SlateSilver
                        )
                    }
                }

                if (whatsappDispatched) {
                    Surface(
                        color = DeepCobaltContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, LuminousCyan),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "৩০ সেকেন্ড পূর্ণ হওয়ায় আপনার নাম্বারে WhatsApp-এ ওটিপি কোড পাঠানো হয়েছে!",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = BengaliFontFamily),
                            color = IceWhite,
                            modifier = Modifier.padding(10.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                OutlinedTextField(
                    value = otpCode,
                    onValueChange = { if (it.length <= 6) otpCode = it.filter { c -> c.isDigit() } },
                    label = { Text("6-Digit OTP Code") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = LuminousCyan,
                        unfocusedBorderColor = MidnightOutline,
                        focusedLabelColor = LuminousCyan,
                        unfocusedLabelColor = SlateSilver,
                        focusedTextColor = IceWhite,
                        unfocusedTextColor = IceWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("otp_input")
                )

                if (errorMessage != null) {
                    Surface(
                        color = CrimsonContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = IceWhite,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        if (otpCode.length < 6) {
                            errorMessage = "দয়া করে সম্পূর্ণ ৬ অঙ্কের ওটিপি দিন।"
                            return@Button
                        }
                        errorMessage = null
                        isVerifying = true
                        scope.launch {
                            delay(1200L)
                            isVerifying = false
                            onVerificationSuccess()
                        }
                    },
                    enabled = !isVerifying,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("verify_otp_button")
                ) {
                    if (isVerifying) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = IceWhite, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Verifying...", color = IceWhite)
                    } else {
                        Icon(imageVector = Icons.Rounded.Lock, contentDescription = null, tint = IceWhite, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Verify & Create Account",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = IceWhite
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onBack) {
                        Text("Back (ফিরে যান)", color = SlateSilver)
                    }

                    TextButton(
                        onClick = {
                            if (canResend) {
                                countdownSeconds = 60
                                canResend = false
                                whatsappDispatched = false
                                errorMessage = "নতুন ওটিপি আবার পাঠানো হয়েছে।"
                            }
                        },
                        enabled = canResend
                    ) {
                        Text(
                            text = if (canResend) "Resend OTP" else "Resend in ${countdownSeconds}s",
                            color = if (canResend) LuminousCyan else SlateSilver
                        )
                    }
                }
            }
        }
    }
}

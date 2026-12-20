package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Phone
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
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.onGoogleSignInClicked
import com.example.ui.components.GlowingCard
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistrationScreen(
    onAuthSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    onProceedToOtp: (name: String, fullName: String, age: Int, mobile: String, dpUri: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var name by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var ageStr by remember { mutableStateOf("") }
    var mobileNumber by remember { mutableStateOf("") }
    var selectedCountryCode by remember { mutableStateOf("+91") }
    var dpUri by remember { mutableStateOf<Uri?>(null) }

    var countryDropdownExpanded by remember { mutableStateOf(false) }
    val countryCodes = listOf("+91", "+880", "+1", "+44", "+971", "+966")

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            dpUri = uri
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
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        GlowingCard(
            borderColor = LuminousCyan.copy(alpha = 0.45f),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 500.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Logo
                Image(
                    painter = painterResource(id = R.drawable.img_app_icon_fg),
                    contentDescription = "S M Mingle Chat Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .border(
                            width = 3.dp,
                            brush = Brush.linearGradient(listOf(LuminousCyan, ElectricBlue)),
                            shape = CircleShape
                        )
                )

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "S M Mingle Chat",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = IceWhite
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "নতুন অ্যাকাউন্ট তৈরি করুন (Register)",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = BengaliFontFamily),
                        color = LuminousCyan,
                        textAlign = TextAlign.Center
                    )
                }

                // Circular DP Upload with Camera Icon
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(MidnightBase)
                        .border(2.dp, LuminousCyan, CircleShape)
                        .clickable {
                            imagePickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("dp_upload_button"),
                    contentAlignment = Alignment.Center
                ) {
                    if (dpUri != null) {
                        Image(
                            painter = coil.compose.rememberAsyncImagePainter(dpUri),
                            contentDescription = "Profile Picture Preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = null,
                                tint = LuminousCyan,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "DP",
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateSilver
                            )
                        }
                    }
                }

                // Name
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Display Name (নাম)") },
                    singleLine = true,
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
                        .testTag("reg_name_input")
                )

                // Full Name
                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it },
                    label = { Text("Full Name (পূর্ণ নাম)") },
                    singleLine = true,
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
                        .testTag("reg_fullname_input")
                )

                // Age
                OutlinedTextField(
                    value = ageStr,
                    onValueChange = { ageStr = it.filter { c -> c.isDigit() } },
                    label = { Text("Age (বয়স - সর্বনিম্ন ১৩)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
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
                        .testTag("reg_age_input")
                )

                // Mobile Number with Country Code
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.width(110.dp)) {
                        OutlinedButton(
                            onClick = { countryDropdownExpanded = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MidnightOutline),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = MidnightBase),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(selectedCountryCode, color = IceWhite)
                        }
                        DropdownMenu(
                            expanded = countryDropdownExpanded,
                            onDismissRequest = { countryDropdownExpanded = false }
                        ) {
                            countryCodes.forEach { code ->
                                DropdownMenuItem(
                                    text = { Text(code) },
                                    onClick = {
                                        selectedCountryCode = code
                                        countryDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = mobileNumber,
                        onValueChange = { mobileNumber = it.filter { c -> c.isDigit() } },
                        label = { Text("Mobile Number (মোবাইল নম্বর)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LuminousCyan,
                            unfocusedBorderColor = MidnightOutline,
                            focusedLabelColor = LuminousCyan,
                            unfocusedLabelColor = SlateSilver,
                            focusedTextColor = IceWhite,
                            unfocusedTextColor = IceWhite
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("reg_mobile_input")
                    )
                }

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

                Spacer(modifier = Modifier.height(4.dp))

                // Create Account with Mobile OTP
                Button(
                    onClick = {
                        val trimmedName = name.trim()
                        val trimmedFull = fullName.trim()
                        val age = ageStr.toIntOrNull() ?: 0
                        val trimmedMobile = mobileNumber.trim()

                        if (trimmedName.isEmpty() || trimmedFull.isEmpty()) {
                            errorMessage = "দয়া করে নাম ও পূর্ণ নাম লিখুন।"
                            return@Button
                        }
                        if (age < 13 || age > 120) {
                            errorMessage = "সঠিক বয়স দিন (কমপক্ষে ১৩ বছর)।"
                            return@Button
                        }
                        if (trimmedMobile.length < 8) {
                            errorMessage = "সঠিক মোবাইল নম্বর দিন।"
                            return@Button
                        }
                        errorMessage = null
                        val fullMobileNumber = "$selectedCountryCode$trimmedMobile"
                        onProceedToOtp(trimmedName, trimmedFull, age, fullMobileNumber, dpUri?.toString())
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("create_with_mobile_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Phone,
                        contentDescription = null,
                        tint = IceWhite,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Create Account with Mobile OTP",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = IceWhite
                    )
                }

                // Create Account with Google
                Button(
                    onClick = {
                        val trimmedName = name.trim()
                        if (trimmedName.isEmpty()) {
                            errorMessage = "দয়া করে নাম লিখুন।"
                            return@Button
                        }
                        errorMessage = null
                        isLoading = true
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isLoading = false
                                onAuthSuccess()
                            },
                            onAuthError = { msg ->
                                isLoading = false
                                errorMessage = msg
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isLoading = false
                            }
                        )
                    },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = DeepCobaltContainer),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, LuminousCyan.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("create_with_google_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = IceWhite, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Connecting Google...", color = IceWhite)
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = LuminousCyan,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Create Account with Google",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = IceWhite
                        )
                    }
                }

                TextButton(onClick = onNavigateToLogin) {
                    Text(
                        text = "Already have an account? Log In (লগইন করুন)",
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = BengaliFontFamily),
                        color = LuminousCyan
                    )
                }
            }
        }
    }
}

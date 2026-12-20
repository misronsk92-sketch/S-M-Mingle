package com.example.ui.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.auth.OFFICIAL_OWNER_GOOGLE_EMAIL
import com.example.auth.attemptAutoSignIn
import com.example.auth.onGoogleSignInClicked
import com.example.ui.components.GlowingCard
import com.example.ui.theme.BengaliFontFamily
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.CrimsonContainer
import com.example.ui.theme.DeepCobaltContainer
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.IceWhite
import com.example.ui.theme.LuminousCyan
import com.example.ui.theme.MidnightBase
import com.example.ui.theme.MidnightOutline
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.SlateSilver

const val ONBOARDING_PREFS_NAME = "ssmingle_onboarding"
const val KEY_PENDING_NAME = "pending_display_name"
const val KEY_PENDING_HANDLE = "pending_handle"

@Composable
fun InstagramAuthScreen(
    onAuthSuccess: () -> Unit,
    initialBannerMessage: String? = null,
    onDismissInitialBanner: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var isSignUp by remember { mutableStateOf(true) }
    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }

    var isLoading by remember { mutableStateOf(true) }
    var loadingLabel by remember { mutableStateOf("Google সেশন যাচাই হচ্ছে...") }
    var errorMessage by remember(initialBannerMessage) { mutableStateOf(initialBannerMessage) }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = {
                isLoading = false
                onDismissInitialBanner()
                onAuthSuccess()
            },
            onUnauthenticated = {
                isLoading = false
            },
            scope = scope,
            onAuthError = { msg ->
                isLoading = false
                errorMessage = msg
            },
            onSessionExpired = { msg ->
                isLoading = false
                errorMessage = msg
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(ObsidianBlack, MidnightBase, DeepCobaltContainer.copy(alpha = 0.4f))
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
                .widthIn(max = 440.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_app_icon_fg),
                    contentDescription = "S M Mingle Chat Logo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(88.dp)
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
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontFamily = BengaliFontFamily
                        ),
                        color = IceWhite
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isSignUp) {
                            "ইনস্টাগ্রাম স্টাইলে নিরাপদ অ্যাকাউন্ট তৈরি করুন"
                        } else {
                            "আপনার অ্যাকাউন্টে নিরাপদে লগইন করুন"
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = BengaliFontFamily),
                        color = LuminousCyan,
                        textAlign = TextAlign.Center
                    )
                }

                if (isSignUp) {
                    OutlinedTextField(
                        value = fullName,
                        onValueChange = { fullName = it.take(50) },
                        label = { Text("Full Name (পূর্ণ নাম - ঐচ্ছিক)") },
                        leadingIcon = {
                            Icon(imageVector = Icons.Rounded.Person, contentDescription = null, tint = LuminousCyan)
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LuminousCyan,
                            unfocusedBorderColor = MidnightOutline,
                            focusedTextColor = IceWhite,
                            unfocusedTextColor = IceWhite,
                            focusedContainerColor = MidnightBase,
                            unfocusedContainerColor = MidnightBase
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_full_name_input")
                    )

                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it.take(24) },
                        label = { Text("Username (ইউজারনেম যেমন @username)") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = LuminousCyan,
                            unfocusedBorderColor = MidnightOutline,
                            focusedTextColor = IceWhite,
                            unfocusedTextColor = IceWhite,
                            focusedContainerColor = MidnightBase,
                            unfocusedContainerColor = MidnightBase
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_username_input")
                    )
                }

                Surface(
                    color = MidnightBase,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ElectricBlue.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VerifiedUser,
                            contentDescription = "Google OAuth Security",
                            tint = LuminousCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "নিরাপদ Google OAuth সংযোগ: প্রথমবার অনুমোদনের পর আপনার লগইন অবস্থা মনে রাখা হবে। অফিসিয়াল ওনার ($OFFICIAL_OWNER_GOOGLE_EMAIL) সাইন-ইন করলে স্বয়ংক্রিয়ভাবে Owner Dashboard খুলবে—অন্য কোনো Google অ্যাকাউন্টে Owner Access থাকবে না।",
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = BengaliFontFamily),
                            color = SlateSilver
                        )
                    }
                }

                if (errorMessage != null) {
                    Surface(
                        color = CrimsonContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_error_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = "Authentication Error",
                                tint = CrimsonAlert,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = errorMessage!!,
                                style = MaterialTheme.typography.bodySmall.copy(fontFamily = BengaliFontFamily),
                                color = IceWhite,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        errorMessage = null
                        onDismissInitialBanner()
                        val prefs = context.getSharedPreferences(ONBOARDING_PREFS_NAME, Context.MODE_PRIVATE)
                        if (isSignUp && (fullName.isNotBlank() || username.isNotBlank())) {
                            prefs.edit()
                                .putString(KEY_PENDING_NAME, fullName.trim())
                                .putString(KEY_PENDING_HANDLE, username.trim())
                                .apply()
                        } else {
                            prefs.edit().clear().apply()
                        }

                        loadingLabel = "Google OAuth দিয়ে যাচাই হচ্ছে..."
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
                                errorMessage = "Google সাইন-ইন বাতিল করা হয়েছে। সংযোগ করতে আবার নিচের বাটনে ট্যাপ করুন।"
                            }
                        )
                    },
                    enabled = !isLoading,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("instagram_auth_submit_button")
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color = IceWhite,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = loadingLabel,
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = BengaliFontFamily),
                            color = IceWhite
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = IceWhite,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isSignUp) {
                                "Continue with Gmail / Google (নিবন্ধন)"
                            } else {
                                "Log In with Gmail / Google (লগইন)"
                            },
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontFamily = BengaliFontFamily
                            ),
                            color = IceWhite
                        )
                    }
                }

                TextButton(
                    onClick = {
                        isSignUp = !isSignUp
                        errorMessage = null
                        onDismissInitialBanner()
                    },
                    modifier = Modifier.testTag("auth_mode_toggle_button")
                ) {
                    Text(
                        text = if (isSignUp) {
                            "আগে থেকেই অ্যাকাউন্ট আছে? লগইন করুন (Log In)"
                        } else {
                            "নতুন অ্যাকাউন্ট খুলতে চান? সাইন আপ করুন (Sign Up)"
                        },
                        color = LuminousCyan,
                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = BengaliFontFamily)
                    )
                }
            }
        }
    }
}

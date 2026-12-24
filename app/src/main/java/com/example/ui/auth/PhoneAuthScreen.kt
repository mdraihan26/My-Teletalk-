package com.example.ui.auth

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.core.view.WindowCompat
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.LocalAppStrings
import com.example.data.local.LocalTeletalkRepository
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.TeletalkWordmark
import com.example.ui.theme.TeletalkGreen
import com.example.ui.theme.TeletalkGreenContainer
import com.example.ui.theme.TeletalkGreenDark
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class AuthStep {
    LOGIN,
    REGISTER,
    OTP_VERIFY_REGISTER,
    FORGOT_PHONE,
    OTP_VERIFY_RESET
}

private data class PendingRegistration(
    val phone: String,
    val password: String,
    val name: String,
    val gender: String,
    val birthday: String,
    val address: String
)

/**
 * Direct Phone Number + Real SMS OTP Registration + Password Login screen (zero Google sign-in UI).
 * Uses Firebase PhoneAuthProvider for real SMS OTP verification and Room + PBKDF2 for local account login.
 */
@Composable
fun PhoneAuthScreen(
    repository: LocalTeletalkRepository,
    languageCode: String,
    onToggleLanguage: () -> Unit,
    onLoginSuccess: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val view = LocalView.current
    val scope = rememberCoroutineScope()
    val bn = languageCode == "bn"

    DisposableEffect(view) {
        val window = context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val previous = controller?.isAppearanceLightStatusBars ?: false
        controller?.isAppearanceLightStatusBars = true
        onDispose {
            controller?.isAppearanceLightStatusBars = previous
        }
    }

    var step by remember { mutableStateOf(AuthStep.LOGIN) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var otpConfigBlocked by remember { mutableStateOf(false) }
    var successBanner by remember { mutableStateOf<String?>(null) }

    // Login state
    var loginPhone by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }
    var loginShowPassword by remember { mutableStateOf(false) }
    var keepLoggedIn by remember { mutableStateOf(true) }

    // Register state
    var regName by remember { mutableStateOf("") }
    var regPhone by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regConfirmPassword by remember { mutableStateOf("") }
    var regGender by remember { mutableStateOf("Male") }
    var regBirthday by remember { mutableStateOf("") }
    var regAddress by remember { mutableStateOf("") }
    var regShowPassword by remember { mutableStateOf(false) }
    var pendingRegistration by remember { mutableStateOf<PendingRegistration?>(null) }

    // Real Firebase SMS OTP & Reset state
    var verificationId by remember { mutableStateOf<String?>(null) }
    var resendToken by remember { mutableStateOf<PhoneAuthProvider.ForceResendingToken?>(null) }
    var otpSentToE164 by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var resendCooldownSec by remember { mutableIntStateOf(0) }
    var resetPhone by remember { mutableStateOf("") }
    var resetNewPassword by remember { mutableStateOf("") }

    LaunchedEffect(step, resendCooldownSec) {
        if ((step == AuthStep.OTP_VERIFY_REGISTER || step == AuthStep.OTP_VERIFY_RESET) && resendCooldownSec > 0) {
            delay(1000L)
            resendCooldownSec -= 1
        }
    }

    val finishVerifiedAction: suspend (isRegister: Boolean) -> Unit = { isRegister ->
        if (isRegister) {
            val pending = pendingRegistration
            if (pending == null) {
                isLoading = false
                errorMessage = if (bn) "রেজিস্ট্রেশন তথ্য পাওয়া যায়নি।" else "Registration session missing. Please try again."
            } else {
                repository.registerAccount(
                    rawPhone = pending.phone,
                    password = pending.password,
                    displayName = pending.name,
                    gender = pending.gender,
                    birthday = pending.birthday,
                    address = pending.address,
                    languageCode = languageCode
                ).onSuccess { registeredPhone ->
                    isLoading = false
                    loginPhone = registeredPhone
                    loginPassword = ""
                    pendingRegistration = null
                    verificationId = null
                    resendToken = null
                    otpInput = ""
                    successBanner = if (bn) {
                        "রেজিস্ট্রেশন সফল! এখন নম্বর ও পাসওয়ার্ড দিয়ে লগইন করুন।"
                    } else {
                        "Registration successful! Login with your number and password."
                    }
                    step = AuthStep.LOGIN
                }.onFailure { err ->
                    isLoading = false
                    errorMessage = err.message ?: "Registration failed."
                }
            }
        } else {
            repository.resetPasswordByPhone(resetPhone, resetNewPassword)
                .onSuccess {
                    isLoading = false
                    loginPhone = repository.normalizePhone(resetPhone)
                    loginPassword = ""
                    verificationId = null
                    resendToken = null
                    otpInput = ""
                    successBanner = if (bn) {
                        "পাসওয়ার্ড পরিবর্তন হয়েছে! নতুন পাসওয়ার্ড দিয়ে লগইন করুন।"
                    } else {
                        "Password updated! Login with your new password."
                    }
                    step = AuthStep.LOGIN
                }.onFailure { err ->
                    isLoading = false
                    errorMessage = err.message ?: "Failed to reset password."
                }
        }
    }

    val handleAutoVerified: (PhoneAuthCredential, Boolean) -> Unit = { credential, isRegister ->
        scope.launch {
            isLoading = true
            errorMessage = null
            PhoneOtpHelper.verifyWithCredential(context, credential)
                .onSuccess { finishVerifiedAction(isRegister) }
                .onFailure { err ->
                    isLoading = false
                    errorMessage = PhoneOtpHelper.friendlyFirebaseError(err, bn)
                }
        }
    }

    val dispatchRealOtp: (String, Boolean, PhoneAuthProvider.ForceResendingToken?) -> Unit =
        { targetPhone, isRegister, token ->
            isLoading = true
            errorMessage = null
            otpConfigBlocked = false
            PhoneOtpHelper.sendOtp(
                context = context,
                rawPhone = targetPhone,
                resendToken = token,
                bn = bn,
                onCodeSent = { vId, newToken, e164 ->
                    isLoading = false
                    otpConfigBlocked = false
                    verificationId = vId
                    resendToken = newToken
                    otpSentToE164 = e164
                    otpInput = ""
                    resendCooldownSec = 60
                    step = if (isRegister) AuthStep.OTP_VERIFY_REGISTER else AuthStep.OTP_VERIFY_RESET
                },
                onAutoVerified = { credential ->
                    handleAutoVerified(credential, isRegister)
                },
                onFailure = { msg, blocked ->
                    isLoading = false
                    errorMessage = msg
                    otpConfigBlocked = blocked && isRegister
                }
            )
        }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step != AuthStep.LOGIN) {
                    TextButton(
                        onClick = {
                            errorMessage = null
                            otpConfigBlocked = false
                            successBanner = null
                            step = when (step) {
                                AuthStep.OTP_VERIFY_REGISTER -> AuthStep.REGISTER
                                AuthStep.OTP_VERIFY_RESET -> AuthStep.FORGOT_PHONE
                                else -> AuthStep.LOGIN
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (bn) "পিছনে" else "Back")
                    }
                } else {
                    Spacer(modifier = Modifier.width(8.dp))
                }
                LanguageTogglePill(languageCode = languageCode, onToggle = onToggleLanguage)
            }

            Spacer(modifier = Modifier.height(14.dp))
            TeletalkWordmark(darkText = true)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (bn) "আপডেটেড সংস্করণ • নম্বর ও পাসওয়ার্ড লগইন" else "Updated Edition • Number & Password",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (step == AuthStep.LOGIN || step == AuthStep.REGISTER) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = TeletalkGreenContainer.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 440.dp)
                ) {
                    Row(modifier = Modifier.padding(4.dp)) {
                        listOf(
                            AuthStep.LOGIN to if (bn) "লগইন" else "Login",
                            AuthStep.REGISTER to if (bn) "রেজিস্ট্রেশন" else "Register"
                        ).forEach { (tabStep, label) ->
                            val selected = step == tabStep
                            Surface(
                                onClick = {
                                    errorMessage = null
                                    otpConfigBlocked = false
                                    successBanner = null
                                    step = tabStep
                                },
                                shape = RoundedCornerShape(24.dp),
                                color = if (selected) TeletalkGreen else Color.Transparent,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag(if (tabStep == AuthStep.LOGIN) "tab_login" else "tab_register")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = label,
                                        color = if (selected) Color.White else TeletalkGreenDark,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 440.dp),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                AnimatedContent(
                    targetState = step,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "phone_auth_step"
                ) { currentStep ->
                    Column(
                        modifier = Modifier.padding(22.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (successBanner != null && currentStep == AuthStep.LOGIN) {
                            Surface(
                                color = TeletalkGreenContainer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = TeletalkGreenDark)
                                    Text(
                                        text = successBanner!!,
                                        color = TeletalkGreenDark,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        when (currentStep) {
                            AuthStep.LOGIN -> {
                                Text(
                                    text = if (bn) "আপনার একাউন্টে লগইন করুন" else "Sign in with Number",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (bn) {
                                        "রেজিস্টার করা মোবাইল নম্বর ও পাসওয়ার্ড দিয়ে প্রবেশ করুন।"
                                    } else {
                                        "Enter your registered mobile number and password."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                OutlinedTextField(
                                    value = loginPhone,
                                    onValueChange = {
                                        loginPhone = it.filter { c -> c.isDigit() || c == '+' }.take(16)
                                        errorMessage = null
                                    },
                                    label = { Text(strings.phoneNumber) },
                                    placeholder = { Text("015XXXXXXXX") },
                                    leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = TeletalkGreen) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(28.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_phone_input")
                                )

                                OutlinedTextField(
                                    value = loginPassword,
                                    onValueChange = {
                                        loginPassword = it.take(64)
                                        errorMessage = null
                                    },
                                    label = { Text(if (bn) "পাসওয়ার্ড" else "Password") },
                                    placeholder = { Text(if (bn) "আপনার পাসওয়ার্ড দিন" else "Enter password") },
                                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = TeletalkGreen) },
                                    trailingIcon = {
                                        IconButton(onClick = { loginShowPassword = !loginShowPassword }) {
                                            Icon(
                                                imageVector = if (loginShowPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                contentDescription = if (loginShowPassword) "Hide password" else "Show password"
                                            )
                                        }
                                    },
                                    visualTransformation = if (loginShowPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                    singleLine = true,
                                    shape = RoundedCornerShape(28.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("login_password_input")
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(
                                            checked = keepLoggedIn,
                                            onCheckedChange = { keepLoggedIn = it },
                                            colors = CheckboxDefaults.colors(checkedColor = TeletalkGreen)
                                        )
                                        Text(
                                            text = if (bn) "লগইন রাখুন" else "Keep logged in",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            resetPhone = loginPhone
                                            resetNewPassword = ""
                                            errorMessage = null
                                            successBanner = null
                                            step = AuthStep.FORGOT_PHONE
                                        }
                                    ) {
                                        Text(
                                            text = if (bn) "পাসওয়ার্ড ভুলে গেছেন?" else "Forgot?",
                                            color = TeletalkGreenDark,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        if (repository.normalizePhone(loginPhone).length < 10) {
                                            errorMessage = if (bn) "সঠিক মোবাইল নম্বর দিন (যেমন: 015XXXXXXXX)।" else "Enter a valid mobile number (e.g. 015XXXXXXXX)."
                                            return@Button
                                        }
                                        if (loginPassword.isEmpty()) {
                                            errorMessage = if (bn) "পাসওয়ার্ড লিখুন।" else "Enter your password."
                                            return@Button
                                        }
                                        isLoading = true
                                        errorMessage = null
                                        successBanner = null
                                        scope.launch {
                                            repository.loginWithPassword(loginPhone, loginPassword, keepLoggedIn)
                                                .onSuccess { account ->
                                                    isLoading = false
                                                    onLoginSuccess(account.userId)
                                                }
                                                .onFailure { err ->
                                                    isLoading = false
                                                    errorMessage = err.message ?: "Login failed."
                                                }
                                        }
                                    },
                                    enabled = !isLoading,
                                    shape = RoundedCornerShape(28.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = TeletalkGreen, contentColor = Color.White),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("login_submit_button")
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Text(if (bn) "লগইন করুন" else "Login", fontWeight = FontWeight.Bold)
                                    }
                                }

                                OutlinedButton(
                                    onClick = {
                                        regPhone = loginPhone
                                        errorMessage = null
                                        successBanner = null
                                        step = AuthStep.REGISTER
                                    },
                                    enabled = !isLoading,
                                    shape = RoundedCornerShape(28.dp),
                                    border = BorderStroke(1.dp, TeletalkGreen.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Text(
                                        text = if (bn) "নতুন একাউন্ট তৈরি করুন" else "Create New Account",
                                        color = TeletalkGreenDark,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            AuthStep.REGISTER -> {
                                Text(
                                    text = if (bn) "নতুন একাউন্ট রেজিস্ট্রেশন" else "Register with Real SMS OTP",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (bn) {
                                        "নম্বর ও পাসওয়ার্ড দিন — আপনার আসল নম্বরে SMS OTP পাঠানো হবে।"
                                    } else {
                                        "Enter your number and set a password. A real 6-digit SMS OTP will be sent to your phone."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                OutlinedTextField(
                                    value = regName,
                                    onValueChange = {
                                        regName = it.take(80)
                                        errorMessage = null
                                    },
                                    label = { Text(if (bn) "পূর্ণ নাম" else "Full Name") },
                                    leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null, tint = TeletalkGreen) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(28.dp),
                                    modifier = Modifier.fillMaxWidth().testTag("reg_name_input")
                                )

                                OutlinedTextField(
                                    value = regPhone,
                                    onValueChange = {
                                        regPhone = it.filter { c -> c.isDigit() || c == '+' }.take(16)
                                        errorMessage = null
                                        otpConfigBlocked = false
                                    },
                                    label = { Text(strings.phoneNumber) },
                                    placeholder = { Text("015XXXXXXXX") },
                                    supportingText = {
                                        if (regPhone.filter { it.isDigit() }.length >= 10) {
                                            Text(
                                                if (bn) "SMS যাবে: ${toE164Phone(regPhone)}"
                                                else "SMS will be sent to ${toE164Phone(regPhone)}",
                                                color = TeletalkGreenDark
                                            )
                                        }
                                    },
                                    leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = TeletalkGreen) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(28.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier.fillMaxWidth().testTag("reg_phone_input")
                                )

                                OutlinedTextField(
                                    value = regPassword,
                                    onValueChange = {
                                        regPassword = it.take(64)
                                        errorMessage = null
                                    },
                                    label = { Text(if (bn) "পাসওয়ার্ড (কমপক্ষে ৬ অক্ষর)" else "Password (min 6 chars)") },
                                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = TeletalkGreen) },
                                    trailingIcon = {
                                        IconButton(onClick = { regShowPassword = !regShowPassword }) {
                                            Icon(
                                                imageVector = if (regShowPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                contentDescription = if (regShowPassword) "Hide password" else "Show password"
                                            )
                                        }
                                    },
                                    visualTransformation = if (regShowPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                    singleLine = true,
                                    shape = RoundedCornerShape(28.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    modifier = Modifier.fillMaxWidth().testTag("reg_password_input")
                                )

                                OutlinedTextField(
                                    value = regConfirmPassword,
                                    onValueChange = {
                                        regConfirmPassword = it.take(64)
                                        errorMessage = null
                                    },
                                    label = { Text(if (bn) "পাসওয়ার্ড নিশ্চিত করুন" else "Confirm Password") },
                                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = TeletalkGreen) },
                                    visualTransformation = if (regShowPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                    singleLine = true,
                                    shape = RoundedCornerShape(28.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    modifier = Modifier.fillMaxWidth().testTag("reg_confirm_password_input")
                                )

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    listOf("Male", "Female", "Other").forEach { option ->
                                        FilterChip(
                                            selected = regGender == option,
                                            onClick = { regGender = option },
                                            label = { Text(option) }
                                        )
                                    }
                                }

                                OutlinedTextField(
                                    value = regBirthday,
                                    onValueChange = { regBirthday = it.take(40) },
                                    label = { Text(if (bn) "জন্মদিন (ঐচ্ছিক)" else "Birthday (Optional)") },
                                    placeholder = { Text("26 Nov, 2005") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(28.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = regAddress,
                                    onValueChange = { regAddress = it.take(160) },
                                    label = { Text(if (bn) "ঠিকানা (ঐচ্ছিক)" else "Address (Optional)") },
                                    placeholder = { Text("Dhaka, Bangladesh") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(28.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Button(
                                    onClick = {
                                        val normalized = repository.normalizePhone(regPhone)
                                        if (normalized.length < 10) {
                                            errorMessage = if (bn) "সঠিক মোবাইল নম্বর দিন (যেমন: 015XXXXXXXX)।" else "Enter a valid mobile number (e.g. 015XXXXXXXX)."
                                            return@Button
                                        }
                                        if (regPassword.length < 6) {
                                            errorMessage = if (bn) "পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে।" else "Password must be at least 6 characters."
                                            return@Button
                                        }
                                        if (regPassword != regConfirmPassword) {
                                            errorMessage = if (bn) "দুইটি পাসওয়ার্ড মেলেনি।" else "Passwords do not match."
                                            return@Button
                                        }
                                        isLoading = true
                                        errorMessage = null
                                        scope.launch {
                                            val exists = repository.isPhoneRegistered(normalized)
                                            if (exists) {
                                                isLoading = false
                                                errorMessage = if (bn) {
                                                    "এই নম্বরটি আগেই রেজিস্টার করা আছে। দয়া করে লগইন করুন।"
                                                } else {
                                                    "This number is already registered. Please login."
                                                }
                                            } else {
                                                pendingRegistration = PendingRegistration(
                                                    phone = normalized,
                                                    password = regPassword,
                                                    name = regName.trim().ifEmpty { "Teletalk Subscriber" },
                                                    gender = regGender,
                                                    birthday = regBirthday.trim(),
                                                    address = regAddress.trim().ifEmpty { "Dhaka, Bangladesh" }
                                                )
                                                dispatchRealOtp(regPhone, true, null)
                                            }
                                        }
                                    },
                                    enabled = !isLoading,
                                    shape = RoundedCornerShape(28.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = TeletalkGreen, contentColor = Color.White),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("reg_send_otp_button")
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Text(if (bn) "রিয়েল SMS OTP পাঠান" else "Send Real SMS OTP", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            AuthStep.OTP_VERIFY_REGISTER, AuthStep.OTP_VERIFY_RESET -> {
                                val isRegister = currentStep == AuthStep.OTP_VERIFY_REGISTER
                                val targetRaw = if (isRegister) pendingRegistration?.phone.orEmpty() else resetPhone
                                Text(
                                    text = if (bn) "SMS OTP ভেরিফিকেশন" else "Verify SMS OTP",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )

                                Surface(
                                    color = TeletalkGreenContainer.copy(alpha = 0.7f),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.dp, TeletalkGreen.copy(alpha = 0.35f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .background(TeletalkGreen),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(Icons.Rounded.Sms, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (bn) "SMS পাঠানো হয়েছে" else "SMS code sent to",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TeletalkGreenDark,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = otpSentToE164.ifBlank { toE164Phone(targetRaw) },
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = TeletalkGreenDark
                                            )
                                        }
                                    }
                                }

                                Text(
                                    text = if (bn) {
                                        "আপনার মোবাইলের SMS ইনবক্স চেক করে ৬ সংখ্যার OTP কোডটি লিখুন।"
                                    } else {
                                        "Check your phone SMS inbox and enter the 6-digit verification code."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                OtpDigitRow(
                                    code = otpInput,
                                    onCodeChange = {
                                        otpInput = it.filter { c -> c.isDigit() }.take(6)
                                        errorMessage = null
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("otp_code_input")
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (resendCooldownSec > 0) {
                                            if (bn) "আবার পাঠানো যাবে: ${resendCooldownSec} সে." else "Resend in ${resendCooldownSec}s"
                                        } else {
                                            if (bn) "SMS আসেনি?" else "Didn't receive SMS?"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    TextButton(
                                        onClick = { dispatchRealOtp(targetRaw, isRegister, resendToken) },
                                        enabled = !isLoading && resendCooldownSec == 0
                                    ) {
                                        Text(
                                            text = if (bn) "পুনরায় পাঠান" else "Resend OTP",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Button(
                                    onClick = {
                                        val vId = verificationId
                                        if (vId.isNullOrBlank()) {
                                            errorMessage = if (bn) "OTP সেশন পাওয়া যায়নি। আবার OTP পাঠান।" else "OTP session missing. Tap Resend OTP."
                                            return@Button
                                        }
                                        isLoading = true
                                        errorMessage = null
                                        scope.launch {
                                            PhoneOtpHelper.verifyOtpCode(context, vId, otpInput)
                                                .onSuccess { finishVerifiedAction(isRegister) }
                                                .onFailure { err ->
                                                    isLoading = false
                                                    errorMessage = PhoneOtpHelper.friendlyFirebaseError(err, bn)
                                                }
                                        }
                                    },
                                    enabled = !isLoading && otpInput.length == 6,
                                    shape = RoundedCornerShape(28.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = TeletalkGreen, contentColor = Color.White),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp)
                                        .testTag("verify_otp_button")
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Text(
                                            text = if (isRegister) {
                                                if (bn) "ভেরিফাই ও রেজিস্টার করুন" else "Verify & Complete Registration"
                                            } else {
                                                if (bn) "ভেরিফাই ও পাসওয়ার্ড সেট করুন" else "Verify & Reset Password"
                                            },
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            AuthStep.FORGOT_PHONE -> {
                                Text(
                                    text = if (bn) "পাসওয়ার্ড রিসেট করুন" else "Reset Password",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (bn) {
                                        "আপনার রেজিস্টার করা নম্বর এবং নতুন পাসওয়ার্ড দিন — রিয়েল SMS OTP যাবে।"
                                    } else {
                                        "Enter your registered number and new password. A real SMS OTP will be sent."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = resetPhone,
                                    onValueChange = {
                                        resetPhone = it.filter { c -> c.isDigit() || c == '+' }.take(16)
                                        errorMessage = null
                                    },
                                    label = { Text(strings.phoneNumber) },
                                    placeholder = { Text("015XXXXXXXX") },
                                    leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = TeletalkGreen) },
                                    singleLine = true,
                                    shape = RoundedCornerShape(28.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                OutlinedTextField(
                                    value = resetNewPassword,
                                    onValueChange = {
                                        resetNewPassword = it.take(64)
                                        errorMessage = null
                                    },
                                    label = { Text(if (bn) "নতুন পাসওয়ার্ড (কমপক্ষে ৬ অক্ষর)" else "New Password (min 6 chars)") },
                                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, tint = TeletalkGreen) },
                                    visualTransformation = PasswordVisualTransformation(),
                                    singleLine = true,
                                    shape = RoundedCornerShape(28.dp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Button(
                                    onClick = {
                                        val normalized = repository.normalizePhone(resetPhone)
                                        if (normalized.length < 10) {
                                            errorMessage = if (bn) "সঠিক মোবাইল নম্বর দিন।" else "Enter a valid mobile number."
                                            return@Button
                                        }
                                        if (resetNewPassword.length < 6) {
                                            errorMessage = if (bn) "পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে।" else "Password must be at least 6 characters."
                                            return@Button
                                        }
                                        isLoading = true
                                        errorMessage = null
                                        scope.launch {
                                            val exists = repository.isPhoneRegistered(normalized)
                                            if (!exists) {
                                                isLoading = false
                                                errorMessage = if (bn) "এই নম্বরে কোনো একাউন্ট পাওয়া যায়নি।" else "No account found for this number."
                                            } else {
                                                dispatchRealOtp(resetPhone, false, null)
                                            }
                                        }
                                    },
                                    enabled = !isLoading,
                                    shape = RoundedCornerShape(28.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = TeletalkGreen, contentColor = Color.White),
                                    modifier = Modifier.fillMaxWidth().height(52.dp)
                                ) {
                                    if (isLoading) {
                                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                                    } else {
                                        Text(if (bn) "রিয়েল SMS OTP পাঠান" else "Send Real SMS OTP", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

                        if (errorMessage != null) {
                            Surface(
                                color = MaterialTheme.colorScheme.error.copy(alpha = 0.1f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = errorMessage!!,
                                    color = MaterialTheme.colorScheme.error,
                                    style = MaterialTheme.typography.bodySmall,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        if (currentStep == AuthStep.REGISTER && otpConfigBlocked && pendingRegistration != null) {
                            Surface(
                                color = TeletalkGreenContainer.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, TeletalkGreen.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = if (bn) {
                                            "Firebase Console সেটিংসের কারণে এখন SMS OTP যাচ্ছে না। চাইলে OTP ছাড়াই শুধু নম্বর ও পাসওয়ার্ড দিয়ে এখনই একাউন্ট তৈরি করে অ্যাপ ব্যবহার করতে পারবেন।"
                                        } else {
                                            "SMS OTP is blocked by Firebase Console settings right now. You can register now with your number and password only (without SMS verification)."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TeletalkGreenDark,
                                        textAlign = TextAlign.Center
                                    )
                                    Button(
                                        onClick = {
                                            val normalized = repository.normalizePhone(regPhone)
                                            if (normalized.length < 10) {
                                                errorMessage = if (bn) "সঠিক মোবাইল নম্বর দিন।" else "Enter a valid mobile number."
                                                return@Button
                                            }
                                            if (regPassword.length < 6) {
                                                errorMessage = if (bn) "পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে।" else "Password must be at least 6 characters."
                                                return@Button
                                            }
                                            if (regPassword != regConfirmPassword) {
                                                errorMessage = if (bn) "দুইটি পাসওয়ার্ড মেলেনি।" else "Passwords do not match."
                                                return@Button
                                            }
                                            pendingRegistration = PendingRegistration(
                                                phone = normalized,
                                                password = regPassword,
                                                name = regName.trim().ifEmpty { "Teletalk Subscriber" },
                                                gender = regGender,
                                                birthday = regBirthday.trim(),
                                                address = regAddress.trim().ifEmpty { "Dhaka, Bangladesh" }
                                            )
                                            isLoading = true
                                            errorMessage = null
                                            otpConfigBlocked = false
                                            scope.launch {
                                                finishVerifiedAction(true)
                                            }
                                        },
                                        enabled = !isLoading,
                                        shape = RoundedCornerShape(24.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = TeletalkGreenDark,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .testTag("reg_continue_without_otp_button")
                                    ) {
                                        Text(
                                            text = if (bn) "OTP ছাড়াই একাউন্ট তৈরি করুন" else "Register Without OTP",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    TextButton(
                                        onClick = {
                                            runCatching {
                                                val intent = Intent(
                                                    Intent.ACTION_VIEW,
                                                    Uri.parse("https://console.firebase.google.com/project/gen-lang-client-0916810021/authentication/providers")
                                                )
                                                context.startActivity(intent)
                                            }
                                        },
                                        modifier = Modifier.testTag("open_firebase_console_button")
                                    ) {
                                        Text(
                                            text = if (bn) "Firebase Console খুলুন" else "Open Firebase Console",
                                            color = TeletalkGreenDark,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = strings.carrierDisclaimer,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .padding(bottom = 12.dp)
            )
        }
    }
}

@Composable
private fun OtpDigitRow(
    code: String,
    onCodeChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    BasicTextField(
        value = code,
        onValueChange = onCodeChange,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        singleLine = true,
        modifier = modifier,
        decorationBox = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
            ) {
                repeat(6) { index ->
                    val char = code.getOrNull(index)?.toString().orEmpty()
                    val focused = index == code.length.coerceAtMost(5)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                            .border(
                                width = if (focused || char.isNotEmpty()) 1.8.dp else 1.dp,
                                color = if (focused || char.isNotEmpty()) TeletalkGreen else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = char,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    )
}

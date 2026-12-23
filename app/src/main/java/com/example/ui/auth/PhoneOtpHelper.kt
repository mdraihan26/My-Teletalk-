package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

tailrec fun Context?.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Formats Bangladesh & international numbers into E.164 format required by Firebase Phone Auth.
 * Examples:
 *  - "01575880456" -> "+8801575880456"
 *  - "8801575880456" -> "+8801575880456"
 *  - "+8801575880456" -> "+8801575880456"
 */
fun toE164Phone(raw: String): String {
    val trimmed = raw.trim()
    val digits = trimmed.filter { it.isDigit() }
    return when {
        trimmed.startsWith("+") && digits.length >= 10 -> "+$digits"
        digits.startsWith("8801") && digits.length == 13 -> "+$digits"
        digits.startsWith("01") && digits.length == 11 -> "+88$digits"
        digits.startsWith("1") && digits.length == 10 -> "+880$digits"
        else -> "+$digits"
    }
}

object PhoneOtpHelper {
    private const val TAG = "PhoneOtpHelper"

    fun sendOtp(
        context: Context,
        rawPhone: String,
        resendToken: PhoneAuthProvider.ForceResendingToken? = null,
        bn: Boolean,
        onCodeSent: (verificationId: String, token: PhoneAuthProvider.ForceResendingToken, e164Phone: String) -> Unit,
        onAutoVerified: (credential: PhoneAuthCredential) -> Unit,
        onFailure: (String) -> Unit
    ) {
        val activity = context.findActivity()
        if (activity == null) {
            onFailure(
                if (bn) "OTP পাঠানোর জন্য অ্যাক্টিভিটি পাওয়া যায়নি।"
                else "Unable to send OTP without an active screen context."
            )
            return
        }

        val e164Phone = toE164Phone(rawPhone)
        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                onAutoVerified(credential)
            }

            override fun onVerificationFailed(e: FirebaseException) {
                Log.w(TAG, "Phone OTP failed: ${e.message}", e)
                onFailure(friendlyFirebaseError(e, bn))
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                onCodeSent(verificationId, token, e164Phone)
            }
        }

        val optionsBuilder = PhoneAuthOptions.newBuilder(Firebase.auth)
            .setPhoneNumber(e164Phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)
        if (resendToken != null) {
            optionsBuilder.setForceResendingToken(resendToken)
        }
        try {
            PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
        } catch (e: Exception) {
            Log.e(TAG, "verifyPhoneNumber threw", e)
            onFailure(friendlyFirebaseError(e, bn))
        }
    }

    suspend fun verifyOtpCode(verificationId: String, otpCode: String): Result<Unit> {
        return try {
            val credential = PhoneAuthProvider.getCredential(verificationId, otpCode)
            verifyWithCredential(credential)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun verifyWithCredential(credential: PhoneAuthCredential): Result<Unit> {
        return try {
            Firebase.auth.signInWithCredential(credential).await()
            // Sign out of temporary Firebase Phone Auth session so app login stays strictly Number + Password.
            Firebase.auth.signOut()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun friendlyFirebaseError(error: Throwable, bn: Boolean): String {
        val code = (error as? FirebaseAuthException)?.errorCode.orEmpty()
        val msg = error.message.orEmpty()
        return when {
            error is FirebaseAuthInvalidCredentialsException || code == "ERROR_INVALID_PHONE_NUMBER" ->
                if (bn) "সঠিক মোবাইল নম্বর দিন (যেমন: 015XXXXXXXX বা +88015XXXXXXXX)।"
                else "Invalid phone number format. Use e.g. 015XXXXXXXX."
            code == "ERROR_INVALID_VERIFICATION_CODE" || msg.contains("invalid verification code", ignoreCase = true) ->
                if (bn) "ভুল OTP কোড। SMS-এ আসা সঠিক ৬ সংখ্যার কোড লিখুন।"
                else "Incorrect OTP code. Enter the 6-digit code from your SMS."
            code == "ERROR_SESSION_EXPIRED" ->
                if (bn) "OTP-এর মেয়াদ শেষ হয়ে গেছে। নতুন OTP পাঠান।"
                else "OTP session expired. Tap Resend OTP."
            error is FirebaseTooManyRequestsException || code == "ERROR_QUOTA_EXCEEDED" ->
                if (bn) "অনেকবার চেষ্টা করা হয়েছে বা SMS কোটা শেষ। কিছুক্ষণ পর আবার চেষ্টা করুন।"
                else "Too many OTP requests or SMS quota exceeded. Please try again later."
            code == "ERROR_OPERATION_NOT_ALLOWED" || msg.contains("operation is not allowed", ignoreCase = true) ->
                if (bn) "Firebase Console-এ Phone Auth চালু করা নেই। Project gen-lang-client-0916810021 → Authentication → Sign-in method → Phone enable করুন।"
                else "Phone Auth is not enabled yet. Enable Phone in Firebase Console (gen-lang-client-0916810021 → Authentication → Sign-in method → Phone)."
            msg.contains("BILLING", ignoreCase = true) || msg.contains("billing-not-enabled", ignoreCase = true) ->
                if (bn) "রিয়েল SMS OTP পাঠাতে Firebase Blaze plan চালু থাকতে হবে, অথবা Firebase Console-এ test phone number যোগ করুন।"
                else "Real SMS OTP requires Firebase Blaze plan (or add test phone numbers in Firebase Console)."
            else ->
                error.localizedMessage ?: if (bn) "OTP ভেরিফিকেশন ব্যর্থ হয়েছে।" else "OTP verification failed."
        }
    }
}

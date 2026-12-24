package com.example.ui.auth

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.os.Handler
import android.os.Looper
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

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
    private val mainHandler = Handler(Looper.getMainLooper())
    private val e164Regex = Regex("^\\+[1-9][0-9]{7,14}$")

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            block()
        } else {
            mainHandler.post(block)
        }
    }

    private fun ensureFirebaseAuth(context: Context): FirebaseAuth {
        val appContext = context.applicationContext
        if (FirebaseApp.getApps(appContext).isEmpty()) {
            FirebaseApp.initializeApp(appContext)
        }
        return Firebase.auth
    }

    fun sendOtp(
        context: Context,
        rawPhone: String,
        resendToken: PhoneAuthProvider.ForceResendingToken? = null,
        bn: Boolean,
        onCodeSent: (verificationId: String, token: PhoneAuthProvider.ForceResendingToken, e164Phone: String) -> Unit,
        onAutoVerified: (credential: PhoneAuthCredential) -> Unit,
        onFailure: (message: String, isConfigBlocked: Boolean) -> Unit
    ) {
        val activity = context.findActivity()
        if (activity == null || activity.isFinishing || activity.isDestroyed) {
            runOnMain {
                onFailure(
                    if (bn) "OTP পাঠানোর জন্য অ্যাক্টিভিটি প্রস্তুত নয়। আবার চেষ্টা করুন।"
                    else "Screen is not ready to send OTP. Please try again.",
                    false
                )
            }
            return
        }

        val e164Phone = toE164Phone(rawPhone)
        if (!e164Regex.matches(e164Phone)) {
            runOnMain {
                onFailure(
                    if (bn) "সঠিক মোবাইল নম্বর দিন (যেমন: 015XXXXXXXX বা +88015XXXXXXXX)।"
                    else "Invalid phone number format. Use e.g. 015XXXXXXXX.",
                    false
                )
            }
            return
        }

        val completed = AtomicBoolean(false)

        try {
            val auth = ensureFirebaseAuth(context)

            val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    if (completed.compareAndSet(false, true)) {
                        runOnMain { onAutoVerified(credential) }
                    }
                }

                override fun onVerificationFailed(e: FirebaseException) {
                    Log.w(TAG, "Phone OTP failed: ${e.message}", e)
                    if (completed.compareAndSet(false, true)) {
                        val msg = friendlyFirebaseError(e, bn)
                        val blocked = isConfigBlockedError(e)
                        runOnMain { onFailure(msg, blocked) }
                    }
                }

                override fun onCodeSent(
                    verificationId: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    if (completed.compareAndSet(false, true)) {
                        runOnMain { onCodeSent(verificationId, token, e164Phone) }
                    }
                }
            }

            val optionsBuilder = PhoneAuthOptions.newBuilder(auth)
                .setPhoneNumber(e164Phone)
                .setTimeout(60L, TimeUnit.SECONDS)
                .setActivity(activity)
                .setCallbacks(callbacks)
            if (resendToken != null) {
                optionsBuilder.setForceResendingToken(resendToken)
            }
            PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
        } catch (t: Throwable) {
            Log.e(TAG, "sendOtp threw unexpected error", t)
            if (completed.compareAndSet(false, true)) {
                val msg = friendlyFirebaseError(t, bn)
                val blocked = isConfigBlockedError(t)
                runOnMain { onFailure(msg, blocked) }
            }
        }
    }

    suspend fun verifyOtpCode(context: Context, verificationId: String, otpCode: String): Result<Unit> {
        return try {
            ensureFirebaseAuth(context)
            val credential = PhoneAuthProvider.getCredential(verificationId, otpCode)
            verifyWithCredential(context, credential)
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    suspend fun verifyWithCredential(context: Context, credential: PhoneAuthCredential): Result<Unit> {
        return try {
            val auth = ensureFirebaseAuth(context)
            auth.signInWithCredential(credential).await()
            // Sign out of temporary Firebase Phone Auth session so app login stays strictly Number + Password.
            auth.signOut()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    fun isConfigBlockedError(error: Throwable): Boolean {
        val code = (error as? FirebaseAuthException)?.errorCode.orEmpty()
        val msg = error.message.orEmpty()
        return code == "ERROR_OPERATION_NOT_ALLOWED" ||
            code == "ERROR_APP_NOT_AUTHORIZED" ||
            code == "ERROR_INVALID_APP_CREDENTIAL" ||
            code == "ERROR_MISSING_CLIENT_IDENTIFIER" ||
            msg.contains("operation is not allowed", ignoreCase = true) ||
            msg.contains("region", ignoreCase = true) ||
            msg.contains("SMS unable to be sent", ignoreCase = true) ||
            msg.contains("BILLING", ignoreCase = true) ||
            msg.contains("billing-not-enabled", ignoreCase = true) ||
            msg.contains("app identifier", ignoreCase = true) ||
            msg.contains("PLAY_INTEGRITY", ignoreCase = true) ||
            (error is IllegalStateException && msg.contains("Default FirebaseApp", ignoreCase = true))
    }

    fun friendlyFirebaseError(error: Throwable, bn: Boolean): String {
        val code = (error as? FirebaseAuthException)?.errorCode.orEmpty()
        val msg = error.message.orEmpty().trim()
        val detail = if (msg.isNotEmpty()) "\n(${msg.take(180)})" else ""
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
            msg.contains("region", ignoreCase = true) || msg.contains("SMS unable to be sent", ignoreCase = true) ->
                if (bn) "Firebase Console-এ বাংলাদেশ (+880) SMS Region বন্ধ আছে। Authentication → Settings → SMS region policy-তে Bangladesh (BD) চালু করুন।$detail"
                else "Bangladesh (+880) SMS is blocked by Firebase SMS region policy. Enable Bangladesh (BD) under Authentication → Settings → SMS region policy.$detail"
            code == "ERROR_OPERATION_NOT_ALLOWED" || msg.contains("operation is not allowed", ignoreCase = true) ->
                if (bn) "Firebase Console-এ Phone Auth চালু নেই (অথবা Save করা হয়নি)। Authentication → Sign-in method → Phone চালু করে Save চাপুন।$detail"
                else "Phone Auth is not enabled yet (or not saved). Enable Phone in Firebase Console (gen-lang-client-0916810021 → Authentication → Sign-in method → Phone).$detail"
            code == "ERROR_APP_NOT_AUTHORIZED" ||
                code == "ERROR_INVALID_APP_CREDENTIAL" ||
                code == "ERROR_MISSING_CLIENT_IDENTIFIER" ||
                msg.contains("app identifier", ignoreCase = true) ||
                msg.contains("PLAY_INTEGRITY", ignoreCase = true) ->
                if (bn) "Firebase Console-এ অ্যাপের SHA-1 ও SHA-256 fingerprint যোগ করুন এবং Play Integrity চালু করুন।$detail"
                else "App verification failed. Add SHA-1 & SHA-256 fingerprints in Firebase Console and enable Play Integrity / Phone Auth.$detail"
            code == "ERROR_CAPTCHA_CHECK_FAILED" || msg.contains("captcha", ignoreCase = true) ->
                if (bn) "reCAPTCHA ভেরিফিকেশন সম্পন্ন হয়নি। আবার চেষ্টা করুন।"
                else "reCAPTCHA check failed. Please try again."
            msg.contains("BILLING", ignoreCase = true) || msg.contains("billing-not-enabled", ignoreCase = true) ->
                if (bn) "রিয়েল SMS OTP পাঠাতে Firebase Blaze plan চালু থাকতে হবে, অথবা Firebase Console-এ test phone number যোগ করুন।$detail"
                else "Real SMS OTP requires Firebase Blaze plan (or add test phone numbers in Firebase Console).$detail"
            error is IllegalStateException && msg.contains("Default FirebaseApp", ignoreCase = true) ->
                if (bn) "এই APK build-এ Firebase config (google-services.json) যুক্ত করা হয়নি। GitHub Secret-এ GOOGLE_SERVICES_JSON যোগ করে পুনরায় build করুন।"
                else "Firebase config (google-services.json) is missing in this APK build. Add the GOOGLE_SERVICES_JSON GitHub Secret and rebuild."
            else ->
                error.localizedMessage ?: if (bn) "OTP ভেরিফিকেশন ব্যর্থ হয়েছে।" else "OTP verification failed."
        }
    }
}

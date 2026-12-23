package com.example.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.telephony.TelephonyManager
import androidx.core.content.ContextCompat

data class ParsedSimBalance(
    val balanceTk: Double? = null,
    val dataMb: Double? = null,
    val minutes: Double? = null,
    val smsCount: Long? = null
) {
    val hasAnyValue: Boolean
        get() = balanceTk != null || dataMb != null || minutes != null || smsCount != null
}

sealed interface SimSyncStatus {
    data object Idle : SimSyncStatus
    data object Syncing : SimSyncStatus
    data class Synced(val message: String) : SimSyncStatus
    data object NeedsPermission : SimSyncStatus
    data class Unavailable(val message: String) : SimSyncStatus
}

object SimBalanceHelper {
    const val TELETALK_BALANCE_USSD = "*152#"

    fun hasCallPhonePermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CALL_PHONE
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Queries the carrier's real *152# USSD code using TelephonyManager.sendUssdRequest (API 26+).
     * Requires runtime Manifest.permission.CALL_PHONE and a physical Teletalk SIM.
     */
    @SuppressLint("MissingPermission")
    fun fetchLiveSimBalance(
        context: Context,
        onResult: (Result<String>) -> Unit
    ) {
        if (!hasCallPhonePermission(context)) {
            onResult(Result.failure(SecurityException("Phone permission is required to check *152# balance.")))
            return
        }
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            onResult(Result.failure(UnsupportedOperationException("Auto USSD sync requires Android 8.0 or higher. Use Dial *152#.")))
            return
        }
        val telephonyManager = context.getSystemService(TelephonyManager::class.java)
        if (telephonyManager == null) {
            onResult(Result.failure(IllegalStateException("Telephony service is unavailable on this device.")))
            return
        }

        try {
            if (telephonyManager.simState == TelephonyManager.SIM_STATE_ABSENT) {
                onResult(Result.failure(IllegalStateException("No SIM card detected. Insert your Teletalk SIM to sync live balance.")))
                return
            }

            val callback = object : TelephonyManager.UssdResponseCallback() {
                override fun onReceiveUssdResponse(
                    telephonyManager: TelephonyManager,
                    request: String,
                    response: CharSequence
                ) {
                    val text = response.toString().trim()
                    if (text.isEmpty()) {
                        onResult(Result.failure(IllegalStateException("Carrier returned an empty response. Check your *152# SMS.")))
                    } else {
                        onResult(Result.success(text))
                    }
                }

                override fun onReceiveUssdResponseFailed(
                    telephonyManager: TelephonyManager,
                    request: String,
                    failureCode: Int
                ) {
                    val reason = when (failureCode) {
                        TelephonyManager.USSD_ERROR_SERVICE_UNAVAIL ->
                            "USSD service is currently unavailable. Check network signal or dial *152#."
                        TelephonyManager.USSD_RETURN_FAILURE ->
                            "Carrier did not return inline balance. Teletalk often sends balance via flash/SMS — dial *152# and paste the SMS."
                        else ->
                            "Unable to read live SIM balance automatically. Try Dial *152#."
                    }
                    onResult(Result.failure(IllegalStateException(reason)))
                }
            }

            telephonyManager.sendUssdRequest(
                TELETALK_BALANCE_USSD,
                callback,
                Handler(Looper.getMainLooper())
            )
        } catch (e: SecurityException) {
            onResult(Result.failure(e))
        } catch (e: Exception) {
            onResult(Result.failure(e))
        }
    }

    /**
     * Zero-permission fallback that opens the system dialer with *152# pre-filled.
     */
    fun openDialerForBalance(context: Context) {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:" + Uri.encode(TELETALK_BALANCE_USSD))
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }

    /**
     * Parses real Teletalk *152# USSD / SMS responses into structured account values.
     * Examples handled:
     *  - "Main Balance: Tk 42.50, Internet: 1.5 GB, Min: 25, SMS: 10"
     *  - "Bal: Tk.120.75 Data: 512 MB Voice: 30 Mins"
     *  - "Account Balance ৳18.00"
     */
    fun parseTeletalkBalanceResponse(raw: String): ParsedSimBalance {
        val text = raw.replace(",", "")

        val balancePatterns = listOf(
            Regex("""(?:main\s*bal(?:ance)?|acc(?:ount)?\s*bal(?:ance)?|bal(?:ance)?)\s*[:=\-]?\s*(?:tk\.?|bdt|৳)?\s*([0-9]+(?:\.[0-9]+)?)""", RegexOption.IGNORE_CASE),
            Regex("""(?:tk\.?|bdt|৳)\s*([0-9]+(?:\.[0-9]+)?)""", RegexOption.IGNORE_CASE),
            Regex("""([0-9]+(?:\.[0-9]+)?)\s*(?:tk\.?|taka|bdt|৳)""", RegexOption.IGNORE_CASE)
        )
        val balance = balancePatterns.firstNotNullOfOrNull { regex ->
            regex.find(text)?.groupValues?.getOrNull(1)?.toDoubleOrNull()
        }

        val gbRegex = Regex("""([0-9]+(?:\.[0-9]+)?)\s*gb\b""", RegexOption.IGNORE_CASE)
        val mbRegex = Regex("""([0-9]+(?:\.[0-9]+)?)\s*mb\b""", RegexOption.IGNORE_CASE)
        val gbVal = gbRegex.find(text)?.groupValues?.getOrNull(1)?.toDoubleOrNull()
        val mbVal = mbRegex.find(text)?.groupValues?.getOrNull(1)?.toDoubleOrNull()
        val dataMb = when {
            gbVal != null -> gbVal * 1024.0
            mbVal != null -> mbVal
            else -> null
        }

        val minPatterns = listOf(
            Regex("""(?:min(?:ute)?s?|voice|talk\s*time)\s*[:=\-]?\s*([0-9]+(?:\.[0-9]+)?)""", RegexOption.IGNORE_CASE),
            Regex("""([0-9]+(?:\.[0-9]+)?)\s*min(?:ute)?s?\b""", RegexOption.IGNORE_CASE)
        )
        val minutes = minPatterns.firstNotNullOfOrNull { regex ->
            regex.find(text)?.groupValues?.getOrNull(1)?.toDoubleOrNull()
        }

        val smsPatterns = listOf(
            Regex("""sms\s*[:=\-]?\s*([0-9]+)""", RegexOption.IGNORE_CASE),
            Regex("""([0-9]+)\s*sms\b""", RegexOption.IGNORE_CASE)
        )
        val smsCount = smsPatterns.firstNotNullOfOrNull { regex ->
            regex.find(text)?.groupValues?.getOrNull(1)?.toLongOrNull()
        }

        return ParsedSimBalance(
            balanceTk = balance,
            dataMb = dataMb,
            minutes = minutes,
            smsCount = smsCount
        )
    }
}

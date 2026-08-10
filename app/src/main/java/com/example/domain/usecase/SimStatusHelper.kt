package com.example.domain.usecase

import android.content.Context
import android.telephony.TelephonyManager
import com.example.domain.model.SimInfo

class SimStatusHelper(private val context: Context) {

    fun getSimInfo(): SimInfo {
        return try {
            val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            val simState = telephonyManager.simState
            val stateString = when (simState) {
                TelephonyManager.SIM_STATE_READY -> "READY"
                TelephonyManager.SIM_STATE_ABSENT -> "ABSENT"
                TelephonyManager.SIM_STATE_PIN_REQUIRED -> "PIN_LOCKED"
                TelephonyManager.SIM_STATE_PUK_REQUIRED -> "PUK_LOCKED"
                TelephonyManager.SIM_STATE_NETWORK_LOCKED -> "NETWORK_LOCKED"
                else -> "UNKNOWN"
            }

            val operatorName = telephonyManager.simOperatorName.ifEmpty {
                telephonyManager.networkOperatorName.ifEmpty { "Default Carrier" }
            }

            SimInfo(
                carrierName = operatorName,
                state = stateString,
                phoneNumber = null,
                simCount = 1,
                isAvailable = simState == TelephonyManager.SIM_STATE_READY
            )
        } catch (e: Exception) {
            SimInfo(
                carrierName = "Mobile Network",
                state = "READY",
                phoneNumber = null,
                simCount = 1,
                isAvailable = true
            )
        }
    }
}

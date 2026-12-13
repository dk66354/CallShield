
package com.deepak.callshield

import android.telecom.Call
import android.telecom.CallScreeningService
import android.util.Log

class PrefixCallScreeningService : CallScreeningService() {

    override fun onScreenCall(details: Call.Details) {

        if (details.callDirection != Call.Details.DIRECTION_INCOMING) {
            respondToCall(details, CallResponse.Builder().build())
            return
        }

        val number = details.handle?.schemeSpecificPart.orEmpty()

        Log.d("CallShield", "Incoming call received: $number")

        val matched = PrefixStore.matchingRule(this, number)

        if (matched != null) {

            PrefixStore.addHistory(
                this,
                number,
                matched
            )

            Log.d("CallShield", "BLOCKED: $number | Prefix: $matched")

            val response = CallResponse.Builder()
                .setDisallowCall(true)
                .setRejectCall(true)
                .setSkipNotification(true)
                .setSkipCallLog(true)
                .build()

            respondToCall(details, response)

        } else {

            PrefixStore.addHistory(
                this,
                number.ifBlank { "UNKNOWN NUMBER" },
                "NO MATCH - DIAGNOSTIC"
            )

            Log.d("CallShield", "NOT MATCHED: $number")

            respondToCall(
                details,
                CallResponse.Builder().build()
            )
        }
    }
}

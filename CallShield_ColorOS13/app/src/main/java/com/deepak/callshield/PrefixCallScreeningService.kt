package com.deepak.callshield

import android.telecom.Call
import android.telecom.CallScreeningService

class PrefixCallScreeningService : CallScreeningService() {
    override fun onScreenCall(details: Call.Details) {
        if (details.callDirection != Call.Details.DIRECTION_INCOMING) {
            respondToCall(details, CallResponse.Builder().build())
            return
        }

        val number = details.handle?.schemeSpecificPart.orEmpty()
        val matched = PrefixStore.matchingRule(this, number)

        if (matched != null) {
            PrefixStore.addHistory(this, number, matched)
            val response = CallResponse.Builder()
                .setDisallowCall(true)
                .setRejectCall(true)
                .setSkipNotification(true)
                .setSkipCallLog(true)
                .build()
            respondToCall(details, response)
        } else {
            respondToCall(details, CallResponse.Builder().build())
        }
    }
}

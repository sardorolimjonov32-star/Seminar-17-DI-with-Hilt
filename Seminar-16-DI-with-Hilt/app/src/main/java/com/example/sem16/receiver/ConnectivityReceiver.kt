package com.example.sem16.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.sem16.domain.Logger
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class ConnectivityReceiver : BroadcastReceiver() {
    @Inject lateinit var logger: Logger
    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        logger.log("Broadcast received: ${intent.action}")
    }
}

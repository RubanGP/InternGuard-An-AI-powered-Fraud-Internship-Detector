package com.application.scamsense

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.application.scamsense.ui.Ui.ScamSenseApp
import com.application.scamsense.ui.theme.ScamSenseTheme

class MainActivity : ComponentActivity() {

    // set when the user taps a scam alert; the app then opens that alert's result
    private var alertResultId by mutableStateOf<Long?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // the app is dark only, so keep the status and navigation bar icons light
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        alertResultId = readAlertId(intent)
        setContent {
            ScamSenseTheme {
                ScamSenseApp(
                    openResultId = alertResultId,
                    onResultOpened = {
                        alertResultId = null
                        intent.removeExtra(AlertExtras.EXTRA_RESULT_ID)
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        alertResultId = readAlertId(intent)
    }

    private fun readAlertId(intent: Intent?): Long? =
        intent?.getLongExtra(AlertExtras.EXTRA_RESULT_ID, -1L)?.takeIf { it != -1L }
}
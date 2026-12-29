package com.barbar.app

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.barbar.app.ui.navigation.BarbarApp
import com.barbar.app.ui.theme.BarbarTheme
import com.barbar.app.util.BarbarNotificationHelper
import com.barbar.app.viewmodel.BarbarViewModel

class MainActivity : ComponentActivity() {

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* handled gracefully */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        BarbarNotificationHelper.createChannels(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            BarbarTheme {
                val vm: BarbarViewModel = viewModel()
                vm.initSession(this@MainActivity)

                // Collect real-time notification events and fire native Android system notifications
                LaunchedEffect(vm) {
                    vm.notificationEvents.collect { evt ->
                        BarbarNotificationHelper.showNotification(
                            context = this@MainActivity,
                            channelId = evt.channelId,
                            title = evt.title,
                            body = evt.body
                        )
                    }
                }

                BarbarApp(viewModel = vm)
            }
        }
    }
}

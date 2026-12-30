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
import com.razorpay.Checkout
import com.razorpay.PaymentData
import com.razorpay.PaymentResultWithDataListener

class MainActivity : ComponentActivity(), PaymentResultWithDataListener {

    private var activeViewModel: BarbarViewModel? = null

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* handled gracefully */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Checkout.preload(applicationContext)

        BarbarNotificationHelper.createChannels(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            BarbarTheme {
                val vm: BarbarViewModel = viewModel()
                activeViewModel = vm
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

    override fun onPaymentSuccess(razorpayPaymentId: String?, paymentData: PaymentData?) {
        val pid = razorpayPaymentId ?: "pay_Rzp"
        activeViewModel?.onRazorpayResult(success = true, paymentId = pid, message = "Razorpay Payment Successful ($pid)")
    }

    override fun onPaymentError(code: Int, response: String?, paymentData: PaymentData?) {
        val isCancelled = code == Checkout.PAYMENT_CANCELED
        val msg = if (isCancelled) "Payment cancelled by user" else "Payment failed: ${response ?: "Error $code"}"
        activeViewModel?.onRazorpayResult(success = false, paymentId = null, message = msg)
    }
}

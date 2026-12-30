package com.barbar.app.util

import android.app.Activity
import com.barbar.app.BuildConfig
import com.razorpay.Checkout
import org.json.JSONObject

object RazorpayCheckoutHelper {
    fun openCheckout(
        activity: Activity,
        amountInr: Int,
        title: String,
        description: String,
        orderId: String? = null,
        prefillMobile: String = "",
        prefillEmail: String = ""
    ) {
        Checkout.preload(activity.applicationContext)
        val checkout = Checkout()
        checkout.setKeyID(BuildConfig.RAZORPAY_KEY_ID)
        val options = JSONObject().apply {
            put("name", title.ifBlank { "Barbar" })
            put("description", description)
            put("currency", "INR")
            put("amount", amountInr * 100) // paise
            if (!orderId.isNullOrBlank()) put("order_id", orderId)
            put("theme", JSONObject().apply { put("color", "#0F172A") })
            put("prefill", JSONObject().apply {
                if (prefillMobile.isNotBlank()) put("contact", prefillMobile)
                if (prefillEmail.isNotBlank()) put("email", prefillEmail)
            })
        }
        checkout.open(activity, options)
    }
}

package com.ritesh.cashiro.data.manager

import android.content.Context
import android.content.Intent
import android.telephony.SubscriptionManager

/** Device-local source selection. Never fall back to all SIMs when an ID is unknown. */
object SmsSourcePreference {
    const val ALL = -1
    private const val FILE = "sms_source"
    private const val SELECTED = "subscription_id"
    private const val LAST_SCAN = "last_scan_subscription_id"

    private fun prefs(context: Context) = context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
    fun selected(context: Context): Int = prefs(context).getInt(SELECTED, ALL)
    fun select(context: Context, subscriptionId: Int) {
        require(subscriptionId == ALL || subscriptionId >= 0)
        prefs(context).edit().putInt(SELECTED, subscriptionId).apply()
    }
    fun needsFullScan(context: Context, selected: Int): Boolean =
        prefs(context).getInt(LAST_SCAN, ALL) != selected
    fun markScanned(context: Context, subscriptionId: Int) {
        if (selected(context) == subscriptionId) prefs(context).edit().putInt(LAST_SCAN, subscriptionId).apply()
    }
    fun matches(selected: Int, incoming: Int): Boolean =
        selected == ALL || (incoming >= 0 && incoming == selected)

    fun incomingSubscription(intent: Intent): Int {
        val modern = intent.getIntExtra(SubscriptionManager.EXTRA_SUBSCRIPTION_INDEX, ALL)
        return if (modern >= 0) modern else intent.getIntExtra("subscription", ALL)
    }

    fun selection(base: String, subscriptionId: Int): String =
        if (subscriptionId == ALL) base else "$base AND sub_id = ?"

    fun arguments(base: Array<String>, subscriptionId: Int): Array<String> =
        if (subscriptionId == ALL) base else base + subscriptionId.toString()
}

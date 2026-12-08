package com.example.unitask.data.analytics

import com.example.unitask.domain.analytics.AnalyticsTracker
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent

class FirebaseAnalyticsTracker(
    private val analytics: FirebaseAnalytics
) : AnalyticsTracker {

    override fun logScreen(screenName: String) = logEvent(
        name = FirebaseAnalytics.Event.SCREEN_VIEW,
        params = mapOf(FirebaseAnalytics.Param.SCREEN_NAME to screenName)
    )

    override fun logEvent(name: String, params: Map<String, String>) {
        analytics.logEvent(name) {
            params.forEach { (key, value) -> param(key, value) }
        }
    }
}

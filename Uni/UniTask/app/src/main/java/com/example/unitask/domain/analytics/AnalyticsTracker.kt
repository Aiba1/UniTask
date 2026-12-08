package com.example.unitask.domain.analytics

interface AnalyticsTracker {
    fun logScreen(screenName: String)
    fun logEvent(name: String, params: Map<String, String> = emptyMap())
}

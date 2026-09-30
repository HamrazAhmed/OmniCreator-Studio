package com.example.security

import android.annotation.SuppressLint
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebStorage
import android.webkit.WebView

/**
 * Shared WebView hardening and domain allowlist enforcement across embedded workspaces.
 */
object WebViewSecurityPolicy {
    val GOOGLE_DRIVE_DOMAINS = setOf(
        "google.com",
        "googleusercontent.com",
        "gstatic.com"
    )

    val SOCIAL_PLATFORM_DOMAINS = setOf(
        "tiktok.com",
        "musical.ly",
        "bytedance.com",
        "instagram.com",
        "cdninstagram.com",
        "facebook.com",
        "fb.com",
        "fbsbx.com",
        "youtube.com",
        "youtu.be",
        "google.com",
        "googleusercontent.com",
        "gstatic.com",
        "appleid.apple.com"
    )

    val AI_PORTAL_DOMAINS = setOf(
        "chatgpt.com",
        "openai.com",
        "claude.ai",
        "anthropic.com",
        "gemini.google.com",
        "google.com",
        "googleusercontent.com",
        "gstatic.com",
        "perplexity.ai",
        "appleid.apple.com"
    )

    fun isAllowedHttpsUrl(uri: Uri?, allowedDomains: Set<String>): Boolean {
        if (uri == null) return false
        if (!uri.scheme.equals("https", ignoreCase = true)) return false
        val host = uri.host?.lowercase()?.trimEnd('.') ?: return false
        return allowedDomains.any { domain ->
            host == domain || host.endsWith(".$domain")
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    fun configureHardenedWebView(webView: WebView, customUserAgent: String? = null) {
        val cookieManager = CookieManager.getInstance()
        cookieManager.setAcceptCookie(true)
        cookieManager.setAcceptThirdPartyCookies(webView, false)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
            setSupportMultipleWindows(false)
            loadWithOverviewMode = true
            useWideViewPort = true
            cacheMode = WebSettings.LOAD_DEFAULT
            if (!customUserAgent.isNullOrBlank()) {
                userAgentString = customUserAgent
            }
        }
    }

    fun purgeWebViewSessionState() {
        val cookieManager = CookieManager.getInstance()
        cookieManager.removeAllCookies(null)
        cookieManager.flush()
        try {
            WebStorage.getInstance().deleteAllData()
        } catch (_: Exception) {
        }
    }
}

package com.logiclabs.skillora

import android.annotation.SuppressLint
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.viewinterop.AndroidView
import com.logiclabs.skillora.ui.theme.SkilloraTheme

private const val TARGET_URL = "https://logiclabs-skillora.vercel.app/"
private val AppBackgroundColor = Color(0xFF020813)
private const val APP_BACKGROUND_HEX = "#020813"

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    val darkBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT)
    enableEdgeToEdge(
      statusBarStyle = darkBarStyle,
      navigationBarStyle = darkBarStyle,
    )

    setContent {
      SkilloraTheme {
        FullscreenWebView(url = TARGET_URL)
      }
    }
  }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun FullscreenWebView(url: String, modifier: Modifier = Modifier) {
  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var canGoBack by remember { mutableStateOf(false) }
  var isLoading by remember { mutableStateOf(true) }

  BackHandler(enabled = canGoBack) {
    webViewRef?.goBack()
  }

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .background(AppBackgroundColor)
        .safeDrawingPadding(),
  ) {
    AndroidView(
      modifier = Modifier.fillMaxSize(),
      factory = { context ->
        WebView(context).apply {
          layoutParams =
            ViewGroup.LayoutParams(
              ViewGroup.LayoutParams.MATCH_PARENT,
              ViewGroup.LayoutParams.MATCH_PARENT,
            )
          setBackgroundColor(AndroidColor.parseColor(APP_BACKGROUND_HEX))
          isHorizontalScrollBarEnabled = false
          overScrollMode = View.OVER_SCROLL_NEVER

          settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            loadWithOverviewMode = true
            useWideViewPort = true
            textZoom = 100
            setSupportZoom(false)
            builtInZoomControls = false
            displayZoomControls = false
            mediaPlaybackRequiresUserGesture = false
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
          }

          webViewClient =
            object : WebViewClient() {
              override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?,
              ): Boolean = false

              override fun onPageCommitVisible(view: WebView?, url: String?) {
                super.onPageCommitVisible(view, url)
                applyMobileLayoutFixes(view)
              }

              override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                applyMobileLayoutFixes(view)
                isLoading = false
                canGoBack = view?.canGoBack() == true
              }

              override fun doUpdateVisitedHistory(
                view: WebView?,
                url: String?,
                isReload: Boolean,
              ) {
                super.doUpdateVisitedHistory(view, url, isReload)
                canGoBack = view?.canGoBack() == true
              }
            }

          webChromeClient = WebChromeClient()
          loadUrl(url)
          webViewRef = this
        }
      },
      onRelease = { webView ->
        webView.stopLoading()
        webView.destroy()
      },
    )

    if (isLoading) {
      CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
    }
  }
}

private fun applyMobileLayoutFixes(view: WebView?) {
  view?.evaluateJavascript(
    """
    (function() {
      var meta = document.querySelector('meta[name="viewport"]');
      if (!meta) {
        meta = document.createElement('meta');
        meta.name = 'viewport';
        document.head.appendChild(meta);
      }
      meta.setAttribute('content', 'width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no');

      var styleId = 'skillora-android-mobile-fixes';
      if (!document.getElementById(styleId)) {
        var style = document.createElement('style');
        style.id = styleId;
        style.textContent = `
          html, body, #root {
            width: 100% !important;
            max-width: 100% !important;
            overflow-x: clip !important;
            box-sizing: border-box !important;
          }
          *, *::before, *::after {
            box-sizing: border-box;
          }
          @media (max-width: 768px) {
            .navbar-top {
              height: auto !important;
              min-height: 56px !important;
            }
            .navbar-top__inner {
              display: flex !important;
              align-items: center !important;
              justify-content: space-between !important;
              gap: 6px !important;
              padding: 8px 10px !important;
              max-width: 100% !important;
              flex-wrap: nowrap !important;
            }
            .navbar__logo {
              flex-shrink: 0 !important;
              z-index: 2 !important;
            }
            .navbar__nav-capsule {
              position: static !important;
              left: auto !important;
              transform: none !important;
              z-index: 2 !important;
              flex: 0 1 auto !important;
              min-width: 0 !important;
              gap: 2px !important;
              padding: 3px 5px !important;
            }
            .navbar__capsule-item {
              padding: 5px 8px !important;
              gap: 4px !important;
            }
            .navbar__capsule-item span {
              display: none !important;
            }
            .navbar-top__right {
              position: relative !important;
              z-index: 5 !important;
              flex-shrink: 0 !important;
              gap: 6px !important;
            }
            .theme-toggle {
              flex-shrink: 0 !important;
            }
            .theme-toggle__track {
              width: 44px !important;
              height: 24px !important;
              padding: 0 4px !important;
            }
            .theme-toggle__thumb {
              width: 18px !important;
              height: 18px !important;
              top: 2px !important;
              left: 2px !important;
            }
            .theme-toggle__track.dark .theme-toggle__thumb {
              transform: translate(20px) !important;
            }
            .navbar__auth-group {
              gap: 4px !important;
            }
            .navbar__link {
              padding: 4px 8px !important;
              font-size: 0.72rem !important;
              white-space: nowrap !important;
            }
            .navbar__signup-btn {
              padding: 5px 10px !important;
              font-size: 0.72rem !important;
            }
            .navbar__notif-btn, .navbar__avatar {
              width: 32px !important;
              height: 32px !important;
            }
            .hero {
              width: 100% !important;
              max-width: 100% !important;
              padding-left: 14px !important;
              padding-right: 14px !important;
              box-sizing: border-box !important;
            }
            .hero__badge {
              max-width: 100% !important;
              flex-wrap: wrap !important;
              white-space: normal !important;
              text-align: center !important;
            }
            .hero__bubbles {
              position: relative !important;
              top: auto !important;
              right: auto !important;
              bottom: auto !important;
              left: auto !important;
              inset: auto !important;
              display: grid !important;
              grid-template-columns: repeat(2, minmax(0, 1fr)) !important;
              gap: 10px !important;
              width: 100% !important;
              max-width: 100% !important;
              margin: 24px auto 0 !important;
              box-sizing: border-box !important;
            }
            .hero__stat-card {
              position: static !important;
              top: auto !important;
              right: auto !important;
              bottom: auto !important;
              left: auto !important;
              width: 100% !important;
              min-width: 0 !important;
              max-width: 100% !important;
              padding: 12px 10px !important;
              box-sizing: border-box !important;
              animation: none !important;
              transform: none !important;
            }
            .hero__stat-num {
              font-size: clamp(1rem, 4.2vw, 1.2rem) !important;
              white-space: normal !important;
              word-break: break-word !important;
              text-align: center !important;
            }
            .hero__stat-label {
              font-size: 0.68rem !important;
              line-height: 1.3 !important;
              white-space: normal !important;
              overflow-wrap: break-word !important;
              word-break: break-word !important;
              text-align: center !important;
              max-width: 100% !important;
            }
            .podium {
              grid-template-columns: minmax(0, 1fr) !important;
            }
            .podium-card {
              min-width: 0 !important;
              max-width: 100% !important;
            }
            .lb-table {
              width: 100% !important;
              max-width: 100% !important;
            }
            .lb-table__header {
              display: grid !important;
              grid-template-columns: 32px minmax(0, 1fr) auto !important;
              gap: 8px !important;
              padding: 10px 12px !important;
            }
            .lb-table__header > :nth-child(3),
            .lb-table__header > :nth-child(4),
            .lb-table__header > :nth-child(5),
            .lb-table__header > :nth-child(6),
            .lb-table__header > :nth-child(8) {
              display: none !important;
            }
            .lb-row {
              display: grid !important;
              grid-template-columns: 32px minmax(0, 1fr) auto !important;
              grid-auto-rows: auto !important;
              gap: 6px 10px !important;
              padding: 12px !important;
              align-items: center !important;
              width: 100% !important;
              max-width: 100% !important;
              box-sizing: border-box !important;
            }
            .lb-row > :nth-child(3),
            .lb-row > :nth-child(4),
            .lb-row > :nth-child(5),
            .lb-row > :nth-child(6) {
              display: none !important;
            }
            .lb-row > :nth-child(1) {
              grid-column: 1 !important;
              grid-row: 1 !important;
            }
            .lb-row > :nth-child(2) {
              grid-column: 2 !important;
              grid-row: 1 !important;
              min-width: 0 !important;
            }
            .lb-row > :nth-child(7) {
              grid-column: 3 !important;
              grid-row: 1 !important;
              text-align: right !important;
              white-space: nowrap !important;
            }
            .lb-row > :nth-child(8) {
              grid-column: 2 / 4 !important;
              grid-row: 2 !important;
              justify-self: start !important;
              max-width: 100% !important;
            }
            .lb-user {
              min-width: 0 !important;
              max-width: 100% !important;
            }
            .lb-user > div:last-child {
              min-width: 0 !important;
              flex: 1 1 0% !important;
              overflow: hidden !important;
            }
            .lb-user__name {
              white-space: normal !important;
              overflow-wrap: anywhere !important;
              word-break: break-word !important;
            }
            .lb-user__roll {
              white-space: nowrap !important;
              overflow: hidden !important;
              text-overflow: ellipsis !important;
            }
            .tier-badge {
              max-width: 100% !important;
              white-space: normal !important;
            }
            .footer {
              padding: 28px 12px 24px !important;
              max-width: 100% !important;
            }
            .footer__container {
              width: 100% !important;
              max-width: 100% !important;
              min-width: 0 !important;
              gap: 24px !important;
            }
            .footer__team-section {
              width: 100% !important;
              max-width: 100% !important;
              min-width: 0 !important;
              padding: 18px 14px !important;
              overflow: hidden !important;
            }
            .footer__team-header {
              width: 100% !important;
              max-width: 100% !important;
              margin: 0 auto 18px !important;
            }
            .footer__team-badge {
              display: inline-flex !important;
              flex-wrap: wrap !important;
              justify-content: center !important;
              max-width: 100% !important;
              padding: 5px 12px !important;
              font-size: 0.72rem !important;
              line-height: 1.35 !important;
              text-align: center !important;
              white-space: normal !important;
              word-break: break-word !important;
            }
            .footer__team-title {
              font-size: clamp(1.1rem, 4.8vw, 1.4rem) !important;
              line-height: 1.25 !important;
              max-width: 100% !important;
              overflow-wrap: break-word !important;
              word-break: break-word !important;
            }
            .footer__team-desc {
              font-size: 0.85rem !important;
              max-width: 100% !important;
              overflow-wrap: break-word !important;
            }
            .footer__team-grid {
              display: grid !important;
              grid-template-columns: minmax(0, 1fr) !important;
              gap: 10px !important;
              width: 100% !important;
              max-width: 100% !important;
            }
            .footer__member-card {
              width: 100% !important;
              min-width: 0 !important;
              max-width: 100% !important;
              padding: 10px 12px !important;
            }
            .footer__member-info {
              min-width: 0 !important;
              flex: 1 1 0% !important;
            }
            .footer__member-name {
              flex-wrap: wrap !important;
              min-width: 0 !important;
            }
            .footer__member-role, .footer__member-email {
              white-space: normal !important;
              overflow-wrap: anywhere !important;
              word-break: break-word !important;
            }
            .footer__directory, .footer__col, .footer__disclaimer, .footer__copyright {
              min-width: 0 !important;
              max-width: 100% !important;
              overflow-wrap: break-word !important;
            }
          }
          @media (max-width: 430px) {
            .navbar__logo-text {
              display: none !important;
            }
          }
        `;
        (document.head || document.documentElement).appendChild(style);
      }
    })();
    """.trimIndent(),
    null,
  )
}

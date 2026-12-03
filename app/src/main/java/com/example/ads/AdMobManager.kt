/*
 * SaharNoor v2.0 — "Har Sahar, Ek Noor"
 * Creator & Developer: Hanan
 * © 2026 Hanan Talib. All rights reserved.
 */
package com.example.ads

import android.content.Context
import android.util.Log
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.BuildConfig
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Centralized Google AdMob configuration.
 *
 * Switch between Google's official test banner ID and the live Banner Ad Unit ID
 * in this single file:
 * - Set [USE_TEST_ADS] to `true` to always load Google's official test banner.
 * - Set [USE_TEST_ADS] to `false` to always load the live production banner.
 * - Default (`BuildConfig.DEBUG`) automatically uses test ads in debug builds and
 *   live ads in release builds to comply with AdMob invalid-traffic policies.
 */
object AdMobConfig {
    const val ADMOB_APP_ID = "ca-app-pub-5565368952365420~7968160247"

    // Google's official test banner ad unit ID (safe for debug/emulator testing)
    const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"

    // SaharNoor live production banner ad unit ID
    const val LIVE_BANNER_AD_UNIT_ID = "ca-app-pub-5565368952365420/8250784166"

    // Change to `true` or `false` to override debug/release automatic switching
    val USE_TEST_ADS: Boolean = BuildConfig.DEBUG

    val bannerAdUnitId: String
        get() = if (USE_TEST_ADS) TEST_BANNER_AD_UNIT_ID else LIVE_BANNER_AD_UNIT_ID
}

/**
 * Safe, non-blocking Mobile Ads SDK initializer.
 * Runs off the main thread so app startup and splash animations never stall.
 */
object AdMobInitializer {
    private val initialized = AtomicBoolean(false)
    private val initScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun initializeAsync(context: Context) {
        if (!initialized.compareAndSet(false, true)) return
        val appContext = context.applicationContext
        initScope.launch {
            runCatching {
                MobileAds.initialize(appContext) {
                    Log.d("AdMobInitializer", "Google Mobile Ads SDK initialized")
                }
            }.onFailure { err ->
                initialized.set(false)
                Log.w("AdMobInitializer", "MobileAds initialization deferred/failed: ${err.message}")
            }
        }
    }
}

/**
 * Adaptive Google AdMob Banner Ad composable.
 *
 * - Keeps the underlying [AdView] attached at 0.dp height while loading so requests execute.
 * - Expands to the banner height once [AdListener.onAdLoaded] succeeds.
 * - Collapses cleanly to 0.dp height if [AdListener.onAdFailedToLoad] fires, leaving zero blank space.
 */
@Composable
fun AdMobBannerAd(
    modifier: Modifier = Modifier,
    adUnitId: String = AdMobConfig.bannerAdUnitId,
    onBannerVisibilityChanged: (isVisible: Boolean, heightDp: Dp) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val latestOnVisibilityChanged by rememberUpdatedState(onBannerVisibilityChanged)

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        val widthDp = maxWidth.value.toInt().coerceAtLeast(320)
        val adSize = remember(context, widthDp) {
            AdSize.getCurrentOrientationAnchoredAdaptiveBannerAdSize(context, widthDp)
        }
        val targetHeightDp = remember(adSize) {
            val h = adSize.height.takeIf { it > 0 } ?: 50
            h.dp
        }

        var isAdLoaded by remember(adUnitId, widthDp) { mutableStateOf(false) }

        val adView = remember(context, adUnitId, adSize) {
            AdView(context).apply {
                this.adUnitId = adUnitId
                setAdSize(adSize)
                adListener = object : AdListener() {
                    override fun onAdLoaded() {
                        isAdLoaded = true
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        isAdLoaded = false
                        Log.w("AdMobBannerAd", "Banner failed to load (${error.code}): ${error.message}")
                    }
                }
                loadAd(AdRequest.Builder().build())
            }
        }

        LaunchedEffect(isAdLoaded, targetHeightDp) {
            latestOnVisibilityChanged(isAdLoaded, if (isAdLoaded) targetHeightDp else 0.dp)
        }

        DisposableEffect(adView) {
            onDispose {
                latestOnVisibilityChanged(false, 0.dp)
                runCatching { adView.destroy() }
            }
        }

        AndroidView(
            factory = { adView },
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isAdLoaded) targetHeightDp else 0.dp)
                .alpha(if (isAdLoaded) 1f else 0f)
                .testTag("admob_banner_ad")
        )
    }
}

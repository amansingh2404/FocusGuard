package com.focusguard.app.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.focusguard.app.BuildConfig
import com.focusguard.app.common.isSystemPackage
import com.focusguard.app.domain.usecase.blocking.BlockingAction
import com.focusguard.app.domain.usecase.blocking.HandleAppOpenedUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import javax.inject.Inject

@AndroidEntryPoint
class FocusAccessibilityService : AccessibilityService() {
    @Inject lateinit var handleAppOpenedUseCase: HandleAppOpenedUseCase
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var lastPackage: String? = null
    private var overlayActive = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        serviceInfo = serviceInfo?.apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            notificationTimeout = 100
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (pkg == lastPackage || pkg.isSystemPackage() || pkg == BuildConfig.APPLICATION_ID) return
        lastPackage = pkg
        scope.launch {
            when (val action = handleAppOpenedUseCase(pkg)) {
                is BlockingAction.Allow -> dismiss()
                else -> show(action, pkg)
            }
        }
    }

    private fun show(action: BlockingAction, pkg: String) {
        if (overlayActive) return; overlayActive = true
        startService(BlockingOverlayService.createIntent(this, action, pkg))
    }
    private fun dismiss() {
        if (!overlayActive) return; overlayActive = false
        stopService(Intent(this, BlockingOverlayService::class.java))
    }
    override fun onInterrupt() = scope.cancel()
    override fun onDestroy() { scope.cancel(); super.onDestroy() }
}

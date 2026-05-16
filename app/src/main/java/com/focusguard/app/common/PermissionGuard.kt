package com.focusguard.app.common

import android.content.Context
import android.provider.Settings
import com.focusguard.app.service.FocusAccessibilityService
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

object PermissionGuard {
    fun hasOverlayPermission(ctx: Context): Boolean = Settings.canDrawOverlays(ctx)

    fun hasAccessibilityEnabled(ctx: Context): Boolean {
        val svc = "${ctx.packageName}/${FocusAccessibilityService::class.java.canonicalName}"
        val enabled = Settings.Secure.getString(
            ctx.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabled.contains(svc)
    }

    fun observePermissions(ctx: Context): Flow<Boolean> = flow {
        while (true) {
            emit(hasOverlayPermission(ctx) && hasAccessibilityEnabled(ctx))
            delay(3_000L)
        }
    }
}
